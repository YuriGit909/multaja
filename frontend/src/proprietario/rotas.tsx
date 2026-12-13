import { Navigate, type RouteObject } from 'react-router-dom';

import { AreaProprietario } from './AreaProprietario';
import { caminhosProprietario } from './caminhos';
import MinhaNotificacaoPagina from './paginas/MinhaNotificacaoPagina';
import MinhasNotificacoesPagina from './paginas/MinhasNotificacoesPagina';

export const rotasProprietario: RouteObject[] = [
  {
    path: 'proprietario',
    element: <AreaProprietario />,
    children: [
      { index: true, element: <Navigate to={caminhosProprietario.lista()} replace /> },
      { path: 'notificacoes', element: <MinhasNotificacoesPagina /> },
      { path: 'notificacoes/:id', element: <MinhaNotificacaoPagina /> },
    ],
  },
];
