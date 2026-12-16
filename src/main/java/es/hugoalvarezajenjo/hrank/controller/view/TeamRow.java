package es.hugoalvarezajenjo.hrank.controller.view;

import es.hugoalvarezajenjo.hrank.domain.Team;
import es.hugoalvarezajenjo.hrank.service.AccessCodes;

public record TeamRow(Long id, String name, int phaseIndex, int percentage, String code) {

    public static TeamRow of(Team team) {
        return new TeamRow(team.getId(), team.getName(), team.getPhaseIndex(), team.getPercentage(),
                AccessCodes.format(team.getAccessCode()));
    }
}
