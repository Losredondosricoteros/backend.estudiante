package com.backend.estudiantes.repositories;

import com.backend.estudiantes.model.Role;
import com.backend.estudiantes.model.Usuario;
import com.backend.estudiantes.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class UsuarioRepositoryTest {
    @Autowired
    private UsuarioRepository repository; //inyección de dependencias para poder usar y hacer los test.

    @Test
    void findByEmail_UsuarioExistente_RetornaUsuario() {
        //constructor de Usuario
        Usuario testUser = new Usuario(
                "Test",
                "User",
                "test@unicolombo.edu.co",
                "123",
                Role.ESTUDIANTE

        );

        Usuario guardado = repository.save(testUser); //guarda al usuario ingresado.

        Optional<Usuario> encontradoOptional = repository.findByEmail(guardado.getEmail());

        assertTrue(encontradoOptional.isPresent(), "El Usuario debería existir en la base de datos"); // verificamos por si falla al querer obtener al usuario, si el usuario esta presente no pasa nada(sigue) y si no esat manda el mensaje.

        Usuario encontrado = encontradoOptional.get(); //si encontró en el paso anterior al usuario, aca obtenemos realmente al usuario.

        assertEquals("test@unicolombo.edu.co", encontrado.getEmail(),
                "El email del usuario encontrado debería coincidir con el de prueba"); // Comparando emails, para ver si coinciden.

    }

}