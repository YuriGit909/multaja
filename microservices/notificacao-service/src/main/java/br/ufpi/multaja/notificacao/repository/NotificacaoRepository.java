package br.ufpi.multaja.notificacao.repository;

import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.notificacao.domain.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;

public interface NotificacaoRepository
        extends JpaRepository<Notificacao, Long>, JpaSpecificationExecutor<Notificacao> {

    List<Notificacao> findByStatusAndPrazoContestacaoBefore(StatusNotificacao status, LocalDate data);
}
