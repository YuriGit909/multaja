import { createBrowserRouter, RouterProvider } from 'react-router-dom';

import { rotasAdmin } from './admin/rotas';
import { Casca, Inicio, SomentePerfil } from './casca/Casca';
import { PaginaLogin } from './casca/PaginaLogin';
import { rotasProprietario } from './proprietario/rotas';

const roteador = createBrowserRouter([
  { path: '/login', element: <PaginaLogin /> },
  {
    path: '/',
    element: <Casca />,
    children: [
      { index: true, element: <Inicio /> },
      { element: <SomentePerfil perfil="ADMIN" />, children: rotasAdmin },
      { element: <SomentePerfil perfil="PROPRIETARIO" />, children: rotasProprietario },
      { path: '*', element: <Inicio /> },
    ],
  },
]);

export default function App() {
  return <RouterProvider router={roteador} />;
}
