import { Navigate, Outlet, useLocation } from 'react-router-dom';

import type { Perfil } from '../api/tipos';
import { apagarSessao, lerSessao } from './sessao';

export function sair(): void {
  apagarSessao();
  window.location.assign('/login');
}

export function Casca() {
  const sessao = lerSessao();
  const local = useLocation();
  if (!sessao) {
    return <Navigate to="/login" replace state={{ voltarPara: local.pathname + local.search }} />;
  }
  return (
    <div className="casca">
      <header className="casca__topo">
        <div className="casca__barra">
          <span className="casca__area">{sessao.perfil === 'ADMIN' ? 'Administração' : 'Proprietário'}</span>
          <span className="casca__usuario">{sessao.nome}</span>
          <button type="button" className="casca__sair" onClick={sair}>
            Sair
          </button>
        </div>
        <p className="casca__marca">MultaJá</p>
      </header>
      <main>
        <Outlet />
      </main>
    </div>
  );
}

export function SomentePerfil({ perfil }: { perfil: Perfil }) {
  const sessao = lerSessao();
  if (sessao?.perfil !== perfil) {
    return (
      <p className="casca__aviso">
        Esta área é do perfil {perfil}. Você entrou como {sessao?.perfil ?? 'visitante'}.
      </p>
    );
  }
  return <Outlet />;
}

export function Inicio() {
  const sessao = lerSessao();
  return <Navigate to={sessao?.perfil === 'ADMIN' ? '/admin/notificacoes' : '/proprietario/notificacoes'} replace />;
}
