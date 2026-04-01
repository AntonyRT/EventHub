package au.edu.rmit.sept.webapp.controllers;

import java.util.*;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import au.edu.rmit.sept.webapp.forms.EventForm;
import au.edu.rmit.sept.webapp.models.Category;
import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.repositories.UserRepository;
import au.edu.rmit.sept.webapp.services.CategoryService;
import au.edu.rmit.sept.webapp.services.EventService;
import au.edu.rmit.sept.webapp.services.FeedbackService;
import au.edu.rmit.sept.webapp.repositories.UserRepository;
import au.edu.rmit.sept.webapp.models.User;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

import au.edu.rmit.sept.webapp.services.RsvpService;

@Controller
@RequestMapping("/events")
public class EventsController {

    private final EventService service;
    private final CategoryService categoryService;
    private final RsvpService rsvpService;
    private final FeedbackService feedbackService;
    private final UserRepository userRepository;

    @Autowired
    public EventsController(EventService service,
                            CategoryService categoryService,
                            RsvpService rsvpService,
                            UserRepository userRepository,
                            FeedbackService feedbackService) {
        this.service = service;
        this.categoryService = categoryService;
        this.rsvpService = rsvpService;
        this.userRepository = userRepository;
        this.feedbackService = feedbackService;

    }

    @GetMapping
    String displayEvents(@RequestParam(value = "search", required = false) String searchKeyword,
                         @RequestParam(value = "category", required = false) String categoryId,
                         @RequestParam(value = "startDate", required = false) String startDate,
                         @RequestParam(value = "endDate", required = false) String endDate,
                         Model model) {

        Integer categoryIdInt = null;
        if (categoryId != null && !categoryId.trim().isEmpty()) {
            try {
                categoryIdInt = Integer.parseInt(categoryId.trim());
            } catch (NumberFormatException ignored) {
            }
        }

        Collection<Event> events = service.getUpcomingEvents(searchKeyword, categoryIdInt, startDate, endDate);

        model.addAttribute("events", events);
        model.addAttribute("categories", categoryService.getAllCategories());

        // Return filter values to model for form retention
        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            model.addAttribute("searchKeyword", searchKeyword.trim());
        }
        if (categoryIdInt != null) {
            model.addAttribute("selectedCategory", categoryIdInt);
        }
        if (startDate != null && !startDate.trim().isEmpty()) {
            model.addAttribute("startDate", startDate.trim());
        }
        if (endDate != null && !endDate.trim().isEmpty()) {
            model.addAttribute("endDate", endDate.trim());
        }

        // Determine if this is a filtered result for UI purposes
        boolean hasFilters = (searchKeyword != null && !searchKeyword.trim().isEmpty()) ||
                categoryIdInt != null ||
                (startDate != null && !startDate.trim().isEmpty()) ||
                (endDate != null && !endDate.trim().isEmpty());
        model.addAttribute("isSearchResult", hasFilters);

