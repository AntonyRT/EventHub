package au.edu.rmit.sept.webapp.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("tagline", "Build your Network, Build your Community, Build your Future!");
        model.addAttribute("purpose", "Connecting you with like-minded individuals to foster growth and opportunities.");
        return "welcome/index";
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        return "access-denied";
    }
}