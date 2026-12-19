package com.jobconnect.config;

import com.jobconnect.user.EmployerProfile;
import com.jobconnect.user.EmployerProfileRepository;
import com.jobconnect.user.User;
import com.jobconnect.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

/** Gives the hidden "system" employer that owns imported and sample listings. */
@Component
@RequiredArgsConstructor
public class SystemEmployerProvider {

    private static final String SYSTEM_EMAIL = "imports@jobconnect.local";

    private final UserRepository userRepo;
    private final EmployerProfileRepository employerRepo;
    private final PasswordEncoder passwordEncoder;
    private final PlatformTransactionManager txManager;

    public EmployerProfile get() {
        new TransactionTemplate(txManager).executeWithoutResult(status -> {
            User user = userRepo.findByEmail(SYSTEM_EMAIL).orElseGet(() -> User.builder()
                    .email(SYSTEM_EMAIL)
                    .password(passwordEncoder.encode(UUID.randomUUID().toString())) // nobody can log in
                    .role(User.Role.ROLE_EMPLOYER)
                    .build());

            if (user.getId() == null || employerRepo.findByUserId(user.getId()).isEmpty()) {
                // same pattern as AuthService.register: attach the profile to the user and save the user
                user.setEmployerProfile(EmployerProfile.builder()
                        .user(user)
                        .companyName("External Listings")
                        .build());
                userRepo.save(user);
            }
        });
        User user = userRepo.findByEmail(SYSTEM_EMAIL).orElseThrow();
        return employerRepo.findByUserId(user.getId()).orElseThrow();
    }
}
