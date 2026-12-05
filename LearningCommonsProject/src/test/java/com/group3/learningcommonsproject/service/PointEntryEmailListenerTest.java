package com.group3.learningcommonsproject.service;

import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PointEntryEmailListenerTest {
    private static final PointEntrySubmitted EVENT = new PointEntrySubmitted(
            10L,
            "Submitter",
            "submitter@example.com",
            "Supervisor",
            "supervisor@example.com",
            "Test Employee",
            "Job Performance",
            "Bonus",
            5,
            LocalDate.of(2026, 12, 3),
            LocalDate.of(2026, 12, 5),
            "Reviewed details"
    );

    @Test
    void sendsSeparateConfirmationAndSupervisorMessagesWithEntryLink() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        PointEntryEmailListener listener = new PointEntryEmailListener(
                mailSender,
                "noreply@learningcommons.test",
                "https://learningcommons.example/"
        );

        listener.onPointEntrySubmitted(EVENT);

        var captor = org.mockito.ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(2)).send(captor.capture());
        var messages = captor.getAllValues();

        assertThat(messages.get(0).getTo()).containsExactly("submitter@example.com");
        assertThat(messages.get(0).getSubject()).isEqualTo("Submission received — #10");
        assertThat(messages.get(0).getText())
                .contains("Hello Submitter")
                .contains("successfully submitted and received")
                .contains("Submission date: 2026-12-05")
                .contains("Reviewed details");

        assertThat(messages.get(1).getTo()).containsExactly("supervisor@example.com");
        assertThat(messages.get(1).getSubject()).isEqualTo("New entry requires review — #10");
        assertThat(messages.get(1).getText())
                .contains("requires your attention")
                .contains("Submitted by: Submitter")
                .contains("Submission date: 2026-12-05")
                .contains("https://learningcommons.example/entries/10");
    }

    @Test
    void sendsAvailableNotificationWhenOtherRecipientIsMissing() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        PointEntryEmailListener listener = new PointEntryEmailListener(
                mailSender, "noreply@learningcommons.test", ""
        );

        listener.onPointEntrySubmitted(new PointEntrySubmitted(
                EVENT.entryId(), EVENT.submitterName(), "", EVENT.supervisorName(),
                EVENT.supervisorEmail(), EVENT.staffName(), EVENT.eventName(),
                EVENT.eventType(), EVENT.pointsApplied(), EVENT.eventDate(),
                EVENT.submittedDate(), EVENT.comments()
        ));

        var captor = org.mockito.ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        assertThat(captor.getValue().getTo()).containsExactly("supervisor@example.com");
        assertThat(captor.getValue().getText()).doesNotContain("Review this entry:");
    }

    @Test
    void mailFailureDoesNotPreventAttemptingTheOtherNotification() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        doThrow(new MailSendException("SMTP unavailable"))
                .when(mailSender).send(any(SimpleMailMessage.class));
        PointEntryEmailListener listener = new PointEntryEmailListener(
                mailSender, "noreply@learningcommons.test", ""
        );

        assertThatCode(() -> listener.onPointEntrySubmitted(EVENT))
                .doesNotThrowAnyException();
        verify(mailSender, times(2)).send(any(SimpleMailMessage.class));
    }
}
