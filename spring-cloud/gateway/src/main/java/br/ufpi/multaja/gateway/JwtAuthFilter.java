package br.ufpi.multaja.gateway;

import br.ufpi.multaja.api.Headers;
import br.ufpi.multaja.api.Perfil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private final SecretKey chave;

    public JwtAuthFilter(@Value("${multaja.jwt.secret}") String segredo) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest original = exchange.getRequest();
        String caminho = original.getPath().value();
        HttpMethod metodo = original.getMethod();

        ServerHttpRequest.Builder builder = original.mutate().headers(h -> {
            h.remove(Headers.USUARIO_ID);
            h.remove(Headers.PERFIL);
        });

        if (caminho.startsWith("/auth/")) {
            return chain.filter(exchange.mutate().request(builder.build()).build());
        }

        String autorizacao = original.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (autorizacao == null || !autorizacao.startsWith("Bearer ")) {
            return erro(exchange, HttpStatus.UNAUTHORIZED, "Token ausente");
        }

        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(chave)
                    .build()
                    .parseSignedClaims(autorizacao.substring(7))
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return erro(exchange, HttpStatus.UNAUTHORIZED, "Token inválido ou expirado");
        }

        String perfil = claims.get("perfil", String.class);
        String perfilExigido = perfilExigido(caminho, metodo);
        if (perfilExigido != null && !perfilExigido.equals(perfil)) {
            return erro(exchange, HttpStatus.FORBIDDEN, "Acesso negado para o perfil " + perfil);
        }

        ServerHttpRequest requisicao = builder
                .header(Headers.USUARIO_ID, claims.getSubject())
                .header(Headers.PERFIL, perfil)
                .build();
        return chain.filter(exchange.mutate().request(requisicao).build());
    }

    private String perfilExigido(String caminho, HttpMethod metodo) {
        String admin = Perfil.ADMIN.name();
        String proprietario = Perfil.PROPRIETARIO.name();
        if (caminho.startsWith("/proprietario/")) {
            return proprietario;
        }
        if (caminho.equals("/notificacoes") || caminho.startsWith("/notificacoes/")) {
            return admin;
        }
        if (caminho.equals("/unidades") || caminho.startsWith("/unidades/")) {
            return admin; // lista de unidades do formulário
        }
        if (caminho.matches("/contestacoes/[^/]+/resposta")) {
            return admin;
        }
        if (caminho.equals("/contestacoes") && HttpMethod.POST.equals(metodo)) {
            return proprietario;
        }
        return null;
    }

    private Mono<Void> erro(ServerWebExchange exchange, HttpStatus status, String mensagem) {
        ServerHttpResponse resposta = exchange.getResponse();
        resposta.setStatusCode(status);
        resposta.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String json = "{\"status\":" + status.value() + ",\"erro\":\"" + mensagem.replace("\"", "'") + "\"}";
        DataBuffer corpo = resposta.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return resposta.writeWith(Mono.just(corpo));
    }

    @Override
    public int getOrder() {
        return -1; // roda antes do roteamento
    }
}
