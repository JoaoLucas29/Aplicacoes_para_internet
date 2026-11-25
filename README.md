# Ideias & Votos — API (Java + MySQL)

API RESTful do projeto **Ideias & Votos** (usuários publicam ideias, votam e comentam). Trabalho de *Aplicações para Internet*: Java puro (sem framework de API), MVC em camadas, MySQL, JWT, Docker.

> **Este é um projeto independente.** O SaaS (Java/JSP) fica em outra pasta/repositório, `ideias-votos-saas`, e só se comunica com esta API por HTTP + JSON. Não há código compartilhado.
>
> Esta API **substitui a versão em PHP** mantendo o mesmo contrato HTTP (rotas, JSON, códigos de status, mensagens de erro, JWT e schema do banco). O SaaS e a coleção do Postman funcionam sem nenhuma alteração.

## Arquitetura

```
 SaaS (projeto ideias-votos-saas, Java + JSP, :8080)
        │  HTTP Request / Response, JSON, Authorization: Bearer <JWT>
        ▼
 API (este projeto, Java 17 sem framework, :8081)   Controller → Service → DAO
        │  JDBC + PreparedStatement
        ▼
 MySQL 8 (somente na rede interna do Docker)
```

- O servidor HTTP é o do próprio JDK (`com.sun.net.httpserver`). Roteador, leitura/escrita de JSON e JWT (HS256) são código do projeto; as únicas bibliotecas são o **driver JDBC do MySQL** e o **jBCrypt** (hash de senha).
- As regras de negócio (permissões, voto único, tamanhos) ficam **aqui**, na API.
- Redes Docker: `api` ↔ `mysql` na rede privada `backend`; `api` ↔ SaaS na rede compartilhada `ideias-votos-net` (criada por este compose, com o alias `api`). O SaaS **não enxerga o banco** e o MySQL não publica porta no host.
- Dentro do container a API escuta na **porta 80** (o compose publica `8081:80`), igual à versão PHP. Por isso o SaaS continua chamando `http://api/api` sem mudança.

### Estrutura de diretórios

```
src/main/java/ideiasvotos/
  Main.java, Servidor.java, Rotas.java, Healthcheck.java   Entrada, servidor HTTP, tabela de rotas, healthcheck do Docker
  core/        Router, Request, Response, Json, Jwt, Database (JDBC), Config (env), Senha (bcrypt), HttpException
  controller/  HTTP in/out (recebe, chama o Service, devolve status + JSON)
  service/     Regras de negócio, validação, autorização (dono), emissão/validação de JWT
  dao/         Único lugar com SQL (PreparedStatement)
  model/       Usuario, Ideia, Comentario
database/script.sql   Esquema MySQL (executado na 1ª subida do container) — idêntico ao da versão PHP
postman/              Coleção + ambiente do Postman
scripts/testar-api.sh Verificação rápida com cURL
pom.xml  Dockerfile  docker-compose.yml  .env.example
```

## Tecnologias

Java 17 · MySQL 8 · Maven · Docker Compose · Postman · JWT (HS256).

## Como executar (Docker)

Pré-requisito: Docker Desktop em execução.

```bash
cp .env.example .env        # opcional: troque JWT_SECRET e senhas (sem .env, usa padrões de desenvolvimento)
docker compose up --build
```

| Serviço | URL / acesso |
|---|---|
| **API (Java)** | http://localhost:8081/api (ex.: `http://localhost:8081/api/health`) |
| MySQL | só pela rede Docker (`mysql:3306`). Para olhar pelo Workbench, descomente `ports` no `docker-compose.yml` |

Ordem de inicialização garantida por healthchecks: `mysql` (saudável só quando o schema existe) → `api` (`GET /api/health`). Depois, suba o SaaS no projeto dele.

```bash
docker compose ps                 # estado/saúde dos serviços
docker compose logs -f api        # logs (também: mysql)
docker compose down               # para os containers (mantém os dados)
docker compose down -v            # apaga também o volume do MySQL (recria o schema do zero)
```

> Se você já subiu a versão PHP, os dados do volume `db_data` **continuam valendo**: o schema é o mesmo e as senhas (bcrypt) são compatíveis. Só rode `docker compose down -v` se quiser começar do zero.
> Troque o container antigo: pare a API PHP antes (`docker compose down` na pasta antiga), pois ela usa o mesmo nome de container, a mesma porta e a mesma rede.

### Variáveis de ambiente

