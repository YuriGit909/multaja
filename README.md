# MultaJá — microsserviços com Spring Boot e Spring Cloud

Sistema de notificações de infração de condomínio, em microsserviços, seguindo o modelo das aulas:
Spring Boot, Gradle multi-project, Docker Compose, PostgreSQL por serviço, Spring Cloud Gateway,
Eureka, OpenFeign e Resilience4j.

## Pré-requisitos

- JDK 17 ou mais novo (`java -version`)
- Docker com Docker Compose (`docker compose version`)
- Postman (para testar)
- Node 20.19+ ou 22.12+ (só para as telas em `frontend/`)

## Como rodar

```bash
./gradlew build                  # compila tudo e gera os JARs (no Windows: gradlew.bat build)
docker compose up --build        # sobe os 8 containers
```

Espere uns 30 a 60 segundos: os serviços precisam se registrar no Eureka antes de o Gateway
conseguir encontrá-los. Até lá, o Gateway pode responder 503.

- Painel do Eureka: http://localhost:8761 — devem aparecer USUARIOS-SERVICE, NOTIFICACAO-SERVICE,
  CONTESTACAO-SERVICE e GATEWAY.
- Toda chamada da aplicação passa pelo Gateway: http://localhost:8080

Para parar: `Ctrl+C` e depois `docker compose down`. Para apagar também os dados dos bancos:
`docker compose down -v`.

Depois de mudar código Java, rode `./gradlew build` de novo antes do `docker compose up --build`.

## Como testar

Importe `postman/MultaJa.postman_collection.json` no Postman e rode as requisições na ordem
(ou a coleção inteira com o Runner). Os logins salvam os tokens automaticamente.

Usuários do seed:

| E-mail | Senha | Perfil | Unidades |
|---|---|---|---|
| admin@multaja.com | admin123 | ADMIN | — |
| maria@multaja.com | maria123 | PROPRIETARIO | Bloco A - 101, Bloco A - 102 |
| joao@multaja.com | joao123 | PROPRIETARIO | Bloco B - 201 |

### Telas

Com o `docker compose up` rodando:

```bash
cd frontend
npm install
npm run dev        # http://localhost:5173 (entre com admin@multaja.com / admin123)
```

Detalhes em `frontend/README.md`.

## Estrutura

```
api/                         contratos compartilhados: enums, DTOs, nomes dos headers
util/                        tratamento global de erros (formato ErroDTO) e exceções prontas
spring-cloud/eureka-server   service discovery (:8761)              — Pessoa 1
spring-cloud/gateway         porta única + validação do JWT (:8080)  — Pessoa 1
microservices/usuarios-service     login, JWT, usuários, unidades (:8081)  — Pessoa 1
microservices/notificacao-service  notificações (:8082)                    — Pessoa 2
microservices/contestacao-service  contestações (:8083)                    — Pessoa 3
docker-compose.yml           sobe tudo
postman/                     coleção de testes
frontend/                    telas (React + TypeScript): admin da Pessoa 2, login provisório
```

Cada microsserviço segue as camadas: `controller` → `service` → `repository` → `domain` (entidades).

## Contrato do grupo (não mude sem combinar)

### Rotas do Gateway

| Caminho | Vai para | Quem pode acessar |
|---|---|---|
| `/auth/**` | usuarios-service | qualquer um (sem token) |
| `/unidades/**` | usuarios-service | ADMIN |
| `/notificacoes/**` | notificacao-service | ADMIN |
| `/proprietario/notificacoes/**` | notificacao-service | PROPRIETARIO |
| `POST /contestacoes` | contestacao-service | PROPRIETARIO |
| `/contestacoes/{id}/resposta` | contestacao-service | ADMIN |
| demais `/contestacoes/**` | contestacao-service | qualquer usuário logado |

As regras de perfil ficam em `spring-cloud/gateway/.../JwtAuthFilter.java`.

### Identidade do usuário

O Gateway valida o JWT e repassa dois headers para o serviço de destino:

- `X-User-Id`: id do usuário logado
- `X-User-Perfil`: `ADMIN` ou `PROPRIETARIO`

Nos controllers, leia assim (constantes em `br.ufpi.multaja.api.Headers`):

```java
@GetMapping("/proprietario/notificacoes")
public List<NotificacaoDTO> minhas(@RequestHeader(Headers.USUARIO_ID) Long usuarioId) { ... }
```

Nunca receba o id do usuário pela URL ou pelo corpo: use sempre o header.

### Erros

Lance as exceções de `br.ufpi.multaja.util.Excecoes` e o `GlobalExceptionHandler` devolve
`{"status": 409, "erro": "mensagem"}`:

| Exceção | Status | Quando usar |
|---|---|---|
| `RequisicaoInvalida` | 400 | dado obrigatório faltando |
| `NaoAutorizado` | 401 | login inválido |
| `AcessoNegado` | 403 | notificação de outra unidade |
| `NaoEncontrado` | 404 | id que não existe |
| `RegraNegocio` | 409 | prazo expirado, segunda contestação, status errado |

### Status (em `br.ufpi.multaja.api`)

- `StatusNotificacao`: `PENDENTE`, `CONTESTADA`, `ENCERRADA`
- `StatusContestacao`: `AGUARDANDO_ANALISE`, `ACEITA`, `REJEITADA`

Transições da notificação (conferidas no notificacao-service; fora disso → 409):

