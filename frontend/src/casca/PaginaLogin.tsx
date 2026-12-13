import { useState, type FormEvent } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';

import { entrar } from '../api/auth';
import { comoErroApi } from '../api/cliente';
import { lerSessao, salvarSessao } from './sessao';

export function PaginaLogin() {
  const navegar = useNavigate();
  const voltarPara = (useLocation().state as { voltarPara?: string } | null)?.voltarPara;
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState<string | null>(null);
  const [entrando, setEntrando] = useState(false);

  if (lerSessao()) {
    return <Navigate to="/" replace />;
  }

  const enviar = async (evento: FormEvent) => {
    evento.preventDefault();
    setErro(null);
    setEntrando(true);
    try {
      const sessao = await entrar(email.trim(), senha);
      salvarSessao(sessao);
      navegar(voltarPara ?? '/', { replace: true });
    } catch (e) {
      setErro(comoErroApi(e).message);
      setEntrando(false);
    }
  };

  return (
    <main className="login">
      <div className="login__faixa">
        <p className="login__marca">MultaJá</p>
      </div>
      <form className="login__cartao" onSubmit={enviar}>
        <h1>Entrar</h1>
        <p className="login__sub">Entre com o seu e-mail do condomínio.</p>

        {erro && (
          <p className="login__erro" role="alert">
            {erro}
          </p>
        )}

        <label>
          E-mail
          <input type="email" autoComplete="username" value={email} onChange={(e) => setEmail(e.target.value)} required />
        </label>
        <label>
          Senha
          <input
            type="password"
            autoComplete="current-password"
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
            required
          />
        </label>
        <button type="submit" disabled={entrando}>
          {entrando ? 'Entrando…' : 'Entrar'}
        </button>

        {import.meta.env.DEV && (
          <p className="login__dica">
            Usuários do seed: admin@multaja.com / admin123, maria@multaja.com / maria123, joao@multaja.com / joao123
          </p>
        )}
      </form>
    </main>
  );
}
