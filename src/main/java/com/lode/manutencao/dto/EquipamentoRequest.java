package com.lode.manutencao.dto;

import com.lode.manutencao.model.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EquipamentoRequest (
        @NotBlank(message = "Nome é obrigatório")
        String nome,

        @NotBlank(message = "Tipo é obrigatório")
        String tipo,

        @NotNull
        LocalDate dataInstalacao,

        Status status
){
}
