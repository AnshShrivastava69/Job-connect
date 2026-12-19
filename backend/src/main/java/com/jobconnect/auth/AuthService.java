package com.jobconnect.auth;

import com.jobconnect.auth.dto.AuthResponse;
import com.jobconnect.auth.dto.LoginRequest;
import com.jobconnect.auth.dto.RegisterRequest;
import com.jobconnect.common.exception.BadRequestException;
import com.jobconnect.user.EmployerProfile;
import com.jobconnect.user.SeekerProfile;
import com.jobconnect.user.User;
import com.jobconnect.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthService — business logic for registration and login.
 *
 * Follows the pattern: Controller → Service → Repository
 * Controllers handle HTTP, Services handle business logic, Repositories handle DB.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    /**
     * Register a new user.
     * 1. Check email not already taken
     * 2. Hash the password
     * 3. Save the User
     * 4. Create the role-specific profile (Seeker or Employer)
     * 5. Generate and return JWT token
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        // Admins are never created through public registration
        if (request.getRole() == User.Role.ROLE_ADMIN) {
            throw new BadRequestException("Invalid role");
        }

        // 1. Check for duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("An account with this email already exists");
        }

        // 2. Build and save the user
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // BCrypt hash
                .role(request.getRole())
                .build();

        user = userRepository.save(user);

        // 3. Create role-specific profile
        if (request.getRole() == User.Role.ROLE_SEEKER) {
            SeekerProfile profile = SeekerProfile.builder()
                    .user(user)
                    .fullName(request.getFullName())
                    .build();
            user.setSeekerProfile(profile);
        } else if (request.getRole() == User.Role.ROLE_EMPLOYER) {
            if (request.getCompanyName() == null || request.getCompanyName().isBlank()) {
                throw new BadRequestException("Company name is required for employer registration");
            }
            EmployerProfile profile = EmployerProfile.builder()
                    .user(user)
                    .companyName(request.getCompanyName())
                    .build();
            user.setEmployerProfile(profile);
        }

        userRepository.save(user);

        // 4. Generate JWT token
        var userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole())
                .userId(user.getId())
                .build();
    }

    /**
     * Authenticate existing user.
     * 1. Spring Security verifies email + password (BCrypt compare)
     * 2. Generate and return JWT token
     */
    public AuthResponse login(LoginRequest request) {

        // This throws BadCredentialsException if email/password is wrong
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // If we reach here, authentication succeeded
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        var userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole())
                .userId(user.getId())
                .build();
    }
}
