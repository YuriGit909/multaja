package br.ufpi.multaja.usuarios.controller;

import br.ufpi.multaja.api.LoginRequest;
import br.ufpi.multaja.api.LoginResponse;
import br.ufpi.multaja.usuarios.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest requisicao) {
        return authService.login(requisicao);
    }
}
