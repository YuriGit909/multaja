import type { ErroDTO } from './tipos';

export class ErroApi extends Error {
  readonly status: number;

  constructor(status: number, mensagem: string) {
    super(mensagem);
    this.name = 'ErroApi';
    this.status = status;
  }
}

interface ConfiguracaoCliente {
  urlBase: string;
  obterToken: () => string | null;
  aoNaoAutenticado: () => void;
}

const configuracao: ConfiguracaoCliente = {
  urlBase: import.meta.env.VITE_API_URL ?? '/api',
  obterToken: () => null,
  aoNaoAutenticado: () => {},
};

export function configurarCliente(alteracoes: Partial<ConfiguracaoCliente>): void {
  Object.assign(configuracao, alteracoes);
}

const mensagensPadrao: Record<number, string> = {
  400: 'Os dados enviados estão inválidos.',
  401: 'Sua sessão expirou. Entre de novo.',
  403: 'Seu perfil não tem permissão para isso.',
  404: 'Não encontrado.',
  409: 'Essa operação não é permitida agora.',
  500: 'Erro no servidor. Confira se o backend está rodando.',
  502: 'O gateway não conseguiu falar com o serviço.',
  503: 'Um serviço ainda não está disponível. Se o sistema acabou de subir, espere uns segundos.',
};

export async function requisitar<T>(caminho: string, opcoes: RequestInit = {}): Promise<T> {
  const headers = new Headers(opcoes.headers);
  headers.set('Accept', 'application/json');
  if (opcoes.body !== undefined && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  const token = configuracao.obterToken();
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  let resposta: Response;
  try {
    resposta = await fetch(configuracao.urlBase + caminho, { ...opcoes, headers });
  } catch {
    throw new ErroApi(0, 'Sem resposta do servidor. Confira se o docker compose está rodando.');
  }

  const corpo = lerJson(await resposta.text());

  if (!resposta.ok) {
    if (resposta.status === 401) {
      configuracao.aoNaoAutenticado();
    }
    const erro = (corpo ?? {}) as Partial<ErroDTO>;
    const mensagem = erro.erro ?? mensagensPadrao[resposta.status] ?? `Erro ${resposta.status}.`;
    throw new ErroApi(resposta.status, mensagem);
  }

  return corpo as T;
}

export function paraQuery(parametros: Record<string, string | number | undefined | null>): string {
  const busca = new URLSearchParams();
  for (const [chave, valor] of Object.entries(parametros)) {
    if (valor !== undefined && valor !== null && valor !== '') {
      busca.set(chave, String(valor));
    }
  }
  const texto = busca.toString();
  return texto ? `?${texto}` : '';
}

export function comoErroApi(erro: unknown): ErroApi {
  if (erro instanceof ErroApi) {
    return erro;
  }
  return new ErroApi(0, erro instanceof Error ? erro.message : 'Erro inesperado.');
}

function lerJson(texto: string): unknown {
  if (!texto) {
    return null;
  }
  try {
    return JSON.parse(texto);
  } catch {
    return null;
  }
}
