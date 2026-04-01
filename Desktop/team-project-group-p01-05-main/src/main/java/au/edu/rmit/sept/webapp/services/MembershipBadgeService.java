package au.edu.rmit.sept.webapp.services;

import java.time.LocalDateTime;

public interface MembershipBadgeService {

    void checkAndAwardMembershipBadges();

    void awardMembershipBadgesForUser(int userId, LocalDateTime dateCreated, LocalDateTime now);

    void checkAndAwardMembershipBadgesForUser(int userId);

}
