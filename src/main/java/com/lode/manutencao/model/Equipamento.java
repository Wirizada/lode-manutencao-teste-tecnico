package com.lode.manutencao.model;

import com.lode.manutencao.model.enums.Status;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "equipamentos")
public class Equipamento {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String nome;

    @NotBlank
    @Column(nullable = false ,length = 255)
    private String tipo;

    @NotNull
    @Column(nullable = false)
    private LocalDate dataInstalacao;

    @NotNull
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;

    public Equipamento(UUID id, String nome, String tipo, LocalDate dataInstalacao, Status status) {
        validarNome(nome);
        validarTipo(tipo);
        validarDataInstalacao(dataInstalacao);

        this.id = id;
        this.nome = nome;
        this.tipo = tipo;
        this.dataInstalacao = dataInstalacao;
        this.status = status == null ? Status.OPERACIONAL : status;
    }

    public Equipamento() {}

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        validarNome(nome);
        this.nome = nome;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        validarTipo(tipo);
        this.tipo = tipo;
    }

    public LocalDate getDataInstalacao() {
        return dataInstalacao;
    }

    public void setDataInstalacao(LocalDate dataInstalacao) {
        validarDataInstalacao(dataInstalacao);
        this.dataInstalacao = dataInstalacao;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        alterarStatus(status);
    }

    public void alterarStatus(Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status invalido");
        }
        this.status = status;
    }

    private static void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome invalido");
        }
    }

    private static void validarTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Tipo invalido");
        }
    }

    private static void validarDataInstalacao(LocalDate dataInstalacao) {
        if (dataInstalacao == null || dataInstalacao.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de instalacao invalida");
        }
    }
}

