package es.hugoalvarezajenjo.hrank.controller;

import es.hugoalvarezajenjo.hrank.controller.view.Flash;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    /** Spring Security and the rate limiter report outcomes as query parameters; show them as messages. */
    @GetMapping("/login")
    public String login(@RequestParam Map<String, String> params, Model model) {
        if (params.containsKey("blocked")) {
            model.addAttribute("error", Flash.of("login.blocked"));
        } else if (params.containsKey("error")) {
            model.addAttribute("error", Flash.of("login.error"));
        }
        return "login";
    }
}
