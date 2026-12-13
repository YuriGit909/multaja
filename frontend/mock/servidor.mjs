import { createServer } from 'node:http';

const PORTA = 3333;
const DIAS_PARA_CONTESTAR = 5;

const dd = (n) => String(n).padStart(2, '0');
const dataIso = (d) => `${d.getFullYear()}-${dd(d.getMonth() + 1)}-${dd(d.getDate())}`;
const dataHoraIso = (d) => `${dataIso(d)}T${dd(d.getHours())}:${dd(d.getMinutes())}:00`;
const somarDias = (d, n) => {
  const c = new Date(d);
  c.setDate(c.getDate() + n);
  return c;
};
const diasAtras = (n) => {
  const d = somarDias(new Date(), -n);
  d.setHours(9 + (n % 9), (n * 7) % 60, 0, 0);
  return d;
};
const hoje = () => dataIso(new Date());

const usuarios = [
  { id: 1, nome: 'Síndico', email: 'admin@multaja.com', senha: 'admin123', perfil: 'ADMIN' },
  { id: 2, nome: 'Maria Souza', email: 'maria@multaja.com', senha: 'maria123', perfil: 'PROPRIETARIO' },
  { id: 3, nome: 'João Lima', email: 'joao@multaja.com', senha: 'joao123', perfil: 'PROPRIETARIO' },
];
const unidades = [
  { id: 1, identificacao: 'Bloco A - 101', proprietarioId: 2 },
  { id: 2, identificacao: 'Bloco A - 102', proprietarioId: 2 },
  { id: 3, identificacao: 'Bloco B - 201', proprietarioId: 3 },
];

const TIPOS = ['BARULHO', 'ANIMAIS', 'LIXO', 'ESTACIONAMENTO', 'AREA_COMUM', 'OUTROS'];

const exemplos = [
  ['BARULHO', 'Som alto no apartamento até 1h da manhã de sábado, registrado pela portaria.'],
  ['LIXO', 'Sacos de lixo deixados no corredor do 2º andar às 15h.'],
  ['ESTACIONAMENTO', 'Carro estacionado na vaga de outra unidade por dois dias.'],
  ['ANIMAIS', 'Cachorro solto no hall de entrada, sem guia.'],
  ['AREA_COMUM', 'Uso do salão de festas sem reserva no domingo.'],
];

const historico = [
  [0, 'PENDENTE', null], [1, 'PENDENTE', null], [2, 'CONTESTADA', 'AGUARDANDO_ANALISE'],
  [3, 'CONTESTADA', 'AGUARDANDO_ANALISE'], [4, 'PENDENTE', null], [7, 'ENCERRADA', 'REJEITADA'],
  [9, 'PENDENTE', null], [12, 'ENCERRADA', 'ACEITA'], [15, 'PENDENTE', null], [21, 'ENCERRADA', 'REJEITADA'],
];

const notificacoes = [];
const contestacoes = [];

historico.forEach(([dias, status, situacao], i) => {
  const [tipo, descricao] = exemplos[i % exemplos.length];
  const unidade = unidades[i % unidades.length];
  const emissao = diasAtras(dias);
  const n = {
    id: historico.length - i,
    unidadeId: unidade.id,
    unidadeIdentificacao: unidade.identificacao,
    proprietarioId: unidade.proprietarioId,
    tipo,
    descricao,
    dataOcorrencia: dataIso(somarDias(emissao, -1)),
    dataEmissao: dataHoraIso(emissao),
    prazoContestacao: dataIso(somarDias(emissao, DIAS_PARA_CONTESTAR)),
    status,
  };
  notificacoes.push(n);
  if (situacao) {
    const enviada = somarDias(emissao, 1);
    const respondida = situacao !== 'AGUARDANDO_ANALISE';
    contestacoes.push({
      id: contestacoes.length + 1,
      notificacaoId: n.id,
      proprietarioId: n.proprietarioId,
      texto: 'Nesse dia eu estava viajando e o apartamento estava vazio. Posso mandar as passagens.',
      status: situacao,
      dataEnvio: dataHoraIso(enviada),
      justificativa: !respondida
        ? null
        : situacao === 'REJEITADA'
          ? 'As câmeras mostram a ocorrência na unidade. A notificação fica mantida.'
          : null,
      dataResposta: respondida ? dataHoraIso(somarDias(enviada, 1)) : null,
    });
  }
});

let proximoId = notificacoes.length + 1;

const comoDTO = (n) => ({ ...n, podeSerContestada: n.status === 'PENDENTE' && hoje() <= n.prazoContestacao });

