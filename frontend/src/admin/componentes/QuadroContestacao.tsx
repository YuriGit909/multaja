import type { ReactNode } from 'react';

import type { Contestacao } from '../../api/tipos';
import { formatarDataHora } from '../formatos';
import { resultadoContestacao, rotuloStatusContestacao } from '../rotulos';

interface Props {
  c: Contestacao;
  autor: string;
  enquantoAguarda?: ReactNode;
}

export function QuadroContestacao({ c, autor, enquantoAguarda }: Props) {
  return (
    <div className="adm-contestacao">
      <p className="adm-contestacao__meta">
        {autor} enviou em {formatarDataHora(c.dataEnvio)}. Status da contestação:{' '}
        <strong>{rotuloStatusContestacao[c.status]}</strong>.
      </p>
      <blockquote className="adm-citacao">{c.texto}</blockquote>

      {c.status === 'AGUARDANDO_ANALISE' ? (
        enquantoAguarda
      ) : (
        <div className="adm-resposta">
          <p className="adm-contestacao__meta">
            <strong>Resultado: {rotuloStatusContestacao[c.status]}.</strong> {resultadoContestacao[c.status]} Analisada em{' '}
            {formatarDataHora(c.dataResposta)}.
          </p>
          <p>
            <strong>Justificativa do administrador:</strong> {c.justificativa ?? 'nenhuma justificativa informada.'}
          </p>
        </div>
      )}
    </div>
  );
}
