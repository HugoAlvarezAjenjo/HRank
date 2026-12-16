package es.hugoalvarezajenjo.hrank.controller;

import es.hugoalvarezajenjo.hrank.controller.view.Flash;
import es.hugoalvarezajenjo.hrank.domain.Team;
import es.hugoalvarezajenjo.hrank.security.TeamPrincipal;
import es.hugoalvarezajenjo.hrank.security.TeamSessions;
import es.hugoalvarezajenjo.hrank.service.HackathonService;
import es.hugoalvarezajenjo.hrank.service.InvalidInputException;
import es.hugoalvarezajenjo.hrank.service.TeamService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/team")
@RequiredArgsConstructor
public class TeamPanelController {
    private final TeamSessions teamSessions;
    private final TeamService teamService;
    private final HackathonService hackathonService;

    @GetMapping
    public String panel(@AuthenticationPrincipal TeamPrincipal principal, HttpServletRequest request, Model model)
            throws ServletException {
        Optional<Team> team = teamSessions.current(principal);
        if (team.isEmpty()) {
            return expired(request);
        }
        model.addAttribute("team", team.get());
        model.addAttribute("hackathon", hackathonService.get(team.get().getHackathon().getId()));
        return "team-panel";
    }

    @PostMapping
    public String update(@AuthenticationPrincipal TeamPrincipal principal, @RequestParam int phaseIndex,
                         @RequestParam int percentage, HttpServletRequest request, RedirectAttributes attributes)
            throws ServletException {
        Optional<Team> team = teamSessions.current(principal);
        if (team.isEmpty()) {
            return expired(request);
        }
        try {
            teamService.updateStatus(team.get().getId(), phaseIndex, percentage);
            Flash.notice(attributes, "team.saved");
        } catch (InvalidInputException e) {
            Flash.error(attributes, e);
        }
        return "redirect:/team";
    }

    private static String expired(HttpServletRequest request) throws ServletException {
        request.logout();
        return "redirect:/join?expired";
    }
}
