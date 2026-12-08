package com.yummyexpress.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "Email or 10-digit mobile number is required")
    private String identifier;

    @NotBlank(message = "Password is required")
    private String password;
}
