package com.itau.transacoes.controller;

import com.itau.transacoes.dto.EstatisticaResponse;
import com.itau.transacoes.service.TransacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/estatistica")
@Tag(name = "Estatísticas", description = "Endpoint para consulta de estatísticas de transações")
public class EstatisticaController {

    private final TransacaoService service;

    public EstatisticaController(TransacaoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(
            summary = "Calcular estatísticas",
            description = "Retorna count, sum, avg, min e max das transações nos últimos N segundos (padrão: 60s)"
    )
    @ApiResponse(responseCode = "200", description = "Estatísticas calculadas com sucesso")
    public ResponseEntity<EstatisticaResponse> calcular() {
        return ResponseEntity.ok(service.calcularEstatisticas());
    }
}