package es.hugoalvarezajenjo.hrank.controller.view;

import es.hugoalvarezajenjo.hrank.service.InvalidInputException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** A message key plus arguments, resolved in the template so it shows in the user's language. */
public record Flash(String key, Object[] args) {

    public static Flash of(String key) {
        return new Flash(key, new Object[0]);
    }

    public static void error(RedirectAttributes attributes, InvalidInputException e) {
        attributes.addFlashAttribute("error", new Flash(e.getMessageKey(), e.getArgs()));
    }

    public static void notice(RedirectAttributes attributes, String key) {
        attributes.addFlashAttribute("notice", of(key));
    }
}
