package au.edu.rmit.sept.webapp.forms;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import au.edu.rmit.sept.webapp.models.Event;

public class EventForm {
    private int eventId;
    private String title;
    private String description;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dateTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime endDateTime;
    
    private String location;
    private Integer categoryId;
    private List<String> tags = new ArrayList<>();

    // Default constructor
    public EventForm() {}

    // Constructor for editing existing event
    public EventForm(Event event) {
        this.eventId = event.eventId();
        this.title = event.title();
        this.description = event.description();
        this.dateTime = event.dateTime();
        this.endDateTime = event.endDateTime();
        this.location = event.location();
        this.categoryId = event.categoryId();
        this.tags = new ArrayList<>(event.tags());
    }

    // Getters and setters

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public LocalDateTime getEndDateTime() { return endDateTime; }
    public void setEndDateTime(LocalDateTime endDateTime) { this.endDateTime = endDateTime; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public HashSet<String> getTagsAsSet() {
        return new HashSet<>(tags);
    }
}