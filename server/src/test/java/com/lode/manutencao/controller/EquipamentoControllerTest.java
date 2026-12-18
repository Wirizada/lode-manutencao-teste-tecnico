package com.lode.manutencao.controller;

import com.lode.manutencao.exception.EquipamentoNaoEncontradoException;
import com.lode.manutencao.model.Equipamento;
import com.lode.manutencao.model.enums.Status;
import com.lode.manutencao.service.EquipamentoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EquipamentoController.class)
class EquipamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EquipamentoService equipamentoService;

    @Test
    void cadastrarEquipamentoValidoRetorna201() throws Exception {
        Equipamento equipamentoSalvo =
                new Equipamento(UUID.randomUUID(), "Tubulação", "Tubo de 2 metros",
                        LocalDate.of(2026,12,18), Status.OPERACIONAL);
        when(equipamentoService.registrarEquipamento(any(), any(), any(), any())).thenReturn(equipamentoSalvo);

        mockMvc.perform(post("/equipamentos")
        .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {"nome":"Tubulação","tipo":"Tubo de 2 metros","dataInstalacao":"2026-12-18"}
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Tubulação"));
    }

    @Test
    void atualizarEquipamentoInexistenteRetorna404() throws Exception {
        UUID id = UUID.randomUUID();
        when(equipamentoService.atualizarEquipamento(eq(id), any(), any(), any(), any()))
                .thenThrow(new EquipamentoNaoEncontradoException("inexistente"));

        mockMvc.perform(put("/equipamentos/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"nome":"Bomba 1","tipo":"Bomba","dataInstalacao":"2020-05-10","status":"OPERACIONAL"}
                            """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletarEquipamentoInexistenteRetorna4040() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new EquipamentoNaoEncontradoException("inexistente"))
                .when(equipamentoService).removerEquipamento(id);

        mockMvc.perform(delete("/equipamentos/" + id))
                .andExpect(status().isNotFound());
    }
}