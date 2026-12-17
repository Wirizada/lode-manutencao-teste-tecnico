package com.lode.manutencao.model;

import com.lode.manutencao.model.enums.Status;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EquipamentoTest {

    @Test
    void nomeEmBrancoNaoSalvaEquipamento() {
        assertThrows(IllegalArgumentException.class, () -> new Equipamento(UUID.randomUUID(), "", "Bomba", LocalDate.now(), Status.OPERACIONAL));
    }

    @Test
    void naoAlterarStatusNulo() {
        Equipamento equipamento = new Equipamento(UUID.randomUUID(), "Bomba 1", "Bomba", LocalDate.now(), null);
        assertThrows(IllegalArgumentException.class, () -> equipamento.alterarStatus(null));
    }

    @Test
    void alterarStatusParaCritico() {
        Equipamento equipamento = new Equipamento(UUID.randomUUID(), "Bomba 1", "Bomba", LocalDate.now(), null);
        equipamento.alterarStatus(Status.CRITICO);
        assertEquals(Status.CRITICO, equipamento.getStatus());
    }
}