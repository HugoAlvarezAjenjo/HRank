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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/accounts")
@RequiredArgsConstructor
public class AdminAccountsController {
    private static final String BACK = "redirect:/admin/accounts";

    private final AccountService accountService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("accounts", accountService.findAll());
        model.addAttribute("minPasswordLength", AccountService.MIN_PASSWORD_LENGTH);
        return "admin/accounts";
    }

    @PostMapping
    public String create(@RequestParam String email, @RequestParam String displayName,
                         @RequestParam String password, RedirectAttributes attributes) {
        try {
            accountService.createOrganizer(email, displayName, password);
            Flash.notice(attributes, "admin.accountCreated");
        } catch (InvalidInputException e) {
            Flash.error(attributes, e);
        }
        return BACK;
    }

    @PostMapping("/{accountId}/delete")
    public String delete(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long accountId,
                         RedirectAttributes attributes) {
        try {
            accountService.delete(accountId, me.getAccountId());
        } catch (InvalidInputException e) {
            Flash.error(attributes, e);
        }
        return BACK;
    }
}
