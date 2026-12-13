package br.ufpi.multaja.contestacao.repository;

import br.ufpi.multaja.api.StatusContestacao;
import br.ufpi.multaja.contestacao.domain.Contestacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContestacaoRepository extends JpaRepository<Contestacao, Long> {

    boolean existsByNotificacaoId(Long notificacaoId);

    Optional<Contestacao> findByNotificacaoId(Long notificacaoId);
    List<Contestacao> findAllByOrderByDataEnvioDesc();
    List<Contestacao> findByStatusOrderByDataEnvioDesc(StatusContestacao status);
    List<Contestacao> findByProprietarioIdOrderByDataEnvioDesc(Long proprietarioId);
    List<Contestacao> findByProprietarioIdAndStatusOrderByDataEnvioDesc(Long proprietarioId, StatusContestacao status);
}