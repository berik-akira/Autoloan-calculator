package com.example.autoloan.dto;

import jakarta.validation.constraints.NotBlank;

public record UserDto (
        @NotBlank
        String userName,
        @NotBlank
        String password
) {
}
