import type { StatusNotificacao } from '../../api/tipos';
import { explicacaoStatus, rotuloStatus } from '../rotulos';

interface Props {
  status: StatusNotificacao;
  variante?: 'selo' | 'carimbo';
}

export function StatusSelo({ status, variante = 'selo' }: Props) {
  return (
    <span
      className={`adm-${variante} adm-status--${status.toLowerCase()}`}
      title={explicacaoStatus[status]}
    >
      {rotuloStatus[status]}
    </span>
  );
}
