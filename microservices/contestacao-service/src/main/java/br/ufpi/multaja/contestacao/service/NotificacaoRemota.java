package br.ufpi.multaja.contestacao.service;

import br.ufpi.multaja.api.AlterarStatusRequest;
import br.ufpi.multaja.api.NotificacaoDTO;
import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.contestacao.client.NotificacaoClient;
import br.ufpi.multaja.contestacao.domain.Contestacao;
import br.ufpi.multaja.contestacao.repository.ContestacaoRepository;
import br.ufpi.multaja.util.ApiException;
import br.ufpi.multaja.util.Excecoes;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class NotificacaoRemota {

    static final String CIRCUITO = "notificacao-service";

    private static final Logger log = LoggerFactory.getLogger(NotificacaoRemota.class);
    private static final ObjectMapper JSON = new ObjectMapper();

    private final NotificacaoClient client;
    private final ContestacaoRepository contestacoes;

    public NotificacaoRemota(NotificacaoClient client, ContestacaoRepository contestacoes) {
        this.client = client;
        this.contestacoes = contestacoes;
    }

    @CircuitBreaker(name = CIRCUITO, fallbackMethod = "buscarFallback")
    public NotificacaoDTO buscar(Long notificacaoId) {
        return client.buscar(notificacaoId);
    }

    public NotificacaoDTO buscarFallback(Long notificacaoId, Throwable erro) {
        throw traduzir(erro, "Notificação não encontrada");
    }

    @CircuitBreaker(name = CIRCUITO, fallbackMethod = "marcarContestadaFallback")
    public void marcarContestada(Contestacao salva) {
        client.alterarStatus(salva.getNotificacaoId(), new AlterarStatusRequest(StatusNotificacao.CONTESTADA));
    }

    public void marcarContestadaFallback(Contestacao salva, Throwable erro) {
        log.warn("Desfazendo a contestação {} da notificação {}: {}",
                salva.getId(), salva.getNotificacaoId(), erro.toString());
        contestacoes.deleteById(salva.getId());
        if (resultadoIncerto(erro)) {
            voltarParaPendente(salva.getNotificacaoId());
        }
        throw traduzir(erro, "Notificação não encontrada");
    }

    @CircuitBreaker(name = CIRCUITO, fallbackMethod = "encerrarFallback")
    public void encerrar(Long notificacaoId) {
        client.alterarStatus(notificacaoId, new AlterarStatusRequest(StatusNotificacao.ENCERRADA));
    }

    public void encerrarFallback(Long notificacaoId, Throwable erro) {
        throw traduzir(erro, "Notificação não encontrada");
    }

    private void voltarParaPendente(Long notificacaoId) {
        try {
            client.alterarStatus(notificacaoId, new AlterarStatusRequest(StatusNotificacao.PENDENTE));
        } catch (RuntimeException e) {
            log.error("Não consegui voltar a notificação {} para PENDENTE: {}", notificacaoId, e.toString());
        }
    }
    static boolean resultadoIncerto(Throwable erro) {
        if (erro instanceof FeignException f) {
            return f.status() < 400 || f.status() >= 500;
        }
        return !(erro instanceof CallNotPermittedException) && !(erro instanceof ApiException);
    }

    static ApiException traduzir(Throwable erro, String mensagem404) {
        if (erro instanceof ApiException api) {
            return api;
        }
        if (erro instanceof FeignException f) {
            String mensagem = mensagemDoErro(f);
            switch (f.status()) {
                case 400:
                    return new Excecoes.RequisicaoInvalida(mensagem != null ? mensagem : "Requisição inválida");
                case 404:
                    return new Excecoes.NaoEncontrado(mensagem != null ? mensagem : mensagem404);
                case 409:
                    return new Excecoes.RegraNegocio(mensagem != null ? mensagem : "A notificação não pode mudar de status");
                default:
                    break;
            }
        }
        log.warn("Falha ao chamar o notificacao-service: {}", erro.toString());
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                "O serviço de notificações não respondeu. Tente de novo em instantes");
    }

    private static String mensagemDoErro(FeignException f) {
        try {
            String corpo = f.contentUTF8();
            if (corpo == null || corpo.isBlank()) {
                return null;
            }
            JsonNode erro = JSON.readTree(corpo).get("erro");
            return erro != null && erro.isTextual() ? erro.asText() : null;
        } catch (Exception e) {
            return null;
        }
    }
}