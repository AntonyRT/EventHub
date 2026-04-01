package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.UserBadge;
import au.edu.rmit.sept.webapp.repositories.BadgeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BadgeServiceImpl implements BadgeService {

    private final BadgeRepository badgeRepository;

    @Autowired
    public BadgeServiceImpl(BadgeRepository badgeRepository) {
        this.badgeRepository = badgeRepository;
    }

    @Override
    public List<Badge> getAllBadges() {
        return badgeRepository.findAll();
    }

    @Override
    public Badge getBadgeByName(String name) {
        return badgeRepository.findByName(name);
    }

    @Override
    public Badge getBadgeById(int badgeId) {
        return badgeRepository.findById(badgeId);
    }

    @Override
    public List<UserBadge> getUserBadges(int userId) {
        return badgeRepository.getUserBadges(userId);
    }

    @Override
    public List<Badge> getBadgesForUser(int userId) {
        return badgeRepository.getBadgesForUser(userId);
    }

    @Override
    public Map<Integer, Integer> getBadgeCountForUsers(List<Integer> userIds) {
        Map<Integer, Integer> badgeCounts = new HashMap<>();
        for (Integer userId : userIds) {
            List<UserBadge> userBadges = badgeRepository.getUserBadges(userId);
            badgeCounts.put(userId, userBadges.size());
        }
        return badgeCounts;
    }
}
