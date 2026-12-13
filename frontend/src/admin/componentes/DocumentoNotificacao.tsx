import type { Notificacao } from '../../api/tipos';
import { formatarData, formatarDataHora } from '../formatos';
import { explicacaoStatus, rotuloTipo } from '../rotulos';
import { StatusSelo } from './StatusSelo';

interface Props {
  n: Notificacao;
  mostrarProprietario?: boolean;
}

export function DocumentoNotificacao({ n, mostrarProprietario = false }: Props) {
  return (
    <article className={`adm-documento adm-status--${n.status.toLowerCase()}`} aria-labelledby="titulo-notificacao">
      <header className="adm-documento__topo">
        <div>
          <p className="adm-documento__tipo">Notificação de infração</p>
          <h1 id="titulo-notificacao" className="adm-documento__numero">
            Notificação nº {n.id}
          </h1>
        </div>
        <StatusSelo status={n.status} variante="carimbo" />
      </header>

      <p className="adm-documento__explicacao">{explicacaoStatus[n.status]}</p>

      <h2 className="adm-documento__motivo">{rotuloTipo[n.tipo]}</h2>
      <p className="adm-documento__descricao">{n.descricao}</p>

      <dl className="adm-documento__campos">
        <div>
          <dt>Unidade</dt>
          <dd>{n.unidadeIdentificacao ?? `Unidade ${n.unidadeId}`}</dd>
        </div>
        {mostrarProprietario && (
          <div>
            <dt>Proprietário</dt>
            <dd>Usuário nº {n.proprietarioId}</dd>
          </div>
        )}
        <div>
          <dt>Data da ocorrência</dt>
          <dd>{formatarData(n.dataOcorrencia)}</dd>
        </div>
        <div>
          <dt>Registrada em</dt>
          <dd>{formatarDataHora(n.dataEmissao)}</dd>
        </div>
        <div>
          <dt>Prazo para contestar</dt>
          <dd>{formatarData(n.prazoContestacao)}</dd>
        </div>
      </dl>
    </article>
  );
}
