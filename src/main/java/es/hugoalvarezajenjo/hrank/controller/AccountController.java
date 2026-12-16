package es.hugoalvarezajenjo.hrank.controller;

import es.hugoalvarezajenjo.hrank.controller.view.Flash;
import es.hugoalvarezajenjo.hrank.security.AccountUserDetails;
import es.hugoalvarezajenjo.hrank.service.AccountService;
import es.hugoalvarezajenjo.hrank.service.InvalidInputException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/account/password")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @GetMapping
    public String form(Model model) {
        model.addAttribute("minPasswordLength", AccountService.MIN_PASSWORD_LENGTH);
        return "account/password";
    }

    @PostMapping
    public String change(@AuthenticationPrincipal AccountUserDetails me, @RequestParam String currentPassword,
                         @RequestParam String newPassword, @RequestParam String confirmPassword,
                         RedirectAttributes attributes) {
        try {
            if (!newPassword.equals(confirmPassword)) {
                throw new InvalidInputException("error.password.mismatch");
            }
            accountService.changePassword(me.getAccountId(), currentPassword, newPassword);
            Flash.notice(attributes, "account.passwordChanged");
        } catch (InvalidInputException e) {
            Flash.error(attributes, e);
        }
        return "redirect:/account/password";
    }
}
