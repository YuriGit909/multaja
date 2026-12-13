package br.ufpi.multaja.notificacao.domain;

import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.api.TipoInfracao;
import br.ufpi.multaja.util.Excecoes;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "notificacoes")
public class Notificacao {

    public static final int DIAS_PARA_CONTESTAR = 5;

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "unidade_id", nullable = false)
    private Long unidadeId;

    @Column(name = "unidade_identificacao")
    private String unidadeIdentificacao;

    @Column(name = "proprietario_id", nullable = false)
    private Long proprietarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoInfracao tipo;

    @Column(nullable = false, length = 2000)
    private String descricao;

    @Column(name = "data_ocorrencia", nullable = false)
    private LocalDate dataOcorrencia;

    @Column(name = "data_emissao", nullable = false)
    private LocalDateTime dataEmissao;

    @Column(name = "prazo_contestacao", nullable = false)
    private LocalDate prazoContestacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusNotificacao status;

    @Column(name = "criado_por", nullable = false)
    private Long criadoPor;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @Version
    private Long versao;

    protected Notificacao() {
    }

    public static Notificacao emitir(Long unidadeId, String unidadeIdentificacao, Long proprietarioId,
                                     TipoInfracao tipo, String descricao,
                                     LocalDate dataOcorrencia, Long criadoPor, LocalDateTime agora) {
        Notificacao n = new Notificacao();
        n.unidadeId = unidadeId;
        n.unidadeIdentificacao = unidadeIdentificacao;
        n.proprietarioId = proprietarioId;
        n.tipo = tipo;
        n.descricao = descricao;
        n.dataOcorrencia = dataOcorrencia;
        n.criadoPor = criadoPor;
        n.dataEmissao = agora;
        n.prazoContestacao = agora.toLocalDate().plusDays(DIAS_PARA_CONTESTAR);
        n.status = StatusNotificacao.PENDENTE;
        n.atualizadoEm = agora;
        return n;
    }

    public void alterarStatus(StatusNotificacao novoStatus, LocalDateTime agora) {
        if (status == novoStatus) {
            return;
        }
        if (!transicaoPermitida(status, novoStatus)) {
            throw new Excecoes.RegraNegocio(
                    "Não é possível mudar o status de " + status + " para " + novoStatus);
        }
        if (novoStatus == StatusNotificacao.CONTESTADA && agora.toLocalDate().isAfter(prazoContestacao)) {
            throw new Excecoes.RegraNegocio(
                    "O prazo para contestar terminou em " + prazoContestacao.format(DATA_BR));
        }
        this.status = novoStatus;
        this.atualizadoEm = agora;
    }

    static boolean transicaoPermitida(StatusNotificacao de, StatusNotificacao para) {
        return switch (de) {
            case PENDENTE -> para == StatusNotificacao.CONTESTADA || para == StatusNotificacao.ENCERRADA;
            case CONTESTADA -> para == StatusNotificacao.ENCERRADA || para == StatusNotificacao.PENDENTE;
            case ENCERRADA -> false;
        };
    }

    public boolean podeSerContestada(LocalDate hoje) {
        return status == StatusNotificacao.PENDENTE && !hoje.isAfter(prazoContestacao);
    }

    public boolean pertenceA(Long usuarioId) {
        return proprietarioId.equals(usuarioId);
    }

    public Long getId() {
        return id;
    }

    public Long getUnidadeId() {
        return unidadeId;
    }

    public String getUnidadeIdentificacao() {
        return unidadeIdentificacao;
    }

    public Long getProprietarioId() {
        return proprietarioId;
    }

    public TipoInfracao getTipo() {
        return tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getDataOcorrencia() {
        return dataOcorrencia;
    }

    public LocalDateTime getDataEmissao() {
        return dataEmissao;
    }

    public LocalDate getPrazoContestacao() {
        return prazoContestacao;
    }

    public StatusNotificacao getStatus() {
        return status;
    }

    public Long getCriadoPor() {
        return criadoPor;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
