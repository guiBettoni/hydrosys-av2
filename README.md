# HydroSys AV2

API em Spring Boot com login por JWT, perfis de acesso e um frontend simples.

## Como rodar

Precisa de JDK 26 e do MySQL ligado. Na pasta do projeto, no PowerShell:

    $env:JWT_SECRET = "HydroSys-local-demo-secret-change-before-deploy-32chars"
    $env:BOOTSTRAP_ADMIN_EMAIL = "operador@hydrosys.com"
    $env:BOOTSTRAP_ADMIN_PASSWORD = "senha123"
    $env:DB_URL = "jdbc:mysql://localhost:3306/hydrosys_db?createDatabaseIfNotExist=true"
    $env:DB_USERNAME = "root"
    $env:DB_PASSWORD = "root"
    .\mvnw.cmd spring-boot:run

A API fica em http://localhost:8080.

## Atualização do banco local após a mudança de perfil

O perfil agora fica na tabela `user_profiles`, em vez da coluna `perfil` da tabela `usuario`. Como o Hibernate usa `ddl-auto=update`, ele cria a nova tabela, mas não remove a coluna antiga, que pode continuar obrigatória e impedir novos cadastros.

Se não precisar preservar os dados locais, pare a API e execute no MySQL:

    DROP DATABASE hydrosys_db;

Depois, inicie a API novamente. A configuração `createDatabaseIfNotExist=true` recria o banco e o Hibernate cria as tabelas atualizadas. Esse comando apaga os dados de teste existentes.

## Frontend

Abra a pasta `view` em um servidor na porta 5500 (por exemplo, o Live Server do VS Code) e entre por `index.html`.

## Usuários de teste

- Admin: operador@hydrosys.com / senha123
- Quem se cadastra em "Criar conta" entra como CIDADAO.

## Postman

Importe `HydroSys_AV2.postman_collection.json` e rode a collection inteira, na ordem.

## Respostas de erro

As respostas de erro incluem `timestamp` como data e hora local, `status` como código HTTP e `message` com uma explicação. Os campos `path` e `details` também podem aparecer para indicar a rota e os campos inválidos.

Exemplo de recurso não encontrado:

    {
      "timestamp": "2026-11-30T10:00:00",
      "status": 404,
      "message": "Sensor não encontrado",
      "path": "/sensor/123",
      "details": {}
    }

## Testes

    .\mvnw.cmd test
