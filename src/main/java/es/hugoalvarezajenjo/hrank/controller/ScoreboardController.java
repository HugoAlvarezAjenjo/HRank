package es.hugoalvarezajenjo.hrank.controller;

import es.hugoalvarezajenjo.hrank.domain.Logo;
import es.hugoalvarezajenjo.hrank.service.HackathonService;
import es.hugoalvarezajenjo.hrank.service.LogoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.Duration;

@Controller
@RequiredArgsConstructor
public class ScoreboardController {
    private final HackathonService hackathonService;
    private final LogoService logoService;

    @GetMapping("/h/{slug}")
    public String scoreboard(@PathVariable String slug, Model model) {
        model.addAttribute("hackathon", hackathonService.getBySlug(slug));
        return "scoreboard";
    }

    @GetMapping("/h/{slug}/logos/{logoId}")
    public ResponseEntity<byte[]> logo(@PathVariable String slug, @PathVariable Long logoId) {
        Logo logo = logoService.get(hackathonService.getBySlug(slug).getId(), logoId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(logo.getContentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                .body(logo.getData());
    }
}
