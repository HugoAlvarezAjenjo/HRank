package es.hugoalvarezajenjo.hrank.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PhaseListTest {

    @Test
    void parseTrimsAndSkipsBlankLines() {
        assertThat(PhaseList.parse("  Idea \n\n Build\r\nPitch  \n")).containsExactly("Idea", "Build", "Pitch");
    }

    @Test
    void parseRejectsEmptyText() {
        assertThatThrownBy(() -> PhaseList.parse(" \n "))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("error.phases.empty");
    }

    @Test
    void parseRejectsTooManyPhases() {
        String text = "phase\n".repeat(PhaseList.MAX_PHASES + 1);

        assertThatThrownBy(() -> PhaseList.parse(text)).hasMessage("error.phases.tooMany");
    }

    @Test
    void parseRejectsLongNames() {
        assertThatThrownBy(() -> PhaseList.parse("x".repeat(PhaseList.MAX_NAME_LENGTH + 1)))
                .hasMessage("error.phases.tooLong");
    }

    @Test
    void formatIsTheInverseOfParse() {
        assertThat(PhaseList.parse(PhaseList.format(List.of("A", "B")))).containsExactly("A", "B");
    }
}
