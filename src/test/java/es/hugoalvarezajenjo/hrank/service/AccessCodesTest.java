package es.hugoalvarezajenjo.hrank.service;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class AccessCodesTest {
    private final AccessCodes accessCodes = new AccessCodes();

    @Test
    void generatedCodesUseTheAlphabetAndLength() {
        String code = accessCodes.generate();

        assertThat(code).hasSize(AccessCodes.LENGTH);
        assertThat(AccessCodes.isWellFormed(code)).isTrue();
    }

    @Test
    void generatedCodesDoNotRepeat() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            codes.add(accessCodes.generate());
        }
        assertThat(codes).hasSize(1000);
    }

    @Test
    void alphabetExcludesLookAlikes() {
        assertThat(AccessCodes.ALPHABET).doesNotContain("0", "O", "1", "I", "L", "U", "V");
    }

    @Test
    void normalizeAcceptsTypedFormattedCodes() {
        assertThat(AccessCodes.normalize(" abcd-efgh hjkm-npqr ")).isEqualTo("ABCDEFGHHJKMNPQR");
    }

    @Test
    void normalizeHandlesNull() {
        assertThat(AccessCodes.normalize(null)).isEmpty();
    }

    @Test
    void wellFormedRejectsWrongLengthAndCharacters() {
        assertThat(AccessCodes.isWellFormed("ABCD")).isFalse();
        assertThat(AccessCodes.isWellFormed("ABCDEFGHHJKMNPQ0")).isFalse();
    }

    @Test
    void formatGroupsInFours() {
        assertThat(AccessCodes.format("ABCDEFGHHJKMNPQR")).isEqualTo("ABCD-EFGH-HJKM-NPQR");
    }
}
