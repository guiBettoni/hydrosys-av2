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

## Frontend

Abra a pasta `view` em um servidor na porta 5500 (por exemplo, o Live Server do VS Code) e entre por `index.html`.

## Usuários de teste

- Admin: operador@hydrosys.com / senha123
- Quem se cadastra em "Criar conta" entra como CIDADAO.

## Postman

Importe `HydroSys_AV2.postman_collection.json` e rode a collection inteira, na ordem.

## Testes

    .\mvnw.cmd test
