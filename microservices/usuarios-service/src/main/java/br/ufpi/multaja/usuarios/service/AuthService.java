package br.ufpi.multaja.usuarios.service;

import br.ufpi.multaja.api.LoginRequest;
import br.ufpi.multaja.api.LoginResponse;
import br.ufpi.multaja.usuarios.domain.Usuario;
import br.ufpi.multaja.usuarios.repository.UsuarioRepository;
import br.ufpi.multaja.util.Excecoes;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Login com e-mail e senha
@Service
public class AuthService {
    private static final String CREDENCIAIS_INVALIDAS = "E-mail ou senha inválidos";
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwtService) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest requisicao) {
        if (requisicao == null || requisicao.email() == null || requisicao.senha() == null) {
            throw new Excecoes.NaoAutorizado(CREDENCIAIS_INVALIDAS);
        }

        Usuario usuario = usuarios.findByEmail(requisicao.email().trim().toLowerCase())
                .filter(u -> encoder.matches(requisicao.senha(), u.getSenhaHash()))
                .orElseThrow(() -> new Excecoes.NaoAutorizado(CREDENCIAIS_INVALIDAS));

        return new LoginResponse(
                jwtService.gerarToken(usuario),
                usuario.getId(),
                usuario.getNome(),
                usuario.getPerfil());
    }
}
