package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.models.UserBadge;

public interface UserBadgeService {

    UserBadge awardBadge(int userId, int badgeId);

    UserBadge getUserBadge(int userId, int badgeId);

    boolean hasUserEarnedBadge(int userId, int badgeId);

    User getUserByUserBadgeId(int userBadgeId);

    Badge getBadgeByUserBadgeId(int userBadgeId);
}
