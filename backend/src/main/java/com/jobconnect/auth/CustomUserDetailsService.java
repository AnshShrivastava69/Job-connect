package com.jobconnect.auth;

import com.jobconnect.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * CustomUserDetailsService — bridges Spring Security with our User entity.
 *
 * Spring Security calls loadUserByUsername() when it needs to authenticate a user.
 * We load the user from the database by email (our "username").
 *
 * We return a Spring Security UserDetails object with:
 * - username (email)
 * - password (BCrypt hash)
 * - authorities (roles: ROLE_SEEKER, ROLE_EMPLOYER, ROLE_ADMIN)
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority(user.getRole().name()))
        );
    }
}
