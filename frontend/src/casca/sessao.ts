import type { Sessao } from '../api/tipos';

const CHAVE = 'multaja.sessao';

export function lerSessao(): Sessao | null {
  try {
    const texto = localStorage.getItem(CHAVE);
    return texto ? (JSON.parse(texto) as Sessao) : null;
  } catch {
    return null;
  }
}

export function salvarSessao(sessao: Sessao): void {
  try {
    localStorage.setItem(CHAVE, JSON.stringify(sessao));
  } catch {
  }
}

export function apagarSessao(): void {
  try {
    localStorage.removeItem(CHAVE);
  } catch {
  }
}
