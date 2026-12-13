import { Link, useSearchParams } from 'react-router-dom';

import { listarNotificacoes } from '../../api/notificacoes';
import type { FiltroNotificacoes, StatusNotificacao, TipoInfracao } from '../../api/tipos';
import { caminhos } from '../caminhos';
import { AvisoErro } from '../componentes/AvisoErro';
import { EstadoVazio } from '../componentes/EstadoVazio';
import { FiltrosNotificacoes, type ValoresFiltro } from '../componentes/FiltrosNotificacoes';
import { IconeMais } from '../componentes/Icones';
import { StatusSelo } from '../componentes/StatusSelo';
import { formatarData } from '../formatos';
import { rotuloTipo } from '../rotulos';
import { useCarregar } from '../useCarregar';

export default function ListaNotificacoesPagina() {
  const [busca, setBusca] = useSearchParams();

  const valores: ValoresFiltro = {
    status: busca.get('status') ?? '',
    tipo: busca.get('tipo') ?? '',
    unidadeId: busca.get('unidadeId') ?? '',
    emitidaDe: busca.get('emitidaDe') ?? '',
    emitidaAte: busca.get('emitidaAte') ?? '',
  };

  const filtro: FiltroNotificacoes = {
    status: (valores.status || undefined) as StatusNotificacao | undefined,
    tipo: (valores.tipo || undefined) as TipoInfracao | undefined,
    unidadeId: valores.unidadeId || undefined,
    emitidaDe: valores.emitidaDe || undefined,
    emitidaAte: valores.emitidaAte || undefined,
  };

  const { dados, erro, carregando, recarregar } = useCarregar(() => listarNotificacoes(filtro), [busca.toString()]);

  const aplicarFiltros = (novos: ValoresFiltro) => {
    const nova = new URLSearchParams();
    Object.entries(novos).forEach(([chave, valor]) => {
      if (valor) nova.set(chave, valor);
    });
    setBusca(nova);
  };

  const vazia = dados !== null && dados.length === 0;
  const comFiltro = Object.values(valores).some((v) => v !== '');
  const abertas = dados?.filter((n) => n.status === 'CONTESTADA').length ?? 0;

  return (
    <section className="adm-pagina">
      <div className="adm-topo-lista">
        <FiltrosNotificacoes valores={valores} aoAplicar={aplicarFiltros} />
        <Link className="adm-botao adm-botao--primario adm-botao--criar" to={caminhos.nova()}>
          Registrar <IconeMais />
        </Link>
      </div>

      <header className="adm-contadores" aria-live="polite">
        <h1 className="adm-contador">
          {comFiltro ? 'Notificações filtradas' : 'Notificações'} <span className="adm-pilula">{dados?.length ?? 0}</span>
        </h1>
        <p className="adm-contador">
          Contestações abertas <span className="adm-pilula">{abertas}</span>
        </p>
      </header>

      {erro && <AvisoErro erro={erro} aoTentarDeNovo={recarregar} />}

      {vazia && (
        <EstadoVazio
          titulo={comFiltro ? 'Nenhuma notificação com esses filtros' : 'Você ainda não tem notificações registradas'}
          texto={
            comFiltro
              ? 'Mude ou limpe os filtros para ver outras notificações'
              : 'Registre notificações de infração para as unidades do condomínio'
          }
        />
      )}

      {dados && !vazia && (
        <div className="adm-tabela-rolagem">
          <table className="adm-tabela" aria-busy={carregando}>
            <thead>
              <tr>
                <th scope="col" className="adm-num">
                  Nº
                </th>
                <th scope="col">Unidade</th>
                <th scope="col" className="adm-coluna-motivo">
                  Tipo de infração
                </th>
                <th scope="col">Data da ocorrência</th>
                <th scope="col">Prazo para contestar</th>
                <th scope="col">Status</th>
                <th scope="col">Contestação aberta</th>
              </tr>
            </thead>
            <tbody>
              {dados.map((n) => (
                <tr key={n.id}>
                  <td className="adm-num">{n.id}</td>
                  <td className="adm-nowrap">{n.unidadeIdentificacao ?? `Unidade ${n.unidadeId}`}</td>
                  <td>
                    <Link to={caminhos.detalhe(n.id)} className="adm-link-forte">
                      {rotuloTipo[n.tipo]}
                    </Link>
                  </td>
                  <td className="adm-nowrap">{formatarData(n.dataOcorrencia)}</td>
                  <td className="adm-nowrap">{formatarData(n.prazoContestacao)}</td>
                  <td>
                    <StatusSelo status={n.status} />
                  </td>
                  <td>{n.status === 'CONTESTADA' ? <strong>Sim, aguardando resposta</strong> : 'Não'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {carregando && !dados && <p className="adm-carregando">Carregando notificações…</p>}
    </section>
  );
}
