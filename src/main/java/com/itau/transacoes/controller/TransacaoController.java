package com.itau.transacoes.controller;

import com.itau.transacoes.dto.TransacaoRequest;
import com.itau.transacoes.service.TransacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transacao")
@Tag(name = "Transações", description = "Endpoints para gerenciamento de transações")
public class TransacaoController {

    private static final Logger log = LoggerFactory.getLogger(TransacaoController.class);

    private final TransacaoService service;

    public TransacaoController(TransacaoService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Registrar transação", description = "Recebe e valida uma nova transação financeira")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transação aceita e registrada"),
            @ApiResponse(responseCode = "422", description = "Transação rejeitada por regras de negócio"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida ou JSON malformado")
    })
    public ResponseEntity<Void> registrar(@Valid @RequestBody TransacaoRequest request) {
        log.info("Recebendo transação: valor={}, dataHora={}", request.valor(), request.dataHora());

        boolean aceita = service.registrar(request);

        if (aceita) {
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
    }

    @DeleteMapping
    @Operation(summary = "Limpar transações", description = "Remove todas as transações armazenadas em memória")
    @ApiResponse(responseCode = "200", description = "Todas as transações foram removidas")
    public ResponseEntity<Void> limpar() {
        log.info("Requisição para limpar todas as transações.");
        service.limpar();
        return ResponseEntity.ok().build();
    }
}
