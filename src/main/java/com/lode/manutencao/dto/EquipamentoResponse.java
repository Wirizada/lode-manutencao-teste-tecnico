package com.lode.manutencao.dto;

import com.lode.manutencao.model.enums.Status;

import java.time.LocalDate;
import java.util.UUID;

public record EquipamentoResponse(
        UUID id,
        String nome,
        String tipo,
        LocalDate dataInstalacao,
        Status status
) {
}
