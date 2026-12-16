package es.hugoalvarezajenjo.hrank.controller;

import es.hugoalvarezajenjo.hrank.domain.Team;
import es.hugoalvarezajenjo.hrank.security.LoginAttemptLimiter;
import es.hugoalvarezajenjo.hrank.security.RateLimitKeys;
import es.hugoalvarezajenjo.hrank.security.TeamSessions;
import es.hugoalvarezajenjo.hrank.service.TeamService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/** Team entry: the QR opens GET /join?code=..., and the home page form posts the code by hand. */
@Controller
@RequiredArgsConstructor
public class TeamJoinController {
    private final TeamService teamService;
    private final TeamSessions teamSessions;
    private final LoginAttemptLimiter limiter;

    @GetMapping("/join")
    public String joinPage(@RequestParam(required = false) String code,
                           HttpServletRequest request, HttpServletResponse response) {
        if (code == null || code.isBlank()) {
            return "index";
        }
        return join(code, request, response);
    }

    @PostMapping("/join")
    public String join(@RequestParam String code, HttpServletRequest request, HttpServletResponse response) {
        String key = RateLimitKeys.join(request);
        if (limiter.isBlocked(key)) {
            return "redirect:/join?blocked";
        }
        Optional<Team> team = teamService.findByAccessCode(code);
        if (team.isEmpty()) {
            limiter.recordFailure(key);
            return "redirect:/join?invalid";
        }
        teamSessions.signIn(team.get(), request, response);
        return "redirect:/team";
    }
}
