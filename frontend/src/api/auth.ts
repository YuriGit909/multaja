import { requisitar } from './cliente';
import type { Sessao } from './tipos';

export function entrar(email: string, senha: string): Promise<Sessao> {
  return requisitar('/auth/login', { method: 'POST', body: JSON.stringify({ email, senha }) });
}
