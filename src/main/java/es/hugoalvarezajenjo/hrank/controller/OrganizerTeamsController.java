package es.hugoalvarezajenjo.hrank.controller;

import es.hugoalvarezajenjo.hrank.controller.view.Flash;
import es.hugoalvarezajenjo.hrank.security.AccountUserDetails;
import es.hugoalvarezajenjo.hrank.service.InvalidInputException;
import es.hugoalvarezajenjo.hrank.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizer/hackathons/{id}/teams")
@RequiredArgsConstructor
public class OrganizerTeamsController {
    private static final String BACK = "redirect:/organizer/hackathons/{id}#teams";

    private final TeamService teamService;

    @PostMapping
    public String create(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id,
                         @RequestParam String name, RedirectAttributes attributes) {
        try {
            teamService.create(id, me.getAccountId(), name);
        } catch (InvalidInputException e) {
            Flash.error(attributes, e);
        }
        return BACK;
    }

    @PostMapping("/{teamId}")
    public String update(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id,
                         @PathVariable Long teamId, @RequestParam String name, @RequestParam int phaseIndex,
                         @RequestParam int percentage, RedirectAttributes attributes) {
        try {
            teamService.update(id, me.getAccountId(), teamId, name, phaseIndex, percentage);
            Flash.notice(attributes, "organizer.saved");
        } catch (InvalidInputException e) {
            Flash.error(attributes, e);
        }
        return BACK;
    }

    @PostMapping("/{teamId}/regenerate")
    public String regenerate(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id,
                             @PathVariable Long teamId, RedirectAttributes attributes) {
        teamService.regenerateCode(id, me.getAccountId(), teamId);
        Flash.notice(attributes, "organizer.codeRegenerated");
        return BACK;
    }

    @PostMapping("/{teamId}/delete")
    public String delete(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id,
                         @PathVariable Long teamId) {
        teamService.delete(id, me.getAccountId(), teamId);
        return BACK;
    }
}
