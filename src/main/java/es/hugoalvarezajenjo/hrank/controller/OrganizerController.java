package es.hugoalvarezajenjo.hrank.controller;

import es.hugoalvarezajenjo.hrank.controller.view.Flash;
import es.hugoalvarezajenjo.hrank.controller.view.QrCard;
import es.hugoalvarezajenjo.hrank.controller.view.TeamRow;
import es.hugoalvarezajenjo.hrank.domain.Hackathon;
import es.hugoalvarezajenjo.hrank.security.AccountUserDetails;
import es.hugoalvarezajenjo.hrank.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/organizer")
@RequiredArgsConstructor
public class OrganizerController {
    private static final List<String> TIME_ZONES = ZoneId.getAvailableZoneIds().stream().sorted().toList();
    private static final String BACK = "redirect:/organizer/hackathons/";

    private final HackathonService hackathonService;
    private final TeamService teamService;
    private final LogoService logoService;
    private final JoinLinks joinLinks;
    private final MessageSource messages;

    @GetMapping
    public String dashboard(@AuthenticationPrincipal AccountUserDetails me, Model model) {
        model.addAttribute("hackathons", hackathonService.findOwnedBy(me.getAccountId()));
        return "organizer/dashboard";
    }

    @PostMapping("/hackathons")
    public String create(@AuthenticationPrincipal AccountUserDetails me, @RequestParam String title,
                         Locale locale, RedirectAttributes attributes) {
        try {
            Hackathon hackathon = hackathonService.create(me.getAccountId(), title, defaultPhases(locale));
            return BACK + hackathon.getId();
        } catch (InvalidInputException e) {
            Flash.error(attributes, e);
            return "redirect:/organizer";
        }
    }

    @GetMapping("/hackathons/{id}")
    public String edit(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id, Model model) {
        Hackathon hackathon = hackathonService.getOwned(id, me.getAccountId());
        model.addAttribute("hackathon", hackathon);
        model.addAttribute("phasesText", PhaseList.format(hackathon.getPhases()));
        model.addAttribute("timeZones", TIME_ZONES);
        model.addAttribute("logoIds", logoService.findIds(id));
        model.addAttribute("teams", teamService.findByHackathon(id).stream().map(TeamRow::of).toList());
        return "organizer/hackathon";
    }

    @PostMapping("/hackathons/{id}/settings")
    public String updateSettings(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id,
                                 @RequestParam String title, @RequestParam String slug,
                                 @RequestParam(required = false)
                                 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
                                 @RequestParam String timeZone, @RequestParam String phases,
                                 RedirectAttributes attributes) {
        try {
            hackathonService.update(id, me.getAccountId(),
                    new HackathonSettings(title, slug, endTime, timeZone, phases));
            Flash.notice(attributes, "organizer.saved");
        } catch (InvalidInputException e) {
            Flash.error(attributes, e);
        }
        return BACK + id;
    }

    @PostMapping("/hackathons/{id}/delete")
    public String delete(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id,
                         @RequestParam(defaultValue = "false") boolean confirm, RedirectAttributes attributes) {
        if (!confirm) {
            Flash.error(attributes, new InvalidInputException("error.hackathon.confirmDelete"));
            return BACK + id;
        }
        hackathonService.delete(id, me.getAccountId());
        return "redirect:/organizer";
    }

    @PostMapping("/hackathons/{id}/logos")
    public String addLogo(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id,
                          @RequestParam MultipartFile file, RedirectAttributes attributes) throws IOException {
        try {
            logoService.add(id, me.getAccountId(), file.getBytes());
        } catch (InvalidInputException e) {
            Flash.error(attributes, e);
        }
        return BACK + id;
    }

    @PostMapping("/hackathons/{id}/logos/{logoId}/delete")
    public String deleteLogo(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id,
                             @PathVariable Long logoId) {
        logoService.delete(id, me.getAccountId(), logoId);
        return BACK + id;
    }

    @GetMapping("/hackathons/{id}/qr")
    public String qrSheet(@AuthenticationPrincipal AccountUserDetails me, @PathVariable Long id, Model model) {
        model.addAttribute("hackathon", hackathonService.getOwned(id, me.getAccountId()));
        model.addAttribute("cards", teamService.findByHackathon(id).stream()
                .map(team -> new QrCard(team.getName(), AccessCodes.format(team.getAccessCode()),
                        QrCodes.svg(joinLinks.forCode(team.getAccessCode()))))
                .toList());
        return "organizer/qr-sheet";
    }

    private List<String> defaultPhases(Locale locale) {
        return Arrays.stream(messages.getMessage("hackathon.defaultPhases", null, locale).split(","))
                .map(String::strip)
                .toList();
    }
}
