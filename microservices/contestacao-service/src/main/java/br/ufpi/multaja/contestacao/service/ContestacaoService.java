package br.ufpi.multaja.contestacao.service;

import br.ufpi.multaja.api.NotificacaoDTO;
import br.ufpi.multaja.api.Perfil;
import br.ufpi.multaja.api.StatusContestacao;
import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.contestacao.domain.Contestacao;
import br.ufpi.multaja.contestacao.dto.ContestacaoDTO;
import br.ufpi.multaja.contestacao.dto.NovaContestacaoRequest;
import br.ufpi.multaja.contestacao.dto.RespostaContestacaoRequest;
import br.ufpi.multaja.contestacao.repository.ContestacaoRepository;
import br.ufpi.multaja.util.Excecoes;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class ContestacaoService {

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ContestacaoRepository contestacoes;
    private final NotificacaoRemota notificacoes;
    private final Clock relogio;

    public ContestacaoService(ContestacaoRepository contestacoes, NotificacaoRemota notificacoes, Clock relogio) {
        this.contestacoes = contestacoes;
        this.notificacoes = notificacoes;
        this.relogio = relogio;
    }

    public ContestacaoDTO contestar(NovaContestacaoRequest req, Long proprietarioId) {
        NotificacaoDTO notificacao = notificacoes.buscar(req.notificacaoId());

        if (!proprietarioId.equals(notificacao.proprietarioId())) {
            throw new Excecoes.AcessoNegado("Esta notificação é de uma unidade que não é sua");
        }
        if (contestacoes.existsByNotificacaoId(notificacao.id())) {
            throw new Excecoes.RegraNegocio("Esta notificação já foi contestada");
        }
        if (!notificacao.podeSerContestada()) {
            throw new Excecoes.RegraNegocio(motivoDeNaoPoderContestar(notificacao));
        }

        Contestacao salva;
        try {
            salva = contestacoes.saveAndFlush(
                    Contestacao.abrir(notificacao.id(), proprietarioId, req.texto().trim(), agora()));
        } catch (DataIntegrityViolationException e) {
            throw new Excecoes.RegraNegocio("Esta notificação já foi contestada");
        }

        notificacoes.marcarContestada(salva);
        return paraDTO(salva);
    }

    @Transactional
    public ContestacaoDTO responder(Long id, RespostaContestacaoRequest req, Long adminId) {
        Contestacao c = buscar(id);
        c.responder(req.decisao(), req.justificativa(), adminId, agora());
        notificacoes.encerrar(c.getNotificacaoId());
        return paraDTO(c);
    }

    @Transactional(readOnly = true)
    public List<ContestacaoDTO> listar(Long notificacaoId, StatusContestacao status, Long usuarioId, String perfil) {
        List<Contestacao> encontradas;
        if (notificacaoId != null) {
            Optional<Contestacao> daNotificacao = contestacoes.findByNotificacaoId(notificacaoId);
            encontradas = daNotificacao.stream().filter(c -> status == null || c.getStatus() == status).toList();
        } else if (status != null) {
            encontradas = contestacoes.findByStatusOrderByDataEnvioDesc(status);
        } else {
            encontradas = contestacoes.findAllByOrderByDataEnvioDesc();
        }
        boolean admin = Perfil.ADMIN.name().equals(perfil);
        return encontradas.stream()
                .filter(c -> admin || c.pertenceA(usuarioId))
                .map(this::paraDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ContestacaoDTO detalhar(Long id, Long usuarioId, String perfil) {
        Contestacao c = buscar(id);
        if (!Perfil.ADMIN.name().equals(perfil) && !c.pertenceA(usuarioId)) {
            throw new Excecoes.AcessoNegado("Esta contestação não é sua");
        }
        return paraDTO(c);
    }

    @Transactional(readOnly = true)
    public List<ContestacaoDTO> listarDoProprietario(Long proprietarioId, StatusContestacao status) {
        List<Contestacao> minhas = status == null
                ? contestacoes.findByProprietarioIdOrderByDataEnvioDesc(proprietarioId)
                : contestacoes.findByProprietarioIdAndStatusOrderByDataEnvioDesc(proprietarioId, status);
        return minhas.stream().map(this::paraDTO).toList();
    }

    @Transactional(readOnly = true)
    public ContestacaoDTO detalharDoProprietario(Long id, Long proprietarioId) {
        return detalhar(id, proprietarioId, Perfil.PROPRIETARIO.name());
    }

    private Contestacao buscar(Long id) {
        return contestacoes.findById(id)
                .orElseThrow(() -> new Excecoes.NaoEncontrado("Contestação não encontrada"));
    }

    private static String motivoDeNaoPoderContestar(NotificacaoDTO n) {
        if (n.status() != StatusNotificacao.PENDENTE) {
            return "Só notificações pendentes podem ser contestadas (status atual: " + n.status() + ")";
        }
        return "O prazo para contestar terminou em " + n.prazoContestacao().format(DATA_BR);
    }

    ContestacaoDTO paraDTO(Contestacao c) {
        return new ContestacaoDTO(c.getId(), c.getNotificacaoId(), c.getProprietarioId(), c.getTexto(),
                c.getStatus(), c.getDataEnvio(), c.getJustificativa(), c.getDataResposta());
    }

    private LocalDateTime agora() {
        return LocalDateTime.now(relogio).truncatedTo(ChronoUnit.SECONDS);
    }
}