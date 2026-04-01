package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.models.UserBadge;
import au.edu.rmit.sept.webapp.repositories.UserBadgeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserBadgeServiceImpl implements UserBadgeService {

    private final UserBadgeRepository userBadgeRepository;

    public UserBadgeServiceImpl(UserBadgeRepository userBadgeRepository) {
        this.userBadgeRepository = userBadgeRepository;
    }

    @Override
    public UserBadge awardBadge(int userId, int badgeId) {
        if (hasUserEarnedBadge(userId, badgeId)) {
            return getUserBadge(userId, badgeId);
        }

        UserBadge userBadge = new UserBadge(0, userId, badgeId, LocalDateTime.now());
        userBadgeRepository.save(userBadge);
        return getUserBadge(userId, badgeId);
    }

    @Override
    public UserBadge getUserBadge(int userId, int badgeId) {
        return userBadgeRepository.getUserBadge(userId, badgeId);
    }

    @Override
    public boolean hasUserEarnedBadge(int userId, int badgeId) {
        return userBadgeRepository.hasUserEarnedBadge(userId, badgeId);
    }

    @Override
    public User getUserByUserBadgeId(int userBadgeId) {
        return userBadgeRepository.getUserByUserBadgeId(userBadgeId);
    }

    @Override
    public Badge getBadgeByUserBadgeId(int userBadgeId) {
        return userBadgeRepository.getBadgeByUserBadgeId(userBadgeId);
    }
}
