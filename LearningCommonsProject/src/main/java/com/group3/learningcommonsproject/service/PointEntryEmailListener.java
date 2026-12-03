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

import java.util.LinkedHashSet;

@Component
public class PointEntryEmailListener {
    private static final Logger log =
            LoggerFactory.getLogger(PointEntryEmailListener.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public PointEntryEmailListener(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String fromAddress
    ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    /** Sends only after the point entry and updated balance have committed. */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPointEntrySubmitted(PointEntrySubmitted event) {
        var recipients = new LinkedHashSet<String>();
        recipients.add(event.submitterEmail());
        recipients.add(event.staffEmail());

        var message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(recipients.toArray(String[]::new));
        message.setSubject("Point entry recorded — #" + event.entryId());
        message.setText("""
                A point entry has been recorded.

                Entry: #%d
                Staff member: %s
                Event: %s (%s)
                Points applied: %+d
                Event date: %s
                """.formatted(
                event.entryId(),
                event.staffName(),
                event.eventName(),
                event.eventType(),
                event.pointsApplied(),
                event.eventDate()
        ));

        try {
            mailSender.send(message);
        } catch (MailException exception) {
            // The database transaction is already committed; don't make the user
            // retry the form and risk confusion about whether the entry was saved.
            log.error("Entry #{} saved, but notification email could not be sent",
                    event.entryId(), exception);
        }
    }
}