package com.lode.manutencao.controller;

import com.lode.manutencao.dto.EquipamentoRequest;
import com.lode.manutencao.dto.EquipamentoResponse;
import com.lode.manutencao.model.Equipamento;
import com.lode.manutencao.service.EquipamentoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/equipamento")
public class EquipamentoController {

    @Autowired
    EquipamentoService equipamentoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipamentoResponse cadastrarEquipamento(
            @RequestBody @Valid EquipamentoRequest request) {
        try {
            Equipamento equipamento = equipamentoService.registrarEquipamento(request.nome(), request.tipo(), request.dataInstalacao(), request.status());
            return new EquipamentoResponse(equipamento.getId(), equipamento.getNome(),
                    equipamento.getDataInstalacao(), equipamento.getStatus());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }  catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage());
        }
    }
}
