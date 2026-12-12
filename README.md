# Ecommerce de Mesas

API REST de e-commerce de mesas (Quarkus 3, Hibernate ORM, PostgreSQL, JWT RS256).
Projeto acadêmico - Tópicos Especiais em Programação 1 (Unitins).

## Pré-requisitos

- Java 21 (ou a versão definida no `pom.xml`)
- PostgreSQL rodando em `localhost:5432`
- Maven não precisa estar instalado: o projeto traz o `mvnw`

## Banco de dados

Crie o usuário e o banco (uma única vez), por exemplo no `psql` como `postgres`:

```sql
CREATE USER topicos1 WITH PASSWORD '123456';
CREATE DATABASE topicos1db OWNER topicos1;
```

Esses dados já estão em `src/main/resources/application.properties`
(url `jdbc:postgresql://localhost:5432/topicos1db`, usuário `topicos1`, senha `123456`).
As tabelas são recriadas a cada execução (`drop-and-create`) e populadas pelo
`src/main/resources/import.sql` (marcas, cores, materiais, fornecedores, mesas, usuários e um pedido de exemplo).

## Como rodar

```shell
./mvnw quarkus:dev        # Linux/Mac
mvnw.cmd quarkus:dev      # Windows
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/q/swagger-ui
- Dev UI: http://localhost:8080/q/dev/

## Usuários de teste

| Perfil  | Login             | Senha        |
|---------|-------------------|--------------|
| ADM     | admin@mesas.com   | admin123     |
| CLIENTE | maria@email.com   | cliente123   |

Faça `POST /auth/login` com `{"login": "...", "senha": "..."}` e use o token retornado
no header `Authorization: Bearer <token>`.

## JWT

As chaves RS256 de desenvolvimento estão incluídas de propósito, para o projeto rodar sem configuração extra:
`jwt-private.pem` (raiz do projeto) e `src/main/resources/jwt-public.pem`.

## E-mail (recuperação de senha)

Em dev e test o mailer está em modo mock: o e-mail **não** é enviado, e o conteúdo
(com o token de redefinição) aparece no console do `quarkus:dev`.

## Principais endpoints

| Recurso | Caminho |
|---|---|
| Autenticação / conta | `/auth/login`, `/auth/cadastro`, `/auth/cadastro-completo`, `/auth/me`, `/auth/alterar-senha`, `/auth/esqueci-senha`, `/auth/redefinir-senha` |
| Vitrine (pública) | `/vitrine/mesas` |
| Cadastros (ADM) | `/mesas`, `/marcas`, `/cores`, `/materiais`, `/fornecedores` |
| Cliente | `/enderecos`, `/lista-desejos`, `/pedidos`, `/pedidos/me` |
| Pagamento | `/pedidos/{id}/pagamentos/aprovar`, `/pedidos/{id}/pagamentos/recusar`, `/pedidos/{id}/cancelar` |

## Modelo

Diagrama UML em [Ecommecer_mesaUML.puml](Ecommecer_mesaUML.puml) (renderizável no PlantUML).
