export const BASE = '/admin';

export const caminhos = {
  lista: () => `${BASE}/notificacoes`,
  nova: () => `${BASE}/notificacoes/nova`,
  detalhe: (id: number | string) => `${BASE}/notificacoes/${id}`,
  responder: (id: number | string) => `${BASE}/notificacoes/${id}/responder`,
};
