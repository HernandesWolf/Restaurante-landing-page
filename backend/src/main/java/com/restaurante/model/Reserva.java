package com.restaurante.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nomeCliente;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false)
    private int quantidadePessoas;

    @Column(nullable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();

    protected Reserva() {
    }

    public Reserva(String nomeCliente, String telefone, LocalDateTime dataHora, int quantidadePessoas) {
        this.nomeCliente = nomeCliente;
        this.telefone = telefone;
        this.dataHora = dataHora;
        this.quantidadePessoas = quantidadePessoas;
    }

    public Long getId() {
        return id;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public String getTelefone() {
        return telefone;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public int getQuantidadePessoas() {
        return quantidadePessoas;
    }
}
