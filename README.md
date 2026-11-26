# Ideias & Votos — SaaS (Java + JSP)

Interface web do projeto **Ideias & Votos**. É uma aplicação **independente**: não tem banco de dados nem código da API. Ela só se comunica com a **API PHP** (projeto `ideias-votos-api`) por **HTTP + JSON**.

```
Navegador → Servlet (Controller) → Service → DAO → ApiClient ──HTTP/JSON, Bearer JWT──▶ API PHP (:8081)
```

Porta: **8080**. Tecnologias: Java 17, Servlets, JSP/JSTL, Tomcat 10.1, Maven (sem frameworks).

## Estrutura

```
src/main/java/ideiasvotos/servlet/   Controllers (Servlets)
src/main/java/ideiasvotos/service/   Services do SaaS
src/main/java/ideiasvotos/dao/       DAOs: chamam a API (não existe SQL aqui)
src/main/java/ideiasvotos/api/       ApiClient (HTTP), Json, ApiException
src/main/webapp/WEB-INF/views/       Páginas JSP
Dockerfile  docker-compose.yml
```

## Como executar

1. **Suba a API antes** (no projeto `ideias-votos-api`): `docker compose up --build` — isso também cria a rede Docker `ideias-votos-net`.
2. Neste projeto:
   ```bash
   docker compose up --build
   ```
3. Abra http://localhost:8080

O SaaS encontra a API pelo nome do serviço na rede compartilhada: `API_BASE_URL=http://api/api` (padrão no compose). Nunca use `localhost` para isso dentro do container.

### Sem Docker (Tomcat/IntelliJ)

`mvn package` e publique `target/ideias-votos-web.war` num Tomcat 10.1 com Java 17. Defina `API_BASE_URL` no ambiente do Tomcat (padrão `http://localhost:8081/api`, com a API rodando na 8081).

## Autenticação

O SaaS pede o JWT à API (`POST /api/login`) e o guarda **somente na sessão HTTP do servidor**; o navegador recebe apenas o cookie `JSESSIONID` (HttpOnly). Cada chamada à API leva `Authorization: Bearer <JWT>`. Se a API devolver `401` (expirado/revogado), a sessão é encerrada e o usuário volta ao login.

## Páginas

Listagem de ideias (mais votadas/recentes/minhas), detalhe com votos e comentários, criar/editar/excluir ideia, comentar/editar/excluir comentário, cadastro, login/logout, perfil (nome/senha, excluir conta).
