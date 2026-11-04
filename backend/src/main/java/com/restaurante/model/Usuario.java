package com.restaurante.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** Nunca guardamos a senha pura: só o hash BCrypt. */
    @Column(nullable = false)
    private String senhaHash;

    @Column(nullable = false, length = 20)
    private String papel = "ADMIN";

    protected Usuario() {
    }

    public Usuario(String username, String senhaHash, String papel) {
        this.username = username;
        this.senhaHash = senhaHash;
        this.papel = papel;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public String getPapel() {
        return papel;
    }
}
