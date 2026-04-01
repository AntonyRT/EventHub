package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Feedback;
import au.edu.rmit.sept.webapp.repositories.FeedbackRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class FeedbackServiceTest {
    @Autowired
    private FeedbackServiceImpl feedbackService;

    @MockBean
    private FeedbackRepository feedbackRepository;

    @Test
    void submitFeedback_delegatesToRepo_withValidData() {
        when(feedbackRepository.hasUserSubmittedFeedback(1, 5)).thenReturn(false);
        
        feedbackService.submitFeedback(1, 5, 4, "Great event!");

        verify(feedbackRepository).hasUserSubmittedFeedback(1, 5);
        verify(feedbackRepository).addFeedback(1, 5, 4, "Great event!");
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void submitFeedback_delegatesToRepo_withNullComments() {
        when(feedbackRepository.hasUserSubmittedFeedback(1, 5)).thenReturn(false);
        
        feedbackService.submitFeedback(1, 5, 3, null);

        verify(feedbackRepository).hasUserSubmittedFeedback(1, 5);
        verify(feedbackRepository).addFeedback(1, 5, 3, null);
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void submitFeedback_throwsException_whenRatingTooLow() {
        assertThatThrownBy(() -> feedbackService.submitFeedback(1, 5, 0, "Invalid rating"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Rating must be between 1 and 5");

        verifyNoInteractions(feedbackRepository);
    }

    @Test
    void submitFeedback_throwsException_whenRatingTooHigh() {
        assertThatThrownBy(() -> feedbackService.submitFeedback(1, 5, 6, "Invalid rating"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Rating must be between 1 and 5");

        verifyNoInteractions(feedbackRepository);
    }

    @Test
    void submitFeedback_throwsException_whenUserAlreadySubmitted() {
        when(feedbackRepository.hasUserSubmittedFeedback(1, 5)).thenReturn(true);

        assertThatThrownBy(() -> feedbackService.submitFeedback(1, 5, 4, "Duplicate feedback"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already submitted feedback");

        verify(feedbackRepository).hasUserSubmittedFeedback(1, 5);
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void submitFeedback_acceptsValidRatings() {
        when(feedbackRepository.hasUserSubmittedFeedback(1, 5)).thenReturn(false);
        
        // Test all valid ratings
        for (int rating = 1; rating <= 5; rating++) {
            feedbackService.submitFeedback(1, 5, rating, "Rating " + rating);
        }

        verify(feedbackRepository, times(5)).hasUserSubmittedFeedback(1, 5);
        verify(feedbackRepository, times(5)).addFeedback(eq(1), eq(5), anyInt(), anyString());
    }

    @Test
    void getFeedbackForEvent_returnsListFromRepository() {
        int eventId = 123;
        List<Feedback> expectedFeedbacks = Arrays.asList(
            new Feedback(1, eventId, 1, 5, "Excellent!", LocalDateTime.now()),
            new Feedback(2, eventId, 2, 4, "Good event", LocalDateTime.now()),
            new Feedback(3, eventId, 3, 3, "Average", LocalDateTime.now())
        );
        when(feedbackRepository.findByEvent(eventId)).thenReturn(expectedFeedbacks);

        List<Feedback> result = feedbackService.getFeedbackForEvent(eventId);

        assertThat(result).isEqualTo(expectedFeedbacks);
        verify(feedbackRepository).findByEvent(eventId);
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void getFeedbackForEvent_returnsEmptyListWhenNoFeedback() {
        int eventId = 456;
        when(feedbackRepository.findByEvent(eventId)).thenReturn(Collections.emptyList());

        List<Feedback> result = feedbackService.getFeedbackForEvent(eventId);

        assertThat(result).isEmpty();
        verify(feedbackRepository).findByEvent(eventId);
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void getFeedbackForEvent_propagatesRepositoryException() {
        int eventId = 789;
        when(feedbackRepository.findByEvent(eventId))
            .thenThrow(new RuntimeException("Database error"));

        assertThatThrownBy(() -> feedbackService.getFeedbackForEvent(eventId))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Database error");

        verify(feedbackRepository).findByEvent(eventId);
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void getUserFeedbackForEvent_returnsFeedbackFromRepository() {
        int userId = 1;
        int eventId = 123;
        Feedback expectedFeedback = new Feedback(1, eventId, userId, 4, "Good event", LocalDateTime.now());
        when(feedbackRepository.findByUserAndEvent(userId, eventId)).thenReturn(expectedFeedback);

        Feedback result = feedbackService.getUserFeedbackForEvent(userId, eventId);

        assertThat(result).isEqualTo(expectedFeedback);
        verify(feedbackRepository).findByUserAndEvent(userId, eventId);
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void getUserFeedbackForEvent_returnsNullWhenNoFeedback() {
        int userId = 1;
        int eventId = 456;
        when(feedbackRepository.findByUserAndEvent(userId, eventId)).thenReturn(null);

        Feedback result = feedbackService.getUserFeedbackForEvent(userId, eventId);

        assertThat(result).isNull();
        verify(feedbackRepository).findByUserAndEvent(userId, eventId);
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void getUserFeedbackForEvent_propagatesRepositoryException() {
        int userId = 1;
        int eventId = 789;
        when(feedbackRepository.findByUserAndEvent(userId, eventId))
            .thenThrow(new RuntimeException("Database error"));

        assertThatThrownBy(() -> feedbackService.getUserFeedbackForEvent(userId, eventId))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Database error");

        verify(feedbackRepository).findByUserAndEvent(userId, eventId);
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void hasUserSubmittedFeedback_returnsTrueFromRepository() {
        int userId = 1;
        int eventId = 123;
        when(feedbackRepository.hasUserSubmittedFeedback(userId, eventId)).thenReturn(true);

        boolean result = feedbackService.hasUserSubmittedFeedback(userId, eventId);

        assertThat(result).isTrue();
        verify(feedbackRepository).hasUserSubmittedFeedback(userId, eventId);
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void hasUserSubmittedFeedback_returnsFalseFromRepository() {
        int userId = 1;
        int eventId = 456;
        when(feedbackRepository.hasUserSubmittedFeedback(userId, eventId)).thenReturn(false);

        boolean result = feedbackService.hasUserSubmittedFeedback(userId, eventId);

        assertThat(result).isFalse();
        verify(feedbackRepository).hasUserSubmittedFeedback(userId, eventId);
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void hasUserSubmittedFeedback_propagatesRepositoryException() {
        int userId = 1;
        int eventId = 789;
        when(feedbackRepository.hasUserSubmittedFeedback(userId, eventId))
            .thenThrow(new RuntimeException("Database error"));

        assertThatThrownBy(() -> feedbackService.hasUserSubmittedFeedback(userId, eventId))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Database error");

        verify(feedbackRepository).hasUserSubmittedFeedback(userId, eventId);
        verifyNoMoreInteractions(feedbackRepository);
    }

    @Test
    void submitFeedback_propagatesRepositoryException() {
        when(feedbackRepository.hasUserSubmittedFeedback(1, 5)).thenReturn(false);
        doThrow(new RuntimeException("DB error"))
                .when(feedbackRepository).addFeedback(anyInt(), anyInt(), anyInt(), anyString());

        assertThatThrownBy(() -> feedbackService.submitFeedback(1, 5, 4, "Test"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("DB error");

        verify(feedbackRepository).hasUserSubmittedFeedback(1, 5);
        verify(feedbackRepository).addFeedback(1, 5, 4, "Test");
        verifyNoMoreInteractions(feedbackRepository);
    }
}
