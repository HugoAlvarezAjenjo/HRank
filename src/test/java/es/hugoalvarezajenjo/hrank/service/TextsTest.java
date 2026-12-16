package es.hugoalvarezajenjo.hrank.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TextsTest {

    @Test
    void returnsTheStrippedValue() {
        assertThat(Texts.required("  Los Lambdas ", 20, "key")).isEqualTo("Los Lambdas");
    }

    @Test
    void acceptsExactlyTheMaximumLength() {
        assertThat(Texts.required("x".repeat(5), 5, "key")).hasSize(5);
    }

    @Test
    void rejectsBlankAndNull() {
        assertThatThrownBy(() -> Texts.required("   ", 5, "error.key")).hasMessage("error.key");
        assertThatThrownBy(() -> Texts.required(null, 5, "error.key")).hasMessage("error.key");
    }

    @Test
    void rejectsTooLongWithTheLimitAsArgument() {
        assertThatThrownBy(() -> Texts.required("x".repeat(6), 5, "error.key"))
                .isInstanceOfSatisfying(InvalidInputException.class,
                        e -> assertThat(e.getArgs()).containsExactly(5));
    }
}
