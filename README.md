# Avaliação Desenvolvedor Backend Java

## Objetivo:
Avaliar a capacidade do desenvolvedor em construir e evoluir uma API REST robusta, utilizando
Java (versão estável mais recente), Spring Boot, banco de dados PostgreSQL, integrações externas,
boas práticas de arquitetura, organização de código, segurança, Docker e documentação

## Requisitos técnicos:

- Java 25
- Spring Boot
- Docker
- PostgreSQL 16.X
- Flyway
- Spring Security
- Arquitetura em camadas
- WebClient ou RestTemplate
- Tratamento de erros padronizado
- Documentação via SpringDoc (Swagger)

## Estrutura disponibilizada

- Camada de segurança parcialmente pronta
- DTOs da API externa
- User (controller, service, repository)
- Flyway com tabelas user e show
- Classe de paginação (Util.class)

- Classe modelo para chamadas externas (AbstractRequest<T>.class)

## Como executar (Docker)
Na pasta do projeto (`backend-java-developer`):

- `docker compose up --build`

A API sobe em `http://localhost:9012`.
Swagger/OpenAPI: `http://localhost:9012/swagger-ui/index.html`

## Autenticação (JWT)
- Login: `POST /api/auth/login`
- Enviar token nas requisições protegidas: `Authorization: Bearer <token>`

Usuários seed do projeto:
- ADMIN: `admin` / `admin`
- USER: `postman_user` / `postman123`

## Como testar os endpoints principais
- Listar shows (USER/ADMIN): `GET /api/shows?page=0&size=10`
- Média por temporada (USER/ADMIN): `GET /api/episodes/average`
- Sincronizar show (ADMIN): `POST /api/show` com body `{"name":"NOME_DA_SERIE"}`

## Arquitetura e decisões técnicas (resumo)
- Arquitetura em camadas: `controller` -> `service` -> `repository` (JPA/Flyway)
- Integração externa com a TVMaze em `integration` usando `RestTemplate`
- Segurança com Spring Security (Resource Server JWT) e autorização por papel via `@PreAuthorize`
- Erros padronizados em `GlobalExceptionHandler`
