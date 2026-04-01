package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.UserBadge;
import java.util.List;
import java.util.Optional;


public interface BadgeRepository {
    List<Badge> findAll();
    Badge findByName(String name);
    Badge findById(int id);
    List<UserBadge> getUserBadges(int userId);
    List<Badge> getBadgesForUser(int userId);
}
