<h1 align="center">🏆 HRank 🏆</h1>
<p align="center">Live progress board for hackathons.</p>

**HRank** (short for **HackRank**) lets the organizers of any hackathon project a live board with every team's progress. Teams update their phase and percentage from their phones by scanning a QR code, and the board refreshes on its own.

## Features
- Organizer accounts, each with as many hackathons as they need
- Per hackathon: title, public URL, end time with countdown, logos and its own list of phases
- Teams join with a QR code or a 16-character code, no account needed
- Public scoreboard at `/h/<slug>`, updated live over Server-Sent Events
- Printable QR sheet with one card per team
- Spanish and English, chosen from the browser language

## Run it with Docker

```bash
cp .env.example .env    # set HRANK_ADMIN_EMAIL and HRANK_ADMIN_PASSWORD
docker compose up -d --build
```

The app listens on `http://127.0.0.1:8080`, reachable only from that machine. To use it at an event, put a reverse proxy with HTTPS in front (Caddy, nginx, Traefik) and set `HRANK_PUBLIC_URL` to the public address so the QR codes point to it.

Data lives in the `hrank-data` volume. It is an H2 database for now; PostgreSQL with Flyway comes when the app is deployed for real.

### Configuration

| Variable | Default | Purpose |
|---|---|---|
| `HRANK_ADMIN_EMAIL` | (required on first start) | Email of the admin account |
| `HRANK_ADMIN_PASSWORD` | (required on first start) | Its password, at least 10 characters |
| `HRANK_PUBLIC_URL` | taken from each request | Base URL used in the QR codes |
| `HRANK_TIME_ZONE` | `Europe/Madrid` | Default time zone for new hackathons |
| `PORT` | `8080` | HTTP port |

The admin account is created only when none exists, so changing these variables later does not change its password.

## Organizer guide
1. The admin logs in at `/login` and creates an organizer account in **Accounts**. Share the initial password privately; the organizer can change it in **Password**.
2. The organizer creates a hackathon, then sets the end time, phases and logos in its settings.
3. Add the teams and open **Print QR codes**. Hand each team its card.
4. Project `/h/<slug>` on the big screen. Teams scan their QR and update their status from the phone.
5. If a code leaks, use **New code** on that team: the old code and any open session stop working.

## Development

Requires Java 17 or newer.

```bash
HRANK_ADMIN_EMAIL=admin@local.test HRANK_ADMIN_PASSWORD=change-me-please ./mvnw spring-boot:run
./mvnw test
```

Local data goes to `./data/` (ignored by git).

Code layout under `src/main/java/es/hugoalvarezajenjo/hrank/`:
- `domain`: JPA entities (`Account`, `Hackathon`, `Team`, `Logo`)
- `repository`: Spring Data repositories
- `service`: business rules, plus pure helpers with their own tests (`AccessCodes`, `Slugs`, `PhaseList`, `ImageTypes`, `QrCodes`)
- `security`: Spring Security setup, team sessions and the login rate limiter
- `controller`: MVC controllers and view records

Templates under `src/main/resources/templates/`:
- `layout/`: page shells for [Thymeleaf Layout Dialect](https://ultraq.github.io/thymeleaf-layout-dialect/). `base` is for signed-in pages, `centered` for entry pages and the team panel, `minimal` for full-screen pages. A page declares `layout:decorate="~{layout/base}"` and fills `layout:fragment="content"`.
- `ui.html`: shared components (`card`, `field`, `text-area`, `btn`, `action`, `link-button`, `alert`). Each one documents its parameters at the top. Use them instead of writing the markup by hand, so the UI stays consistent.

## Contributing
Contributions and bug reports are welcome. Open pull requests against the repository and follow existing code style.
