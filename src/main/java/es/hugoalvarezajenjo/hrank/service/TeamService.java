package es.hugoalvarezajenjo.hrank.service;

import es.hugoalvarezajenjo.hrank.domain.Hackathon;
import es.hugoalvarezajenjo.hrank.domain.Team;
import es.hugoalvarezajenjo.hrank.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TeamService {
    public static final int MAX_NAME_LENGTH = 60;

    private final TeamRepository teamRepository;
    private final HackathonService hackathonService;
    private final AccessCodes accessCodes;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<Team> findByHackathon(Long hackathonId) {
        return teamRepository.findByHackathonIdOrderByIdAsc(hackathonId);
    }

    @Transactional(readOnly = true)
    public Optional<Team> findByAccessCode(String code) {
        String normalized = AccessCodes.normalize(code);
        if (!AccessCodes.isWellFormed(normalized)) {
            return Optional.empty();
        }
        return teamRepository.findByAccessCode(normalized);
    }

    @Transactional(readOnly = true)
    public Team get(Long teamId) {
        return teamRepository.findById(teamId).orElseThrow(NotFoundException::new);
    }

    @Transactional
    public Team create(Long hackathonId, Long accountId, String name) {
        Hackathon hackathon = hackathonService.getOwned(hackathonId, accountId);
        Team team = new Team();
        team.setHackathon(hackathon);
        team.setName(validName(name));
        team.setAccessCode(newCode());
        team.setUpdatedAt(clock.instant());
        teamRepository.save(team);
        events.publishEvent(new ScoreboardChanged(hackathonId));
        return team;
    }

    /** Organizer edit: name and status in one go, as on the admin panel table. */
    @Transactional
    public void update(Long hackathonId, Long accountId, Long teamId, String name, int phaseIndex, int percentage) {
        Team team = getOwned(hackathonId, accountId, teamId);
        team.setName(validName(name));
        applyStatus(team, phaseIndex, percentage);
    }

    @Transactional
    public void updateStatus(Long teamId, int phaseIndex, int percentage) {
        applyStatus(get(teamId), phaseIndex, percentage);
    }

    @Transactional
    public void regenerateCode(Long hackathonId, Long accountId, Long teamId) {
        getOwned(hackathonId, accountId, teamId).setAccessCode(newCode());
    }

    @Transactional
    public void delete(Long hackathonId, Long accountId, Long teamId) {
        teamRepository.delete(getOwned(hackathonId, accountId, teamId));
        events.publishEvent(new ScoreboardChanged(hackathonId));
    }

    private Team getOwned(Long hackathonId, Long accountId, Long teamId) {
        hackathonService.getOwned(hackathonId, accountId);
        Team team = get(teamId);
        if (!team.getHackathon().getId().equals(hackathonId)) {
            throw new NotFoundException();
        }
        return team;
    }

    private void applyStatus(Team team, int phaseIndex, int percentage) {
        int phaseCount = team.getHackathon().getPhases().size();
        if (phaseIndex < 0 || phaseIndex >= phaseCount) {
            throw new InvalidInputException("error.team.invalidPhase");
        }
        if (percentage < 0 || percentage > 100) {
            throw new InvalidInputException("error.team.invalidPercentage");
        }
        team.setPhaseIndex(phaseIndex);
        team.setPercentage(percentage);
        team.setUpdatedAt(clock.instant());
        events.publishEvent(new ScoreboardChanged(team.getHackathon().getId()));
    }

    private String newCode() {
        String code;
        do {
            code = accessCodes.generate();
        } while (teamRepository.existsByAccessCode(code));
        return code;
    }

    private static String validName(String name) {
        String stripped = name == null ? "" : name.strip();
        if (stripped.isEmpty() || stripped.length() > MAX_NAME_LENGTH) {
            throw new InvalidInputException("error.team.invalidName", MAX_NAME_LENGTH);
        }
        return stripped;
    }
}
