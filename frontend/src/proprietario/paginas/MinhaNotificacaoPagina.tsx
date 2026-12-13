import { useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';

import { comoErroApi, type ErroApi } from '../../api/cliente';
import { buscarContestacaoDaNotificacao, contestar } from '../../api/contestacoes';
import { detalharMinhaNotificacao } from '../../api/notificacoes';
import type { Notificacao } from '../../api/tipos';
import { AvisoErro } from '../../admin/componentes/AvisoErro';
import { DocumentoNotificacao } from '../../admin/componentes/DocumentoNotificacao';
import { QuadroContestacao } from '../../admin/componentes/QuadroContestacao';
import { formatarData, quandoAcaba } from '../../admin/formatos';
import { useCarregar } from '../../admin/useCarregar';
import { caminhosProprietario } from '../caminhos';

const MAX_TEXTO = 2000;

export default function MinhaNotificacaoPagina() {
  const id = Number(useParams().id);
  const notificacao = useCarregar(() => detalharMinhaNotificacao(id), [id]);

  return (
    <section className="adm-pagina adm-pagina--estreita">
      <Link to={caminhosProprietario.lista()} className="adm-voltar">
        Voltar para minhas notificações
      </Link>

      {notificacao.erro && <AvisoErro erro={notificacao.erro} aoTentarDeNovo={notificacao.recarregar} />}
      {notificacao.carregando && !notificacao.dados && <p className="adm-carregando">Carregando notificação…</p>}

      {notificacao.dados && (
        <>
          <DocumentoNotificacao n={notificacao.dados} />
          <SecaoContestacao n={notificacao.dados} aoContestar={notificacao.recarregar} />
        </>
      )}
    </section>
  );
}

function SecaoContestacao({ n, aoContestar }: { n: Notificacao; aoContestar: () => void }) {
  const contestacao = useCarregar(() => buscarContestacaoDaNotificacao(n.id), [n.id, n.status]);

  return (
    <section className="adm-secao" aria-labelledby="titulo-contestacao">
      <h2 id="titulo-contestacao">Contestação</h2>

      {contestacao.carregando && !contestacao.dados && <p className="adm-carregando">Buscando contestação…</p>}
      {contestacao.erro && <AvisoErro erro={contestacao.erro} aoTentarDeNovo={contestacao.recarregar} />}

      {contestacao.dados && (
        <QuadroContestacao
          c={contestacao.dados}
          autor="Você"
          enquantoAguarda={<p>O administrador ainda vai analisar a sua contestação.</p>}
        />
      )}

      {!contestacao.carregando && !contestacao.erro && !contestacao.dados &&
        (n.podeSerContestada ? (
          <FormularioContestacao n={n} aoEnviar={aoContestar} />
        ) : (
          <p>
            {n.status === 'PENDENTE'
              ? `O prazo para contestar terminou em ${formatarData(n.prazoContestacao)}.`
              : 'Esta notificação não pode mais ser contestada.'}
          </p>
        ))}
    </section>
  );
}

function FormularioContestacao({ n, aoEnviar }: { n: Notificacao; aoEnviar: () => void }) {
  const [texto, setTexto] = useState('');
  const [erroTexto, setErroTexto] = useState<string | null>(null);
  const [erroGeral, setErroGeral] = useState<ErroApi | null>(null);
  const [enviando, setEnviando] = useState(false);

  const enviar = async (evento: FormEvent) => {
    evento.preventDefault();
    setErroGeral(null);
    if (!texto.trim()) {
      setErroTexto('Escreva por que você está contestando.');
      return;
    }
    setEnviando(true);
    try {
      await contestar({ notificacaoId: n.id, texto: texto.trim() });
      aoEnviar();
    } catch (e) {
      setErroGeral(comoErroApi(e));
      setEnviando(false);
    }
  };

  return (
    <form className="adm-formulario" onSubmit={enviar} noValidate>
      <p>
        Você pode contestar esta notificação até {formatarData(n.prazoContestacao)} ({quandoAcaba(n.prazoContestacao)}).
        Cada notificação aceita uma única contestação.
      </p>

      {erroGeral && <AvisoErro erro={erroGeral} />}

      <div className={`adm-campo${erroTexto ? ' adm-campo--erro' : ''}`}>
        <label htmlFor="texto">Texto da contestação</label>
        <textarea id="texto" rows={6} maxLength={MAX_TEXTO} value={texto} aria-invalid={!!erroTexto}
          onChange={(e) => {
            setTexto(e.target.value);
            setErroTexto(null);
          }} />
        {erroTexto ? (
          <p className="adm-campo__erro">{erroTexto}</p>
        ) : (
          <p className="adm-campo__ajuda">
            Explique o que aconteceu. {texto.length}/{MAX_TEXTO}
          </p>
        )}
      </div>

      <div className="adm-acoes">
        <button type="submit" className="adm-botao adm-botao--primario" disabled={enviando}>
          {enviando ? 'Enviando…' : 'Enviar contestação'}
        </button>
      </div>
    </form>
  );
}
