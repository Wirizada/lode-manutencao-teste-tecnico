package com.lode.manutencao.service;

import com.lode.manutencao.model.Equipamento;
import com.lode.manutencao.model.enums.Status;
import com.lode.manutencao.repository.EquipamentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipamentoServiceTest {

    @Mock
    private EquipamentoRepository equipamentoRepository;

    @InjectMocks
    private EquipamentoService service;

    @Test
    void nomeEmBrancoNaoCadastraEquipamento() {
        assertThrows(IllegalArgumentException.class,
                () -> service.registrarEquipamento(" ", "Bomba", LocalDate.now(), Status.OPERACIONAL));

        verify(equipamentoRepository, never()).save(any());
    }

    @Test
    void tipoEmBrancoNaoCadastraEquipamento() {
        assertThrows(IllegalArgumentException.class,
                () -> service.registrarEquipamento("Bomba 1", "", LocalDate.now(), Status.OPERACIONAL));

        verify(equipamentoRepository, never()).save(any());
    }

    @Test
    void dataDeInstalacaoNoFuturoNaoCadastraEquipamento() {
        LocalDate amanha = LocalDate.now().plusDays(1);

        assertThrows(IllegalArgumentException.class,
                () -> service.registrarEquipamento("Bomba 1", "Bomba", amanha, Status.OPERACIONAL));

        verify(equipamentoRepository, never()).save(any());
    }

    @Test
    void dataDeInstalacaoNoPassadoEPermitida() {
        LocalDate passado = LocalDate.of(2020, 5, 10);
        when(equipamentoRepository.save(any(Equipamento.class))).then(returnsFirstArg());

        Equipamento equipamento = service.registrarEquipamento("Bomba 1", "Bomba", passado, Status.OPERACIONAL);

        assertEquals(passado, equipamento.getDataInstalacao());
    }

    @Test
    void statusNaoInformadoComecaOperacional() {
        when(equipamentoRepository.save(any(Equipamento.class))).then(returnsFirstArg());

        Equipamento equipamento = service.registrarEquipamento("Bomba 1", "Bomba", LocalDate.now(), null);

        assertEquals(Status.OPERACIONAL, equipamento.getStatus());
    }

    @Test
    void atualizarStatusDoEquipamento() {
        UUID id = UUID.randomUUID();
        Equipamento equipamento = new Equipamento(id, "Bomba1" , "Bomba", LocalDate.now(), Status.OPERACIONAL);

        when(equipamentoRepository.findById(id)).thenReturn(Optional.of(equipamento));
        when(equipamentoRepository.save(any(Equipamento.class))).thenReturn(equipamento);

        Equipamento equipamentoAtualizado = service.atualizarEquipamento(id, "Bomba1" , "Bomba", LocalDate.now(), Status.MANUTENCAO_NECESSARIA);

        assertEquals(Status.MANUTENCAO_NECESSARIA, equipamentoAtualizado.getStatus());
    }
}
