package es.hugoalvarezajenjo.hrank.service;

import es.hugoalvarezajenjo.hrank.domain.Hackathon;
import es.hugoalvarezajenjo.hrank.domain.Team;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ScoreboardService {
    private final HackathonService hackathonService;
    private final TeamService teamService;
    private final LogoService logoService;

    @Transactional(readOnly = true)
    public ScoreboardSnapshot snapshot(String slug) {
        Hackathon hackathon = hackathonService.getBySlug(slug);
        List<String> phases = hackathon.getPhases();
        List<ScoreboardSnapshot.TeamStatus> teams = teamService.findByHackathon(hackathon.getId()).stream()
                .map(team -> status(team, phases))
                .toList();
        return new ScoreboardSnapshot(hackathon.getTitle(), hackathon.endsAt(),
                logoService.findIds(hackathon.getId()), teams);
    }

    private static ScoreboardSnapshot.TeamStatus status(Team team, List<String> phases) {
        int index = Math.min(team.getPhaseIndex(), phases.size() - 1);
        return new ScoreboardSnapshot.TeamStatus(team.getName(), phases.get(index), index, phases.size(),
                team.getPercentage());
    }
}
