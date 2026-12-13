import { useState, type FormEvent } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';

import { comoErroApi, type ErroApi } from '../../api/cliente';
import { buscarContestacaoDaNotificacao, responderContestacao } from '../../api/contestacoes';
import { detalharNotificacao } from '../../api/notificacoes';
import type { RespostaContestacao } from '../../api/tipos';
import { caminhos } from '../caminhos';
import { AvisoErro } from '../componentes/AvisoErro';
import { formatarData, formatarDataHora } from '../formatos';
import { rotuloStatusContestacao, rotuloTipo } from '../rotulos';
import { useCarregar } from '../useCarregar';

type Decisao = RespostaContestacao['decisao'];

export default function ResponderContestacaoPagina() {
  const id = Number(useParams().id);
  const navegar = useNavigate();

  const dados = useCarregar(async () => {
    const [notificacao, contestacao] = await Promise.all([
      detalharNotificacao(id),
      buscarContestacaoDaNotificacao(id),
    ]);
    return { notificacao, contestacao };
  }, [id]);

  const [decisao, setDecisao] = useState<Decisao | ''>('');
  const [justificativa, setJustificativa] = useState('');
  const [erros, setErros] = useState<{ decisao?: string; justificativa?: string }>({});
  const [erroGeral, setErroGeral] = useState<ErroApi | null>(null);
  const [enviando, setEnviando] = useState(false);

  const enviar = async (evento: FormEvent) => {
    evento.preventDefault();
    const contestacao = dados.dados?.contestacao;
    if (!contestacao) return;

    const encontrados = {
      decisao: decisao ? undefined : 'Escolha aceitar ou rejeitar.',
      justificativa:
        decisao === 'REJEITADA' && !justificativa.trim() ? 'Para rejeitar, informe a justificativa.' : undefined,
    };
    setErros(encontrados);
    if (encontrados.decisao || encontrados.justificativa || !decisao) return;

    setEnviando(true);
    setErroGeral(null);
    try {
      const texto = justificativa.trim();
      await responderContestacao(contestacao.id, texto ? { decisao, justificativa: texto } : { decisao });
      navegar(caminhos.detalhe(id), { state: { aviso: 'Resposta registrada. A notificação foi encerrada.' } });
    } catch (e) {
      setErroGeral(comoErroApi(e));
      setEnviando(false);
    }
  };

  const notificacao = dados.dados?.notificacao;
  const contestacao = dados.dados?.contestacao;

  return (
    <section className="adm-pagina adm-pagina--estreita">
      <Link to={caminhos.detalhe(id)} className="adm-voltar">
        Voltar para a notificação nº {id}
      </Link>
      <header className="adm-cabecalho">
        <h1>Responder contestação</h1>
      </header>

      {dados.erro && <AvisoErro erro={dados.erro} aoTentarDeNovo={dados.recarregar} />}
      {dados.carregando && !dados.dados && <p className="adm-carregando">Carregando…</p>}

      {notificacao && !contestacao && <p>Esta notificação não tem contestação.</p>}

      {notificacao && contestacao && contestacao.status !== 'AGUARDANDO_ANALISE' && (
        <p className="adm-aviso adm-aviso--neutro">
          Esta contestação já foi respondida ({rotuloStatusContestacao[contestacao.status].toLowerCase()}).
        </p>
      )}

      {notificacao && contestacao && contestacao.status === 'AGUARDANDO_ANALISE' && (
        <>
          <div className="adm-resumo">
            <p>
              <strong>Notificação nº {notificacao.id}</strong> para{' '}
              {notificacao.unidadeIdentificacao ?? `a unidade ${notificacao.unidadeId}`}, ocorrida em{' '}
              {formatarData(notificacao.dataOcorrencia)}.
            </p>
            <p className="adm-resumo__motivo">{rotuloTipo[notificacao.tipo]}</p>
          </div>

          <h2 className="adm-titulo-secao">O que o proprietário escreveu</h2>
          <p className="adm-contestacao__meta">Enviado em {formatarDataHora(contestacao.dataEnvio)}.</p>
          <blockquote className="adm-citacao">{contestacao.texto}</blockquote>

          {erroGeral && <AvisoErro erro={erroGeral} />}

          <form className="adm-formulario" onSubmit={enviar} noValidate>
            <fieldset className={`adm-escolha${erros.decisao ? ' adm-escolha--erro' : ''}`}>
              <legend>Decisão</legend>
              <label>
                <input type="radio" name="decisao" value="ACEITA" checked={decisao === 'ACEITA'}
                  onChange={() => setDecisao('ACEITA')} />
                <span>
                  <strong>Aceitar</strong>
                  <small>A contestação passa para Aceita.</small>
                </span>
              </label>
              <label>
                <input type="radio" name="decisao" value="REJEITADA" checked={decisao === 'REJEITADA'}
                  onChange={() => setDecisao('REJEITADA')} />
                <span>
                  <strong>Rejeitar</strong>
                  <small>A contestação passa para Rejeitada. Exige justificativa.</small>
                </span>
              </label>
              {erros.decisao && <p className="adm-campo__erro">{erros.decisao}</p>}
            </fieldset>

            <div className={`adm-campo${erros.justificativa ? ' adm-campo--erro' : ''}`}>
              <label htmlFor="justificativa">
                Justificativa {decisao === 'REJEITADA' ? '(obrigatória)' : '(opcional ao aceitar)'}
              </label>
              <textarea id="justificativa" rows={5} maxLength={2000} value={justificativa}
                aria-invalid={!!erros.justificativa} onChange={(e) => setJustificativa(e.target.value)} />
              {erros.justificativa ? (
                <p className="adm-campo__erro">{erros.justificativa}</p>
              ) : (
                <p className="adm-campo__ajuda">O proprietário vai ver este texto junto com o resultado.</p>
              )}
            </div>

            <p className="adm-nota">Nos dois casos, a notificação passa a Encerrada.</p>

            <div className="adm-acoes">
              <button type="submit" className="adm-botao adm-botao--primario" disabled={enviando}>
                {enviando ? 'Registrando…' : 'Registrar resposta'}
              </button>
              <Link to={caminhos.detalhe(id)} className="adm-botao adm-botao--discreto">
                Cancelar
              </Link>
            </div>
          </form>
        </>
      )}
    </section>
  );
}
