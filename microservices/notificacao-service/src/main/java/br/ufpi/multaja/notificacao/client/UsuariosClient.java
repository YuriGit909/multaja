package br.ufpi.multaja.notificacao.client;

import br.ufpi.multaja.api.UnidadeDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "usuarios-service")
public interface UsuariosClient {

    @GetMapping("/unidades/{id}")
    UnidadeDTO buscarUnidade(@PathVariable("id") Long id);

    @GetMapping("/usuarios/{id}/unidades")
    List<UnidadeDTO> unidadesDoProprietario(@PathVariable("id") Long proprietarioId);
}
