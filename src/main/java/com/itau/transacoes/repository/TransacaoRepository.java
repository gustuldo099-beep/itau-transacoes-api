package com.itau.transacoes.repository;

import com.itau.transacoes.model.Transacao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Repositório em memória usando CopyOnWriteArrayList.
 * Thread-safe para leituras concorrentes sem lock.
 */
@Repository
public class TransacaoRepository {

    private static final Logger log = LoggerFactory.getLogger(TransacaoRepository.class);

    private final CopyOnWriteArrayList<Transacao> transacoes = new CopyOnWriteArrayList<>();

    public void salvar(Transacao transacao) {
        transacoes.add(transacao);
        log.debug("Transação registrada. Total em memória: {}", transacoes.size());
    }

    public List<Transacao> buscarTodas() {
        return List.copyOf(transacoes);
    }

    public void limpar() {
        int total = transacoes.size();
        transacoes.clear();
        log.info("Repositório limpo. {} transações removidas.", total);
    }
}