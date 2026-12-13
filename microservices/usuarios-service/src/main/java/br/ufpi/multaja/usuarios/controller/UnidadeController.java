package br.ufpi.multaja.usuarios.controller;

import br.ufpi.multaja.api.UnidadeDTO;
import br.ufpi.multaja.usuarios.service.UnidadeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class UnidadeController {

    private final UnidadeService unidadeService;

    public UnidadeController(UnidadeService unidadeService) {
        this.unidadeService = unidadeService;
    }

    @GetMapping("/unidades")
    public List<UnidadeDTO> listar() {
        return unidadeService.listarTodas();
    }

    @GetMapping("/unidades/{id}")
    public UnidadeDTO buscar(@PathVariable Long id) {
        return unidadeService.buscar(id);
    }

    @GetMapping("/usuarios/{id}/unidades")
    public List<UnidadeDTO> doProprietario(@PathVariable Long id) {
        return unidadeService.doProprietario(id);
    }
}
