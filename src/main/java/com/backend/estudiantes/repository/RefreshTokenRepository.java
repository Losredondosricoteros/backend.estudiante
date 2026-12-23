package com.backend.estudiantes.repository;

import com.backend.estudiantes.model.RefreshToken;
import com.backend.estudiantes.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token); // verifica si el token enviado coincide con el de la base de datos

    Optional<RefreshToken> findByUsuario(Usuario usuario); // verifica que el token este asociado a un usuario.

    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.usuario = :usuario") // eliminar todos los tókenes asociados a un usuario.
    void deleteByUsuario(@Param("usuario") Usuario usuario);

    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.expiryDate < CURRENT TIMESTAMP ") // Eliminar todos los tokens expirados.
    void deleteExpiredTokens();
}
