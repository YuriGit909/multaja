import { Navigate, type RouteObject } from 'react-router-dom';

import { AreaAdmin } from './AreaAdmin';
import { caminhos } from './caminhos';
import DetalheNotificacaoPagina from './paginas/DetalheNotificacaoPagina';
import ListaNotificacoesPagina from './paginas/ListaNotificacoesPagina';
import NovaNotificacaoPagina from './paginas/NovaNotificacaoPagina';
import ResponderContestacaoPagina from './paginas/ResponderContestacaoPagina';

export const rotasAdmin: RouteObject[] = [
  {
    path: 'admin',
    element: <AreaAdmin />,
    children: [
      { index: true, element: <Navigate to={caminhos.lista()} replace /> },
      { path: 'notificacoes', element: <ListaNotificacoesPagina /> },
      { path: 'notificacoes/nova', element: <NovaNotificacaoPagina /> },
      { path: 'notificacoes/:id', element: <DetalheNotificacaoPagina /> },
      { path: 'notificacoes/:id/responder', element: <ResponderContestacaoPagina /> },
    ],
  },
];
