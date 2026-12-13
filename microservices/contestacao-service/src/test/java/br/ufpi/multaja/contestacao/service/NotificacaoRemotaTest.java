package br.ufpi.multaja.contestacao.service;

import br.ufpi.multaja.api.AlterarStatusRequest;
import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.contestacao.client.NotificacaoClient;
import br.ufpi.multaja.contestacao.domain.Contestacao;
import br.ufpi.multaja.contestacao.repository.ContestacaoRepository;
import br.ufpi.multaja.util.ApiException;
import br.ufpi.multaja.util.Excecoes;
import feign.FeignException;
import feign.Request;
import feign.Response;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificacaoRemotaTest {

    @Mock
    private NotificacaoClient client;

    @Mock
    private ContestacaoRepository repositorio;

    private NotificacaoRemota remota;
    private Contestacao salva;

    @BeforeEach
    void setUp() {
        remota = new NotificacaoRemota(client, repositorio);
        salva = Contestacao.abrir(10L, 2L, "Eu estava viajando", LocalDateTime.of(2026, 12, 8, 16, 0));
        ReflectionTestUtils.setField(salva, "id", 7L);
    }

    @Test
    void conflitoApagaAContestacaoERepassaAMensagem() {
        FeignException conflito = erroHttp(409, "{\"status\":409,\"erro\":\"O prazo para contestar terminou\"}");

        Excecoes.RegraNegocio erro = assertThrows(Excecoes.RegraNegocio.class,
                () -> remota.marcarContestadaFallback(salva, conflito));

        assertEquals("O prazo para contestar terminou", erro.getMessage());
        verify(repositorio).deleteById(7L);
        verify(client, never()).alterarStatus(anyLong(), any());
    }

    @Test
    void erro500ApagaEVoltaParaPendente() {
        ApiException erro = assertThrows(ApiException.class,
                () -> remota.marcarContestadaFallback(salva, erroHttp(500, "")));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, erro.getStatus());
        verify(repositorio).deleteById(7L);
        verify(client).alterarStatus(10L, new AlterarStatusRequest(StatusNotificacao.PENDENTE));
    }

    @Test
    void circuitoAbertoApagaSemChamarNinguem() {
        CallNotPermittedException aberto =
                CallNotPermittedException.createCallNotPermittedException(CircuitBreaker.ofDefaults("teste"));

        ApiException erro = assertThrows(ApiException.class, () -> remota.marcarContestadaFallback(salva, aberto));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, erro.getStatus());
        verify(repositorio).deleteById(7L);
        verifyNoInteractions(client);
    }

    @Test
    void notificacaoInexistenteDa404() {
        assertThrows(Excecoes.NaoEncontrado.class,
                () -> remota.buscarFallback(99L, erroHttp(404, "{\"status\":404,\"erro\":\"Notificação não encontrada\"}")));
    }

    private static FeignException erroHttp(int status, String corpo) {
        Request requisicao = Request.create(Request.HttpMethod.PUT,
                "http://notificacao-service/internal/notificacoes/10/status",
                Map.of(), null, StandardCharsets.UTF_8, null);
        Response resposta = Response.builder()
                .status(status)
                .reason("erro")
                .request(requisicao)
                .headers(Map.of())
                .body(corpo, StandardCharsets.UTF_8)
                .build();
        return FeignException.errorStatus("NotificacaoClient#alterarStatus", resposta);
    }
}