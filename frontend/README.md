# Frontend do MultaJá

React 19 + TypeScript + Vite + React Router 7.

| Pasta | O que é | De quem |
| --- | --- | --- |
| `src/admin/` | Telas do administrador: lista com filtros, registrar, detalhe, responder contestação | Pessoa 2 |
| `src/api/` | Cliente HTTP (token + erros `{status, erro}`) e tipos iguais aos DTOs do `:api` | Pessoa 2, compartilhado |
| `src/casca/` | Login (RF-A01, RF-P01), cabeçalho e guarda de rotas por perfil | Pessoa 1 |
| `src/proprietario/` | Telas do proprietário: minhas notificações, detalhe, contestar, resultado | Pessoa 3 |
| `mock/servidor.mjs` | Backend falso para trabalhar nas telas sem Docker (admin e proprietário) | Pessoa 2 e 3 |

## Rodar

Precisa de Node 20.19+ ou 22.12+.

```bash
cd frontend
npm install
```

| Comando | Para onde vão as chamadas |
| --- | --- |
| `npm run dev` | Gateway do `docker compose up` (localhost:8080). Login com os usuários do seed |
| `npm run mock` e, em outro terminal, `npm run dev:mock` | Backend falso, com os mesmos usuários do seed |

Abra http://localhost:5173. O Vite repassa `/api/...` para o Gateway, então não precisa de CORS
em desenvolvimento.

```bash
npm test          # testes do cliente da API e da formatação (Vitest)
npm run build     # confere os tipos e gera dist/
```

## Telas do administrador

| Tela | Endereço | Endpoints |
| --- | --- | --- |
| Lista (RF-A03) | `/admin/notificacoes` | `GET /notificacoes` |
| Registrar (RF-A02) | `/admin/notificacoes/nova` | `POST /notificacoes`, `GET /unidades` |
| Detalhe (RF-A04) | `/admin/notificacoes/:id` | `GET /notificacoes/{id}`, `GET /contestacoes?notificacaoId=` (Pessoa 3) |
| Responder contestação (RF-A05) | `/admin/notificacoes/:id/responder` | `PUT /contestacoes/{id}/resposta` (Pessoa 3) |

## Telas do proprietário

| Tela | Endereço | Endpoints |
| --- | --- | --- |
| Minhas notificações (RF-P02) | `/proprietario/notificacoes` | `GET /proprietario/notificacoes` |
| Detalhe, contestar e resultado (RF-P02, RF-P03, RF-P04) | `/proprietario/notificacoes/:id` | `GET /proprietario/notificacoes/{id}`, `GET /contestacoes?notificacaoId=`, `POST /contestacoes` |

As telas do proprietário reaproveitam os componentes e o CSS do admin (`src/admin/componentes/`,
`formatos.ts`, `rotulos.ts`, `admin.css`).

## Backend falso: limites

`npm run mock` é só para trabalhar nas telas sem Docker. O token é o texto `mock-<id>` (não é JWT), os
dados ficam em memória e somem ao reiniciar, e as regras são uma cópia simplificada das do Java.
Antes de cada merge, teste a tela também com `npm run dev` (backend real). **Na apresentação, use só o
backend real.**
