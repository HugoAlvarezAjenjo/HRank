const root = document.getElementById('scoreboard');
const slug = root.dataset.slug;
const api = `/api/h/${encodeURIComponent(slug)}`;
const FALLBACK_REFRESH_MS = 60_000;
const LAST_MINUTES_MS = 15 * 60_000;

let endsAt = null;
let eventSource = null;
const timers = [];

async function refresh() {
    const response = await fetch(api, {cache: 'no-store'});
    if (response.status === 404) {
        showGone();
        return;
    }
    if (!response.ok) {
        return;
    }
    const snapshot = await response.json();
    endsAt = snapshot.endsAt ? new Date(snapshot.endsAt).getTime() : null;
    document.getElementById('title').textContent = snapshot.title;
    document.title = `${snapshot.title} · HRank`;
    renderLogos(snapshot.logoIds);
    renderTeams(snapshot.teams);
    updateCountdown();
}

let logoKey = null;

function renderLogos(logoIds) {
    const key = logoIds.join();
    if (key === logoKey) {
        return;
    }
    logoKey = key;
    document.getElementById('logos').replaceChildren(...logoIds.map((id) => {
        const img = document.createElement('img');
        img.src = `/h/${encodeURIComponent(slug)}/logos/${id}`;
        img.alt = '';
        return img;
    }));
}

function renderTeams(teams) {
    document.getElementById('teamCount').textContent = teams.length;
    const average = teams.length === 0 ? 0 : teams.reduce((sum, team) => sum + team.percentage, 0) / teams.length;
    document.getElementById('average').textContent = `${Math.round(average)}%`;

    const board = document.getElementById('teams');
    if (teams.length === 0) {
        const empty = document.createElement('p');
        empty.className = 'empty';
        empty.textContent = root.dataset.empty;
        board.replaceChildren(empty);
        return;
    }
    board.replaceChildren(...teams.map(teamCard));
}

function teamCard(team, index) {
    const card = document.createElement('article');
    card.className = 'team-card';

    const header = document.createElement('div');
    header.className = 'team-header';
    const name = document.createElement('h2');
    name.textContent = team.name;
    const percentage = document.createElement('span');
    percentage.className = 'pill';
    percentage.textContent = `${team.percentage}%`;
    header.append(name, percentage);

    const phase = document.createElement('p');
    phase.className = 'phase';
    phase.textContent = `${team.phase} · ${team.phaseIndex + 1}/${team.phaseCount}`;

    const bar = document.createElement('div');
    bar.className = 'bar';
    const fill = document.createElement('div');
    fill.className = `fill color-${index % 6}`;
    fill.style.width = `${team.percentage}%`;
    bar.append(fill);

    card.append(header, phase, bar);
    return card;
}

function updateCountdown() {
    const element = document.getElementById('countdown');
    if (endsAt === null) {
        element.textContent = '--:--:--';
        element.className = '';
        return;
    }
    const remaining = endsAt - Date.now();
    if (remaining <= 0) {
        element.textContent = root.dataset.finished;
        element.className = 'finished';
        return;
    }
    const pad = (value) => String(value).padStart(2, '0');
    const hours = Math.floor(remaining / 3_600_000);
    const minutes = Math.floor((remaining % 3_600_000) / 60_000);
    const seconds = Math.floor((remaining % 60_000) / 1000);
    element.textContent = `${pad(hours)}:${pad(minutes)}:${pad(seconds)}`;
    element.className = remaining < LAST_MINUTES_MS ? 'ending' : '';
}

function listen() {
    const connection = document.getElementById('connection');
    eventSource = new EventSource(`${api}/events`);
    eventSource.addEventListener('changed', refresh);
    eventSource.onopen = () => {
        connection.hidden = true;
        refresh();
    };
    eventSource.onerror = () => {
        connection.hidden = false;
    };
}

/** The hackathon was deleted or its URL changed: stop updating and say so instead of showing stale data. */
function showGone() {
    eventSource?.close();
    timers.forEach(clearInterval);
    document.getElementById('connection').hidden = true;
    const message = document.createElement('p');
    message.className = 'empty';
    message.textContent = root.dataset.gone;
    document.getElementById('teams').replaceChildren(message);
    document.getElementById('countdown').textContent = '--:--:--';
}

refresh();
listen();
timers.push(setInterval(updateCountdown, 1000), setInterval(refresh, FALLBACK_REFRESH_MS));
