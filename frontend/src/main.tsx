import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';

import App from './App';
import { configurarCliente } from './api/cliente';
import { lerSessao } from './casca/sessao';
import { sair } from './casca/Casca';
import './estilos.css';

configurarCliente({
  obterToken: () => lerSessao()?.token ?? null,
  aoNaoAutenticado: () => {
    if (window.location.pathname !== '/login') sair();
  },
});

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
