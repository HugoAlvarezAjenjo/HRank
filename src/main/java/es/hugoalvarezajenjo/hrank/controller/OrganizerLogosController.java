package es.hugoalvarezajenjo.hrank.controller;

import es.hugoalvarezajenjo.hrank.controller.view.Flash;
import es.hugoalvarezajenjo.hrank.security.AccountUserDetails;
import es.hugoalvarezajenjo.hrank.service.InvalidInputException;
import es.hugoalvarezajenjo.hrank.service.LogoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/organizer/hackathons/{id}/logos")
@RequiredArgsConstructor
public class OrganizerLogosController {
    private static final String BACK = "redirect:/organizer/hackathons/{id}";

    private final LogoService logoService;

    @PostMapping
    public String add(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id,
                      @RequestParam MultipartFile file, RedirectAttributes attributes) throws IOException {
        try {
            logoService.add(id, me.getAccountId(), file.getBytes());
        } catch (InvalidInputException e) {
            Flash.error(attributes, e);
        }
        return BACK;
    }

    @PostMapping("/{logoId}/delete")
    public String delete(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id,
                         @PathVariable Long logoId) {
        logoService.delete(id, me.getAccountId(), logoId);
        return BACK;
    }
}
