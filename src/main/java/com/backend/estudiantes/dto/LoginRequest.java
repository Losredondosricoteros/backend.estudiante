package com.backend.estudiantes.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LoginRequest {

    //esto (email y contraseña) le vamos a enviar al controlador desde la BD
    @NotBlank(message ="El email es obligatorio!")
    @Email(message ="El email debe ser valido!")
    private String email;

    @NotBlank(message ="La contraseña es obligatorio")
    private String password;

}
