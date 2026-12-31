package tz.tuko;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "waitlist", uniqueConstraints = {
        @UniqueConstraint(name = "uk_waitlist_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_waitlist_phone", columnNames = "phone")
})
public class WaitlistEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100) private String name;
    @Column(nullable = false, length = 150) private String email;
    @Column(nullable = false, length = 16) private String phone;
    @Column(name = "consented_at", nullable = false) private Instant consentedAt;
    @Column(name = "policy_version", nullable = false, length = 32) private String policyVersion;

    protected WaitlistEntry() {}
    public WaitlistEntry(String name, String email, String phone, Instant consentedAt, String policyVersion) {
        this.name = name; this.email = email; this.phone = phone; this.consentedAt = consentedAt; this.policyVersion = policyVersion;
    }
    public String getEmail() { return email; }
}
