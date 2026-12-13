package br.ufpi.multaja.notificacao.domain;

import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.api.TipoInfracao;
import br.ufpi.multaja.util.Excecoes;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NotificacaoTest {

    private static final LocalDateTime EMISSAO = LocalDateTime.of(2026, 12, 6, 10, 0);

    private static Notificacao emitir() {
        return Notificacao.emitir(1L, "Bloco A - 101", 2L, TipoInfracao.BARULHO,
                "Som alto no sábado após as 22h", LocalDate.of(2026, 12, 5), 1L, EMISSAO);
    }

    @Test
    void notificacaoNovaComecaPendenteComPrazoDeCincoDias() {
        Notificacao n = emitir();

        assertThat(n.getStatus()).isEqualTo(StatusNotificacao.PENDENTE);
        assertThat(n.getTipo()).isEqualTo(TipoInfracao.BARULHO);
        assertThat(n.getPrazoContestacao()).isEqualTo(LocalDate.of(2026, 12, 11));
    }

    @Test
    void podeSerContestadaAteOUltimoDiaDoPrazo() {
        Notificacao n = emitir();

        assertThat(n.podeSerContestada(LocalDate.of(2026, 12, 11))).isTrue();
        assertThat(n.podeSerContestada(LocalDate.of(2026, 12, 12))).isFalse();
    }

    @Test
    void fluxoCompletoPendenteContestadaEncerrada() {
        Notificacao n = emitir();

        n.alterarStatus(StatusNotificacao.CONTESTADA, EMISSAO.plusDays(1));
        n.alterarStatus(StatusNotificacao.CONTESTADA, EMISSAO.plusDays(1));
        n.alterarStatus(StatusNotificacao.ENCERRADA, EMISSAO.plusDays(3));

        assertThat(n.getStatus()).isEqualTo(StatusNotificacao.ENCERRADA);
    }

    @Test
    void pessoa3PodeDesfazerUmaContestacao() {
        Notificacao n = emitir();

        n.alterarStatus(StatusNotificacao.CONTESTADA, EMISSAO.plusDays(1));
        n.alterarStatus(StatusNotificacao.PENDENTE, EMISSAO.plusDays(1));

        assertThat(n.getStatus()).isEqualTo(StatusNotificacao.PENDENTE);
    }

    @Test
    void encerradaNaoMudaMais() {
        Notificacao n = emitir();
        n.alterarStatus(StatusNotificacao.ENCERRADA, EMISSAO.plusDays(6));

        assertThatThrownBy(() -> n.alterarStatus(StatusNotificacao.CONTESTADA, EMISSAO.plusDays(6)))
                .isInstanceOf(Excecoes.RegraNegocio.class);
        assertThatThrownBy(() -> n.alterarStatus(StatusNotificacao.PENDENTE, EMISSAO.plusDays(6)))
                .isInstanceOf(Excecoes.RegraNegocio.class);
    }

    @Test
    void naoDaParaContestarDepoisDoPrazo() {
        Notificacao n = emitir();

        assertThatThrownBy(() -> n.alterarStatus(StatusNotificacao.CONTESTADA, EMISSAO.plusDays(6)))
                .isInstanceOf(Excecoes.RegraNegocio.class)
                .hasMessageContaining("11/12/2026");
        assertThat(n.getStatus()).isEqualTo(StatusNotificacao.PENDENTE);
    }
}
