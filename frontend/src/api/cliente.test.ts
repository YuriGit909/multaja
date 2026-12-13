import { afterEach, describe, expect, it, vi } from 'vitest';

import { configurarCliente, ErroApi, paraQuery, requisitar } from './cliente';

function respostaJson(status: number, corpo: unknown): Response {
  return new Response(JSON.stringify(corpo), { status, headers: { 'Content-Type': 'application/json' } });
}

afterEach(() => {
  vi.unstubAllGlobals();
  configurarCliente({ obterToken: () => null, aoNaoAutenticado: () => {} });
});

describe('cliente da API', () => {
  it('manda o token e devolve o JSON', async () => {
    const fetchFalso = vi.fn(async () => respostaJson(200, { id: 1 }));
    vi.stubGlobal('fetch', fetchFalso);
    configurarCliente({ obterToken: () => 'abc' });

    const dados = await requisitar<{ id: number }>('/notificacoes/1');

    expect(dados.id).toBe(1);
    const [url, opcoes] = fetchFalso.mock.calls[0] as unknown as [string, RequestInit];
    expect(url).toBe('/api/notificacoes/1');
    expect(new Headers(opcoes.headers).get('Authorization')).toBe('Bearer abc');
  });

  it('usa a mensagem do ErroDTO do grupo ({status, erro})', async () => {
    vi.stubGlobal('fetch', async () => respostaJson(409, { status: 409, erro: 'O prazo para contestar terminou' }));

    const erro = await requisitar('/notificacoes').catch((e: unknown) => e);

    expect(erro).toBeInstanceOf(ErroApi);
    expect((erro as ErroApi).status).toBe(409);
    expect((erro as ErroApi).message).toBe('O prazo para contestar terminou');
  });

  it('avisa a casca quando a sessão expira (401)', async () => {
    const aoNaoAutenticado = vi.fn();
    configurarCliente({ aoNaoAutenticado });
    vi.stubGlobal('fetch', async () => respostaJson(401, { status: 401, erro: 'Token inválido ou expirado' }));

    const erro = (await requisitar('/notificacoes').catch((e: unknown) => e)) as ErroApi;

    expect(aoNaoAutenticado).toHaveBeenCalledOnce();
    expect(erro.message).toBe('Token inválido ou expirado');
  });

  it('tem uma mensagem própria quando o corpo do erro vem vazio', async () => {
    vi.stubGlobal('fetch', async () => new Response('', { status: 503 }));

    const erro = (await requisitar('/notificacoes').catch((e: unknown) => e)) as ErroApi;

    expect(erro.message).toContain('ainda não está disponível');
  });

  it('explica quando o servidor nem responde', async () => {
    vi.stubGlobal('fetch', async () => {
      throw new TypeError('Failed to fetch');
    });

    const erro = (await requisitar('/notificacoes').catch((e: unknown) => e)) as ErroApi;

    expect(erro.status).toBe(0);
    expect(erro.message).toContain('Sem resposta do servidor');
  });

  it('monta a query string ignorando filtros vazios', () => {
    expect(paraQuery({ status: 'PENDENTE', tipo: undefined, unidadeId: '' })).toBe('?status=PENDENTE');
    expect(paraQuery({})).toBe('');
  });
});
