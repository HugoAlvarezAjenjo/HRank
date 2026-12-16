package es.hugoalvarezajenjo.hrank.controller;

import es.hugoalvarezajenjo.hrank.controller.view.Flash;
import es.hugoalvarezajenjo.hrank.domain.Team;
import es.hugoalvarezajenjo.hrank.security.TeamPrincipal;
import es.hugoalvarezajenjo.hrank.security.TeamSessionExpiredException;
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
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/team")
@RequiredArgsConstructor
public class TeamPanelController {
    private final TeamSessions teamSessions;
    private final TeamService teamService;
    private final HackathonService hackathonService;

    @GetMapping
    public String panel(@AuthenticationPrincipal TeamPrincipal principal, Model model) {
        Team team = teamSessions.require(principal);
        model.addAttribute("team", team);
        model.addAttribute("hackathon", hackathonService.get(team.getHackathon().getId()));
        return "team-panel";
    }

    @PostMapping
    public String update(@AuthenticationPrincipal TeamPrincipal principal, @RequestParam int phaseIndex,
                         @RequestParam int percentage, RedirectAttributes attributes) {
        Team team = teamSessions.require(principal);
        try {
            teamService.updateStatus(team.getId(), phaseIndex, percentage);
            Flash.notice(attributes, "team.saved");
        } catch (InvalidInputException e) {
            Flash.error(attributes, e);
        }
        return "redirect:/team";
    }

    @ExceptionHandler(TeamSessionExpiredException.class)
    public String expired(HttpServletRequest request) throws ServletException {
        request.logout();
        return "redirect:/join?expired";
    }
}