| Variável | Padrão (dev) | Função |
|---|---|---|
| `JWT_SECRET` | `dev-only-secret-…` | Segredo de assinatura do JWT (**mín. 32 caracteres**; sem ele a API nem sobe) |
| `JWT_TTL` | `3600` | Validade do token em segundos |
| `JWT_ISSUER` | `ideias-votos-api` | Claim `iss` |
| `PORT` | `8081` (Docker: `80`) | Porta HTTP da API |
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` / `DB_PASS` | `mysql` / `3306` / `ideias_votos` / `ideias` / `ideias_dev` | Conexão MySQL (no Docker o host é o **nome do serviço**) |
| `DB_URL` | — | URL JDBC completa (substitui host/porta/nome, se precisar de parâmetros próprios) |
| `MYSQL_ROOT_PASSWORD` | `root_dev` | Senha do root do MySQL (só o compose) |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:8080` | Origens de navegador aceitas (lista separada por vírgula) |

### Sem Docker (IntelliJ / terminal)

- **Banco:** MySQL 8 com `database/script.sql` aplicado e um usuário com acesso ao banco `ideias_votos`.
- **API:** JDK 17+ e Maven:
  ```bash
  mvn package
  DB_HOST=127.0.0.1 DB_USER=… DB_PASS=… JWT_SECRET=uma-frase-com-mais-de-32-caracteres \
    java -jar target/ideias-votos-api.jar          # escuta em http://localhost:8081
  ```
  O `mvn package` copia as dependências para `target/lib/` (o `.jar` as referencia; mantenha a pasta ao lado dele).
- No IntelliJ: abra a pasta como projeto Maven, rode `ideiasvotos.Main` e defina as variáveis acima em *Run Configuration → Environment variables*.

## Autenticação JWT

1. `POST /api/usuarios` cadastra (senha guardada com bcrypt).
2. `POST /api/login` confere a senha e devolve um **JWT assinado (HS256)**.
3. As rotas protegidas exigem `Authorization: Bearer <JWT>`.

O token é um JWT de verdade (`header.payload.assinatura`, base64url), e **não** um valor opaco guardado no banco:

```json
{ "iss": "ideias-votos-api", "sub": "1", "name": "ana", "iat": 1764000000, "nbf": 1764000000,
  "exp": 1764003600, "jti": "0a1b2c3d4e5f60718293a4b5c6d7e8f9" }
```

A API (`core/Jwt.java` + `UsuarioService`) valida a cada requisição: formato → **algoritmo** (só HS256; `alg: none` é rejeitado) → **assinatura** (HMAC-SHA256, comparação em tempo constante) → **expiração** (`exp`, `nbf`) → **emissor** (`iss`) → **revogação** (`jti`) → **existência do usuário** (`sub`). Falhou qualquer uma: `401`.

- **Autorização:** leituras de ideias e comentários são públicas; criar, editar, excluir, votar, listar/buscar usuários e o perfil exigem JWT. Editar/excluir ideia ou comentário só é permitido ao **autor** (senão `403`).
- **Logout:** o `jti` do token entra na tabela `token_revogado` até a data em que ele expiraria; depois disso é limpo. O token passa a dar `401 Token revogado`.
- **Transporte e armazenamento no SaaS:** o JWT **nunca vai para o navegador**. O backend Java do SaaS guarda o token na **sessão HTTP do servidor**; o navegador recebe só o cookie `JSESSIONID`. Cada chamada do SaaS à API leva `Authorization: Bearer`. Se a API responder `401`, o SaaS encerra a sessão e manda para o login.
- O formato do token é o mesmo da API PHP: com o mesmo `JWT_SECRET`, um token emitido por uma versão é aceito pela outra.
- A implementação do JWT é própria e mínima (`javax.crypto`). Em um projeto real, prefira uma biblioteca madura.

## Endpoints da API

JSON em requisições e respostas. 🔒 = exige JWT. Erros: `{"erro": "mensagem"}`.

### Saúde
| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| GET | `/api/health` | API e banco no ar (usado pelo healthcheck do Docker) | 200 (503 se o banco falhar) |

### Usuários e autenticação
| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/api/usuarios` | Cadastra. Body `{"nome","senha"}` (nome 3–100 caracteres; senha 6 a 72 bytes) | 201 |
| POST | `/api/login` | Body `{"nome","senha"}` → `{"token","tipo":"Bearer","expira_em","usuario"}` | 200 |
| POST | `/api/logout` 🔒 | Revoga o JWT atual | 204 |
| GET | `/api/usuarios/me` 🔒 | Perfil do usuário do token | 200 |
| PUT / PATCH | `/api/usuarios/me` 🔒 | Atualização **parcial**: `nome` e/ou `senha` (ao menos um) | 200 |
| DELETE | `/api/usuarios/me` 🔒 | Exclui a conta (cascata: ideias, votos, comentários) | 204 |
| GET | `/api/usuarios` 🔒 | Lista usuários | 200 |
| GET | `/api/usuarios/{id}` 🔒 | Busca usuário | 200 |

### Ideias
| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| GET | `/api/ideias` | Lista. Query: `ordem=votos\|recentes`, `usuario_id=N` | 200 |
| GET | `/api/ideias/{id}` | Detalhe (com `total_votos`) | 200 |
| POST | `/api/ideias` 🔒 | Body `{"titulo","descricao"}` (título ≤ 150) | 201 |
| PUT | `/api/ideias/{id}` 🔒 | Edita (só o autor) | 200 |
| DELETE | `/api/ideias/{id}` 🔒 | Exclui (só o autor) | 204 |

### Votos
| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/api/ideias/{id}/votos` 🔒 | Vota (um por usuário) → `{"ideia_id","total_votos"}` | 201 |
| DELETE | `/api/ideias/{id}/votos` 🔒 | Remove o próprio voto | 200 |

