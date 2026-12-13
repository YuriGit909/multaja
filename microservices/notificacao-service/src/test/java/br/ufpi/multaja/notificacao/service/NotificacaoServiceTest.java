package br.ufpi.multaja.notificacao.service;

import br.ufpi.multaja.api.AlterarStatusRequest;
import br.ufpi.multaja.api.NotificacaoDTO;
import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.api.TipoInfracao;
import br.ufpi.multaja.api.UnidadeDTO;
import br.ufpi.multaja.notificacao.client.UsuariosClient;
import br.ufpi.multaja.notificacao.domain.Notificacao;
import br.ufpi.multaja.notificacao.dto.NovaNotificacaoRequest;
import br.ufpi.multaja.notificacao.repository.NotificacaoRepository;
import br.ufpi.multaja.util.ApiException;
import br.ufpi.multaja.util.Excecoes;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificacaoServiceTest {

    private final Clock relogio = Clock.fixed(Instant.parse("2026-12-06T13:00:00Z"), ZoneId.of("America/Sao_Paulo"));

    private static final Long ADMIN = 1L;
    private static final Long MARIA = 2L;
    private static final Long JOAO = 3L;

    @Mock
    private NotificacaoRepository repositorio;

    @Mock
    private UsuariosClient usuariosClient;

    private NotificacaoService servico;

    @BeforeEach
    void setUp() {
        servico = new NotificacaoService(repositorio, usuariosClient, relogio);
    }

    @Test
    void registrarGuardaODonoQueOUsuariosServiceInformou() {
        when(usuariosClient.buscarUnidade(1L)).thenReturn(new UnidadeDTO(1L, "Bloco A - 101", MARIA));
        when(repositorio.save(any(Notificacao.class))).thenAnswer(chamada -> chamada.getArgument(0));

        NotificacaoDTO criada = servico.registrar(barulho(), ADMIN);

        assertThat(criada.proprietarioId()).isEqualTo(MARIA);
        assertThat(criada.tipo()).isEqualTo(TipoInfracao.BARULHO);
        assertThat(criada.unidadeIdentificacao()).isEqualTo("Bloco A - 101");
        assertThat(criada.status()).isEqualTo(StatusNotificacao.PENDENTE);
        assertThat(criada.dataEmissao()).isEqualTo(LocalDateTime.of(2026, 12, 6, 10, 0));
        assertThat(criada.prazoContestacao()).isEqualTo(LocalDate.of(2026, 12, 11));
        assertThat(criada.podeSerContestada()).isTrue();
    }

    @Test
    void dataNoFuturoDa400() {
        NovaNotificacaoRequest req = new NovaNotificacaoRequest(1L, TipoInfracao.LIXO,
                "Lixo no corredor", LocalDate.of(2026, 12, 7));

        assertThatThrownBy(() -> servico.registrar(req, ADMIN)).isInstanceOf(Excecoes.RequisicaoInvalida.class);
        verifyNoInteractions(usuariosClient, repositorio);
    }

    @Test
    void unidadeInexistenteDa404() {
        when(usuariosClient.buscarUnidade(1L))
                .thenThrow(new FeignException.NotFound("Not Found", requisicaoFalsa(), null, Map.of()));

        assertThatThrownBy(() -> servico.registrar(barulho(), ADMIN))
                .isInstanceOf(Excecoes.NaoEncontrado.class)
                .hasMessage("Unidade não encontrada");
    }

    @Test
    void usuariosServiceForaDoArDa503() {
        when(usuariosClient.buscarUnidade(1L)).thenThrow(
                new FeignException.ServiceUnavailable("Service Unavailable", requisicaoFalsa(), null, Map.of()));

        assertThatThrownBy(() -> servico.registrar(barulho(), ADMIN))
                .isInstanceOfSatisfying(ApiException.class,
                        e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE));
    }

    @Test
    void proprietarioSoVeAsProprias() {
        when(repositorio.findById(42L)).thenReturn(Optional.of(notificacaoEmitidaEm(LocalDateTime.of(2026, 12, 6, 9, 0))));

        assertThat(servico.detalharDoProprietario(42L, MARIA).proprietarioId()).isEqualTo(MARIA);
        assertThatThrownBy(() -> servico.detalharDoProprietario(42L, JOAO))
                .isInstanceOf(Excecoes.AcessoNegado.class);
    }

    @Test
    void notificacaoInexistenteDa404() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.detalhar(99L)).isInstanceOf(Excecoes.NaoEncontrado.class);
    }

    @Test
    void alterarStatusSemCorpoDa400() {
        assertThatThrownBy(() -> servico.alterarStatus(42L, new AlterarStatusRequest(null)))
                .isInstanceOf(Excecoes.RequisicaoInvalida.class);
    }

    @Test
    void contestarDentroDoPrazoMudaParaContestada() {
        Notificacao n = notificacaoEmitidaEm(LocalDateTime.of(2026, 12, 4, 9, 0));
        when(repositorio.findById(42L)).thenReturn(Optional.of(n));

        NotificacaoDTO dto = servico.alterarStatus(42L, new AlterarStatusRequest(StatusNotificacao.CONTESTADA));

        assertThat(dto.status()).isEqualTo(StatusNotificacao.CONTESTADA);
        assertThat(dto.podeSerContestada()).isFalse();
    }

    @Test
    void encerrarVencidasMudaAsPendentesComPrazoPassado() {
        Notificacao vencida = notificacaoEmitidaEm(LocalDateTime.of(2026, 11, 20, 9, 0));
        when(repositorio.findByStatusAndPrazoContestacaoBefore(StatusNotificacao.PENDENTE, LocalDate.of(2026, 12, 6)))
                .thenReturn(List.of(vencida));

        assertThat(servico.encerrarVencidas()).isEqualTo(1);
        assertThat(vencida.getStatus()).isEqualTo(StatusNotificacao.ENCERRADA);
    }

    private static NovaNotificacaoRequest barulho() {
        return new NovaNotificacaoRequest(1L, TipoInfracao.BARULHO,
                "Som alto no sábado após as 22h", LocalDate.of(2026, 12, 5));
    }

    private static Notificacao notificacaoEmitidaEm(LocalDateTime emissao) {
        return Notificacao.emitir(1L, "Bloco A - 101", MARIA, TipoInfracao.BARULHO,
                "Som alto", emissao.toLocalDate(), ADMIN, emissao);
    }

    private static Request requisicaoFalsa() {
        return Request.create(Request.HttpMethod.GET, "http://usuarios-service/unidades/1",
                Map.of(), null, StandardCharsets.UTF_8, null);
    }
}
