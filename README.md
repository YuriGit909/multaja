# MultaJá — microsserviços com Spring Boot e Spring Cloud

Sistema de notificações de infração de condomínio, em microsserviços, utilizando: Spring Boot, Gradle multi-project, Docker Compose, PostgreSQL por serviço, Spring Cloud Gateway, Eureka, OpenFeign e Resilience4j.

## Pré-requisitos

- JDK 17 ou 21 (`java -version`). O Gradle 8.14 do projeto **não roda com Java 22 ou mais novo**. Se o seu Java padrão for mais novo, aponte o Gradle para o 17 ou 21 em `~/.gradle/gradle.properties`: `org.gradle.java.home=/caminho/do/jdk-21`
- Docker com Docker Compose (`docker compose version`)
- Postman (para testar)
- Node 20.19+ ou 22.12+ (para as telas em `frontend/`)

## Como rodar

```bash
./gradlew build                  # compila tudo e gera os JARs (no Windows: gradlew.bat build)
docker compose up --build        # sobe os 8 containers (Ctrl+C para parar)
```

Opcional: `docker compose up --build -d` sobe em segundo plano e libera o terminal. Nesse caso, para ver os logs: `docker compose logs -f` (ou `docker compose logs -f contestacao-service`).

Espere uns 30 a 60 segundos: os serviços precisam se registrar no Eureka antes de o Gateway conseguir encontrá-los. Até lá, o Gateway pode responder 503.

- Painel do Eureka: http://localhost:8761 — exibe USUARIOS-SERVICE, NOTIFICACAO-SERVICE, CONTESTACAO-SERVICE e GATEWAY.
- Toda chamada da aplicação passa pelo Gateway: http://localhost:8080

**OBS.:** Ao realizar alterações no código Java, rode `./gradlew build` de novo antes do `docker compose up --build`.

**Mudou uma entidade (coluna nova, removida ou renomeada)?** Rode `docker compose down -v` antes de subir. O `ddl-auto: update` cria colunas novas, mas não apaga as antigas: uma coluna obrigatória que saiu da entidade faz todo INSERT falhar.

## Como parar

```bash
docker compose down              # para e remove os containers (os dados dos bancos ficam salvos)
./gradlew --stop                 # encerra o processo do Gradle que fica em segundo plano
docker ps                        # confere: a lista deve vir vazia
```

- `docker compose down -v`: também apaga os dados dos bancos (o seed roda de novo na próxima subida).
- `docker compose stop` / `docker compose start`: pausa e retoma sem recriar os containers.
- Se não for usar mais o Docker hoje, feche o Docker Desktop pela bandeja do sistema: ele reserva memória mesmo sem containers rodando.

## Como testar

Importe `postman/MultaJa.postman_collection.json` no Postman e rode as requisições na ordem (ou a coleção inteira com o Runner). Os logins salvam os tokens automaticamente. Rode a coleção com os bancos recém-criados (`docker compose down -v` antes), porque ela conta com o seed limpo.

