package com.lode.manutencao.controller;

import com.lode.manutencao.dto.EquipamentoRequest;
import com.lode.manutencao.dto.EquipamentoResponse;
import com.lode.manutencao.dto.StatusRequest;
import com.lode.manutencao.exception.EquipamentoNaoEncontradoException;
import com.lode.manutencao.model.Equipamento;
import com.lode.manutencao.service.EquipamentoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin(origins = "${app.cors.allowed-origin}")
@RequestMapping("/equipamentos")
public class EquipamentoController {

    @Autowired
    EquipamentoService equipamentoService;

    @PostMapping
    public ResponseEntity<EquipamentoResponse> cadastrarEquipamento(
            @RequestBody @Valid EquipamentoRequest request) {
        try {
            Equipamento equipamento =
                    equipamentoService.registrarEquipamento(request.nome(), request.tipo(),
                            request.dataInstalacao(), request.status());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new EquipamentoResponse(
                            equipamento.getId(),
                            equipamento.getNome(),
                            equipamento.getTipo(),
                            equipamento.getDataInstalacao(),
                            equipamento.getStatus())
                    );
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<EquipamentoResponse>> listarEquipamentos() {
        List<Equipamento> equipamentos = equipamentoService.listarEquipamentos();

        List<EquipamentoResponse> equipamentosResponse = equipamentos.stream()
                .map(equipamento -> new EquipamentoResponse(
                        equipamento.getId(),
                        equipamento.getNome(),
                        equipamento.getTipo(),
                        equipamento.getDataInstalacao(),
                        equipamento.getStatus()))
                .toList();
        return ResponseEntity.ok(equipamentosResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipamentoResponse> getEquipamento(@PathVariable UUID id) {
        return equipamentoService.buscarEquipamentoPorId(id)
                .map(equipamento -> new EquipamentoResponse(
                        equipamento.getId(),
                        equipamento.getNome(),
                        equipamento.getTipo(),
                        equipamento.getDataInstalacao(),
                        equipamento.getStatus()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipamentoResponse> atualizarEquipamento(@PathVariable UUID id,
                                                                    @RequestBody @Valid EquipamentoRequest request) {
        try {
            Equipamento equipamentoAtualizado =
                    equipamentoService.atualizarEquipamento(id, request.nome(), request.tipo(),
                            request.dataInstalacao(), request.status());
            return ResponseEntity.ok(new EquipamentoResponse(
                    equipamentoAtualizado.getId(),
                    equipamentoAtualizado.getNome(),
                    equipamentoAtualizado.getTipo(),
                    equipamentoAtualizado.getDataInstalacao(),
                    equipamentoAtualizado.getStatus())
            );
        } catch (EquipamentoNaoEncontradoException exception){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage());
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EquipamentoResponse> atualizarStatus(@PathVariable UUID id,
                                                               @RequestBody @Valid StatusRequest request) {
        try {
            Equipamento equipamento = equipamentoService.atualizarStatus(id, request.status());
            return ResponseEntity.ok(new EquipamentoResponse(
                    equipamento.getId(),
                    equipamento.getNome(),
                    equipamento.getTipo(),
                    equipamento.getDataInstalacao(),
                    equipamento.getStatus())
            );
        } catch (EquipamentoNaoEncontradoException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarEquipamento(@PathVariable UUID id) {
        try {
            equipamentoService.removerEquipamento(id);
            return ResponseEntity.noContent().build();
        } catch (EquipamentoNaoEncontradoException exception){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage());
        }
    }
}
