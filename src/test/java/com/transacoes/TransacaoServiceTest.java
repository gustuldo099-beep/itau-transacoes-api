package com.itau.transacoes.service;

import com.itau.transacoes.dto.EstatisticaResponse;
import com.itau.transacoes.dto.TransacaoRequest;
import com.itau.transacoes.model.Transacao;
import com.itau.transacoes.repository.TransacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransacaoService - Testes Unitários")
class TransacaoServiceTest {

    @Mock
    private TransacaoRepository repository;

    @InjectMocks
    private TransacaoService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "janelaSegundos", 60);
    }

    // ===================== REGISTRAR =====================

    @Test
    @DisplayName("Deve aceitar transação válida com valor positivo e dataHora no passado")
    void registrar_transacaoValida_deveRetornarTrue() {
        TransacaoRequest request = new TransacaoRequest(
                new BigDecimal("100.00"),
                OffsetDateTime.now().minusSeconds(10)
        );

        boolean resultado = service.registrar(request);

        assertThat(resultado).isTrue();
        verify(repository, times(1)).salvar(any(Transacao.class));
    }

    @Test
    @DisplayName("Deve aceitar transação com valor igual a zero")
    void registrar_valorZero_deveRetornarTrue() {
        TransacaoRequest request = new TransacaoRequest(
                BigDecimal.ZERO,
                OffsetDateTime.now().minusSeconds(1)
        );

        boolean resultado = service.registrar(request);

        assertThat(resultado).isTrue();
        verify(repository).salvar(any());
    }

    @Test
    @DisplayName("Deve rejeitar transação com dataHora no futuro")
    void registrar_dataHoraFuturo_deveRetornarFalse() {
        TransacaoRequest request = new TransacaoRequest(
                new BigDecimal("50.00"),
                OffsetDateTime.now().plusMinutes(5)
        );

        boolean resultado = service.registrar(request);

        assertThat(resultado).isFalse();
        verify(repository, never()).salvar(any());
    }

    @Test
    @DisplayName("Deve salvar exatamente os dados da transação recebida")
    void registrar_deveSalvarDadosCorretos() {
        BigDecimal valor = new BigDecimal("150.75");
        OffsetDateTime dataHora = OffsetDateTime.now().minusMinutes(2);
        TransacaoRequest request = new TransacaoRequest(valor, dataHora);

        service.registrar(request);

        ArgumentCaptor<Transacao> captor = ArgumentCaptor.forClass(Transacao.class);
        verify(repository).salvar(captor.capture());
        Transacao salva = captor.getValue();

        assertThat(salva.valor()).isEqualByComparingTo(valor);
        assertThat(salva.dataHora()).isEqualTo(dataHora);
    }

    // ===================== LIMPAR =====================

    @Test
    @DisplayName("Deve delegar a limpeza ao repositório")
    void limpar_deveChamarRepositorio() {
        service.limpar();
        verify(repository, times(1)).limpar();
    }

    // ===================== CALCULAR ESTATÍSTICAS =====================

    @Test
    @DisplayName("Deve retornar zeros quando não há transações")
    void calcularEstatisticas_semTransacoes_deveRetornarZeros() {
        when(repository.buscarTodas()).thenReturn(Collections.emptyList());

        EstatisticaResponse resultado = service.calcularEstatisticas();

        assertThat(resultado.count()).isZero();
        assertThat(resultado.sum()).isZero();
        assertThat(resultado.avg()).isZero();
        assertThat(resultado.min()).isZero();
        assertThat(resultado.max()).isZero();
    }

    @Test
    @DisplayName("Deve calcular estatísticas corretamente para transações na janela")
    void calcularEstatisticas_comTransacoesNaJanela_deveCalcularCorretamente() {
        OffsetDateTime agora = OffsetDateTime.now();
        List<Transacao> transacoes = List.of(
                new Transacao(new BigDecimal("100.00"), agora.minusSeconds(10)),
                new Transacao(new BigDecimal("200.00"), agora.minusSeconds(20)),
                new Transacao(new BigDecimal("50.00"), agora.minusSeconds(30))
        );
        when(repository.buscarTodas()).thenReturn(transacoes);

        EstatisticaResponse resultado = service.calcularEstatisticas();

        assertThat(resultado.count()).isEqualTo(3);
        assertThat(resultado.sum()).isEqualTo(350.0);
        assertThat(resultado.avg()).isEqualTo(350.0 / 3);
        assertThat(resultado.min()).isEqualTo(50.0);
        assertThat(resultado.max()).isEqualTo(200.0);
    }

    @Test
    @DisplayName("Deve ignorar transações fora da janela de 60 segundos")
    void calcularEstatisticas_comTransacoesForaDaJanela_deveIgnorar() {
        OffsetDateTime agora = OffsetDateTime.now();
        List<Transacao> transacoes = List.of(
                new Transacao(new BigDecimal("100.00"), agora.minusSeconds(30)),  // dentro
                new Transacao(new BigDecimal("999.99"), agora.minusSeconds(120)), // fora
                new Transacao(new BigDecimal("999.99"), agora.minusHours(1))      // fora
        );
        when(repository.buscarTodas()).thenReturn(transacoes);

        EstatisticaResponse resultado = service.calcularEstatisticas();

        assertThat(resultado.count()).isEqualTo(1);
        assertThat(resultado.sum()).isEqualTo(100.0);
    }

    @Test
    @DisplayName("Deve retornar zeros quando todas as transações estão fora da janela")
    void calcularEstatisticas_todasForaDaJanela_deveRetornarZeros() {
        OffsetDateTime agora = OffsetDateTime.now();
        List<Transacao> transacoes = List.of(
                new Transacao(new BigDecimal("500.00"), agora.minusHours(2)),
                new Transacao(new BigDecimal("300.00"), agora.minusDays(1))
        );
        when(repository.buscarTodas()).thenReturn(transacoes);

        EstatisticaResponse resultado = service.calcularEstatisticas();

        assertThat(resultado.count()).isZero();
        assertThat(resultado.sum()).isZero();
    }
}
