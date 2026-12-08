# MultaJá — microsserviços com Spring Boot e Spring Cloud

Sistema de notificações de infração de condomínio, em microsserviços: Spring Boot, Gradle multi-project, Docker Compose, banco de dados PostgreSQL por serviço, Spring Cloud Gateway, Eureka, OpenFeign e Resilience4j.

## Pré-requisitos

- JDK 17 ou mais novo (`java -version`)
- Docker com Docker Compose (`docker compose version`)
- Postman (para testar)

## Como rodar

```bash
./gradlew build                  compila tudo e gera os JARs (no Windows: gradlew.bat build)
docker compose up --build        sobe os 8 containers (Ctrl+C para parar)
```

Opcional: `docker compose up --build -d` sobe em segundo plano e libera o terminal.
Para ver os logs nesse caso: `docker compose logs -f` (ou `docker compose logs -f usuarios-service`).

Espere uns 30 a 60 segundos: os serviços precisam se registrar no Eureka antes de o Gateway
conseguir encontrá-los. Até lá, o Gateway pode responder 503.

- Painel do Eureka: http://localhost:8761
- Toda chamada da aplicação passa pelo Gateway: http://localhost:8080

Depois de mudar código Java, rode `./gradlew build` de novo antes do `docker compose up --build`.

## Como parar

```bash
docker compose down              para e remove os containers (os dados dos bancos ficam salvos)
./gradlew --stop                 encerra o processo do Gradle que fica em segundo plano
docker ps                        confere: a lista deve vir vazia
```

- `docker compose down -v`: também apaga os dados dos bancos (o seed roda de novo na próxima subida).
- `docker compose stop` / `docker compose start`: pausa e retoma sem recriar os containers.

## Como testar

Importe `postman/MultaJa.postman_collection.json` no Postman e rode as requisições na ordem
(ou a coleção inteira com o Runner). Os logins salvam os tokens automaticamente.

Usuários do seed:

| E-mail | Senha | Perfil | Unidades |
|---|---|---|---|
| admin@multaja.com | admin123 | ADMIN | — |
| maria@multaja.com | maria123 | PROPRIETARIO | Bloco A - 101, Bloco A - 102 |
| joao@multaja.com | joao123 | PROPRIETARIO | Bloco B - 201 |

## Estrutura

```
api/                                contratos compartilhados: enums, DTOs, nomes dos headers
util/                               tratamento global de erros (formato ErroDTO) e exceções prontas
spring-cloud/eureka-server          service discovery (:8761)
spring-cloud/gateway                porta única + validação do JWT (:8080)
microservices/usuarios-service      login, JWT, usuários, unidades (:8081)
microservices/notificacao-service   notificações (:8082)
microservices/contestacao-service   contestações (:8083)
docker-compose.yml                  sobe tudo
postman/                            coleção de testes
```

Cada microsserviço segue as camadas: `controller` --> `service` --> `repository` --> `domain` (entidades).

## Contrato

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

Nos controllers, constantes estão em `br.ufpi.multaja.api.Headers`:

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

### Endpoints internos do usuarios-service (para Feign)

Chamados direto entre serviços, sem passar pelo Gateway:

- `GET /unidades/{id}` --> `UnidadeDTO(id, identificacao, proprietarioId)`
- `GET /usuarios/{id}/unidades` --> lista de `UnidadeDTO` do proprietário

O notificacao-service já tem o cliente pronto: `client/UsuariosClient.java`.
