import { useCallback, useEffect, useState } from 'react';

import { comoErroApi, type ErroApi } from '../api/cliente';

export interface Carregamento<T> {
  dados: T | null;
  erro: ErroApi | null;
  carregando: boolean;
  recarregar: () => void;
}

export function useCarregar<T>(carregar: () => Promise<T>, dependencias: readonly unknown[]): Carregamento<T> {
  const [estado, setEstado] = useState<Omit<Carregamento<T>, 'recarregar'>>({
    dados: null,
    erro: null,
    carregando: true,
  });
  const [versao, setVersao] = useState(0);

  useEffect(() => {
    let ativo = true;
    setEstado((anterior) => ({ ...anterior, carregando: true, erro: null }));
    carregar()
      .then((dados) => {
        if (ativo) setEstado({ dados, erro: null, carregando: false });
      })
      .catch((erro: unknown) => {
        if (ativo) setEstado({ dados: null, erro: comoErroApi(erro), carregando: false });
      });
    return () => {
      ativo = false;
    };
  }, [...dependencias, versao]);

  const recarregar = useCallback(() => setVersao((v) => v + 1), []);

  return { ...estado, recarregar };
}
