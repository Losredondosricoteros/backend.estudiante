package com.backend.estudiantes.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name= "refresh_tokens")
@Getter
@Setter
@AllArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "usuario_id", referencedColumnName = "id")
    private Usuario usuario;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private Instant expiryDate;

    public  RefreshToken(){}

    public boolean ixExpired() {
        return Instant.now().isAfter(this.expiryDate);
    }


    public boolean isExpired() {
        return Instant.now().isAfter(this.expiryDate);
    }
}
