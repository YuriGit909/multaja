package br.ufpi.multaja.notificacao.repository;

import br.ufpi.multaja.notificacao.domain.Notificacao;
import br.ufpi.multaja.notificacao.dto.FiltroNotificacoes;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class NotificacaoSpecs {

    private NotificacaoSpecs() {
    }

    public static Specification<Notificacao> comFiltro(FiltroNotificacoes filtro) {
        return (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();

            if (filtro.status() != null) {
                condicoes.add(cb.equal(root.get("status"), filtro.status()));
            }
            if (filtro.tipo() != null) {
                condicoes.add(cb.equal(root.get("tipo"), filtro.tipo()));
            }
            if (filtro.unidadeId() != null) {
                condicoes.add(cb.equal(root.get("unidadeId"), filtro.unidadeId()));
            }
            if (filtro.proprietarioId() != null) {
                condicoes.add(cb.equal(root.get("proprietarioId"), filtro.proprietarioId()));
            }
            if (filtro.emitidaDe() != null) {
                condicoes.add(cb.greaterThanOrEqualTo(root.<LocalDateTime>get("dataEmissao"),
                        filtro.emitidaDe().atStartOfDay()));
            }
            if (filtro.emitidaAte() != null) {
                condicoes.add(cb.lessThan(root.<LocalDateTime>get("dataEmissao"),
                        filtro.emitidaAte().plusDays(1).atStartOfDay()));
            }

            return cb.and(condicoes.toArray(new Predicate[0]));
        };
    }
}
