package au.edu.rmit.sept.webapp.controllers;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.services.BadgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/badges")
public class BadgeController {

    private final BadgeService badgeService;

    @Autowired
    public BadgeController(BadgeService badgeService) {
        this.badgeService = badgeService;
    }

    @GetMapping
    public ResponseEntity<List<Badge>> getAllBadges() {
        return ResponseEntity.ok(badgeService.getAllBadges());
    }

    @GetMapping("/{badgeId}")
    public ResponseEntity<Badge> getBadgeById(@PathVariable int badgeId) {
        Badge badge = badgeService.getBadgeById(badgeId);
        if (badge != null) {
            return ResponseEntity.ok(badge);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<Badge> getBadgeByName(@PathVariable String name) {
        Badge badge = badgeService.getBadgeByName(name);
        if (badge != null) {
            return ResponseEntity.ok(badge);
        }
        return ResponseEntity.notFound().build();
    }
}