| De | Para | Quando |
|---|---|---|
| `PENDENTE` | `CONTESTADA` | o proprietário contestou dentro dos 5 dias |
| `CONTESTADA` | `ENCERRADA` | o admin respondeu a contestação (aceita ou rejeitada) |
| `CONTESTADA` | `PENDENTE` | a Pessoa 3 desfaz a contestação porque algo falhou do lado dela |
| `PENDENTE` | `ENCERRADA` | prazo vencido sem contestação (opcional, desligado por padrão) |

### Endpoints internos do usuarios-service (para Feign)

Chamados direto entre serviços, sem passar pelo Gateway:

- `GET /unidades/{id}` → `UnidadeDTO(id, identificacao, proprietarioId)`
- `GET /usuarios/{id}/unidades` → lista de `UnidadeDTO` do proprietário

O notificacao-service já tem o cliente pronto: `client/UsuariosClient.java`.

### Endpoints do notificacao-service (Pessoa 2)

Pelo Gateway:

| Método e caminho | Perfil | Requisito |
|---|---|---|
| `POST /notificacoes` | ADMIN | RF-A02 registrar (201) |
| `GET /notificacoes?status=&tipo=&unidadeId=&emitidaDe=&emitidaAte=` | ADMIN | RF-A03 listar com filtros |
| `GET /notificacoes/{id}` | ADMIN | RF-A04 detalhar |
| `GET /proprietario/notificacoes?status=` | PROPRIETARIO | RF-P02 minhas notificações |
| `GET /proprietario/notificacoes/{id}` | PROPRIETARIO | detalhe de uma notificação minha (403 se for de outro) |

Corpo do `POST /notificacoes`:

```json
{"unidadeId": 1, "tipo": "MULTA", "motivo": "Barulho após as 22h",
 "descricao": "Som alto na madrugada de sábado.", "valor": 150.00, "dataOcorrencia": "2026-12-05"}
```

`tipo`: `ADVERTENCIA` (sem valor) ou `MULTA` (valor obrigatório). A resposta é um `NotificacaoDTO`
(em `br.ufpi.multaja.api`), com `prazoContestacao` (emissão + 5 dias corridos) e `podeSerContestada`.

### Endpoints internos do notificacao-service (para a Pessoa 3)

Chamados direto pelo contestacao-service via Feign. O Gateway não tem rota para `/internal/**`,
então eles não são alcançáveis de fora:

- `GET /internal/notificacoes/{id}` → `NotificacaoDTO` (404 se não existir)
- `PUT /internal/notificacoes/{id}/status` com `AlterarStatusRequest` `{"novoStatus": "CONTESTADA"}`
  → `NotificacaoDTO` atualizado; 409 se a transição não for permitida ou o prazo já passou.
  Pedir o status que ela já tem devolve 200 (pode repetir depois de um timeout).

Cliente Feign pronto para copiar no contestacao-service:

```java
@FeignClient(name = "notificacao-service")
public interface NotificacaoClient {

    @GetMapping("/internal/notificacoes/{id}")
    NotificacaoDTO buscar(@PathVariable("id") Long id);

    @PutMapping("/internal/notificacoes/{id}/status")   // PUT: o cliente padrão do Feign não aceita PATCH
    NotificacaoDTO alterarStatus(@PathVariable("id") Long id, @RequestBody AlterarStatusRequest corpo);
}
```

Fluxo de contestação (RF-P03): `buscar` → validar `proprietarioId == X-User-Id` e `podeSerContestada`
→ salvar a contestação → `alterarStatus(CONTESTADA)`; no fallback do `@CircuitBreaker`, desfazer a
contestação salva. Ao responder (RF-A05): salvar `ACEITA`/`REJEITADA` → `alterarStatus(ENCERRADA)`.

As telas do admin (Pessoa 2) esperam do contestacao-service, pelo Gateway (proposta, combinar):

- `GET /contestacoes?notificacaoId={id}` → lista com `id, notificacaoId, proprietarioId, justificativa,
  status, dataCriacao, resposta, dataResposta`
- `PUT /contestacoes/{id}/resposta` com `{"decisao": "ACEITA" | "REJEITADA", "resposta": "..."}`

## O que cada pessoa faz a partir daqui

**Pessoa 1 (infraestrutura e usuários):** já entregue neste esqueleto: Eureka, Gateway com JWT,
usuarios-service com login (RF-A01, RF-P01), seed e unidades, docker-compose e Postman.
Próximos passos: acompanhar os PRs, manter o contrato acima e conduzir os testes finais.

**Pessoa 2 (notificacao-service):** entregue: entidade `Notificacao`, RF-A02, RF-A03, RF-A04 e
RF-P02, endpoints internos para a Pessoa 3, testes (`./gradlew :microservices:notificacao-service:test`),
requisições 7, 8, 10 e 11 a 24 do Postman e as telas do administrador em `frontend/`.
O `PingController` saiu; as requisições 7, 8 e 10 do Postman agora usam os endpoints de verdade.

**Pessoa 3 (contestacao-service):** apagar o `PingController`, criar a entidade `Contestacao`
e os endpoints de RF-P03, RF-P04 e RF-A05. Chamar o notificacao-service via Feign com
`@CircuitBreaker` e fallback, como no slide da Aula 04.

## Fluxo no Git

- `main` protegida: ninguém faz push direto.
- Uma branch por requisito: `feat/rf-a02-registrar-notificacao`, `feat/rf-p03-contestar`...
- Pull request revisado por outra pessoa do grupo antes do merge.
