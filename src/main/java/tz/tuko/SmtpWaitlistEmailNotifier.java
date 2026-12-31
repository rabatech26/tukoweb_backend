package tz.tuko;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
public class SmtpWaitlistEmailNotifier implements WaitlistEmailNotifier {
    private static final Logger log = LoggerFactory.getLogger(SmtpWaitlistEmailNotifier.class);
    private final JavaMailSender mailSender;
    private final String from;
    private final String ownerEmail;

    public SmtpWaitlistEmailNotifier(JavaMailSender mailSender,
                                     @Value("${app.mail.from:}") String from,
                                     @Value("${app.waitlist.owner-email:tukotanzania@gmail.com}") String ownerEmail) {
        this.mailSender = mailSender;
        this.from = from;
        this.ownerEmail = ownerEmail;
    }

    @Override
    public DeliveryResult sendSignupEmails(String name, String email, String phone) {
        boolean confirmationSent = send(message(email, "We received your Tuko AI waitlist request",
                "Hello " + name + ",\n\nWe received your request to join the Tuko AI waitlist for Wakala Guard. " +
                        "This is an expression of interest, not a purchase or a guarantee of product availability.\n\n" +
                        "We’ll share launch updates by email.\n\nTuko AI"), "confirmation");
        boolean ownerNoticeSent = send(message(ownerEmail, "New Tuko AI waitlist request",
                "A new Wakala Guard waitlist request was received.\n\nName: " + name +
                        "\nEmail: " + email + "\nPhone: " + phone), "owner notice");
        return new DeliveryResult(confirmationSent, ownerNoticeSent);
    }

    private SimpleMailMessage message(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        if (from != null && !from.isBlank()) message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        return message;
    }

    private boolean send(SimpleMailMessage message, String kind) {
        try {
            mailSender.send(message);
            return true;
        } catch (MailException | IllegalArgumentException ex) {
            log.warn("Waitlist {} email could not be delivered; configure and check SMTP settings", kind);
            return false;
        }
    }
}
