package es.hugoalvarezajenjo.hrank.service;

import java.time.Instant;
import java.util.List;

/** Public scoreboard data. It must never carry access codes or owner details. */
public record ScoreboardSnapshot(String title, Instant endsAt, List<Long> logoIds, List<TeamStatus> teams) {

    public record TeamStatus(String name, String phase, int phaseIndex, int phaseCount, int percentage) {
    }
}
