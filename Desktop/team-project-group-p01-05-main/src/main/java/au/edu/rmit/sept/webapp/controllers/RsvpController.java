package au.edu.rmit.sept.webapp.controllers;

import au.edu.rmit.sept.webapp.services.EventService;
import au.edu.rmit.sept.webapp.services.FeedbackService;
import au.edu.rmit.sept.webapp.services.RsvpService;
import au.edu.rmit.sept.webapp.services.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collection;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.Feedback;
import au.edu.rmit.sept.webapp.models.Rsvp;


// RSVP CONTROLLER
@Controller
public class RsvpController {

    private final RsvpService rsvpService;
    private final EventService eventService;
    private final UserService userService;
    private final FeedbackService feedbackService;

    public RsvpController(RsvpService rsvpService, EventService eventService, UserService userService, FeedbackService feedbackService) {
        this.rsvpService = rsvpService;
        this.eventService = eventService;
        this.userService = userService;
        this.feedbackService = feedbackService;
    }

    @PostMapping("/events/{eventId}/rsvp")
    public String rsvp(@PathVariable int eventId,
                       @RequestParam String status,
                       Authentication authentication,
                       Model model) {
        try {
            // Get the current user ID from Spring Security
            int userId = getCurrentUserId(authentication);
            
            rsvpService.addRsvp(userId, eventId, status);
            return "redirect:/events/" + eventId;
        } catch (IllegalStateException e) {
            model.addAttribute("rsvpError", e.getMessage());
            Event event = eventService.getEventById(eventId);
            model.addAttribute("event", event);
            model.addAttribute("isAdmin", false);
            int userId = getCurrentUserId(authentication);
            model.addAttribute("hasRsvpd", rsvpService.existsByUserIdAndEventId(userId, eventId));
            model.addAttribute("hasCheckedIn", rsvpService.isUserCheckedIn(userId, eventId));
            
            boolean eventHasStarted = event.dateTime().isBefore(java.time.LocalDateTime.now());
            boolean eventIsComplete = event.endDateTime().isBefore(java.time.LocalDateTime.now());
            model.addAttribute("isComplete", eventIsComplete);
            model.addAttribute("isOngoing", eventHasStarted && !eventIsComplete);
            return "events/details";
        }
    }

    // Helper method to get current user ID from Authentication username
    private int getCurrentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("User must be authenticated to RSVP");
        }
        
        // Get username from Spring Security
        String username = authentication.getName();
        
        // Use UserService to get user ID by username
        return userService.getUserIdByUsername(username);
    }

    @GetMapping("/events/{eventId}/rsvp/count")
    @ResponseBody
    public int count(@PathVariable int eventId,
                     @RequestParam String status) {
        return rsvpService.countForEvent(eventId, status);
    }

    @GetMapping("/events/dashboard")
    public String viewAllRSVPs(Model model) {
        // Fetch all events
        Collection<Event> events = eventService.listAllEvents();

        // Prepare maps for summaries and RSVP lists
        Map<Integer, Map<String, Integer>> rsvpSummaries = new HashMap<>();
        Map<Integer, List<Rsvp>> eventRsvps = new HashMap<>();
        Map<Integer, Feedback> feedbackData = new HashMap<>();
        Map<Integer, Boolean> eventCompletion = new HashMap<>();

        for (Event event : events) {
            int eventId = event.eventId();
            
            // RSVP summary per event
            rsvpSummaries.put(eventId, rsvpService.getSummaryForEvent(eventId));
            List<Rsvp> rsvps = rsvpService.findByEvent(eventId);
            eventRsvps.put(eventId, rsvps);
            
            // Check if event is complete
            boolean isComplete = event.endDateTime().isBefore(java.time.LocalDateTime.now());
            eventCompletion.put(eventId, isComplete);

            // Feedback data
            List<Feedback> eventFeedback = feedbackService.getFeedbackForEvent(eventId);
            for (Feedback feedback : eventFeedback) {
                feedbackData.put(feedback.userId(), feedback);
            }
        }

        model.addAttribute("events", events);
        model.addAttribute("rsvpSummaries", rsvpSummaries);
        model.addAttribute("eventRsvps", eventRsvps);
        model.addAttribute("feedbackData", feedbackData);
        model.addAttribute("eventCompletion", eventCompletion);

        return "events/dashboard";
    }

    @PutMapping("/events/{eventId}/rsvp")
    public String updateRsvp(@PathVariable int eventId,
                           @RequestParam String status,
                           Authentication authentication,
                           Model model) {
        try {
            int userId = getCurrentUserId(authentication);
            rsvpService.updateRsvp(userId, eventId, status);
            return "redirect:/events/" + eventId;
        } catch (IllegalStateException | IllegalArgumentException e) {
            model.addAttribute("rsvpError", e.getMessage());
            Event event = eventService.getEventById(eventId);
            model.addAttribute("event", event);
            model.addAttribute("isAdmin", false);
            int userId = getCurrentUserId(authentication);
            model.addAttribute("hasRsvpd", rsvpService.existsByUserIdAndEventId(userId, eventId));
            model.addAttribute("hasCheckedIn", rsvpService.isUserCheckedIn(userId, eventId));
            
            boolean eventHasStarted = event.dateTime().isBefore(java.time.LocalDateTime.now());
            boolean eventIsComplete = event.endDateTime().isBefore(java.time.LocalDateTime.now());
            model.addAttribute("isComplete", eventIsComplete);
            model.addAttribute("isOngoing", eventHasStarted && !eventIsComplete);
            
            return "events/details";
        }
    }

    @PostMapping("/events/{eventId}/checkin")
    public String checkIn(@PathVariable int eventId,
                        @RequestParam(defaultValue = "true") boolean checkedIn,
                          Authentication authentication,
                          Model model) {
        try {
            int userId = getCurrentUserId(authentication);
            rsvpService.updateCheckInStatus(userId, eventId, checkedIn);
            return "redirect:/events/" + eventId;
        }
        catch (IllegalStateException | IllegalArgumentException e) {
            model.addAttribute("rsvpError", e.getMessage());
            Event event = eventService.getEventById(eventId);
            model.addAttribute("event", event);
            model.addAttribute("isAdmin", false);
            int userId = getCurrentUserId(authentication);
            model.addAttribute("hasRsvpd", rsvpService.existsByUserIdAndEventId(userId, eventId));
            model.addAttribute("hasCheckedIn", rsvpService.isUserCheckedIn(userId, eventId));
            
            boolean eventHasStarted = event.dateTime().isBefore(java.time.LocalDateTime.now());
            boolean eventIsComplete = event.endDateTime().isBefore(java.time.LocalDateTime.now());
            model.addAttribute("isComplete", eventIsComplete);
            model.addAttribute("isOngoing", eventHasStarted && !eventIsComplete);
            
            return "events/details";
        }
    }
}
