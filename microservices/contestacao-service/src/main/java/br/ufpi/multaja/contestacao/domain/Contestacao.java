package br.ufpi.multaja.contestacao.domain;

import br.ufpi.multaja.api.StatusContestacao;
import br.ufpi.multaja.util.Excecoes;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "contestacoes",
        uniqueConstraints = @UniqueConstraint(name = "uk_contestacao_notificacao", columnNames = "notificacao_id"))
public class Contestacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notificacao_id", nullable = false)
    private Long notificacaoId;

    @Column(name = "proprietario_id", nullable = false)
    private Long proprietarioId;

    @Column(nullable = false, length = 2000)
    private String texto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusContestacao status;

    @Column(name = "data_envio", nullable = false)
    private LocalDateTime dataEnvio;

    @Column(length = 2000)
    private String justificativa;

    @Column(name = "data_resposta")
    private LocalDateTime dataResposta;

    @Column(name = "respondido_por")
    private Long respondidoPor;

    @Version
    private Long versao;

    protected Contestacao() {
    }

    public static Contestacao abrir(Long notificacaoId, Long proprietarioId, String texto, LocalDateTime agora) {
        Contestacao c = new Contestacao();
        c.notificacaoId = notificacaoId;
        c.proprietarioId = proprietarioId;
        c.texto = texto;
        c.status = StatusContestacao.AGUARDANDO_ANALISE;
        c.dataEnvio = agora;
        return c;
    }

    public void responder(StatusContestacao decisao, String justificativa, Long adminId, LocalDateTime agora) {
        if (decisao != StatusContestacao.ACEITA && decisao != StatusContestacao.REJEITADA) {
            throw new Excecoes.RequisicaoInvalida("decisao: informe ACEITA ou REJEITADA");
        }
        String limpa = justificativa == null || justificativa.isBlank() ? null : justificativa.trim();
        if (decisao == StatusContestacao.REJEITADA && limpa == null) {
            throw new Excecoes.RequisicaoInvalida("justificativa: informe a justificativa para rejeitar");
        }
        if (!aguardandoAnalise()) {
            throw new Excecoes.RegraNegocio("Esta contestação já foi respondida (" + status + ")");
        }
        this.status = decisao;
        this.justificativa = limpa;
        this.respondidoPor = adminId;
        this.dataResposta = agora;
    }

    public boolean aguardandoAnalise() { return status == StatusContestacao.AGUARDANDO_ANALISE; }
    public boolean pertenceA(Long usuarioId) { return proprietarioId.equals(usuarioId); }

    public Long getId() { return id; }
    public Long getNotificacaoId() { return notificacaoId; }
    public Long getProprietarioId() { return proprietarioId; }
    public String getTexto() { return texto; }
    public StatusContestacao getStatus() { return status; }
    public LocalDateTime getDataEnvio() { return dataEnvio; }
    public String getJustificativa() { return justificativa; }
    public LocalDateTime getDataResposta() { return dataResposta; }
    public Long getRespondidoPor() { return respondidoPor; }
}
