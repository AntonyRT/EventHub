package au.edu.rmit.sept.webapp.controllers;

import au.edu.rmit.sept.webapp.services.FeedbackService;
import au.edu.rmit.sept.webapp.services.EventService;
import au.edu.rmit.sept.webapp.services.UserService;

import au.edu.rmit.sept.webapp.models.Feedback;
import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.User;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Controller
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final EventService eventService;
    private final UserService userService;

    public FeedbackController(FeedbackService feedbackService, EventService eventService, UserService userService) {
        this.feedbackService = feedbackService;
        this.eventService = eventService;
        this.userService = userService;
    }

    @PostMapping("/events/{eventId}/feedback")
    public String submitFeedback(@PathVariable int eventId,
                                @RequestParam int rating,
                                @RequestParam(required = false) String comments,
                                Authentication authentication,
                                Model model) {
        try {
            // Get the current user ID from Spring Security
            int userId = getCurrentUserId(authentication);
            
            // Submit the feedback
            feedbackService.submitFeedback(userId, eventId, rating, comments);
            
            // Add success message
            model.addAttribute("feedbackSuccess", "Thank you for your feedback!");
            
            // Redirect back to event details
            return "redirect:/events/" + eventId + "?feedbackSubmitted=true";
            
        } catch (IllegalArgumentException e) {
            model.addAttribute("feedbackError", e.getMessage());
            model.addAttribute("event", eventService.getEventById(eventId));
            model.addAttribute("isAdmin", false);
            return "events/details";
        } catch (IllegalStateException e) {
            model.addAttribute("feedbackError", e.getMessage());
            model.addAttribute("event", eventService.getEventById(eventId));
            model.addAttribute("isAdmin", false);
            return "events/details";
        } catch (Exception e) {
            model.addAttribute("feedbackError", e.getMessage());
            model.addAttribute("event", eventService.getEventById(eventId));
            model.addAttribute("isAdmin", false);
            return "events/details";
        }
    }

    @GetMapping("/events/{eventId}/feedback/{userId}")
    public String getUserFeedback(@PathVariable int eventId, @PathVariable int userId, Model model, RedirectAttributes redirectAttrs) {

        Event event = eventService.getEventById(eventId);
        if (event == null) {
            redirectAttrs.addFlashAttribute("errorMessage", "Event not found.");
            return "redirect:/events/dashboard";
        }

        Feedback feedback = feedbackService.getUserFeedbackForEvent(userId, eventId);
        if (feedback == null) {
            redirectAttrs.addFlashAttribute("errorMessage", "No feedback found for this user.");
            return "redirect:/events/dashboard";
        }

        model.addAttribute("feedback", feedback);
        model.addAttribute("event", event);
        return "feedback/event-feedback";
    }


    @GetMapping("/events/{eventId}/feedback")
    @ResponseBody
    public List<Feedback> getFeedbackForEvent(@PathVariable int eventId) {
        return feedbackService.getFeedbackForEvent(eventId);
    }

    @GetMapping("/events/{eventId}/feedback/summary")
    @ResponseBody
    public Map<String, Object> getFeedbackSummary(@PathVariable int eventId) {
        List<Feedback> feedbacks = feedbackService.getFeedbackForEvent(eventId);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalFeedback", feedbacks.size());
        
        if (!feedbacks.isEmpty()) {
            double averageRating = feedbacks.stream()
                .mapToInt(Feedback::rating)
                .average()
                .orElse(0.0);
            summary.put("averageRating", Math.round(averageRating * 10.0) / 10.0);
            
            // Rating distribution
            Map<Integer, Long> ratingCounts = new HashMap<>();
            for (int i = 1; i <= 5; i++) {
                final int rating = i;
                ratingCounts.put(rating, feedbacks.stream()
                    .mapToLong(f -> f.rating() == rating ? 1 : 0)
                    .sum());
            }
            summary.put("ratingDistribution", ratingCounts);
        } else {
            summary.put("averageRating", 0.0);
            summary.put("ratingDistribution", new HashMap<Integer, Long>());
        }
        
        return summary;
    }

    // Helper method to get current user ID from Authentication username
    private int getCurrentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("User must be authenticated to submit feedback");
        }
        
        // Get username from Spring Security
        String username = authentication.getName();
        
        // Use UserService to get user ID by username
        return userService.getUserIdByUsername(username);
    }
}
