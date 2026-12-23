package com.backend.estudiantes.dto;

import jakarta.validation.constraints.NotBlank;

public class RefreshTokenRequest {

    @NotBlank(message = "El refresh token es obligatorio")
    private String refreshToken;

    public @NotBlank(message = "El refresh token es obligatorio") String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(@NotBlank(message = "El refresh token es obligatorio") String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
