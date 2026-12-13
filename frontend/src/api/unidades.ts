import { requisitar } from './cliente';
import type { Unidade } from './tipos';

export function listarUnidades(): Promise<Unidade[]> {
  return requisitar('/unidades');
}
