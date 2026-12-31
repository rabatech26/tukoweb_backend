package tz.tuko;

public interface WaitlistEmailNotifier {
    DeliveryResult sendSignupEmails(String name, String email, String phone);

    record DeliveryResult(boolean confirmationSent, boolean ownerNoticeSent) {}
}
