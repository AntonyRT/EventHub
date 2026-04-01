package au.edu.rmit.sept.webapp.controllers;

import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.services.UserService;
import au.edu.rmit.sept.webapp.services.BadgeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class UserController {
    private final UserService userService;
    private final BadgeService badgeService;

    public UserController(UserService userService, BadgeService badgeService) {
        this.userService = userService;
        this.badgeService = badgeService;
    }

    @GetMapping("/admin/users")
    public String viewUsers(@RequestParam(value = "sort", defaultValue = "username") String sort,
                            @RequestParam(value = "dir", defaultValue = "asc") String dir,
                            HttpServletRequest request,
                            Model model) {
        List<User> users;

        if ("true".equalsIgnoreCase(request.getParameter("empty"))) {
            users = List.of();
        } else {
            users = userService.listAllUsersSorted(sort, dir);
        }

        // Get badge counts for all users
        List<Integer> userIds = users.stream().map(User::userId).collect(Collectors.toList());
        Map<Integer, Integer> badgeCounts = badgeService.getBadgeCountForUsers(userIds);

        model.addAttribute("users", users);
        model.addAttribute("badgeCounts", badgeCounts);
        model.addAttribute("currentSort", sort);
        model.addAttribute("currentDir", dir);

        return "admin/users";
    }

    @GetMapping("/admin/users/{userId}/badges")
    public String viewUserBadges(@PathVariable int userId, Model model) {
    User user = userService.findById(userId);
        List<Badge> userBadges = badgeService.getBadgesForUser(userId);
        
        model.addAttribute("user", user);
        model.addAttribute("userBadges", userBadges);
        return "admin/user-badges";
    }

    @GetMapping("/profile")
    public String viewAccount(Authentication authentication, Model model) {
        String username = authentication.getName();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("User must be logged in to view account");
        } 
        User user = userService.findByUsername(username);
        List<Badge> userBadges = badgeService.getBadgesForUser(user.userId());
        
        model.addAttribute("user", user);
        model.addAttribute("userBadges", userBadges);
        return "user/view-account";
    }

    @PostMapping("/admin/users/{userId}/toggle")
    public String updateUserEnabled(@PathVariable int userId) {
        userService.updateUserEnabled(userId, !userService.findById(userId).enabled());
        return "redirect:/admin/users";
    }

}
