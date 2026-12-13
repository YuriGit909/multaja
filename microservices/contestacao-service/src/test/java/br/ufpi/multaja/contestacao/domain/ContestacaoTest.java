package br.ufpi.multaja.contestacao.domain;

import br.ufpi.multaja.api.StatusContestacao;
import br.ufpi.multaja.util.Excecoes;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ContestacaoTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 12, 8, 16, 0);

    @Test
    void abrirComecaAguardandoAnalise() {
        Contestacao c = Contestacao.abrir(1L, 2L, "Eu estava viajando", AGORA);
        assertEquals(StatusContestacao.AGUARDANDO_ANALISE, c.getStatus());
        assertNull(c.getJustificativa());
        assertEquals("Eu estava viajando", c.getTexto());
        assertTrue(c.pertenceA(2L));
        assertFalse(c.pertenceA(3L));
    }

    @Test
    void responderGuardaDecisaoTextoAdminEData() {
        Contestacao c = Contestacao.abrir(1L, 2L, "Eu estava viajando", AGORA);

        c.responder(StatusContestacao.ACEITA, "Comprovou a viagem", 9L, AGORA.plusDays(1));

        assertEquals(StatusContestacao.ACEITA, c.getStatus());
        assertEquals("Comprovou a viagem", c.getJustificativa());
        assertEquals(9L, c.getRespondidoPor());
        assertEquals(AGORA.plusDays(1), c.getDataResposta());
    }

    @Test
    void naoRespondeDuasVezes() {
        Contestacao c = Contestacao.abrir(1L, 2L, "Eu estava viajando", AGORA);
        c.responder(StatusContestacao.REJEITADA, "Não", 9L, AGORA);

        assertThrows(Excecoes.RegraNegocio.class,
                () -> c.responder(StatusContestacao.ACEITA, "Mudei de ideia", 9L, AGORA));
        assertEquals(StatusContestacao.REJEITADA, c.getStatus());
    }

    @Test
    void decisaoPrecisaSerAceitaOuRejeitada() {
        Contestacao c = Contestacao.abrir(1L, 2L, "Eu estava viajando", AGORA);

        assertThrows(Excecoes.RequisicaoInvalida.class,
                () -> c.responder(StatusContestacao.AGUARDANDO_ANALISE, "?", 9L, AGORA));
    }

    @Test
    void rejeitarExigeJustificativa() {
        Contestacao c = Contestacao.abrir(1L, 2L, "Eu estava viajando", AGORA);

        assertThrows(Excecoes.RequisicaoInvalida.class,
                () -> c.responder(StatusContestacao.REJEITADA, "   ", 9L, AGORA));
        assertEquals(StatusContestacao.AGUARDANDO_ANALISE, c.getStatus());
    }

    @Test
    void aceitarSemJustificativaPode() {
        Contestacao c = Contestacao.abrir(1L, 2L, "Eu estava viajando", AGORA);

        c.responder(StatusContestacao.ACEITA, null, 9L, AGORA);

        assertEquals(StatusContestacao.ACEITA, c.getStatus());
        assertNull(c.getJustificativa());
    }
}
