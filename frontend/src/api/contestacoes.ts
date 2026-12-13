import { requisitar } from './cliente';
import type { Contestacao, NovaContestacao, RespostaContestacao } from './tipos';

export async function buscarContestacaoDaNotificacao(notificacaoId: number): Promise<Contestacao | null> {
  const lista = await requisitar<Contestacao[]>(`/contestacoes?notificacaoId=${notificacaoId}`);
  return lista.length > 0 ? lista[0] : null;
}

export function contestar(dados: NovaContestacao): Promise<Contestacao> {
  return requisitar('/contestacoes', { method: 'POST', body: JSON.stringify(dados) });
}

export function responderContestacao(id: number, resposta: RespostaContestacao): Promise<Contestacao> {
  return requisitar(`/contestacoes/${id}/resposta`, { method: 'PUT', body: JSON.stringify(resposta) });
}
