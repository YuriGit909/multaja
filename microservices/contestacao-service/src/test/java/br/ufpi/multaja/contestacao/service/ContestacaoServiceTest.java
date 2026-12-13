package br.ufpi.multaja.contestacao.service;

import br.ufpi.multaja.api.NotificacaoDTO;
import br.ufpi.multaja.api.StatusContestacao;
import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.api.TipoInfracao;
import br.ufpi.multaja.contestacao.domain.Contestacao;
import br.ufpi.multaja.contestacao.dto.ContestacaoDTO;
import br.ufpi.multaja.contestacao.dto.NovaContestacaoRequest;
import br.ufpi.multaja.contestacao.dto.RespostaContestacaoRequest;
import br.ufpi.multaja.contestacao.repository.ContestacaoRepository;
import br.ufpi.multaja.util.Excecoes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContestacaoServiceTest {

    private static final Long MARIA = 2L;
    private static final Long JOAO = 3L;
    private static final Long ADMIN = 1L;

    @Mock
    private ContestacaoRepository repositorio;

    @Mock
    private NotificacaoRemota remota;

    private ContestacaoService servico;

    @BeforeEach
    void setUp() {
        Clock parado = Clock.fixed(Instant.parse("2026-12-08T19:00:00Z"), ZoneId.of("America/Sao_Paulo"));
        servico = new ContestacaoService(repositorio, remota, parado);
    }

    @Test
    void contestaNotificacaoPendenteDentroDoPrazo() {
        when(remota.buscar(10L)).thenReturn(notificacao(MARIA, StatusNotificacao.PENDENTE, true));
        when(repositorio.existsByNotificacaoId(10L)).thenReturn(false);
        when(repositorio.saveAndFlush(any(Contestacao.class))).thenAnswer(inv -> comId(inv.getArgument(0), 7L));

        ContestacaoDTO dto = servico.contestar(new NovaContestacaoRequest(10L, "  Eu estava viajando  "), MARIA);

        assertEquals(7L, dto.id());
        assertEquals("Eu estava viajando", dto.texto());
        assertEquals(StatusContestacao.AGUARDANDO_ANALISE, dto.status());
        assertEquals(LocalDateTime.of(2026, 12, 8, 16, 0), dto.dataEnvio());
        verify(remota).marcarContestada(any(Contestacao.class));
    }

    @Test
    void naoContestaNotificacaoDeOutroProprietario() {
        when(remota.buscar(10L)).thenReturn(notificacao(JOAO, StatusNotificacao.PENDENTE, true));

        assertThrows(Excecoes.AcessoNegado.class,
                () -> servico.contestar(new NovaContestacaoRequest(10L, "Não fui eu"), MARIA));
        verify(repositorio, never()).saveAndFlush(any());
    }

    @Test
    void naoContestaDuasVezes() {
        when(remota.buscar(10L)).thenReturn(notificacao(MARIA, StatusNotificacao.PENDENTE, true));
        when(repositorio.existsByNotificacaoId(10L)).thenReturn(true);

        assertThrows(Excecoes.RegraNegocio.class,
                () -> servico.contestar(new NovaContestacaoRequest(10L, "De novo"), MARIA));
        verify(repositorio, never()).saveAndFlush(any());
    }

    @Test
    void naoContestaDepoisDoPrazo() {
        when(remota.buscar(10L)).thenReturn(notificacao(MARIA, StatusNotificacao.PENDENTE, false));
        when(repositorio.existsByNotificacaoId(10L)).thenReturn(false);

        Excecoes.RegraNegocio erro = assertThrows(Excecoes.RegraNegocio.class,
                () -> servico.contestar(new NovaContestacaoRequest(10L, "Atrasada"), MARIA));
        assertTrue(erro.getMessage().contains("prazo"));
    }

    @Test
    void responderEncerraANotificacao() {
        Contestacao c = comId(Contestacao.abrir(10L, MARIA, "Viajando", LocalDateTime.of(2026, 12, 7, 9, 0)), 7L);
        when(repositorio.findById(7L)).thenReturn(Optional.of(c));

        ContestacaoDTO dto = servico.responder(7L,
                new RespostaContestacaoRequest(StatusContestacao.ACEITA, null), ADMIN);

        assertEquals(StatusContestacao.ACEITA, dto.status());
        verify(remota).encerrar(10L);
    }

    @Test
    void naoRespondeContestacaoJaRespondida() {
        Contestacao c = comId(Contestacao.abrir(10L, MARIA, "Viajando", LocalDateTime.of(2026, 12, 7, 9, 0)), 7L);
        c.responder(StatusContestacao.REJEITADA, "Não", ADMIN, LocalDateTime.of(2026, 12, 7, 10, 0));
        when(repositorio.findById(7L)).thenReturn(Optional.of(c));

        assertThrows(Excecoes.RegraNegocio.class, () -> servico.responder(7L,
                new RespostaContestacaoRequest(StatusContestacao.ACEITA, "Sim"), ADMIN));
        verify(remota, never()).encerrar(anyLong());
    }

    @Test
    void proprietarioSoVeAsDele() {
        Contestacao daMaria = comId(Contestacao.abrir(10L, MARIA, "a", LocalDateTime.of(2026, 12, 7, 9, 0)), 1L);
        Contestacao doJoao = comId(Contestacao.abrir(11L, JOAO, "b", LocalDateTime.of(2026, 12, 7, 9, 0)), 2L);
        when(repositorio.findAllByOrderByDataEnvioDesc()).thenReturn(List.of(daMaria, doJoao));

        assertEquals(1, servico.listar(null, null, MARIA, "PROPRIETARIO").size());
        assertEquals(2, servico.listar(null, null, ADMIN, "ADMIN").size());
    }

    @Test
    void proprietarioNaoDetalhaContestacaoDeOutro() {
        Contestacao doJoao = comId(Contestacao.abrir(11L, JOAO, "b", LocalDateTime.of(2026, 12, 7, 9, 0)), 2L);
        when(repositorio.findById(2L)).thenReturn(Optional.of(doJoao));

        assertThrows(Excecoes.AcessoNegado.class, () -> servico.detalharDoProprietario(2L, MARIA));
    }

    private static NotificacaoDTO notificacao(Long dono, StatusNotificacao status, boolean podeContestar) {
        return new NotificacaoDTO(10L, 1L, "Bloco A - 101", dono, TipoInfracao.BARULHO,
                "Som alto", LocalDate.of(2026, 12, 1),
                LocalDateTime.of(2026, 12, 2, 10, 0), LocalDate.of(2026, 12, 7), status, podeContestar);
    }

    private static Contestacao comId(Contestacao c, Long id) {
        ReflectionTestUtils.setField(c, "id", id);
        return c;
    }
}