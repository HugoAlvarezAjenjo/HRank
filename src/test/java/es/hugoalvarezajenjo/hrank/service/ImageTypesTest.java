package es.hugoalvarezajenjo.hrank.service;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class ImageTypesTest {

    @Test
    void detectsPng() {
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0};

        assertThat(ImageTypes.detect(png)).contains("image/png");
    }

    @Test
    void detectsJpeg() {
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};

        assertThat(ImageTypes.detect(jpeg)).contains("image/jpeg");
    }

    @Test
    void detectsWebp() {
        byte[] webp = "RIFF\0\0\0\0WEBPVP8 ".getBytes(StandardCharsets.ISO_8859_1);

        assertThat(ImageTypes.detect(webp)).contains("image/webp");
    }

    @Test
    void rejectsSvgEvenIfNamedAsImage() {
        byte[] svg = "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>"
                .getBytes(StandardCharsets.UTF_8);

        assertThat(ImageTypes.detect(svg)).isEmpty();
    }

    @Test
    void rejectsShortInput() {
        assertThat(ImageTypes.detect(new byte[]{(byte) 0xFF})).isEmpty();
    }
}
