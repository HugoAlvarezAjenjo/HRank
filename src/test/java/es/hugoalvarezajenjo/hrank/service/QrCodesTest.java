package es.hugoalvarezajenjo.hrank.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class QrCodesTest {

    @Test
    void producesASquareSvgWithModules() {
        String svg = QrCodes.svg("https://hrank.example/join?code=ABCDEFGHHJKMNPQR");

        assertThat(svg).startsWith("<svg").endsWith("</svg>").contains("h1v1h-1z");
        assertThat(svg).containsPattern("viewBox=\"0 0 (\\d+) \\1\"");
    }

    @Test
    void doesNotEmbedTheEncodedText() {
        assertThat(QrCodes.svg("<script>")).doesNotContain("<script>");
    }
}
