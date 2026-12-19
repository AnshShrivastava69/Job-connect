package com.jobconnect.admin;

import com.jobconnect.admin.dto.StatsDto;
import com.jobconnect.common.response.ApiResponse;
import com.jobconnect.user.User;
import com.jobconnect.user.dto.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<StatsDto>> getPlatformStats() {
        StatsDto stats = adminService.getPlatformStats();
        return ResponseEntity.ok(ApiResponse.success("Platform statistics fetched successfully", stats));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserDto>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<User> usersPage = adminService.getAllUsers(PageRequest.of(page, size, Sort.by("createdAt").descending()));
        Page<UserDto> userDtoPage = usersPage.map(user -> UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build());
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", userDtoPage));
    }

}
