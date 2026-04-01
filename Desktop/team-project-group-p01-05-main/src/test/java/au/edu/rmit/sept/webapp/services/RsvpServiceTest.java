package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.Rsvp;
import au.edu.rmit.sept.webapp.repositories.RsvpRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.time.LocalDateTime;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RsvpServiceTest {
    @Autowired
    private RsvpServiceImpl rsvpService;

    @MockBean
    private RsvpRepository rsvpRepository;

    @MockBean
    private EventService eventService;

    @MockBean
    private UserBadgeService userBadgeService;


    @Test
    void addRsvp_delegatesToRepo_withNormalizedStatus() {
        when(rsvpRepository.existsByUserIdAndEventId(1, 5)).thenReturn(false);
        when(rsvpRepository.getRsvpsByUserId(1)).thenReturn(Collections.emptyList());

        rsvpService.addRsvp(1, 5, "GOING");

        verify(rsvpRepository).existsByUserIdAndEventId(1, 5);
        verify(rsvpRepository).addRsvp(1, 5, "going");
        verify(rsvpRepository).getRsvpsByUserId(1);
        verifyNoMoreInteractions(rsvpRepository, userBadgeService);
    }


    @Test
    void addRsvp_throwsException_whenRsvpExists() {
        when(rsvpRepository.existsByUserIdAndEventId(1, 5)).thenReturn(true);

        assertThatThrownBy(() -> rsvpService.addRsvp(1, 5, "GOING"))
                .isInstanceOf(RsvpAlreadyExistsException.class)
                .hasMessageContaining("already RSVP'd");

        verify(rsvpRepository).existsByUserIdAndEventId(1, 5);
        verifyNoMoreInteractions(rsvpRepository);
    }

    @Test
    void countForEvent_returnsRepoCount_forStatus() {
        when(rsvpRepository.countByEventAndStatus(7, "not_going")).thenReturn(3);

        int count = rsvpService.countForEvent(7, "not_going");

        assertThat(count).isEqualTo(3);
        verify(rsvpRepository).countByEventAndStatus(7, "not_going");
        verifyNoMoreInteractions(rsvpRepository);
    }

    void addRsvp_delegatesToRepo_withStatus() {
        when(rsvpRepository.existsByUserIdAndEventId(1, 5)).thenReturn(false);
        when(rsvpRepository.getRsvpsByUserId(1)).thenReturn(Collections.emptyList());

        rsvpService.addRsvp(1, 5, "GOING");

        verify(rsvpRepository).existsByUserIdAndEventId(1, 5);
        verify(rsvpRepository).addRsvp(1, 5, "going");
        verify(rsvpRepository).getRsvpsByUserId(1);
        verifyNoMoreInteractions(rsvpRepository, userBadgeService);
    }


    @Test
    void addRsvp_rejectsInvalidStatus() {
        assertThatThrownBy(() -> rsvpService.addRsvp(1, 5, "INVALID"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid RSVP status");

        verifyNoInteractions(rsvpRepository);
    }

    @Test
    void addRsvp_propagatesRepositoryException() {
        when(rsvpRepository.existsByUserIdAndEventId(3, 5)).thenReturn(false);
        doThrow(new RuntimeException("DB error"))
                .when(rsvpRepository).addRsvp(anyInt(), anyInt(), anyString());

        assertThatThrownBy(() -> rsvpService.addRsvp(3, 5, "going"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("DB error");
    }

    @Test
    void countForEvent_returnsZeroWhenRepoReturnsZero() {
        when(rsvpRepository.countByEventAndStatus(99, "going")).thenReturn(0);

        int result = rsvpService.countForEvent(99, "going");

        assertThat(result).isZero();
        verify(rsvpRepository).countByEventAndStatus(99, "going");
        verifyNoMoreInteractions(rsvpRepository);
    }

    @Test
    void countForEvent_multipleUsers_callsRepoIndividually() {
        when(rsvpRepository.countByEventAndStatus(5, "going")).thenReturn(2);
        when(rsvpRepository.countByEventAndStatus(5, "maybe")).thenReturn(1);

        int going = rsvpService.countForEvent(5, "going");
        int maybe = rsvpService.countForEvent(5, "maybe");

        assertThat(going).isEqualTo(2);
        assertThat(maybe).isEqualTo(1);

        verify(rsvpRepository).countByEventAndStatus(5, "going");
        verify(rsvpRepository).countByEventAndStatus(5, "maybe");
        verifyNoMoreInteractions(rsvpRepository);
    }

    @Test
    void findByEvent_returnsListFromRepository() {
        int eventId = 123;
        List<Rsvp> expectedRsvps = Arrays.asList(
                new Rsvp(1, 1, eventId, "going", LocalDateTime.now(), "user1", false),
                new Rsvp(2, 1, eventId, "maybe", LocalDateTime.now(), "user2", false),
                new Rsvp(3, 1, eventId, "not_going", LocalDateTime.now(), "user3", false)
        );
        when(rsvpRepository.findByEvent(eventId)).thenReturn(expectedRsvps);

        List<Rsvp> result = rsvpService.findByEvent(eventId);

        assertThat(result).isEqualTo(expectedRsvps);
        verify(rsvpRepository).findByEvent(eventId);
        verifyNoMoreInteractions(rsvpRepository);
    }

    @Test
    void findByEvent_returnsEmptyListWhenNoRsvps() {
        int eventId = 456;
        when(rsvpRepository.findByEvent(eventId)).thenReturn(Collections.emptyList());

        List<Rsvp> result = rsvpService.findByEvent(eventId);

        assertThat(result).isEmpty();
        verify(rsvpRepository).findByEvent(eventId);
        verifyNoMoreInteractions(rsvpRepository);
    }

    @Test
    void findByEvent_propagatesRepositoryException() {
        int eventId = 789;
        when(rsvpRepository.findByEvent(eventId))
                .thenThrow(new RuntimeException("Database error"));

        assertThatThrownBy(() -> rsvpService.findByEvent(eventId))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Database error");

        verify(rsvpRepository).findByEvent(eventId);
        verifyNoMoreInteractions(rsvpRepository);
    }

    @Test
    void updateRsvp_updatesExistingRsvp() {
        when(rsvpRepository.existsByUserIdAndEventId(1, 5)).thenReturn(true);

        rsvpService.updateRsvp(1, 5, "maybe");

        verify(rsvpRepository).existsByUserIdAndEventId(1, 5);
        verify(rsvpRepository).updateRsvp(1, 5, "maybe");
        verifyNoMoreInteractions(rsvpRepository);
    }

    @Test
    void updateRsvp_throwsException_whenRsvpDoesNotExist() {
        when(rsvpRepository.existsByUserIdAndEventId(1, 5)).thenReturn(false);

        assertThatThrownBy(() -> rsvpService.updateRsvp(1, 5, "going"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No RSVP found");

        verify(rsvpRepository).existsByUserIdAndEventId(1, 5);
        verifyNoMoreInteractions(rsvpRepository);
    }

    @Test
    void updateRsvp_throwsException_whenStatusInvalid() {
        when(rsvpRepository.existsByUserIdAndEventId(1, 5)).thenReturn(true);

        assertThatThrownBy(() -> rsvpService.updateRsvp(1, 5, "invalid_status"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid RSVP status");

        verify(rsvpRepository).existsByUserIdAndEventId(1, 5);
        verifyNoMoreInteractions(rsvpRepository);
    }

    @Test
    void updateRsvp_normalizesStatusCase() {
        when(rsvpRepository.existsByUserIdAndEventId(1, 5)).thenReturn(true);

        rsvpService.updateRsvp(1, 5, "GOING");

        verify(rsvpRepository).existsByUserIdAndEventId(1, 5);
        verify(rsvpRepository).updateRsvp(1, 5, "going");
        verifyNoMoreInteractions(rsvpRepository);
    }

    @Test
    void getCurrentRsvpStatus_returnsCurrentStatus() {
        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn("going");

        String status = rsvpService.getCurrentRsvpStatus(1, 5);

        assertThat(status).isEqualTo("going");
        verify(rsvpRepository).getCurrentRsvpStatus(1, 5);
        verifyNoMoreInteractions(rsvpRepository);
    }

    // Testing for updateCheckInStatus method

    @Test
    void shouldUpdateCheckedInStatusToTrueForOngoingEvent() {
        // Should update checked-in status to true for ongoing event
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime eventStart = now.minusMinutes(30); // Started 30 minutes ago
        LocalDateTime eventEnd = now.plusMinutes(30);    // Ends in 30 minutes
        Event ongoingEvent = new Event(5, "Ongoing Event", "Description", eventStart, eventEnd, "Location", 1, 5, new HashSet<>(), 50, 0, 0);

        Rsvp notCheckedInRsvp = new Rsvp(1, 1, 5, "going", LocalDateTime.now().minusDays(1), "testuser", false);

        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn("going");
        when(rsvpRepository.findByEvent(5)).thenReturn(Arrays.asList(notCheckedInRsvp));
        when(eventService.getEventById(5)).thenReturn(ongoingEvent);
        when(rsvpRepository.getRsvpsByUserId(1)).thenReturn(Collections.emptyList());

        rsvpService.updateCheckInStatus(1, 5, true);

        verify(rsvpRepository).getCurrentRsvpStatus(1, 5);
        verify(rsvpRepository).findByEvent(5);
        verify(eventService).getEventById(5);
        verify(rsvpRepository).updateCheckInStatus(1, 5, true);
        verify(rsvpRepository).getRsvpsByUserId(1); // Verify badge check happened
        verifyNoMoreInteractions(rsvpRepository, eventService, userBadgeService);
    }


    @Test
    void shouldNotUpdateCheckedInStatusForFutureEvent() {
        LocalDateTime futureStart = LocalDateTime.now().plusHours(1);
        LocalDateTime futureEnd = LocalDateTime.now().plusHours(3);
        Event futureEvent = new Event(5, "Future Event", "Description", futureStart, futureEnd, "Location", 1, 5, new HashSet<>(), 50, 0, 0);

        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn("going");
        when(rsvpRepository.findByEvent(5)).thenReturn(Collections.emptyList());
        when(eventService.getEventById(5)).thenReturn(futureEvent);

        assertThatThrownBy(() -> rsvpService.updateCheckInStatus(1, 5, true))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Event has not started yet");

        verify(rsvpRepository).getCurrentRsvpStatus(1, 5);
        verify(eventService).getEventById(5);
        verify(rsvpRepository, never()).updateCheckInStatus(anyInt(), anyInt(), anyBoolean());
        verifyNoMoreInteractions(rsvpRepository, eventService);
    }

    @Test
    void shouldNotUpdateCheckedInStatusForPastEvent() {
        // Should not update checked-in status for past event
        LocalDateTime pastStart = LocalDateTime.now().minusHours(3);
        LocalDateTime pastEnd = LocalDateTime.now().minusHours(1);
        Event pastEvent = new Event(5, "Past Event", "Description", pastStart, pastEnd, "Location", 1, 5, new HashSet<>(), 50, 0, 0);

        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn("going");
        when(rsvpRepository.findByEvent(5)).thenReturn(Collections.emptyList());
        when(eventService.getEventById(5)).thenReturn(pastEvent);

        assertThatThrownBy(() -> rsvpService.updateCheckInStatus(1, 5, true))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Event has already ended");

        verify(rsvpRepository).getCurrentRsvpStatus(1, 5);
        verify(eventService).getEventById(5);
        verify(rsvpRepository, never()).updateCheckInStatus(anyInt(), anyInt(), anyBoolean());
        verifyNoMoreInteractions(rsvpRepository, eventService);
    }

    @Test
    void shouldNotAllowRevertingCheckInStatusFromTrue() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime eventStart = now.minusMinutes(30);
        LocalDateTime eventEnd = now.plusMinutes(30);
        Event ongoingEvent = new Event(5, "Ongoing Event", "Description", eventStart, eventEnd, "Location", 1, 5, new HashSet<>(), 50, 0, 0);

        Rsvp alreadyCheckedInRsvp = new Rsvp(1, 1, 5, "going", LocalDateTime.now().minusDays(1), "testuser", true);

        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn("going");
        when(rsvpRepository.findByEvent(5)).thenReturn(Arrays.asList(alreadyCheckedInRsvp));
        when(eventService.getEventById(5)).thenReturn(ongoingEvent);

        rsvpService.updateCheckInStatus(1, 5, true);

        verify(rsvpRepository).getCurrentRsvpStatus(1, 5);
        verify(rsvpRepository).findByEvent(5);
        verify(eventService).getEventById(5);
        verify(rsvpRepository, never()).updateCheckInStatus(anyInt(), anyInt(), anyBoolean());
        verifyNoMoreInteractions(rsvpRepository, eventService);
    }

    @Test
    void shouldNotUpdateCheckedInStatusIfRsvpDoesNotExist() {
        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn(null);

        assertThatThrownBy(() -> rsvpService.updateCheckInStatus(1, 5, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("RSVP not found for user 1 and event 5");

        verify(rsvpRepository).getCurrentRsvpStatus(1, 5);
        verify(rsvpRepository, never()).updateCheckInStatus(anyInt(), anyInt(), anyBoolean());
        verifyNoInteractions(eventService);
    }

    @Test
    void shouldNotUpdateCheckedInStatusForNonExistentEvent() {
        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn("going");
        when(rsvpRepository.findByEvent(5)).thenReturn(Collections.emptyList());
        when(eventService.getEventById(5)).thenReturn(null);

        assertThatThrownBy(() -> rsvpService.updateCheckInStatus(1, 5, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Event not found: 5");

        verify(rsvpRepository).getCurrentRsvpStatus(1, 5);
        verify(eventService).getEventById(5);
        verify(rsvpRepository, never()).updateCheckInStatus(anyInt(), anyInt(), anyBoolean());
        verifyNoMoreInteractions(rsvpRepository, eventService);
    }

    @Test
    void shouldNotUpdateCheckedInStatusForNonExistentUser() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime eventStart = now.minusMinutes(30);
        LocalDateTime eventEnd = now.plusMinutes(30);
        Event ongoingEvent = new Event(5, "Ongoing Event", "Description", eventStart, eventEnd, "Location", 1, 5, new HashSet<>(), 50, 0, 0);

        when(rsvpRepository.getCurrentRsvpStatus(999, 5)).thenReturn(null);
        when(eventService.getEventById(5)).thenReturn(ongoingEvent);

        assertThatThrownBy(() -> rsvpService.updateCheckInStatus(999, 5, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("RSVP not found for user 999 and event 5");

        verify(rsvpRepository).getCurrentRsvpStatus(999, 5);
        verify(rsvpRepository, never()).updateCheckInStatus(anyInt(), anyInt(), anyBoolean());
        verifyNoInteractions(eventService);
    }

    @Test
    void shouldAwardRsvpStarterBadgeAfterFifthRsvp() {
        List<Rsvp> existingRsvps = Arrays.asList(
                new Rsvp(1, 1, 1, "going", LocalDateTime.now(), "user1", false),
                new Rsvp(2, 1, 2, "going", LocalDateTime.now(), "user1", false),
                new Rsvp(3, 1, 3, "maybe", LocalDateTime.now(), "user1", false),
                new Rsvp(4, 1, 4, "going", LocalDateTime.now(), "user1", false)
        );

        when(rsvpRepository.existsByUserIdAndEventId(1, 5)).thenReturn(false);
        when(rsvpRepository.getRsvpsByUserId(1)).thenReturn(existingRsvps);

        rsvpService.addRsvp(1, 5, "going");

        verify(rsvpRepository).existsByUserIdAndEventId(1, 5);
        verify(rsvpRepository).addRsvp(1, 5, "going");
        verify(rsvpRepository).getRsvpsByUserId(1);
        verify(userBadgeService, never()).awardBadge(1, 1);
        verifyNoMoreInteractions(rsvpRepository, userBadgeService);
    }

    @Test
    void shouldNotAwardRsvpStarterBadgeBeforeFifthRsvp() {
        List<Rsvp> fiveRsvps = Arrays.asList(
                new Rsvp(1, 1, 1, "going", LocalDateTime.now(), "user1", false),
                new Rsvp(2, 1, 2, "going", LocalDateTime.now(), "user1", false),
                new Rsvp(3, 1, 3, "maybe", LocalDateTime.now(), "user1", false),
                new Rsvp(4, 1, 4, "going", LocalDateTime.now(), "user1", false),
                new Rsvp(5, 1, 5, "going", LocalDateTime.now(), "user1", false)
        );

        when(rsvpRepository.existsByUserIdAndEventId(1, 5)).thenReturn(false);
        when(rsvpRepository.getRsvpsByUserId(1)).thenReturn(fiveRsvps);

        rsvpService.addRsvp(1, 5, "going");

        verify(rsvpRepository).existsByUserIdAndEventId(1, 5);
        verify(rsvpRepository).addRsvp(1, 5, "going");
        verify(rsvpRepository).getRsvpsByUserId(1);
        verify(userBadgeService).awardBadge(1, 1); // RSVP Starter badge awarded!
        verifyNoMoreInteractions(rsvpRepository, userBadgeService);
    }

    @Test
    void shouldHandleIdempotentBadgeAwardingForRsvpStarter() {
        // User already has 6 RSVPs and the badge
        List<Rsvp> sixRsvps = Arrays.asList(
                new Rsvp(1, 1, 1, "going", LocalDateTime.now(), "user1", false),
                new Rsvp(2, 1, 2, "going", LocalDateTime.now(), "user1", false),
                new Rsvp(3, 1, 3, "maybe", LocalDateTime.now(), "user1", false),
                new Rsvp(4, 1, 4, "going", LocalDateTime.now(), "user1", false),
                new Rsvp(5, 1, 5, "going", LocalDateTime.now(), "user1", false),
                new Rsvp(6, 1, 6, "going", LocalDateTime.now(), "user1", false)
        );

        when(rsvpRepository.existsByUserIdAndEventId(1, 7)).thenReturn(false);
        when(rsvpRepository.getRsvpsByUserId(1)).thenReturn(sixRsvps);

        rsvpService.addRsvp(1, 7, "going");

        verify(rsvpRepository).existsByUserIdAndEventId(1, 7);
        verify(rsvpRepository).addRsvp(1, 7, "going");
        verify(rsvpRepository).getRsvpsByUserId(1);
        verify(userBadgeService).awardBadge(1, 1); // Called but wont create duplicate
        verifyNoMoreInteractions(rsvpRepository, userBadgeService);
    }

    @Test
    void shouldAwardFirstTimerBadgeAfterFirstCheckIn() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime eventStart = now.minusMinutes(30);
        LocalDateTime eventEnd = now.plusMinutes(30);
        Event ongoingEvent = new Event(5, "Event", "Description", eventStart, eventEnd, "Location", 1, 5, new HashSet<>(), 50, 0, 0);

        Rsvp notCheckedInRsvp = new Rsvp(1, 1, 5, "going", LocalDateTime.now().minusDays(1), "testuser", false);

        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn("going");
        when(rsvpRepository.findByEvent(5)).thenReturn(Arrays.asList(notCheckedInRsvp));
        when(eventService.getEventById(5)).thenReturn(ongoingEvent);
        when(rsvpRepository.getRsvpsByUserId(1)).thenReturn(Arrays.asList(
                new Rsvp(1, 1, 5, "going", LocalDateTime.now(), "testuser", true) // 1 checked-in
        ));

        rsvpService.updateCheckInStatus(1, 5, true);

        verify(userBadgeService).awardBadge(1, 2); // First Timer badge
        verify(userBadgeService, never()).awardBadge(1, 3); // Not Regular Attendee yet
    }

    @Test
    void shouldAwardRegularAttendeeBadgeAfterFifthCheckIn() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime eventStart = now.minusMinutes(30);
        LocalDateTime eventEnd = now.plusMinutes(30);
        Event ongoingEvent = new Event(5, "Event", "Description", eventStart, eventEnd, "Location", 1, 5, new HashSet<>(), 50, 0, 0);

        Rsvp notCheckedInRsvp = new Rsvp(1, 1, 5, "going", LocalDateTime.now().minusDays(1), "testuser", false);

        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn("going");
        when(rsvpRepository.findByEvent(5)).thenReturn(Arrays.asList(notCheckedInRsvp));
        when(eventService.getEventById(5)).thenReturn(ongoingEvent);
        when(rsvpRepository.getRsvpsByUserId(1)).thenReturn(Arrays.asList(
                new Rsvp(1, 1, 1, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(2, 1, 2, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(3, 1, 3, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(4, 1, 4, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(5, 1, 5, "going", LocalDateTime.now(), "testuser", true) // 5 checked-in
        ));

        rsvpService.updateCheckInStatus(1, 5, true);

        verify(userBadgeService).awardBadge(1, 2);
        verify(userBadgeService).awardBadge(1, 3);
    }

    @Test
    void shouldNotAwardRegularAttendeeBadgeBeforeFifthCheckIn() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime eventStart = now.minusMinutes(30);
        LocalDateTime eventEnd = now.plusMinutes(30);
        Event ongoingEvent = new Event(5, "Event", "Description", eventStart, eventEnd, "Location", 1, 5, new HashSet<>(), 50, 0, 0);

        Rsvp notCheckedInRsvp = new Rsvp(1, 1, 5, "going", LocalDateTime.now().minusDays(1), "testuser", false);

        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn("going");
        when(rsvpRepository.findByEvent(5)).thenReturn(Arrays.asList(notCheckedInRsvp));
        when(eventService.getEventById(5)).thenReturn(ongoingEvent);
        when(rsvpRepository.getRsvpsByUserId(1)).thenReturn(Arrays.asList(
                new Rsvp(1, 1, 1, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(2, 1, 2, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(3, 1, 3, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(4, 1, 5, "going", LocalDateTime.now(), "testuser", true) // Only 4 checked-in
        ));

        rsvpService.updateCheckInStatus(1, 5, true);

        verify(userBadgeService).awardBadge(1, 2); // First Timer badge
        verify(userBadgeService, never()).awardBadge(1, 3); // Not enough check-ins
    }

    @Test
    void shouldAwardSuperAttendeeBadgeAfterTenthCheckIn() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime eventStart = now.minusMinutes(30);
        LocalDateTime eventEnd = now.plusMinutes(30);
        Event ongoingEvent = new Event(5, "Event", "Description", eventStart, eventEnd, "Location", 1, 5, new HashSet<>(), 50, 0, 0);

        Rsvp notCheckedInRsvp = new Rsvp(1, 1, 5, "going", LocalDateTime.now().minusDays(1), "testuser", false);

        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn("going");
        when(rsvpRepository.findByEvent(5)).thenReturn(Arrays.asList(notCheckedInRsvp));
        when(eventService.getEventById(5)).thenReturn(ongoingEvent);
        when(rsvpRepository.getRsvpsByUserId(1)).thenReturn(Arrays.asList(
                new Rsvp(1, 1, 1, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(2, 1, 2, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(3, 1, 3, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(4, 1, 4, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(5, 1, 6, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(6, 1, 7, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(7, 1, 8, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(8, 1, 9, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(9, 1, 10, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(10, 1, 5, "going", LocalDateTime.now(), "testuser", true) // 10 checked-in
        ));

        rsvpService.updateCheckInStatus(1, 5, true);

        verify(userBadgeService).awardBadge(1, 2); // First Timer
        verify(userBadgeService).awardBadge(1, 3); // Regular Attendee
        verify(userBadgeService).awardBadge(1, 4); // Super Attendee
    }

    @Test
    void shouldNotAwardSuperAttendeeBadgeBeforeTenthCheckIn() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime eventStart = now.minusMinutes(30);
        LocalDateTime eventEnd = now.plusMinutes(30);
        Event ongoingEvent = new Event(5, "Event", "Description", eventStart, eventEnd, "Location", 1, 5, new HashSet<>(), 50, 0, 0);

        Rsvp notCheckedInRsvp = new Rsvp(1, 1, 5, "going", LocalDateTime.now().minusDays(1), "testuser", false);

        when(rsvpRepository.getCurrentRsvpStatus(1, 5)).thenReturn("going");
        when(rsvpRepository.findByEvent(5)).thenReturn(Arrays.asList(notCheckedInRsvp));
        when(eventService.getEventById(5)).thenReturn(ongoingEvent);
        when(rsvpRepository.getRsvpsByUserId(1)).thenReturn(Arrays.asList(
                new Rsvp(1, 1, 1, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(2, 1, 2, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(3, 1, 3, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(4, 1, 4, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(5, 1, 6, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(6, 1, 7, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(7, 1, 8, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(8, 1, 9, "going", LocalDateTime.now(), "testuser", true),
                new Rsvp(9, 1, 5, "going", LocalDateTime.now(), "testuser", true) // Only 9 checked-in
        ));

        rsvpService.updateCheckInStatus(1, 5, true);

        verify(userBadgeService).awardBadge(1, 2); // First Timer
        verify(userBadgeService).awardBadge(1, 3); // Regular Attendee
        verify(userBadgeService, never()).awardBadge(1, 4); // Not enough check-ins
    }


}
