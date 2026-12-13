package br.ufpi.multaja.usuarios.repository;

import br.ufpi.multaja.usuarios.domain.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UnidadeRepository extends JpaRepository<Unidade, Long> {

    List<Unidade> findAllByOrderByIdentificacaoAsc();

    List<Unidade> findByProprietarioIdOrderByIdentificacaoAsc(Long proprietarioId);
}