### Comentários
| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| GET | `/api/ideias/{id}/comentarios` | Lista os comentários da ideia | 200 |
| POST | `/api/ideias/{id}/comentarios` 🔒 | Body `{"texto"}` (≤ 500 caracteres) | 201 |
| GET | `/api/comentarios/{id}` | Busca comentário | 200 |
| PUT | `/api/comentarios/{id}` 🔒 | Edita (só o autor) | 200 |
| DELETE | `/api/comentarios/{id}` 🔒 | Exclui (só o autor) | 204 |

### Códigos de erro
`400` JSON/parâmetro inválido · `401` sem JWT, inválido, expirado, revogado ou login incorreto · `403` não é o autor · `404` não encontrado · `405` método não permitido · `409` nome em uso / voto duplicado / voto inexistente · `413` corpo maior que 1 MB · `422` validação (campo vazio, tamanho, tipo errado) · `503` banco indisponível (health).

### Exemplos (cURL)

```bash
curl -X POST localhost:8081/api/usuarios -H 'Content-Type: application/json' -d '{"nome":"ana","senha":"123456"}'
# 201 {"id":1,"nome":"ana","data_cadastro":"…"}

curl -X POST localhost:8081/api/login -H 'Content-Type: application/json' -d '{"nome":"ana","senha":"123456"}'
# 200 {"token":"eyJ0eXAi…","tipo":"Bearer","expira_em":3600,"usuario":{…}}

TOKEN=eyJ0eXAi…
curl -X POST localhost:8081/api/ideias -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
     -d '{"titulo":"Horta no campus","descricao":"Criar uma horta comunitária"}'
# 201 {"id":1,"titulo":"Horta no campus",…,"autor":{"id":1,"nome":"ana"},"total_votos":0,…}

curl -X POST localhost:8081/api/ideias/1/votos -H "Authorization: Bearer $TOKEN"   # 201 {"ideia_id":1,"total_votos":1}
curl localhost:8081/api/ideias/1                                                    # público
curl localhost:8081/api/usuarios/me                                                 # 401 {"erro":"Autenticação necessária"}
```

## Banco de dados

`database/script.sql` (InnoDB, utf8mb4): `usuario`, `ideia`, `voto`, `comentario`, `token_revogado`.
Chaves estrangeiras com `ON DELETE CASCADE`; `UNIQUE(usuario.nome)`; `UNIQUE(voto.ideia_id, voto.usuario_id)` impede voto duplicado. Todo SQL usa **PreparedStatement**. Datas saem como `YYYY-MM-DD HH:MM:SS` (formatadas pelo MySQL, como na API PHP). Dados persistem no volume Docker `db_data`.

## Postman

1. *Import* → `postman/ideias-votos-api.postman_collection.json` e `postman/ideias-votos.postman_environment.json`.
2. Selecione o ambiente **Ideias & Votos — Docker local** (`baseUrl = http://localhost:8081`; `jwtSecret` deve ser igual ao `JWT_SECRET` da API — só é usado no teste que forja um token expirado).
3. Com a API no ar, **Run collection**.

A coleção é a mesma da versão PHP (o contrato não mudou). Alternativa rápida por terminal: `./scripts/testar-api.sh [http://localhost:8081]` (cURL).

## Integração com o SaaS

O SaaS (projeto `ideias-votos-saas`) entra na mesma rede Docker (`ideias-votos-net`) e chama `http://api/api` — o nome do serviço, não `localhost`. Fora do Docker, aponte-o para `http://localhost:8081/api`. Contrato: os endpoints acima, JSON e `Authorization: Bearer <JWT>`.

## Limitações conhecidas

- Sem HTTPS (ambiente de estudo): em produção, coloque TLS na frente. A conexão com o MySQL usa `allowPublicKeyRetrieval=true`, adequado à rede interna do Docker.
- Uma conexão JDBC por requisição, sem *pool* (suficiente para o trabalho; em produção use um pool como o HikariCP).
- Sem *refresh token*: ao expirar o JWT (1 h por padrão) o usuário entra de novo.
- Trocar a senha não revoga JWTs já emitidos; só o logout revoga (por `jti`).
- Sem limite de tentativas de login (*rate limiting*).
