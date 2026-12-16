package es.hugoalvarezajenjo.hrank.controller;

import es.hugoalvarezajenjo.hrank.controller.view.Flash;
import es.hugoalvarezajenjo.hrank.domain.Team;
import es.hugoalvarezajenjo.hrank.security.LoginAttemptLimiter;
import es.hugoalvarezajenjo.hrank.security.LoginLimits;
import es.hugoalvarezajenjo.hrank.security.TeamSessions;
import es.hugoalvarezajenjo.hrank.service.TeamService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Team entry: the QR opens GET /join?code=..., and the home page form posts the code by hand. */
@Controller
@RequiredArgsConstructor
public class TeamJoinController {
    private static final List<String> ENTRY_ERRORS = List.of("invalid", "blocked", "expired");

    private final TeamService teamService;
    private final TeamSessions teamSessions;
    private final LoginLimits limits;

    @GetMapping("/join")
    public String joinPage(@RequestParam(required = false) String code, @RequestParam Map<String, String> params,
                           Model model, HttpServletRequest request, HttpServletResponse response) {
        if (code == null || code.isBlank()) {
            ENTRY_ERRORS.stream().filter(params::containsKey).findFirst()
                    .ifPresent(key -> model.addAttribute("error", Flash.of("join." + key)));
            return "index";
        }
        return join(code, request, response);
    }

    @PostMapping("/join")
    public String join(@RequestParam String code, HttpServletRequest request, HttpServletResponse response) {
        LoginAttemptLimiter limiter = limits.teams();
        String key = request.getRemoteAddr();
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