O prazo vencido (contestar depois de 5 dias --> 409) não dá para testar pela API, já que a data do registro é sempre a de hoje. Ele é coberto pelos testes automáticos (`NotificacaoTest`, `ContestacaoServiceTest`) e pode ser testado no backend falso do frontend, que tem notificações antigas.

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
npm run dev        # http://localhost:5173
```

Entre como `admin@multaja.com` para as telas do administrador (RF-A02 a RF-A05) ou como `maria@multaja.com` / `joao@multaja.com` para as do proprietário (RF-P02 a RF-P04).

Detalhes em `frontend/README.md`.

## Estrutura

```
api/                                  contratos compartilhados: enums, DTOs, nomes dos headers
util/                                 tratamento global de erros (formato ErroDTO) e exceções prontas
spring-cloud/eureka-server            service discovery (:8761)
spring-cloud/gateway                  porta única + validação do JWT (:8080)
microservices/usuarios-service        login, JWT, usuários, unidades (:8081)
microservices/notificacao-service     notificações (:8082)
microservices/contestacao-service     contestações (:8083)
docker-compose.yml                    sobe tudo
postman/                              coleção de testes
frontend/                             telas (React + TypeScript): login, admin, proprietário
```

Cada microsserviço segue as camadas: `controller` --> `service` --> `repository` --> `domain` (entidades).

## Contrato do grupo (não mude sem combinar)

### Rotas do Gateway

| Caminho | Vai para | Quem pode acessar |
|---|---|---|
| `/auth/**` | usuarios-service | qualquer um (sem token) |
| `/unidades/**` | usuarios-service | ADMIN |
| `/notificacoes/**` | notificacao-service | ADMIN |
| `/proprietario/notificacoes/**` | notificacao-service | PROPRIETARIO |
| `/proprietario/contestacoes/**` | contestacao-service | PROPRIETARIO |
| `POST /contestacoes` | contestacao-service | PROPRIETARIO |
| `/contestacoes/{id}/resposta` | contestacao-service | ADMIN |
| demais `/contestacoes/**` | contestacao-service | qualquer usuário logado |

As regras de perfil ficam em `spring-cloud/gateway/.../JwtAuthFilter.java`.

### Identidade do usuário

O Gateway valida o JWT e repassa dois headers para o serviço de destino:

- `X-User-Id`: id do usuário logado
- `X-User-Perfil`: `ADMIN` ou `PROPRIETARIO`

Nos controllers:

```java
@GetMapping("/proprietario/notificacoes")
public List<NotificacaoDTO> minhas(@RequestHeader(Headers.USUARIO_ID) Long usuarioId) { ... }
```

Nunca receba o id do usuário pela URL ou pelo corpo: use sempre o header.

### Erros

Lance as exceções de `br.ufpi.multaja.util.Excecoes` e o `GlobalExceptionHandler` devolve `{"status": 409, "erro": "mensagem"}`:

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

Transições da notificação (conferidas no notificacao-service; fora disso --> 409):

| De | Para | Quando |
|---|---|---|
| `PENDENTE` | `CONTESTADA` | o proprietário contestou dentro dos 5 dias |
| `CONTESTADA` | `ENCERRADA` | o admin respondeu a contestação (aceita ou rejeitada) |
| `CONTESTADA` | `PENDENTE` | a Pessoa 3 desfaz a contestação porque algo falhou do lado dela |
| `PENDENTE` | `ENCERRADA` | prazo vencido sem contestação (opcional, desligado por padrão) |

Prazo de contestação: `prazoContestacao` = data do registro + 5 dias, e a contestação é aceita até o fim desse dia (fuso de São Paulo). Ex.: registrada em 06/12 às 10h --> pode ser contestada até 11/12 às 23h59.

Prazo vencido sem contestação: por padrão a notificação **continua Pendente**, só não pode mais ser contestada. Para encerrá-las automaticamente, ligue `multaja.notificacao.encerrar-vencidas.habilitado` no `application.yml` do notificacao-service.

### Endpoints internos do usuarios-service (para Feign)

Chamados direto entre serviços, sem passar pelo Gateway:

- `GET /unidades/{id}` --> `UnidadeDTO(id, identificacao, proprietarioId)`
- `GET /usuarios/{id}/unidades` --> lista de `UnidadeDTO` do proprietário

O notificacao-service já tem o cliente pronto: `client/UsuariosClient.java`.

### Endpoints do notificacao-service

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
{"unidadeId": 1, "tipo": "BARULHO", "descricao": "Som alto na madrugada de sábado.", "dataOcorrencia": "2026-12-05"}
```

A resposta é um `NotificacaoDTO` (em `br.ufpi.multaja.api`), com `prazoContestacao` (registro + 5 diasmcorridos) e `podeSerContestada`.

### Endpoints internos do notificacao-service

Chamados direto pelo contestacao-service via Feign. O Gateway não tem rota para `/internal/**`, então eles não são alcançáveis de fora:

- `GET /internal/notificacoes/{id}` --> `NotificacaoDTO` (404 se não existir)
- `PUT /internal/notificacoes/{id}/status` com `AlterarStatusRequest` `{"novoStatus": "CONTESTADA"}` --> `NotificacaoDTO`; 409 se a transição não for permitida ou o prazo já passou. Pedir o status que ela já tem devolve 200 (pode repetir depois de um timeout).

Fluxo de contestação: `buscar` --> validar `proprietarioId == X-User-Id` e `podeSerContestada` --> salvar a contestação --> `alterarStatus(CONTESTADA)`; no fallback do `@CircuitBreaker`, desfazer a contestação salva. Ao responder: `alterarStatus(ENCERRADA)` --> gravar `ACEITA`/`REJEITADA`.

### Endpoints do contestacao-service

Pelo Gateway:

| Método e caminho | Perfil | Requisito |
|---|---|---|
| `POST /contestacoes` | PROPRIETARIO | RF-P03 contestar (201) |
| `GET /contestacoes?notificacaoId=&status=` | logado | admin vê todas; proprietário só as dele |
| `GET /contestacoes/{id}` | logado | detalhe (proprietário: 403 se for de outro) |
| `PUT /contestacoes/{id}/resposta` | ADMIN | RF-A05 aceitar ou rejeitar |
| `GET /proprietario/contestacoes?status=` | PROPRIETARIO | RF-P04 minhas contestações e o resultado |
| `GET /proprietario/contestacoes/{id}` | PROPRIETARIO | RF-P04 resultado de uma contestação minha |

Corpos:

```json
POST /contestacoes {"notificacaoId": 1, "texto": "No dia eu estava viajando."}
PUT  /contestacoes/{id}/resposta {"decisao": "REJEITADA", "justificativa": "As câmeras registram o som."}
PUT  /contestacoes/{id}/resposta {"decisao": "ACEITA"}
```

Resposta (igual ao `Contestacao` de `frontend/src/api/tipos.ts`):
`id, notificacaoId, proprietarioId, texto, status, dataEnvio, justificativa, dataResposta`.

Regras: uma contestação por notificação (409 na segunda), só a dona da notificação contesta (403), só `PENDENTE` dentro dos 5 dias (409), cada contestação é respondida uma vez só (409). Ao responder, a justificativa é **obrigatória para rejeitar** e opcional para aceitar; sem ela, 400.

Integração (`service/NotificacaoRemota.java`, Feign + `@CircuitBreaker`):

- Contestar: salva a contestação e pede `CONTESTADA`. Se falhar (409, timeout, serviço fora do ar ou circuito aberto), o fallback apaga a contestação salva; em timeout ou 5xx também pede `PENDENTE` de volta, porque não dá para saber se a mudança chegou a ser gravada.
- Responder: pede `ENCERRADA` antes de gravar a decisão. Se falhar, nada é gravado e o admin pode repetir.
- 404 e 409 do notificacao-service não contam como falha para abrir o circuito. Com o circuito aberto (50% de falha nas últimas 10 chamadas), o serviço responde 503 na hora por 10 s.
