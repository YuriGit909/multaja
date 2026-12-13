import type { ReactNode } from 'react';

import { IconePrancheta } from './Icones';

interface Props {
  titulo: string;
  texto: string;
  children?: ReactNode;
}

export function EstadoVazio({ titulo, texto, children }: Props) {
  return (
    <div className="adm-vazio">
      <IconePrancheta className="adm-vazio__icone" />
      <p className="adm-vazio__titulo">{titulo}</p>
      <p className="adm-vazio__texto">{texto}</p>
      {children}
    </div>
  );
}
