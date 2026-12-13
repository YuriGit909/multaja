import { useState, type FormEvent, type ReactNode } from 'react';
import { Link, useNavigate } from 'react-router-dom';

import { comoErroApi, type ErroApi } from '../../api/cliente';
import { registrarNotificacao } from '../../api/notificacoes';
import type { TipoInfracao } from '../../api/tipos';
import { listarUnidades } from '../../api/unidades';
import { caminhos } from '../caminhos';
import { AvisoErro } from '../componentes/AvisoErro';
import { hojeIso } from '../formatos';
import { rotuloTipo, todosOsTipos } from '../rotulos';
import { useCarregar } from '../useCarregar';

interface Formulario {
  unidadeId: string;
  tipo: TipoInfracao | '';
  descricao: string;
  dataOcorrencia: string;
}

type Erros = Partial<Record<keyof Formulario, string>>;

const MAX_DESCRICAO = 2000;
const CAMPOS: (keyof Formulario)[] = ['unidadeId', 'tipo', 'descricao', 'dataOcorrencia'];

function validar(f: Formulario, hoje: string): Erros {
  const erros: Erros = {};
  if (!f.unidadeId) erros.unidadeId = 'Escolha a unidade.';
  if (!f.tipo) erros.tipo = 'Escolha o tipo de infração.';
  if (!f.descricao.trim()) erros.descricao = 'Descreva o que aconteceu.';
  else if (f.descricao.length > MAX_DESCRICAO) erros.descricao = `Use no máximo ${MAX_DESCRICAO} caracteres.`;
  if (!f.dataOcorrencia) erros.dataOcorrencia = 'Informe a data da ocorrência.';
  else if (f.dataOcorrencia > hoje) erros.dataOcorrencia = 'A data não pode estar no futuro.';
  return erros;
}

function erroDeCampo(erro: ErroApi): Erros | null {
  const separador = erro.message.indexOf(': ');
  if (erro.status !== 400 || separador < 0) return null;
  const campo = erro.message.slice(0, separador) as keyof Formulario;
  return CAMPOS.includes(campo) ? { [campo]: erro.message.slice(separador + 2) } : null;
}

export default function NovaNotificacaoPagina() {
  const navegar = useNavigate();
  const hoje = hojeIso();
  const [form, setForm] = useState<Formulario>({ unidadeId: '', tipo: '', descricao: '', dataOcorrencia: hoje });
  const [erros, setErros] = useState<Erros>({});
  const [erroGeral, setErroGeral] = useState<ErroApi | null>(null);
  const [enviando, setEnviando] = useState(false);

  const unidades = useCarregar(() => listarUnidades(), []);
  const semListaDeUnidades = unidades.erro !== null;

  const alterar = <K extends keyof Formulario>(campo: K, valor: Formulario[K]) => {
    setForm((atual) => ({ ...atual, [campo]: valor }));
    setErros((atuais) => ({ ...atuais, [campo]: undefined }));
  };

  const enviar = async (evento: FormEvent) => {
    evento.preventDefault();
    setErroGeral(null);
    const encontrados = validar(form, hoje);
    setErros(encontrados);
    if (Object.keys(encontrados).length > 0 || !form.tipo) return;

    setEnviando(true);
    try {
      const criada = await registrarNotificacao({
        unidadeId: Number(form.unidadeId),
        tipo: form.tipo,
        descricao: form.descricao.trim(),
        dataOcorrencia: form.dataOcorrencia,
      });
      navegar(caminhos.detalhe(criada.id), { state: { aviso: 'Notificação registrada.' } });
    } catch (e) {
      const erro = comoErroApi(e);
      const porCampo = erroDeCampo(erro);
      if (porCampo) setErros(porCampo);
      else setErroGeral(erro);
      setEnviando(false);
    }
  };

  return (
    <section className="adm-pagina adm-pagina--estreita">
      <Link to={caminhos.lista()} className="adm-voltar">
        Voltar para a lista
      </Link>
      <header className="adm-cabecalho">
        <h1>Registrar notificação</h1>
      </header>

      {erroGeral && <AvisoErro erro={erroGeral} />}

      <form className="adm-formulario" onSubmit={enviar} noValidate>
        <Campo id="unidadeId" rotulo="Unidade" erro={erros.unidadeId}
          ajuda={semListaDeUnidades ? `A lista de unidades não carregou: ${unidades.erro?.message} Digite o número da unidade.` : undefined}>
          {semListaDeUnidades ? (
            <input id="unidadeId" type="number" min={1} inputMode="numeric" value={form.unidadeId}
              onChange={(e) => alterar('unidadeId', e.target.value)} aria-invalid={!!erros.unidadeId} />
          ) : (
            <select id="unidadeId" value={form.unidadeId} disabled={unidades.carregando}
              onChange={(e) => alterar('unidadeId', e.target.value)} aria-invalid={!!erros.unidadeId}>
              <option value="">{unidades.carregando ? 'Carregando unidades…' : 'Escolha a unidade'}</option>
              {unidades.dados?.map((u) => (
                <option key={u.id} value={u.id}>
                  {u.identificacao}
                </option>
              ))}
            </select>
          )}
        </Campo>

        <Campo id="tipo" rotulo="Tipo de infração" erro={erros.tipo}>
          <select id="tipo" value={form.tipo} onChange={(e) => alterar('tipo', e.target.value as TipoInfracao | '')}
            aria-invalid={!!erros.tipo}>
            <option value="">Escolha o tipo</option>
            {todosOsTipos.map((t) => (
              <option key={t} value={t}>
                {rotuloTipo[t]}
              </option>
            ))}
          </select>
        </Campo>

        <Campo id="descricao" rotulo="Descrição detalhada" erro={erros.descricao}
          ajuda={`O proprietário vai ler este texto. ${form.descricao.length}/${MAX_DESCRICAO}`}>
          <textarea id="descricao" rows={5} maxLength={MAX_DESCRICAO} value={form.descricao}
            placeholder="Ex.: Som alto no apartamento até 1h da manhã de sábado, registrado pela portaria."
            onChange={(e) => alterar('descricao', e.target.value)} aria-invalid={!!erros.descricao} />
        </Campo>

        <Campo id="dataOcorrencia" rotulo="Data da ocorrência" erro={erros.dataOcorrencia}>
          <input id="dataOcorrencia" type="date" max={hoje} value={form.dataOcorrencia}
            onChange={(e) => alterar('dataOcorrencia', e.target.value)} aria-invalid={!!erros.dataOcorrencia} />
        </Campo>

        <p className="adm-nota">
          A notificação começa como Pendente. O proprietário terá 5 dias corridos, a partir de hoje, para contestar.
        </p>

        <div className="adm-acoes">
          <button type="submit" className="adm-botao adm-botao--primario" disabled={enviando}>
            {enviando ? 'Registrando…' : 'Registrar notificação'}
          </button>
          <Link to={caminhos.lista()} className="adm-botao adm-botao--discreto">
            Cancelar
          </Link>
        </div>
      </form>
    </section>
  );
}

interface CampoProps {
  id: string;
  rotulo: string;
  erro?: string;
  ajuda?: string;
  children: ReactNode;
}

function Campo({ id, rotulo, erro, ajuda, children }: CampoProps) {
  return (
    <div className={`adm-campo${erro ? ' adm-campo--erro' : ''}`}>
      <label htmlFor={id}>{rotulo}</label>
      {children}
      {erro ? <p className="adm-campo__erro">{erro}</p> : ajuda && <p className="adm-campo__ajuda">{ajuda}</p>}
    </div>
  );
}
