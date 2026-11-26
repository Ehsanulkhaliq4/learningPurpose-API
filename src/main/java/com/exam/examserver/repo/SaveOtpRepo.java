package com.exam.examserver.repo;

import com.exam.examserver.model.SaveOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SaveOtpRepo extends JpaRepository<SaveOtp, Long> {
    Integer findByOtp(int otp);

    /** Latest OTP issued for an address; used by server-side verification. */
    Optional<SaveOtp> findFirstByEmailOrderByIdDesc(String email);
}
