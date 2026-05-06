package com.itau.transacoes.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itau.transacoes.dto.EstatisticaResponse;
import com.itau.transacoes.dto.TransacaoRequest;
import com.itau.transacoes.service.TransacaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({TransacaoController.class, EstatisticaController.class})
@DisplayName("Controllers - Testes de Integração")
class TransacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransacaoService service;

    // ===================== POST /transacao =====================

    @Test
    @DisplayName("POST /transacao - deve retornar 201 quando transação é aceita pelo service")
    void postTransacao_aceita_deveRetornar201() throws Exception {
        when(service.registrar(any())).thenReturn(true);

        TransacaoRequest request = new TransacaoRequest(
                new BigDecimal("123.45"),
                OffsetDateTime.now().minusSeconds(5)
        );

        mockMvc.perform(post("/transacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /transacao - deve retornar 422 quando transação é rejeitada pelo service")
    void postTransacao_rejeitada_deveRetornar422() throws Exception {
        when(service.registrar(any())).thenReturn(false);

        TransacaoRequest request = new TransacaoRequest(
                new BigDecimal("50.00"),
                OffsetDateTime.now().plusMinutes(1)
        );

        mockMvc.perform(post("/transacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("POST /transacao - deve retornar 422 quando valor é negativo (Bean Validation)")
    void postTransacao_valorNegativo_deveRetornar422() throws Exception {
        String requestJson = """
                {
                    "valor": -1.00,
                    "dataHora": "2024-08-07T12:00:00-03:00"
                }
                """;

        mockMvc.perform(post("/transacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isUnprocessableEntity());

        verify(service, never()).registrar(any());
    }

    @Test
    @DisplayName("POST /transacao - deve retornar 422 quando campo 'valor' está ausente")
    void postTransacao_semValor_deveRetornar422() throws Exception {
        String requestJson = """
                {
                    "dataHora": "2024-08-07T12:00:00-03:00"
                }
                """;

        mockMvc.perform(post("/transacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("POST /transacao - deve retornar 422 quando campo 'dataHora' está ausente")
    void postTransacao_semDataHora_deveRetornar422() throws Exception {
        String requestJson = """
                {
                    "valor": 100.00
                }
                """;

        mockMvc.perform(post("/transacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("POST /transacao - deve retornar 400 quando JSON é inválido")
    void postTransacao_jsonInvalido_deveRetornar400() throws Exception {
        mockMvc.perform(post("/transacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ isso nao é um json }"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /transacao - deve retornar 400 quando body está vazio")
    void postTransacao_bodyVazio_deveRetornar400() throws Exception {
        mockMvc.perform(post("/transacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    // ===================== DELETE /transacao =====================

    @Test
    @DisplayName("DELETE /transacao - deve retornar 200 e chamar service.limpar()")
    void deleteTransacao_deveRetornar200() throws Exception {
        mockMvc.perform(delete("/transacao"))
                .andExpect(status().isOk());

        verify(service, times(1)).limpar();
    }

    // ===================== GET /estatistica =====================

    @Test
    @DisplayName("GET /estatistica - deve retornar 200 com estatísticas")
    void getEstatistica_deveRetornar200ComDados() throws Exception {
        EstatisticaResponse estatistica = new EstatisticaResponse(5, 500.0, 100.0, 50.0, 200.0);
        when(service.calcularEstatisticas()).thenReturn(estatistica);

        mockMvc.perform(get("/estatistica"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.count").value(5))
                .andExpect(jsonPath("$.sum").value(500.0))
                .andExpect(jsonPath("$.avg").value(100.0))
                .andExpect(jsonPath("$.min").value(50.0))
                .andExpect(jsonPath("$.max").value(200.0));
    }

    @Test
    @DisplayName("GET /estatistica - deve retornar zeros quando não há transações")
    void getEstatistica_semTransacoes_deveRetornarZeros() throws Exception {
        when(service.calcularEstatisticas()).thenReturn(EstatisticaResponse.vazia());

        mockMvc.perform(get("/estatistica"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0))
                .andExpect(jsonPath("$.sum").value(0.0))
                .andExpect(jsonPath("$.avg").value(0.0))
                .andExpect(jsonPath("$.min").value(0.0))
                .andExpect(jsonPath("$.max").value(0.0));
    }
}
