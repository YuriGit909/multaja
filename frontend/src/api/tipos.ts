export type Perfil = 'ADMIN' | 'PROPRIETARIO';

export interface Sessao {
  token: string;
  usuarioId: number;
  nome: string;
  perfil: Perfil;
}

export interface Unidade {
  id: number;
  identificacao: string;
  proprietarioId: number;
}

export type StatusNotificacao = 'PENDENTE' | 'CONTESTADA' | 'ENCERRADA';

export type TipoInfracao = 'BARULHO' | 'ANIMAIS' | 'LIXO' | 'ESTACIONAMENTO' | 'AREA_COMUM' | 'OUTROS';

export interface Notificacao {
  id: number;
  unidadeId: number;
  unidadeIdentificacao: string | null;
  proprietarioId: number;
  tipo: TipoInfracao;
  descricao: string;
  dataOcorrencia: string;
  dataEmissao: string;
  prazoContestacao: string;
  status: StatusNotificacao;
  podeSerContestada: boolean;
}

export interface NovaNotificacao {
  unidadeId: number;
  tipo: TipoInfracao;
  descricao: string;
  dataOcorrencia: string;
}

export interface FiltroNotificacoes {
  status?: StatusNotificacao;
  tipo?: TipoInfracao;
  unidadeId?: string;
  emitidaDe?: string;
  emitidaAte?: string;
}

export type StatusContestacao = 'AGUARDANDO_ANALISE' | 'ACEITA' | 'REJEITADA';

export interface Contestacao {
  id: number;
  notificacaoId: number;
  proprietarioId: number;
  texto: string;
  status: StatusContestacao;
  dataEnvio: string;
  justificativa: string | null;
  dataResposta: string | null;
}

export interface NovaContestacao {
  notificacaoId: number;
  texto: string;
}

export interface RespostaContestacao {
  decisao: 'ACEITA' | 'REJEITADA';
  justificativa?: string;
}

export interface ErroDTO {
  status: number;
  erro: string;
}