const responder = (res, status, corpo) => {
  res.writeHead(status, { 'Content-Type': 'application/json' });
  res.end(corpo === undefined ? '' : JSON.stringify(corpo));
};
const erro = (res, status, mensagem) => responder(res, status, { status, erro: mensagem });

async function lerCorpo(req) {
  let texto = '';
  for await (const pedaco of req) texto += pedaco;
  try {
    return texto ? JSON.parse(texto) : {};
  } catch {
    return null;
  }
}

const usuarioDoToken = (req) => {
  const m = (req.headers.authorization ?? '').match(/^Bearer mock-(\d+)$/);
  return m ? usuarios.find((u) => u.id === Number(m[1])) : undefined;
};

const filtrarNotificacoes = (q, base) =>
  base
    .filter(
      (n) =>
        (!q.get('status') || n.status === q.get('status')) &&
        (!q.get('tipo') || n.tipo === q.get('tipo')) &&
        (!q.get('unidadeId') || n.unidadeId === Number(q.get('unidadeId'))) &&
        (!q.get('emitidaDe') || n.dataEmissao.slice(0, 10) >= q.get('emitidaDe')) &&
        (!q.get('emitidaAte') || n.dataEmissao.slice(0, 10) <= q.get('emitidaAte')),
    )
    .sort((a, b) => b.dataEmissao.localeCompare(a.dataEmissao))
    .map(comoDTO);

