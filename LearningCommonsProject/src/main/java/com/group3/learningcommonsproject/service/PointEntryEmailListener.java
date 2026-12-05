package com.group3.learningcommonsproject.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PointEntryEmailListener {
    private static final Logger log =
            LoggerFactory.getLogger(PointEntryEmailListener.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String publicBaseUrl;

    public PointEntryEmailListener(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String fromAddress,
            @Value("${app.public-base-url:}") String publicBaseUrl
    ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.publicBaseUrl = publicBaseUrl;
    }

    /** Sends only after the point entry and updated balance have committed. */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPointEntrySubmitted(PointEntrySubmitted event) {
        send(event, event.submitterEmail(), "submitter", "Submission received — #"
                + event.entryId(), submitterMessage(event));
        if (event.supervisorEmail() == null || event.supervisorEmail().isBlank()) {
            log.warn("Entry #{} saved, but no unique supervisor email was found for assignment '{}'",
                    event.entryId(), event.supervisorName());
            return;
        }
        send(event, event.supervisorEmail(), "supervisor", "New entry requires review — #"
                + event.entryId(), supervisorMessage(event));
    }

    private void send(
            PointEntrySubmitted event,
            String recipient,
            String role,
            String subject,
            String text
    ) {
        if (recipient == null || recipient.isBlank()) {
            log.warn("Entry #{} saved, but no {} email address is available",
                    event.entryId(), role);
            return;
        }

        var message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(text);
        try {
            mailSender.send(message);
        } catch (MailException exception) {
            log.error("Entry #{} saved, but {} notification email could not be sent",
                    event.entryId(), role, exception);
        }
    }

    private String submitterMessage(PointEntrySubmitted event) {
        return """
                Hello %s,

                Your point entry has been successfully submitted and received.

                Entry: #%d
                Staff member: %s
                Event: %s (%s)
                Points applied: %+d
                Event date: %s
                Submission date: %s
                Details: %s
                """.formatted(
                event.submitterName(),
                event.entryId(),
                event.staffName(),
                event.eventName(),
                event.eventType(),
                event.pointsApplied(),
                event.eventDate(),
                event.submittedDate(),
                event.comments().isBlank() ? "None provided" : event.comments()
        );
    }

    private String supervisorMessage(PointEntrySubmitted event) {
        String reviewLink = publicBaseUrl == null || publicBaseUrl.isBlank()
                ? ""
                : "\nReview this entry: " + publicBaseUrl.replaceAll("/+$", "")
                        + "/entries/" + event.entryId() + "\n";
        return """
                Hello %s,

                A new point entry requires your attention.

                Entry: #%d
                Submitted by: %s
                Staff member: %s
                Event: %s (%s)
                Points applied: %+d
                Event date: %s
                Submission date: %s
                Details: %s
                %s""".formatted(
                event.supervisorName(),
                event.entryId(),
                event.submitterName(),
                event.staffName(),
                event.eventName(),
                event.eventType(),
                event.pointsApplied(),
                event.eventDate(),
                event.submittedDate(),
                event.comments().isBlank() ? "None provided" : event.comments(),
                reviewLink
        );
    }
}