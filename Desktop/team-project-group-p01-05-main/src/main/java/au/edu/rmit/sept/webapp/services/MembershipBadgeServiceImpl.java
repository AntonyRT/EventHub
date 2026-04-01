package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.User;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class MembershipBadgeServiceImpl implements MembershipBadgeService {
    
    private final UserService userService;
    private final UserBadgeService userBadgeService;

    private static final int NEW_MEMBER_BADGE_ID = 5;
    private static final int LOYAL_MEMBER_BADGE_ID = 6;
    private static final int VETERAN_MEMBER_BADGE_ID = 7;

    public MembershipBadgeServiceImpl(UserService userService, UserBadgeService userBadgeService) {
        this.userService = userService;
        this.userBadgeService = userBadgeService;
    }


    @Scheduled(cron = "0 0 0 * * ?") // Runs daily at midnight
    public void checkAndAwardMembershipBadges() {
        List<User> allUsers = userService.listAllUsers();
        LocalDateTime now = LocalDateTime.now();

        for (User user : allUsers) {
            if (user.dateCreated() != null) {
                awardMembershipBadgesForUser(user.userId(), user.dateCreated(), now);
            }
        }
    }


    public void awardMembershipBadgesForUser(int userId, LocalDateTime dateCreated, LocalDateTime now) {
        long daysSinceCreation = ChronoUnit.DAYS.between(dateCreated, now);

        // New Member: 1 month (30 days)
        if (daysSinceCreation >= 30) {
            userBadgeService.awardBadge(userId, NEW_MEMBER_BADGE_ID);
        }

        // Loyal Member: 6 months (180 days)
        if (daysSinceCreation >= 180) {
            userBadgeService.awardBadge(userId, LOYAL_MEMBER_BADGE_ID);
        }

        // Veteran Member: 1 year (365 days)
        if (daysSinceCreation >= 365) {
            userBadgeService.awardBadge(userId, VETERAN_MEMBER_BADGE_ID);
        }
    }


    public void checkAndAwardMembershipBadgesForUser(int userId) {
        User user = userService.findById(userId);
        if (user != null && user.dateCreated() != null) {
            awardMembershipBadgesForUser(userId, user.dateCreated(), LocalDateTime.now());
        }
    }
}