const rotas = [
  ['POST', /^\/auth\/login$/, false, async (req, res) => {
    const corpo = (await lerCorpo(req)) ?? {};
    const u = usuarios.find((x) => x.email === String(corpo.email ?? '').toLowerCase() && x.senha === corpo.senha);
    if (!u) return erro(res, 401, 'E-mail ou senha inválidos');
    responder(res, 200, { token: `mock-${u.id}`, usuarioId: u.id, nome: u.nome, perfil: u.perfil });
  }],

  ['GET', /^\/unidades$/, 'ADMIN', (req, res) => responder(res, 200, unidades)],

  ['GET', /^\/notificacoes$/, 'ADMIN', (req, res, _m, url) => {
    responder(res, 200, filtrarNotificacoes(url.searchParams, notificacoes));
  }],

  ['GET', /^\/notificacoes\/(\d+)$/, 'ADMIN', (req, res, m) => {
    const n = notificacoes.find((x) => x.id === Number(m[1]));
    if (!n) return erro(res, 404, 'Notificação não encontrada');
    responder(res, 200, comoDTO(n));
  }],

  ['POST', /^\/notificacoes$/, 'ADMIN', async (req, res) => {
    const c = await lerCorpo(req);
    if (!c) return erro(res, 400, 'Corpo da requisição inválido');
    if (!c.unidadeId) return erro(res, 400, 'unidadeId: informe a unidade');
    if (!TIPOS.includes(c.tipo)) return erro(res, 400, 'tipo: informe o tipo de infração');
    if (!c.descricao?.trim()) return erro(res, 400, 'descricao: descreva o que aconteceu');
    if (!c.dataOcorrencia) return erro(res, 400, 'dataOcorrencia: informe a data da ocorrência');
    if (c.dataOcorrencia > hoje()) return erro(res, 400, 'dataOcorrencia: a data não pode estar no futuro');
    const unidade = unidades.find((u) => u.id === Number(c.unidadeId));
    if (!unidade) return erro(res, 404, 'Unidade não encontrada');
    const agora = new Date();
    const n = {
      id: proximoId++,
      unidadeId: unidade.id,
      unidadeIdentificacao: unidade.identificacao,
      proprietarioId: unidade.proprietarioId,
      tipo: c.tipo,
      descricao: c.descricao.trim(),
      dataOcorrencia: c.dataOcorrencia,
      dataEmissao: dataHoraIso(agora),
      prazoContestacao: dataIso(somarDias(agora, DIAS_PARA_CONTESTAR)),
      status: 'PENDENTE',
    };
    notificacoes.push(n);
    responder(res, 201, comoDTO(n));
  }],

  ['GET', /^\/proprietario\/notificacoes$/, 'PROPRIETARIO', (req, res, _m, url, usuario) => {
    const minhas = notificacoes.filter((n) => n.proprietarioId === usuario.id);
    responder(res, 200, filtrarNotificacoes(url.searchParams, minhas));
  }],

  ['GET', /^\/proprietario\/notificacoes\/(\d+)$/, 'PROPRIETARIO', (req, res, m, _url, usuario) => {
    const n = notificacoes.find((x) => x.id === Number(m[1]));
    if (!n) return erro(res, 404, 'Notificação não encontrada');
    if (n.proprietarioId !== usuario.id) return erro(res, 403, 'Esta notificação é de uma unidade que não é sua');
    responder(res, 200, comoDTO(n));
  }],

  ['GET', /^\/contestacoes$/, null, (req, res, _m, url, usuario) => {
    const id = Number(url.searchParams.get('notificacaoId'));
    const visiveis = contestacoes.filter(
      (c) => (usuario.perfil === 'ADMIN' || c.proprietarioId === usuario.id) && (!id || c.notificacaoId === id),
    );
    responder(res, 200, visiveis);
  }],

  ['GET', /^\/proprietario\/contestacoes$/, 'PROPRIETARIO', (req, res, _m, _url, usuario) => {
    responder(res, 200, contestacoes.filter((c) => c.proprietarioId === usuario.id));
  }],

  ['POST', /^\/contestacoes$/, 'PROPRIETARIO', async (req, res, _m, _url, usuario) => {
    const c = await lerCorpo(req);
    if (!c) return erro(res, 400, 'Corpo da requisição inválido');
    if (!c.notificacaoId) return erro(res, 400, 'notificacaoId: informe a notificação');
    if (!c.texto?.trim()) return erro(res, 400, 'texto: escreva o texto da contestação');
    const n = notificacoes.find((x) => x.id === Number(c.notificacaoId));
    if (!n) return erro(res, 404, 'Notificação não encontrada');
    if (n.proprietarioId !== usuario.id) return erro(res, 403, 'Esta notificação é de uma unidade que não é sua');
    if (contestacoes.some((x) => x.notificacaoId === n.id)) return erro(res, 409, 'Esta notificação já foi contestada');
    if (n.status !== 'PENDENTE') return erro(res, 409, `Só notificações pendentes podem ser contestadas (status atual: ${n.status})`);
    if (hoje() > n.prazoContestacao) return erro(res, 409, `O prazo para contestar terminou em ${n.prazoContestacao}`);
    const nova = {
      id: contestacoes.length + 1,
      notificacaoId: n.id,
      proprietarioId: usuario.id,
      texto: c.texto.trim(),
      status: 'AGUARDANDO_ANALISE',
      dataEnvio: dataHoraIso(new Date()),
      justificativa: null,
      dataResposta: null,
    };
    contestacoes.push(nova);
    n.status = 'CONTESTADA';
    responder(res, 201, nova);
  }],

  ['PUT', /^\/contestacoes\/(\d+)\/resposta$/, 'ADMIN', async (req, res, m) => {
    const c = contestacoes.find((x) => x.id === Number(m[1]));
    if (!c) return erro(res, 404, 'Contestação não encontrada');
    const corpo = await lerCorpo(req);
    if (!corpo || !['ACEITA', 'REJEITADA'].includes(corpo.decisao))
      return erro(res, 400, 'decisao: informe ACEITA ou REJEITADA');
    const justificativa = corpo.justificativa?.trim() || null;
    if (corpo.decisao === 'REJEITADA' && !justificativa)
      return erro(res, 400, 'justificativa: informe a justificativa para rejeitar');
    if (c.status !== 'AGUARDANDO_ANALISE') return erro(res, 409, `Esta contestação já foi respondida (${c.status})`);
    c.status = corpo.decisao;
    c.justificativa = justificativa;
    c.dataResposta = dataHoraIso(new Date());
    const n = notificacoes.find((x) => x.id === c.notificacaoId);
    if (n) n.status = 'ENCERRADA';
    responder(res, 200, c);
  }],
];

createServer(async (req, res) => {
  const url = new URL(req.url, `http://localhost:${PORTA}`);
  for (const [metodo, padrao, perfil, tratar] of rotas) {
    const m = url.pathname.match(padrao);
    if (!m || req.method !== metodo) continue;
    await new Promise((r) => setTimeout(r, 150));
    if (perfil !== false) {
      const usuario = usuarioDoToken(req);
      if (!usuario) return erro(res, 401, 'Token ausente');
      if (perfil && usuario.perfil !== perfil) return erro(res, 403, `Acesso negado para o perfil ${usuario.perfil}`);
      return tratar(req, res, m, url, usuario);
    }
    return tratar(req, res, m, url);
  }
  erro(res, 404, `Rota ${req.method} ${url.pathname} não existe no mock`);
}).listen(PORTA, () => {
  console.log(`Backend falso em http://localhost:${PORTA} (use com: npm run dev:mock)`);
});
