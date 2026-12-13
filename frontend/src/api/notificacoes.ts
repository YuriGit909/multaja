import { paraQuery, requisitar } from './cliente';
import type { FiltroNotificacoes, NovaNotificacao, Notificacao, StatusNotificacao } from './tipos';

export function listarNotificacoes(filtro: FiltroNotificacoes): Promise<Notificacao[]> {
  return requisitar(`/notificacoes${paraQuery({ ...filtro })}`);
}

export function detalharNotificacao(id: number): Promise<Notificacao> {
  return requisitar(`/notificacoes/${id}`);
}

export function registrarNotificacao(dados: NovaNotificacao): Promise<Notificacao> {
  return requisitar('/notificacoes', { method: 'POST', body: JSON.stringify(dados) });
}

export function listarMinhasNotificacoes(status?: StatusNotificacao): Promise<Notificacao[]> {
  return requisitar(`/proprietario/notificacoes${paraQuery({ status })}`);
}

export function detalharMinhaNotificacao(id: number): Promise<Notificacao> {
  return requisitar(`/proprietario/notificacoes/${id}`);
}
