package br.ufpi.multaja.usuarios.service;

import br.ufpi.multaja.api.UnidadeDTO;
import br.ufpi.multaja.usuarios.domain.Unidade;
import br.ufpi.multaja.usuarios.repository.UnidadeRepository;
import br.ufpi.multaja.util.Excecoes;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UnidadeService {

    private final UnidadeRepository unidades;

    public UnidadeService(UnidadeRepository unidades) {
        this.unidades = unidades;
    }

    public List<UnidadeDTO> listarTodas() {
        return unidades.findAllByOrderByIdentificacaoAsc().stream().map(this::paraDTO).toList();
    }

    public UnidadeDTO buscar(Long id) {
        return unidades.findById(id)
                .map(this::paraDTO)
                .orElseThrow(() -> new Excecoes.NaoEncontrado("Unidade não encontrada"));
    }

    public List<UnidadeDTO> doProprietario(Long proprietarioId) {
        return unidades.findByProprietarioIdOrderByIdentificacaoAsc(proprietarioId).stream()
                .map(this::paraDTO)
                .toList();
    }

    private UnidadeDTO paraDTO(Unidade unidade) {
        return new UnidadeDTO(unidade.getId(), unidade.getIdentificacao(), unidade.getProprietario().getId());
    }
}
