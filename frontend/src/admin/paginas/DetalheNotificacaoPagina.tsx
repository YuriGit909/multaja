import { Link, useLocation, useParams } from 'react-router-dom';

import { buscarContestacaoDaNotificacao } from '../../api/contestacoes';
import { detalharNotificacao } from '../../api/notificacoes';
import type { Notificacao } from '../../api/tipos';
import { caminhos } from '../caminhos';
import { AvisoErro } from '../componentes/AvisoErro';
import { DocumentoNotificacao } from '../componentes/DocumentoNotificacao';
import { QuadroContestacao } from '../componentes/QuadroContestacao';
import { formatarData, quandoAcaba } from '../formatos';
import { useCarregar } from '../useCarregar';

export default function DetalheNotificacaoPagina() {
  const id = Number(useParams().id);
  const aviso = (useLocation().state as { aviso?: string } | null)?.aviso;

  const notificacao = useCarregar(() => detalharNotificacao(id), [id]);

  return (
    <section className="adm-pagina adm-pagina--estreita">
      <Link to={caminhos.lista()} className="adm-voltar">
        Voltar para a lista
      </Link>

      {aviso && (
        <p className="adm-aviso adm-aviso--sucesso" role="status">
          {aviso}
        </p>
      )}

      {notificacao.erro && <AvisoErro erro={notificacao.erro} aoTentarDeNovo={notificacao.recarregar} />}
      {notificacao.carregando && !notificacao.dados && <p className="adm-carregando">Carregando notificação…</p>}

      {notificacao.dados && (
        <>
          <DocumentoNotificacao n={notificacao.dados} mostrarProprietario />
          <SecaoContestacao n={notificacao.dados} />
        </>
      )}
    </section>
  );
}

function SecaoContestacao({ n }: { n: Notificacao }) {
  const contestacao = useCarregar(() => buscarContestacaoDaNotificacao(n.id), [n.id, n.status]);

  return (
    <section className="adm-secao" aria-labelledby="titulo-contestacao">
      <h2 id="titulo-contestacao">Contestação</h2>

      {contestacao.carregando && !contestacao.dados && <p className="adm-carregando">Buscando contestação…</p>}

      {contestacao.erro && <AvisoErro erro={contestacao.erro} aoTentarDeNovo={contestacao.recarregar} />}

      {!contestacao.carregando && !contestacao.erro && !contestacao.dados && <SemContestacao n={n} />}

      {contestacao.dados && (
        <QuadroContestacao
          c={contestacao.dados}
          autor="O proprietário"
          enquantoAguarda={
            <Link className="adm-botao adm-botao--primario" to={caminhos.responder(n.id)}>
              Responder contestação
            </Link>
          }
        />
      )}
    </section>
  );
}

function SemContestacao({ n }: { n: Notificacao }) {
  if (n.podeSerContestada) {
    return (
      <p>
        O proprietário ainda não contestou. O prazo acaba {quandoAcaba(n.prazoContestacao)}, em{' '}
        {formatarData(n.prazoContestacao)}.
      </p>
    );
  }
  return <p>Não houve contestação dentro do prazo.</p>;
}
