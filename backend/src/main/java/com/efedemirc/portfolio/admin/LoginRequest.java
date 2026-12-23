package com.efedemirc.portfolio.admin;

import jakarta.validation.constraints.NotBlank;

/** No size limits here: Spring logs the values that validation rejects, and one of them is a password. */
public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password
) {
    @Override
    public String toString() {
        return "LoginRequest[values hidden]";
    }
}
