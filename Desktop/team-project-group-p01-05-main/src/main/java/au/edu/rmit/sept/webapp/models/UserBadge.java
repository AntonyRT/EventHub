package au.edu.rmit.sept.webapp.models;
import java.time.LocalDateTime;

public record UserBadge(
        int userBadgeId,
        int userId,
        int badgeId,
        LocalDateTime earnedAt
) {}