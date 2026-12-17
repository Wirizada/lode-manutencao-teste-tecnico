package com.lode.manutencao.model;

import com.lode.manutencao.model.enums.Status;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "equipamentos")
public class Equipamento {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotBlank
    @Column(length = 255)
    private String nome;

    @NotBlank
    @Column(length = 255)
    private String tipo;

    private LocalDate dataInstalacao;

    @Enumerated(EnumType.STRING)
    private Status status;

    public Equipamento(UUID id, String nome, String tipo, LocalDate dataInstalacao, Status status) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome invalido");
        }
        this.id = id;
        this.nome = nome;
        this.tipo = tipo;
        this.dataInstalacao = dataInstalacao;
        this.status = status;
    }

    public Equipamento() {}

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome invalido");
        }
        this.nome = nome;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public LocalDate getDataInstalacao() {
        return dataInstalacao;
    }

    public void setDataInstalacao(LocalDate dataInstalacao) {
        this.dataInstalacao = dataInstalacao;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void alterarStatus(Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status invalido");
        }
        this.status = status;
    }
}

