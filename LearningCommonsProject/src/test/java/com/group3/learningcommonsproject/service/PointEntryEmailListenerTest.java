package com.group3.learningcommonsproject.service;


import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.mockito.Mockito.*;

class PointEntryEmailListenerTest {
    @Test
    void sendsOneMessageToSubmitterAndStaffMember() {
        JavaMailSender mailSender = mock(JavaMailSender.class);

        PointEntryEmailListener listener =
                new PointEntryEmailListener(
                        mailSender,
                        "noreply@learningcommons.test"
                );

        listener.onPointEntrySubmitted(new PointEntrySubmitted(
                10L,
                "submitter@example.com",
                "employee@example.com",
                "Test Employee",
                "Job Performance",
                "Bonus",
                5,
                LocalDate.of(2026, 12, 3)
        ));

        var captor =
                org.mockito.ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertThat(message.getFrom())
                .isEqualTo("noreply@learningcommons.test");
        assertThat(message.getTo())
                .containsExactlyInAnyOrder(
                        "submitter@example.com",
                        "employee@example.com"
                );
        assertThat(message.getSubject())
                .isEqualTo("Point entry recorded — #10");
        assertThat(message.getText())
                .contains("Test Employee")
                .contains("Job Performance")
                .contains("+5");
    }

    @Test
    void doesNotSendEmailWithoutBothRecipients() {
        JavaMailSender mailSender = mock(JavaMailSender.class);

        PointEntryEmailListener listener =
                new PointEntryEmailListener(
                        mailSender,
                        "noreply@learningcommons.test"
                );

        listener.onPointEntrySubmitted(new PointEntrySubmitted(
                10L,
                "",
                "employee@example.com",
                "Test Employee",
                "Job Performance",
                "Bonus",
                5,
                LocalDate.of(2026, 12, 3)
        ));
        verifyNoInteractions(mailSender);
    }

    @Test
    void doesNotSendEmailWhenStaffEmailIsNull() {
        JavaMailSender mailSender = mock(JavaMailSender.class);

        PointEntryEmailListener listener =
                new PointEntryEmailListener(
                        mailSender,
                        "noreply@learningcommons.test"
                );

        listener.onPointEntrySubmitted(new PointEntrySubmitted(
                10L,
                "submitter@example.com",
                null,
                "Test Employee",
                "Job Performance",
                "Bonus",
                5,
                LocalDate.of(2026, 12, 3)
        ));

        verifyNoInteractions(mailSender);
    }

    @Test
    void logsFailureWhenSMTPRejectsTheMessage() {
        JavaMailSender mailSender = mock(JavaMailSender.class);

        doThrow(new org.springframework.mail.MailSendException(
                "SMTP unavailable"
        ))
                .when(mailSender)
                .send(any(SimpleMailMessage.class));

        PointEntryEmailListener listener =
                new PointEntryEmailListener(
                        mailSender,
                        "noreply@learningcommons.test"
                );

        assertThatCode(() -> listener.onPointEntrySubmitted(
                new PointEntrySubmitted(
                        10L,
                        "submitter@example.com",
                        "employee@example.com",
                        "Test Employee",
                        "Job Performance",
                        "Bonus",
                        5,
                        LocalDate.of(2026, 12, 3)
                )
        ))
                .doesNotThrowAnyException();
    }
}