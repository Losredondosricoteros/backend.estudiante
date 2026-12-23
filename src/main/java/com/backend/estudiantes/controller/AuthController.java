package com.backend.estudiantes.controller;

import com.backend.estudiantes.dto.LoginRequest;
import com.backend.estudiantes.dto.RefreshTokenRequest;
import com.backend.estudiantes.model.RefreshToken;
import com.backend.estudiantes.model.Usuario;
import com.backend.estudiantes.service.AuthService;
import com.backend.estudiantes.service.JwtService;
import com.backend.estudiantes.service.RefreshTokenService;
import com.backend.estudiantes.utils.AuthResponseBuilder;
import com.backend.estudiantes.utils.ErrorResponseBuilder;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    private final JwtService jwtService;

    private  final RefreshTokenService refreshTokenService;

    public AuthController(AuthService authService, JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }
    //endpoint del login
    @PostMapping("login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {

        try{
            Usuario usuario = authService.authenticate(request.getEmail(), request.getPassword()); // autenticando al usuario.
            refreshTokenService.deleteByUsuario(usuario); // elimina tokens antiguos al autenticarse nuevamente.

            Map<String, Object> extraClaims = new HashMap<>();
            extraClaims.put("rol", usuario.getRol());
            extraClaims.put("nombre", usuario.getNombre());
            extraClaims.put("email", usuario.getEmail());

            String jwtToken = jwtService.generateToken(extraClaims, usuario); // aca se genera el token.
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(usuario); // aca se genera el refresh token.

            return  ResponseEntity.ok(AuthResponseBuilder.buildAuthResponse(
                    jwtToken,
                    refreshToken.getToken(),
                    usuario
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ErrorResponseBuilder.buildErrorResponse(
                            e.getMessage(),
                            HttpStatus.UNAUTHORIZED

            ));
        }

    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            RefreshToken refreshToken = refreshTokenService.findByToken(request.getRefreshToken())
                    .orElseThrow(() -> new RuntimeException("Ese Refresh Token no es valido!"));

            if (refreshTokenService.isTokenExpired(refreshToken)) {
                refreshTokenService.deleteByUsuario(refreshToken.getUsuario());
                throw  new RuntimeException("Refresh token ha expirado");
            }
            RefreshToken  newRefreshToken = refreshTokenService.rotateRefreshToken(refreshToken);

            Map<String, Object> extraClaims = new HashMap<>();
            extraClaims.put("rol", refreshToken
                    .getUsuario()
                    .getRol()
                    .name()
            );
            extraClaims.put("nombre", refreshToken
                    .getUsuario()
                    .getNombre()
            );
            String newJwt = jwtService.generateToken(extraClaims, refreshToken.getUsuario());

            return  ResponseEntity.ok(AuthResponseBuilder.buildAuthResponse(
                    newJwt,
                    newRefreshToken.getToken(),
                    refreshToken.getUsuario()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ErrorResponseBuilder.buildErrorResponse(
                            e.getMessage(),
                            HttpStatus.UNAUTHORIZED
                    ));
        }

    }
}
