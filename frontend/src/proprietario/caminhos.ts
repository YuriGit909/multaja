export const BASE = '/proprietario';

export const caminhosProprietario = {
  lista: () => `${BASE}/notificacoes`,
  detalhe: (id: number | string) => `${BASE}/notificacoes/${id}`,
};
