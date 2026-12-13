import type { StatusContestacao, StatusNotificacao, TipoInfracao } from '../api/tipos';

export const rotuloStatus: Record<StatusNotificacao, string> = {
  PENDENTE: 'Pendente',
  CONTESTADA: 'Contestada',
  ENCERRADA: 'Encerrada',
};

export const explicacaoStatus: Record<StatusNotificacao, string> = {
  PENDENTE: 'Registrada e sem contestação.',
  CONTESTADA: 'O proprietário contestou. Aguarda a análise do administrador.',
  ENCERRADA: 'Finalizada: a contestação foi respondida.',
};

export const rotuloTipo: Record<TipoInfracao, string> = {
  BARULHO: 'Barulho',
  ANIMAIS: 'Animais',
  LIXO: 'Lixo',
  ESTACIONAMENTO: 'Estacionamento',
  AREA_COMUM: 'Uso indevido de área comum',
  OUTROS: 'Outros',
};

export const rotuloStatusContestacao: Record<StatusContestacao, string> = {
  AGUARDANDO_ANALISE: 'Aguardando análise',
  ACEITA: 'Aceita',
  REJEITADA: 'Rejeitada',
};

export const resultadoContestacao: Record<Exclude<StatusContestacao, 'AGUARDANDO_ANALISE'>, string> = {
  ACEITA: 'A contestação foi aceita e a notificação, encerrada.',
  REJEITADA: 'A contestação foi rejeitada e a notificação, encerrada.',
};

export const todosOsStatus = Object.keys(rotuloStatus) as StatusNotificacao[];
export const todosOsTipos = Object.keys(rotuloTipo) as TipoInfracao[];
