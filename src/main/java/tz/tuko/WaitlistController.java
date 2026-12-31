package tz.tuko;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Locale;

@RestController
@RequestMapping("/api/waitlist")
public class WaitlistController {
    public record Signup(@NotBlank @Size(max = 100) String name,
                         @NotBlank @Email @Size(max = 150) String email,
                         @NotBlank @Pattern(regexp = "[+()0-9 .-]{9,24}") String phone,
                         @AssertTrue boolean consent) {}
    public record SignupResponse(boolean accepted, boolean confirmationEmailSent, boolean ownerNotificationSent) {}

    private final WaitlistRepository repo;
    private final WaitlistRateLimiter limiter;
    private final String policyVersion;
    private final ObjectProvider<WaitlistEmailNotifier> emailNotifier;
    public WaitlistController(WaitlistRepository repo, WaitlistRateLimiter limiter,
                              ObjectProvider<WaitlistEmailNotifier> emailNotifier,
                              @Value("${app.policy-version:2026-12}") String policyVersion) {
        this.repo = repo; this.limiter = limiter; this.emailNotifier = emailNotifier; this.policyVersion = policyVersion;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SignupResponse join(@Valid @RequestBody Signup signup, jakarta.servlet.http.HttpServletRequest request) {
        String ip = request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
        if (!limiter.allow(ip)) throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "rate_limited", "Too many requests. Please try again later.");
        String email = signup.email().trim().toLowerCase(Locale.ROOT);
        String phone = normalizePhone(signup.phone());
        if (!phone.matches("\\+?[0-9]{9,15}"))
            throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_request", "Please check the submitted information.");
        if (repo.existsByEmailOrPhone(email, phone)) return new SignupResponse(true, false, false);
        try {
            repo.save(new WaitlistEntry(signup.name().trim(), email, phone, Instant.now(), policyVersion));
        } catch (DataIntegrityViolationException duplicateRace) {
            if (!repo.existsByEmailOrPhone(email, phone)) throw duplicateRace;
            return new SignupResponse(true, false, false);
        }
        WaitlistEmailNotifier notifier = emailNotifier.getIfAvailable();
        if (notifier == null) return new SignupResponse(true, false, false);
        WaitlistEmailNotifier.DeliveryResult delivery = notifier.sendSignupEmails(signup.name().trim(), email, phone);
        return new SignupResponse(true, delivery.confirmationSent(), delivery.ownerNoticeSent());
    }

    private String normalizePhone(String input) {
        String compact = input.replaceAll("[\\s().-]", "");
        if (compact.startsWith("00")) compact = "+" + compact.substring(2);
        else if (compact.matches("0[0-9]{9}")) compact = "+255" + compact.substring(1);
        else if (compact.matches("[67][0-9]{8}")) compact = "+255" + compact;
        else if (compact.matches("255[0-9]{9}")) compact = "+" + compact;
        return compact;
    }
}
