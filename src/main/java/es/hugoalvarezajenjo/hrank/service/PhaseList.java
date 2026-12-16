package es.hugoalvarezajenjo.hrank.service;

import java.util.List;

/** Parses the organizer's phase list: one phase per line, in order. */
public final class PhaseList {
    public static final int MAX_PHASES = 20;
    public static final int MAX_NAME_LENGTH = 40;

    private PhaseList() {
    }

    public static List<String> parse(String text) {
        List<String> phases = (text == null ? "" : text).lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .toList();
        if (phases.isEmpty()) {
            throw new InvalidInputException("error.phases.empty");
        }
        if (phases.size() > MAX_PHASES) {
            throw new InvalidInputException("error.phases.tooMany", MAX_PHASES);
        }
        if (phases.stream().anyMatch(phase -> phase.length() > MAX_NAME_LENGTH)) {
            throw new InvalidInputException("error.phases.tooLong", MAX_NAME_LENGTH);
        }
        return phases;
    }

    public static String format(List<String> phases) {
        return String.join("\n", phases);
    }
}
