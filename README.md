# HydroSys — relatório da AV2

Este guia explica o projeto e como executá-lo com passos simples. Ele descreve a versão atual do código; os itens marcados como “ainda não implementados” não devem ser apresentados como funcionalidades prontas.

## 1. 🚀 O que foi desenvolvido

### API (backend)

A API é o programa que recebe pedidos do frontend e acessa o banco de dados.

- **CORS:** permite que páginas nas origens `localhost:5500`, `127.0.0.1:5500`, `localhost:3000` e `localhost:8080` conversem com a API.
- **Tratamento de erros:** erros da API seguem um formato comum com horário, código HTTP, mensagem, endereço solicitado e detalhes por campo quando a validação falha.
- **Login e segurança:** as senhas são armazenadas com BCrypt. O login cria um token JWT; as rotas privadas exigem esse token.
- **Permissões:** ADMIN tem acesso global; GESTOR_ABRIGO administra os próprios abrigos; CIDADAO consulta informações e administra o próprio cadastro.
- **DTOs e validação:** os dados recebidos pela API são validados antes de serem processados. As respostas de todas as entidades e dos relacionamentos usam DTOs, sem serializar as entidades JPA diretamente.
- **Regras de negócio:** por exemplo, a ocupação de um abrigo não pode ultrapassar sua capacidade. Essa regra fica no serviço de abrigos. A verificação de quem pode alterar um abrigo fica no controle de autorização, chamado pelos controllers (classes que recebem os pedidos feitos à API).
- **Lombok:** reduz código repetitivo nas entidades; os DTOs usam records e validação.

**Importante:** JPA Projections — uma técnica para buscar apenas alguns campos diretamente do banco — não são usadas; a proteção das respostas é feita com DTOs. A autorização de propriedade de abrigos fica em `AuthorizationService`, chamado pelos controllers.

### Página web (frontend)

O frontend é uma página de demonstração em `view/index.html` e `view/script.js`. Ela usa `fetch` para chamar a API e oferece:

- login;
- cadastro de uma conta CIDADAO caso a pessoa ainda não tenha uma;
- alteração de senha informando a senha atual;
- painel de abrigos, conforme as permissões da conta;
- armazenamento automático do token no navegador e remoção dele ao clicar em **Sair**.

Não há recuperação de senha por e-mail. A opção implementada altera a senha de uma conta autenticada.

## 2. ⚙️ Iniciar o backend

### O que precisa estar instalado

1. **JDK 26** — o projeto está configurado para Java 26. No terminal, `java -version` mostra a versão instalada.
2. **MySQL** — o servidor do banco precisa estar iniciado.
3. **Visual Studio Code** com o projeto aberto na pasta `api-hydrosys`.

O H2 é usado nos testes automatizados. **Não há console H2 habilitado** para abrir no navegador. Ao executar a aplicação normalmente, o banco configurado é MySQL.

### Passo a passo no Windows

1. Abra a pasta `api-hydrosys` no VS Code.
2. Abra **Terminal → Novo Terminal** e confirme que o terminal é PowerShell.
3. Copie os comandos abaixo e execute-os na mesma janela. O administrador de demonstração é criado se ainda não existir um usuário com esse e-mail:

   ```powershell
   $env:JWT_SECRET = "HydroSys-local-demo-secret-change-before-deploy-32chars"
   $env:BOOTSTRAP_ADMIN_EMAIL = "operador@hydrosys.com"
   $env:BOOTSTRAP_ADMIN_PASSWORD = "senha123"
   $env:DB_URL = "jdbc:mysql://localhost:3306/hydrosys_db?createDatabaseIfNotExist=true"
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "root"
   .\mvnw.cmd spring-boot:run
   ```

   Se seu MySQL usa outro usuário ou senha, troque `DB_USERNAME` e `DB_PASSWORD`. `JWT_SECRET` deve ter pelo menos 32 caracteres. Os valores demonstrativos são apenas para uso local; não os reutilize em produção.

4. Mantenha o terminal aberto. Quando a mensagem indicar que `Av1Application` iniciou, a API estará disponível em **http://localhost:8080**.

Se preferir usar a IDE, abra `src/main/java/com/bettoni/av1/Av1Application.java` e execute essa classe. As mesmas variáveis de ambiente precisam estar configuradas na execução da IDE.

## 3. 💻 Abrir e usar o frontend

1. Abra `http://localhost:5500/index.html` (ou `http://127.0.0.1:5500/index.html`) depois de iniciar o servidor da pasta `view`.
2. Entre com o e-mail e a senha usados em `BOOTSTRAP_ADMIN_EMAIL` e `BOOTSTRAP_ADMIN_PASSWORD`.
3. Após o login, o navegador guarda o token e abre o painel (`index.html#dashboard`). `dashboard.html` é um atalho protegido para esse painel; sem sessão, redireciona ao login. Um token expirado também encerra a sessão.
4. Clique em **Sair** para apagar o token e voltar à tela de login.

