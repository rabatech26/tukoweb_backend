package tz.tuko;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WaitlistRepository extends JpaRepository<WaitlistEntry, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailOrPhone(String email, String phone);
}
