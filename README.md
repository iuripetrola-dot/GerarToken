# spring-sso-token

Projeto Spring Boot com Java 8 e Maven para acessar uma URL de SSO e retornar o token.

## Requisitos

- Java 8
- Maven 3.5.3 ou superior

## Configuracao

Edite o arquivo `src/main/resources/application.properties`:

```properties
sso.url=https://seu-sso.com/oauth/token
sso.method=POST
sso.content-type=application/x-www-form-urlencoded
sso.basic-auth-enabled=false
sso.client-id=seu-client-id
sso.client-secret=seu-client-secret
sso.username=seu-usuario
sso.password=sua-senha
sso.grant-type=password
sso.scope=
sso.token-field=access_token
sso.headers.Accept=application/json
# sso.body-params.audience=meu-sistema
```

## Execucao

```bash
mvn spring-boot:run
```

## Endpoint local

Depois de subir a aplicacao, chame:

```bash
curl http://localhost:8080/api/sso/token
```

A aplicacao faz a chamada ao SSO, devolve o token extraido e inclui a resposta original para facilitar integracao e debug.
