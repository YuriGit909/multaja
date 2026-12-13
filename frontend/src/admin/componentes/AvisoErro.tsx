import type { ErroApi } from '../../api/cliente';

interface Props {
  erro: ErroApi;
  aoTentarDeNovo?: () => void;
}

export function AvisoErro({ erro, aoTentarDeNovo }: Props) {
  return (
    <div className="adm-aviso adm-aviso--erro" role="alert">
      <p>{erro.message}</p>
      {aoTentarDeNovo && (
        <button type="button" className="adm-botao adm-botao--discreto" onClick={aoTentarDeNovo}>
          Tentar de novo
        </button>
      )}
    </div>
  );
}
