package br.ufpi.multaja.notificacao.service;

import br.ufpi.multaja.api.AlterarStatusRequest;
import br.ufpi.multaja.api.NotificacaoDTO;
import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.api.UnidadeDTO;
import br.ufpi.multaja.notificacao.client.UsuariosClient;
import br.ufpi.multaja.notificacao.domain.Notificacao;
import br.ufpi.multaja.notificacao.dto.FiltroNotificacoes;
import br.ufpi.multaja.notificacao.dto.NovaNotificacaoRequest;
import br.ufpi.multaja.notificacao.repository.NotificacaoRepository;
import br.ufpi.multaja.notificacao.repository.NotificacaoSpecs;
import br.ufpi.multaja.util.ApiException;
import br.ufpi.multaja.util.Excecoes;
import feign.FeignException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class NotificacaoService {

    private static final Sort MAIS_RECENTES_PRIMEIRO = Sort.by(Sort.Direction.DESC, "dataEmissao");

    private final NotificacaoRepository notificacoes;
    private final UsuariosClient usuariosClient;
    private final Clock relogio;

    public NotificacaoService(NotificacaoRepository notificacoes, UsuariosClient usuariosClient, Clock relogio) {
        this.notificacoes = notificacoes;
        this.usuariosClient = usuariosClient;
        this.relogio = relogio;
    }

    @Transactional
    public NotificacaoDTO registrar(NovaNotificacaoRequest req, Long adminId) {
        if (req.dataOcorrencia().isAfter(hoje())) {
            throw new Excecoes.RequisicaoInvalida("dataOcorrencia: a data não pode estar no futuro");
        }

        UnidadeDTO unidade = buscarUnidade(req.unidadeId());
        if (unidade.proprietarioId() == null) {
            throw new Excecoes.RegraNegocio("A unidade " + unidade.identificacao() + " não tem proprietário");
        }

        Notificacao nova = Notificacao.emitir(
                unidade.id(),
                unidade.identificacao(),
                unidade.proprietarioId(),
                req.tipo(),
                req.descricao().trim(),
                req.dataOcorrencia(),
                adminId,
                agora());

        return paraDTO(notificacoes.save(nova));
    }

    public List<NotificacaoDTO> listar(FiltroNotificacoes filtro) {
        return notificacoes.findAll(NotificacaoSpecs.comFiltro(filtro), MAIS_RECENTES_PRIMEIRO).stream()
                .map(this::paraDTO)
                .toList();
    }

    public NotificacaoDTO detalhar(Long id) {
        return paraDTO(buscar(id));
    }

    public List<NotificacaoDTO> listarDoProprietario(Long proprietarioId, StatusNotificacao status) {
        return listar(FiltroNotificacoes.doProprietario(proprietarioId, status));
    }

    public NotificacaoDTO detalharDoProprietario(Long id, Long proprietarioId) {
        Notificacao n = buscar(id);
        if (!n.pertenceA(proprietarioId)) {
            throw new Excecoes.AcessoNegado("Esta notificação é de uma unidade que não é sua");
        }
        return paraDTO(n);
    }

    public NotificacaoDTO buscarInterna(Long id) {
        return paraDTO(buscar(id));
    }

    @Transactional
    public NotificacaoDTO alterarStatus(Long id, AlterarStatusRequest req) {
        if (req == null || req.novoStatus() == null) {
            throw new Excecoes.RequisicaoInvalida("novoStatus: informe PENDENTE, CONTESTADA ou ENCERRADA");
        }
        Notificacao n = buscar(id);
        n.alterarStatus(req.novoStatus(), agora());
        return paraDTO(n);
    }

    @Transactional
    public int encerrarVencidas() {
        LocalDateTime agora = agora();
        List<Notificacao> vencidas = notificacoes
                .findByStatusAndPrazoContestacaoBefore(StatusNotificacao.PENDENTE, agora.toLocalDate());
        vencidas.forEach(n -> n.alterarStatus(StatusNotificacao.ENCERRADA, agora));
        return vencidas.size();
    }

    private Notificacao buscar(Long id) {
        return notificacoes.findById(id)
                .orElseThrow(() -> new Excecoes.NaoEncontrado("Notificação não encontrada"));
    }

    private UnidadeDTO buscarUnidade(Long unidadeId) {
        try {
            return usuariosClient.buscarUnidade(unidadeId);
        } catch (FeignException.NotFound e) {
            throw new Excecoes.NaoEncontrado("Unidade não encontrada");
        } catch (FeignException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Não foi possível consultar o usuarios-service. Tente de novo em instantes");
        }
    }

    NotificacaoDTO paraDTO(Notificacao n) {
        return new NotificacaoDTO(
                n.getId(),
                n.getUnidadeId(),
                n.getUnidadeIdentificacao(),
                n.getProprietarioId(),
                n.getTipo(),
                n.getDescricao(),
                n.getDataOcorrencia(),
                n.getDataEmissao(),
                n.getPrazoContestacao(),
                n.getStatus(),
                n.podeSerContestada(hoje()));
    }

    private LocalDateTime agora() {
        return LocalDateTime.now(relogio).truncatedTo(ChronoUnit.SECONDS);
    }

    private LocalDate hoje() {
        return LocalDate.now(relogio);
    }
}
