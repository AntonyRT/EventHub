package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.models.UserBadge;

public interface UserBadgeRepository {
    UserBadge getUserBadge(int userId, int badgeId);
    boolean hasUserEarnedBadge(int userId, int badgeId);
    void save(UserBadge userBadge);
    User getUserByUserBadgeId(int userBadgeId);
    Badge getBadgeByUserBadgeId(int userBadgeId);
}
