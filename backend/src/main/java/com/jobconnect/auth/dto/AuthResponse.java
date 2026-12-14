package com.jobconnect.auth.dto;

import com.jobconnect.user.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {

    private String token;        // JWT token — frontend stores this
    private String email;
    private User.Role role;      // so frontend knows which dashboard to show
    private Long userId;
}
