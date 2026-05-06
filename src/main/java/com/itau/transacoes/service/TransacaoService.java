package com.itau.transacoes.service;

import com.itau.transacoes.dto.EstatisticaResponse;
import com.itau.transacoes.dto.TransacaoRequest;
import com.itau.transacoes.model.Transacao;
import com.itau.transacoes.repository.TransacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.DoubleSummaryStatistics;
import java.util.List;

@Service
public class TransacaoService {

    private static final Logger log = LoggerFactory.getLogger(TransacaoService.class);

    private final TransacaoRepository repository;

    @Value("${transacoes.janela-segundos:60}")
    private int janelaSegundos;

    public TransacaoService(TransacaoRepository repository) {
        this.repository = repository;
    }

    /**
     * Valida e registra uma transação.
     *
     * @return true se aceita, false se rejeitada por regras de negócio (422)
     */
    public boolean registrar(TransacaoRequest request) {
        OffsetDateTime agora = OffsetDateTime.now();

        if (request.dataHora().isAfter(agora)) {
            log.warn("Transação rejeitada: dataHora no futuro. dataHora={}, agora={}", request.dataHora(), agora);
            return false;
        }

        Transacao transacao = new Transacao(request.valor(), request.dataHora());
        repository.salvar(transacao);
        log.info("Transação aceita: valor={}, dataHora={}", transacao.valor(), transacao.dataHora());
        return true;
    }

    /**
     * Remove todas as transações em memória.
     */
    public void limpar() {
        log.info("Limpando todas as transações.");
        repository.limpar();
    }

    /**
     * Calcula estatísticas das transações ocorridas dentro da janela de tempo configurada.
     * Usa DoubleSummaryStatistics do Java 8+ para calcular count/sum/avg/min/max em uma passagem.
     *
     * @return EstatisticaResponse com os dados calculados, ou todos zeros se não houver transações.
     */
    public EstatisticaResponse calcularEstatisticas() {
        long inicio = System.nanoTime();

        OffsetDateTime janela = OffsetDateTime.now().minusSeconds(janelaSegundos);

        List<Transacao> transacoes = repository.buscarTodas();

        DoubleSummaryStatistics stats = transacoes.stream()
                .filter(t -> t.dataHora().isAfter(janela))
                .mapToDouble(t -> t.valor().doubleValue())
                .summaryStatistics();

        long duracaoNs = System.nanoTime() - inicio;
        log.debug("Estatísticas calculadas em {}ns. count={}", duracaoNs, stats.getCount());

        if (stats.getCount() == 0) {
            return EstatisticaResponse.vazia();
        }

        return new EstatisticaResponse(
                stats.getCount(),
                stats.getSum(),
                stats.getAverage(),
                stats.getMin(),
                stats.getMax()
        );
    }
}
