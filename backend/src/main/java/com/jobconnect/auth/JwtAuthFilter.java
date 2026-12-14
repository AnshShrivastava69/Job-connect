package com.jobconnect.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JwtAuthFilter — runs on EVERY incoming HTTP request (once per request).
 *
 * What it does:
 * 1. Checks if the request has an "Authorization: Bearer <token>" header
 * 2. If yes, extracts and validates the JWT token
 * 3. If valid, sets the user as authenticated in Spring Security's context
 * 4. Then lets the request continue to the controller
 *
 * If no token or invalid token → request continues unauthenticated
 * (Spring Security will then block it if the endpoint requires auth)
 *
 * This filter replaces traditional session-based authentication.
 * With JWT, the server is stateless — no sessions stored.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // Step 1: Get the Authorization header
        final String authHeader = request.getHeader("Authorization");

        // If no auth header or doesn't start with "Bearer ", skip this filter
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Step 2: Extract the JWT token (remove "Bearer " prefix)
        final String jwt = authHeader.substring(7);

        // Step 3: Extract username (email) from the token
        final String userEmail = jwtService.extractUsername(jwt);

        // Step 4: If we got a username AND the user isn't already authenticated
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Load the user from database
            UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

            // Step 5: Validate the token
            if (jwtService.isTokenValid(jwt, userDetails)) {

                // Step 6: Create an authentication token and set it in Security Context
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // This marks the request as authenticated for this request's lifecycle
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Step 7: Continue to the next filter / controller
        filterChain.doFilter(request, response);
    }
}
