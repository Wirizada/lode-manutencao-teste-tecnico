package com.lode.manutencao.service;

import com.lode.manutencao.exception.EquipamentoNaoEncontradoException;
import com.lode.manutencao.model.Equipamento;
import com.lode.manutencao.model.enums.Status;
import com.lode.manutencao.repository.EquipamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PutMapping;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class EquipamentoService {

    private final EquipamentoRepository equipamentoRepository;

    public EquipamentoService(EquipamentoRepository equipamentoRepository) {
        this.equipamentoRepository = equipamentoRepository;
    }

    public Equipamento registrarEquipamento(String nome, String tipo,
                                            LocalDate dataInstalacao,
                                            Status status) {
        validarDados(nome, tipo, dataInstalacao, status);
        Equipamento equipamento = new Equipamento();

        equipamento.setNome(nome);
        equipamento.setTipo(tipo);
        equipamento.setDataInstalacao(dataInstalacao);
        equipamento.setStatus(status == null ? Status.OPERACIONAL : status);

        return equipamentoRepository.save(equipamento);
    }

    public List<Equipamento> listarEquipamentos() {
        return equipamentoRepository.findAll();
    }

    public Optional<Equipamento> buscarEquipamentoPorId(UUID id) {
        return equipamentoRepository.findById(id);
    }

    public Equipamento atualizarEquipamento(UUID id, String nome, String tipo,
                                            LocalDate dataInstalacao,
                                            Status status) {
        Equipamento equipamentoExistente = equipamentoRepository.findById(id)
                .orElseThrow(() -> new EquipamentoNaoEncontradoException(
                        "Equipamento com ID: " + id + " não existente"));

        validarDados(nome, tipo, dataInstalacao, status);

        equipamentoExistente.setNome(nome);
        equipamentoExistente.setTipo(tipo);
        equipamentoExistente.setDataInstalacao(dataInstalacao);
        equipamentoExistente.setStatus(status);

        return equipamentoRepository.save(equipamentoExistente);
    }

    public Equipamento atualizarStatus(UUID id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status invalido");
        }

        Equipamento equipamento = equipamentoRepository.findById(id)
                .orElseThrow(() -> new EquipamentoNaoEncontradoException(
                        "Equipamento com ID: " + id + " não existente"));

        equipamento.setStatus(status);

        return equipamentoRepository.save(equipamento);
    }

    public void removerEquipamento(UUID id) {
        if (!equipamentoRepository.existsById(id)) {
            throw new EquipamentoNaoEncontradoException("Equipamento com ID: " + id +" não existente");
        }

        equipamentoRepository.deleteById(id);
    }

    private void validarDados(String nome, String tipo, LocalDate dataInstalacao, Status status) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome invalido");
        }
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Tipo invalido");
        }
        if (dataInstalacao == null || dataInstalacao.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de instalação invalida");
        }
    }
}
