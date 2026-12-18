package com.lode.manutencao.dto;

import com.lode.manutencao.model.enums.Status;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(
        @NotNull(message = "Status é obrigatório")
        Status status
) {
}
