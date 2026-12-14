package com.jobconnect.common;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * A simple health check controller.
 *
 * @RestController = @Controller + @ResponseBody
 * It means: this class handles HTTP requests and returns JSON directly.
 *
 * @RequestMapping("/api") sets the base URL prefix for all methods in this class.
 *
 * Use this to verify the app started correctly before building features.
 * Test it with: GET http://localhost:8080/api/health
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "UP",
            "app", "JobConnect",
            "message", "Backend is running successfully!"
        );
    }
}
