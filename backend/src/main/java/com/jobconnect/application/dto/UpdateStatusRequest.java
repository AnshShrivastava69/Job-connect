package com.jobconnect.application.dto;

import com.jobconnect.application.Application;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusRequest {

    @NotNull(message = "Status is required")
    private Application.ApplicationStatus status;
}
