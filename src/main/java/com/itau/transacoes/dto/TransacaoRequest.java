package com.itau.transacoes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Schema(description = "Dados de uma transação financeira")
public record TransacaoRequest(

        @Schema(description = "Valor da transação (maior ou igual a zero)", example = "123.45")
        @NotNull(message = "O campo 'valor' é obrigatório")
        @DecimalMin(value = "0.0", message = "O campo 'valor' deve ser maior ou igual a zero")
        BigDecimal valor,

        @Schema(description = "Data e hora da transação no padrão ISO 8601", example = "2024-08-07T12:34:56.789-03:00")
        @NotNull(message = "O campo 'dataHora' é obrigatório")
        OffsetDateTime dataHora
) {}