package com.lode.manutencao.model;

import com.lode.manutencao.model.enums.Status;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EquipamentoTest {

    @Test
    void nomeEmBrancoNaoSalvaEquipamento() {
        assertThrows(IllegalArgumentException.class, () -> new Equipamento(null, "", "Bomba", LocalDate.now(), Status.OPERACIONAL));
    }
}