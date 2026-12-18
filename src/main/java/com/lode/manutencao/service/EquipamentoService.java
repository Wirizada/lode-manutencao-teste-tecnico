package com.lode.manutencao.service;

import com.lode.manutencao.model.Equipamento;
import com.lode.manutencao.model.enums.Status;
import com.lode.manutencao.repository.EquipamentoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class EquipamentoService {

    private final EquipamentoRepository equipamentoRepository;

    public EquipamentoService(EquipamentoRepository equipamentoRepository) {
        this.equipamentoRepository = equipamentoRepository;
    }

    public Equipamento registrarEquipamento(String nome, String tipo,
                                            LocalDate dataInstalacao,
                                            Status status) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome invalido");
        }
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Tipo invalido");
        }
        if (dataInstalacao == null || dataInstalacao.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de instalacao invalida");
        }

        Equipamento equipamento = new Equipamento();

        equipamento.setNome(nome);
        equipamento.setTipo(tipo);
        equipamento.setDataInstalacao(dataInstalacao);
        equipamento.setStatus(status == null ? Status.OPERACIONAL : status);

        return equipamentoRepository.save(equipamento);
    }
}
