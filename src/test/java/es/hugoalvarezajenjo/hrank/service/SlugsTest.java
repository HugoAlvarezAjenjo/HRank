package es.hugoalvarezajenjo.hrank.service;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SlugsTest {

    @Test
    void fromTitleStripsAccentsAndSymbols() {
        assertThat(Slugs.fromTitle("Hackatón ETSISI · 2027!")).isEqualTo("hackaton-etsisi-2027");
    }

    @Test
    void fromTitleFallsBackWhenNothingIsLeft() {
        assertThat(Slugs.fromTitle("¡¡¡")).isEqualTo("hackathon");
    }

    @Test
    void fromTitleCutsLongTitlesWithoutTrailingDash() {
        String slug = Slugs.fromTitle("a".repeat(59) + " bcd");

        assertThat(slug).hasSizeLessThanOrEqualTo(Slugs.MAX_LENGTH).doesNotEndWith("-");
    }

    @Test
    void uniqueAddsTheFirstFreeSuffix() {
        Set<String> taken = Set.of("demo", "demo-2");

        assertThat(Slugs.unique("demo", taken::contains)).isEqualTo("demo-3");
    }

    @Test
    void uniqueKeepsTheMaximumLength() {
        String base = "a".repeat(Slugs.MAX_LENGTH);

        String slug = Slugs.unique(base, Set.of(base)::contains);

        assertThat(slug).hasSize(Slugs.MAX_LENGTH).endsWith("-2");
    }

    @Test
    void isValidChecksFormatAndLength() {
        assertThat(Slugs.isValid("hack-2027")).isTrue();
        assertThat(Slugs.isValid("ab")).isFalse();
        assertThat(Slugs.isValid("Hack")).isFalse();
        assertThat(Slugs.isValid("-hack")).isFalse();
        assertThat(Slugs.isValid("hack--2027")).isFalse();
        assertThat(Slugs.isValid(null)).isFalse();
    }
}
