import { Link, useSearchParams } from 'react-router-dom';

import { listarMinhasNotificacoes } from '../../api/notificacoes';
import type { StatusNotificacao } from '../../api/tipos';
import { AvisoErro } from '../../admin/componentes/AvisoErro';
import { EstadoVazio } from '../../admin/componentes/EstadoVazio';
import { StatusSelo } from '../../admin/componentes/StatusSelo';
import { formatarData, quandoAcaba } from '../../admin/formatos';
import { rotuloStatus, rotuloTipo, todosOsStatus } from '../../admin/rotulos';
import { useCarregar } from '../../admin/useCarregar';
import { caminhosProprietario } from '../caminhos';

export default function MinhasNotificacoesPagina() {
  const [busca, setBusca] = useSearchParams();
  const status = (busca.get('status') || undefined) as StatusNotificacao | undefined;

  const { dados, erro, carregando, recarregar } = useCarregar(() => listarMinhasNotificacoes(status), [status]);

  const filtrar = (novo: string) => setBusca(novo ? { status: novo } : {});
  const vazia = dados !== null && dados.length === 0;
  const contestaveis = dados?.filter((n) => n.podeSerContestada).length ?? 0;

  return (
    <section className="adm-pagina">
      <div className="adm-topo-lista">
        <form className="adm-filtros" aria-label="Filtrar minhas notificações" onSubmit={(e) => e.preventDefault()}>
          <label>
            Status
            <select value={status ?? ''} onChange={(e) => filtrar(e.target.value)}>
              <option value="">Todos</option>
              {todosOsStatus.map((s) => (
                <option key={s} value={s}>
                  {rotuloStatus[s]}
                </option>
              ))}
            </select>
          </label>
        </form>
      </div>

      <header className="adm-contadores" aria-live="polite">
        <h1 className="adm-contador">
          Minhas notificações <span className="adm-pilula">{dados?.length ?? 0}</span>
        </h1>
        <p className="adm-contador">
          Podem ser contestadas <span className="adm-pilula">{contestaveis}</span>
        </p>
      </header>

      {erro && <AvisoErro erro={erro} aoTentarDeNovo={recarregar} />}
      {carregando && !dados && <p className="adm-carregando">Carregando notificações…</p>}

      {vazia && (
        <EstadoVazio
          titulo={status ? 'Nenhuma notificação com esse status' : 'Você não tem notificações'}
          texto={
            status
              ? 'Escolha outro status para ver as demais'
              : 'Quando o condomínio registrar uma notificação para a sua unidade, ela aparece aqui'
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
                <th scope="col">Tipo de infração</th>
                <th scope="col">Data da ocorrência</th>
                <th scope="col" className="adm-coluna-motivo">
                  Descrição
                </th>
                <th scope="col">Status</th>
                <th scope="col">Contestar</th>
              </tr>
            </thead>
            <tbody>
              {dados.map((n) => (
                <tr key={n.id}>
                  <td className="adm-num">{n.id}</td>
                  <td className="adm-nowrap">{n.unidadeIdentificacao ?? `Unidade ${n.unidadeId}`}</td>
                  <td>
                    <Link to={caminhosProprietario.detalhe(n.id)} className="adm-link-forte">
                      {rotuloTipo[n.tipo]}
                    </Link>
                  </td>
                  <td className="adm-nowrap">{formatarData(n.dataOcorrencia)}</td>
                  <td>{n.descricao}</td>
                  <td>
                    <StatusSelo status={n.status} />
                  </td>
                  <td>
                    {n.podeSerContestada ? (
                      <Link to={caminhosProprietario.detalhe(n.id)} className="adm-link-forte">
                        Contestar · {quandoAcaba(n.prazoContestacao)}
                      </Link>
                    ) : (
                      '—'
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
