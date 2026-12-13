import { useEffect, useState, type FormEvent } from 'react';

import { listarUnidades } from '../../api/unidades';
import { rotuloStatus, rotuloTipo, todosOsStatus, todosOsTipos } from '../rotulos';
import { useCarregar } from '../useCarregar';

export interface ValoresFiltro {
  status: string;
  tipo: string;
  unidadeId: string;
  emitidaDe: string;
  emitidaAte: string;
}

export const filtroVazio: ValoresFiltro = { status: '', tipo: '', unidadeId: '', emitidaDe: '', emitidaAte: '' };

interface Props {
  valores: ValoresFiltro;
  aoAplicar: (valores: ValoresFiltro) => void;
}

export function FiltrosNotificacoes({ valores, aoAplicar }: Props) {
  const [rascunho, setRascunho] = useState(valores);
  const unidades = useCarregar(() => listarUnidades(), []);

  const chave = JSON.stringify(valores);
  useEffect(() => setRascunho(valores), [chave]);

  const alterar = (campo: keyof ValoresFiltro, valor: string) =>
    setRascunho((atual) => ({ ...atual, [campo]: valor }));

  const enviar = (evento: FormEvent) => {
    evento.preventDefault();
    aoAplicar(rascunho);
  };

  const temFiltro = Object.values(valores).some((v) => v !== '');

  return (
    <form className="adm-filtros" onSubmit={enviar} aria-label="Filtrar notificações">
      <label>
        Status
        <select value={rascunho.status} onChange={(e) => alterar('status', e.target.value)}>
          <option value="">Todos</option>
          {todosOsStatus.map((s) => (
            <option key={s} value={s}>
              {rotuloStatus[s]}
            </option>
          ))}
        </select>
      </label>
      <label>
        Tipo de infração
        <select value={rascunho.tipo} onChange={(e) => alterar('tipo', e.target.value)}>
          <option value="">Todos</option>
          {todosOsTipos.map((t) => (
            <option key={t} value={t}>
              {rotuloTipo[t]}
            </option>
          ))}
        </select>
      </label>
      <label>
        Unidade
        {unidades.erro ? (
          <input
            type="number"
            min={1}
            inputMode="numeric"
            placeholder="nº interno"
            value={rascunho.unidadeId}
            onChange={(e) => alterar('unidadeId', e.target.value)}
          />
        ) : (
          <select value={rascunho.unidadeId} onChange={(e) => alterar('unidadeId', e.target.value)}>
            <option value="">Todas</option>
            {unidades.dados?.map((u) => (
              <option key={u.id} value={String(u.id)}>
                {u.identificacao}
              </option>
            ))}
          </select>
        )}
      </label>
      <label>
        Emitida de
        <input type="date" value={rascunho.emitidaDe} onChange={(e) => alterar('emitidaDe', e.target.value)} />
      </label>
      <label>
        até
        <input type="date" value={rascunho.emitidaAte} onChange={(e) => alterar('emitidaAte', e.target.value)} />
      </label>
      <div className="adm-filtros__acoes">
        <button type="submit" className="adm-botao">
          Filtrar
        </button>
        {temFiltro && (
          <button type="button" className="adm-botao adm-botao--discreto" onClick={() => aoAplicar(filtroVazio)}>
            Limpar filtros
          </button>
        )}
      </div>
    </form>
  );
}
