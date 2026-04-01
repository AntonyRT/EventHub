package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.UserBadge;

import java.util.List;
import java.util.Map;

public interface BadgeService {

    public List<Badge> getAllBadges();
    public Badge getBadgeByName(String name);
    public Badge getBadgeById(int id);
    public List<UserBadge> getUserBadges(int userId);
    public List<Badge> getBadgesForUser(int userId);
    public Map<Integer, Integer> getBadgeCountForUsers(List<Integer> userIds);

}
