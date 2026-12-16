package es.hugoalvarezajenjo.hrank.controller;

import es.hugoalvarezajenjo.hrank.service.HackathonService;
import es.hugoalvarezajenjo.hrank.service.ScoreboardEvents;
import es.hugoalvarezajenjo.hrank.service.ScoreboardService;
import es.hugoalvarezajenjo.hrank.service.ScoreboardSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/h/{slug}")
@RequiredArgsConstructor
public class ScoreboardApiController {
    private final ScoreboardService scoreboardService;
    private final ScoreboardEvents scoreboardEvents;
    private final HackathonService hackathonService;

    @GetMapping
    public ScoreboardSnapshot snapshot(@PathVariable String slug) {
        return scoreboardService.snapshot(slug);
    }

    @GetMapping("/events")
    public SseEmitter events(@PathVariable String slug) {
        return scoreboardEvents.subscribe(hackathonService.getBySlug(slug).getId());
    }
}
