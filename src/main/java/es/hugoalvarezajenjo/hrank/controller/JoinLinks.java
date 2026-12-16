package es.hugoalvarezajenjo.hrank.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

/** Builds the absolute URL a team's QR code points to. */
@Component
public class JoinLinks {
    private final String publicUrl;

    public JoinLinks(@Value("${hrank.public-url}") String publicUrl) {
        this.publicUrl = publicUrl == null ? "" : publicUrl.strip();
    }

    public String forCode(String code) {
        UriComponentsBuilder base = publicUrl.isEmpty()
                ? ServletUriComponentsBuilder.fromCurrentContextPath()
                : UriComponentsBuilder.fromUriString(publicUrl);
        return base.path("/join").queryParam("code", code).build().toUriString();
    }
}