Para criar uma conta sem ser administrador, clique em **Criar conta**. O cadastro público sempre cria um CIDADAO. Depois de entrar, use **Alterar senha**; informe a senha atual, a nova senha e a confirmação. O painel de GESTOR_ABRIGO lista somente os abrigos vinculados ao gestor autenticado; ADMIN mantém a visão administrativa global e CIDADAO pode consultar abrigos públicos.

Para demonstrar a proteção do painel, abra `http://localhost:5500/dashboard.html` em uma janela sem sessão: ela deve voltar ao login. Entre como `GESTOR_ABRIGO` para mostrar que a lista contém apenas os abrigos desse gestor. Clique em **Sair** e confirme que voltou ao login e que `hydrosysToken` foi removido do `localStorage` nas ferramentas de desenvolvedor do navegador.

Se a página não carregar os dados, confira se o terminal do backend continua aberto e se o endereço da API é `http://localhost:8080`.

## 4. 🔑 Contas e perfis para demonstração

| Perfil | O que pode fazer | Como obter |
|---|---|---|
| `ROLE_ADMIN` | Administrar todos os recursos. | Use o e-mail e senha configurados nas variáveis `BOOTSTRAP_ADMIN_EMAIL` e `BOOTSTRAP_ADMIN_PASSWORD`. No exemplo acima: `operador@hydrosys.com` / `senha123`. |
| `ROLE_CIDADAO` | Consultar informações e administrar o próprio cadastro. | Na tela, clique em **Criar conta** e escolha e-mail e senha. |
| `ROLE_GESTOR_ABRIGO` | Administrar os próprios abrigos e consultar alertas e pontos monitorados. | Crie uma conta CIDADAO; depois, entre como ADMIN e altere o perfil dela para `GESTOR_ABRIGO` em `PUT /usuario/{id}`. O usuário deve entrar novamente para receber um token com as novas permissões. |

O administrador inicial só é criado quando as variáveis de ambiente são informadas e o e-mail ainda não está cadastrado. Se a conta já existir no banco, iniciar a aplicação novamente não troca a senha dela.

## 5. 🧪 Testar com Postman

O projeto inclui a collection [HydroSys_AV2.postman_collection.json](./HydroSys_AV2.postman_collection.json). Ela cobre os 35 critérios de endpoints do PDF: CRUD das sete entidades (28 operações) e os sete testes de relacionamento. Também verifica autenticação, autorização, validação, erros e CORS.

1. Inicie o backend e importe `HydroSys_AV2.postman_collection.json` pelo menu **Import → File**.
2. Na collection, abra **Variables** e ajuste `adminEmail` e `adminPassword` para as credenciais configuradas no backend.
3. Execute a collection inteira pelo **Collection Runner**, mantendo a ordem das requisições. Ela inclui listagens autenticadas, acesso sem token (401), cadastro/atualização/consulta, relacionamentos, `GET /erro` (404), validação (400), conflito (409), CORS e acesso cruzado (403).
4. Não execute uma pasta isoladamente: os fluxos seguintes dependem dos tokens e IDs salvos pelas respostas anteriores. A última pasta remove os dados de demonstração criados pela collection.

Se uma requisição falhar, corrija a causa antes de continuar: as seguintes podem depender do token ou do ID que ela deveria salvar. Se a execução for interrompida antes da última pasta, alguns dados de demonstração poderão permanecer no banco.

Se preferir montar as chamadas manualmente, use os exemplos abaixo:

1. **Criar a requisição de login:** no Postman, clique em **New → HTTP Request**, escolha o método `POST` e informe `http://localhost:8080/login`. Abra **Body → raw → JSON** e cole:

   ```json
   {
     "email": "operador@hydrosys.com",
     "senha": "senha123"
   }
   ```

2. **Guardar o token:** a resposta contém o cabeçalho `Authorization: Bearer ...`. Na aba **Scripts → Post-response** (ou **Tests**, dependendo da versão do Postman), salve o token e o ID do usuário:

   ```javascript
   const authorization = pm.response.headers.get("Authorization");
   pm.environment.set("token", authorization.replace(/^Bearer\s+/, ""));
   pm.environment.set("usuarioId", pm.response.json().id);
   ```

3. **Usar o token:** nas outras requisições, abra **Authorization**, escolha **Bearer Token** e informe `{{token}}`. Por exemplo, `GET http://localhost:8080/abrigo`.
4. **Cadastrar cidadão:** envie `POST http://localhost:8080/usuario` com `nome`, `email` e `senha`. Para criar usuário público, a senha deve ter entre 8 e 72 caracteres.
5. **Alterar a própria senha:** envie `PUT http://localhost:8080/usuario/{{usuarioId}}` com o Bearer Token e este corpo:

   ```json
   {
     "senhaAtual": "senha-anterior",
     "senha": "NovaSenha123"
   }
   ```

## Testes automatizados

Para executar os testes, abra um terminal na pasta `api-hydrosys` e rode:

```powershell
.\mvnw.cmd test
```

Os testes de integração usam H2 em memória; isso não significa que o H2 Console esteja disponível durante a execução normal da aplicação.
