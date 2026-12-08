package br.ufpi.multaja.usuarios.config;

import br.ufpi.multaja.api.Perfil;
import br.ufpi.multaja.usuarios.domain.Unidade;
import br.ufpi.multaja.usuarios.domain.Usuario;
import br.ufpi.multaja.usuarios.repository.UnidadeRepository;
import br.ufpi.multaja.usuarios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private final UsuarioRepository usuarios;
    private final UnidadeRepository unidades;
    private final PasswordEncoder encoder;

    public DataSeeder(UsuarioRepository usuarios, UnidadeRepository unidades, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.unidades = unidades;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (usuarios.count() > 0) {
            return; // já populado
        }

        usuarios.save(new Usuario("Síndico", "admin@multaja.com", encoder.encode("admin123"), Perfil.ADMIN));
        Usuario maria = usuarios.save(
                new Usuario("Maria Souza", "maria@multaja.com", encoder.encode("maria123"), Perfil.PROPRIETARIO));
        Usuario joao = usuarios.save(
                new Usuario("João Lima", "joao@multaja.com", encoder.encode("joao123"), Perfil.PROPRIETARIO));

        unidades.saveAll(List.of(
                new Unidade("Bloco A - 101", maria),
                new Unidade("Bloco A - 102", maria),
                new Unidade("Bloco B - 201", joao)));

        log.info("Seed criado: 3 usuários e 3 unidades");
    }
}