        return "events/list";
    }

    @GetMapping("/create-event")
    public String showCreateForm(Model model) {
        model.addAttribute("eventForm", new EventForm());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("editMode", false);
        return "events/create-event";
    }

    @PostMapping("/create-event")
    public String handleCreateForm(@ModelAttribute EventForm eventForm,
                                   Model model,
                                   RedirectAttributes redirectAttrs,
                                   Authentication authentication) {
        String username = authentication.getName();

        User user = userRepository.findByUsername(username);

        int organizerId = user.userId();

        String result = service.createEvent(
                eventForm.getTitle(),
                eventForm.getDescription(),
                eventForm.getDateTime(),
                eventForm.getEndDateTime(),
                eventForm.getLocation(),
                eventForm.getCategoryId(),
                organizerId,
                eventForm.getTagsAsSet()
        );

        if (result.startsWith("Error:")) {
            redirectAttrs.addFlashAttribute("errorMessage", result);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "redirect:/events/create-event";
        }

        redirectAttrs.addFlashAttribute("successMessage", "Event created successfully!");
        return "redirect:/events";
    }

    @GetMapping("/edit/{eventId}")
    public String editEventForm(@PathVariable int eventId, Model model) {
        Event event = service.getEventById(eventId);
        if (event == null) {
            model.addAttribute("errorMessage", "Event not found");
            return "redirect:/events";
        }
        model.addAttribute("eventForm", new EventForm(event));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("editMode", true);
        return "events/create-event";
    }

    @PostMapping("/edit/{eventId}")
    public String handleEditForm(@PathVariable int eventId,
                                 @ModelAttribute EventForm eventForm,
                                 Model model,
                                 RedirectAttributes redirectAttrs) {

        eventForm.setEventId(eventId);
        String result = service.updateEvent(eventForm);

        if (result.startsWith("Error:")) {
            model.addAttribute("errorMessage", result);
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("editMode", true);
            return "events/create-event";
        }

        redirectAttrs.addFlashAttribute("successMessage", "Event updated successfully!");
        return "redirect:/events";
    }

    @GetMapping("/{id}")
    public String viewEvent(@PathVariable int id, Model model, Authentication authentication) {
        Event event = service.getEventById(id);
        User organizer = userRepository.findById(event.userId());
        if (organizer != null) {
            model.addAttribute("organizerEmail", organizer.email());
        }
        model.addAttribute("event", event);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("renderedAbout", service.getRenderedAbout(id));

        boolean hasRsvpd = false;
        boolean hasFeedback = false;
        boolean hasCheckedIn = false;
        boolean eventHasStarted = event.dateTime().isBefore(java.time.LocalDateTime.now());
        boolean eventIsComplete = event.endDateTime().isBefore(java.time.LocalDateTime.now());

        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username);
            if (user != null) {
                hasRsvpd = rsvpService.existsByUserIdAndEventId(user.userId(), id);
                hasFeedback = feedbackService.hasUserSubmittedFeedback(user.userId(), id);

                // Service check that user has checked in
                hasCheckedIn = rsvpService.isUserCheckedIn(user.userId(), id);

                if (hasRsvpd) {
                    String currentStatus = rsvpService.getCurrentRsvpStatus(user.userId(), id);
                    model.addAttribute("currentRsvpStatus", currentStatus);
                }
            }
        }

        // Always set these attributes, regardless of authentication status
        model.addAttribute("hasRsvpd", hasRsvpd);
        model.addAttribute("hasFeedback", hasFeedback);
        model.addAttribute("hasCheckedIn", hasCheckedIn);
        model.addAttribute("isComplete", eventIsComplete);
        model.addAttribute("isOngoing", eventHasStarted && !eventIsComplete);

        // Logic for showFeedbackForm
        if (eventIsComplete && hasRsvpd && !hasFeedback) {
            model.addAttribute("showFeedbackForm", true);
        } else {
            model.addAttribute("showFeedbackForm", false);

        }

        return "events/details";
    }

    @PostMapping("/delete/{eventId}")
    public String deleteEvent(@PathVariable int eventId, RedirectAttributes redirectAttrs) {
        String result = service.deleteEvent(eventId);

        if (result.startsWith("Error:")) {
            redirectAttrs.addFlashAttribute("errorMessage", result);
            return "redirect:/events/" + eventId;
        }

        redirectAttrs.addFlashAttribute("successMessage", "Event deleted successfully!");
        return "redirect:/events";
    }

    @GetMapping("/manage/events")
    public String adminList(@RequestParam(defaultValue = "date_time") String sort,
                            @RequestParam(defaultValue = "asc") String dir,
                            @RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int size,
                            Model model) {
        // Map frontend sort parameters to backend column names
        String sortBy = mapSortParameter(sort);

        Collection<Event> events = service.listAllEventsWithSortingAndPagination(sortBy, dir.toUpperCase(), page, size);
        // Build a map of organizer emails to store event and email pairs
        Map<Integer, String> organizerEmails = new HashMap<>();
        for (Event e : events) {
            User organizer = userRepository.findById(e.userId());
            if (organizer != null) {
                organizerEmails.put(e.eventId(), organizer.email());
            } else {
                organizerEmails.put(e.eventId(), "N/A");
            }
        }

        model.addAttribute("events", events);
        model.addAttribute("organizerEmails", organizerEmails);
        model.addAttribute("currentSort", sort);
        model.addAttribute("currentDir", dir);
        return "admin/admin-view-events";
    }

    private String mapSortParameter(String sort) {
        switch (sort.toLowerCase()) {
            case "title":
                return "title";
            case "start":
                return "date_time";
            case "end":
                return "end_date_time";
            case "location":
                return "location";
            case "category":
                return "category_id";
            default:
                return "date_time";
        }
    }

//urevent

    @GetMapping("/your-events")
    public String yourEvents(@RequestParam(name = "show", defaultValue = "upcoming") String show,
                             @RequestParam(name = "sort", defaultValue = "dateDesc") String sort,
                             Authentication auth,
                             Model model) {
        model.addAttribute("show", show);
        model.addAttribute("sort", sort);

        // Must be logged in
        if (auth == null || !auth.isAuthenticated()) {
            model.addAttribute("events", List.of());
            return "events/your-events";
        }

        User user = userRepository.findByUsername(auth.getName());
        if (user == null) {
            model.addAttribute("events", List.of());
            return "events/your-events";
        }

        List<Event> allEvents = new ArrayList<>(service.listAllEvents());

        int userId = user.userId();
        List<Event> mine = allEvents.stream()
                .filter(e -> rsvpService.existsByUserIdAndEventId(userId, e.eventId()))
                .collect(Collectors.toList());

        LocalDateTime now = LocalDateTime.now();
        List<Event> filtered = mine.stream()
                .filter(e -> {
                    boolean isCompleted = e.endDateTime().isBefore(now);
                    switch (show.toLowerCase()) {
                        case "upcoming":
                            return !isCompleted;
                        case "completed":
                            return isCompleted;
                        default:
                            return true; // "all"
                    }
                })
                .collect(Collectors.toList());

        Comparator<Event> byStartAsc = Comparator.comparing(Event::dateTime);
        Comparator<Event> byStartDesc = byStartAsc.reversed();

        if ("dateAsc".equalsIgnoreCase(sort)) {
            filtered.sort(byStartAsc);
        } else {
            filtered.sort(byStartDesc);
        }

        model.addAttribute("events", filtered);
        return "events/your-events";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/events/{id}/delete")
    public String deleteWithAudit(@PathVariable("id") int eventId,
                                  @RequestParam String reason,
                                  Authentication auth,
                                  RedirectAttributes ra) {
        String deletedBy = (auth != null ? auth.getName() : "system");

        String title = null;
        try {
            var ev = service.getEventById(eventId);
            if (ev != null) title = ev.title();
        } catch (Exception ignored) {
        }

        service.deleteEventWithAudit(eventId, deletedBy, reason);

        String msg = (title == null)
                ? "Event was deleted."
                : "Event \"" + title + "\" was deleted.";
        ra.addFlashAttribute("successMessage", msg);

        return "redirect:/events/manage/events";
    }


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/deleted-events")
    public String viewDeletedEvents(Model model) {
        model.addAttribute("deletedEvents", service.listDeletedEvents());
        return "admin/deleted-events";
    }


}