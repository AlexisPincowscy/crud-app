# CRUD App

A interface Angular 20 e a API Java 17 com Spring Boot 3.5 rodam separadamente. O Angular renderiza as telas e envia requisições JSON. A API valida os dados e persiste os cadastros no H2 com Spring Data JPA. As senhas são armazenadas como hash PBKDF2.

## Rodar localmente

No terminal do backend, a partir da raiz do repositório:

```powershell
cd backend
mvn spring-boot:run
```

No terminal do frontend, a partir da raiz do repositório:

```powershell
npm ci
npm start
```

Abra [http://localhost:4200/users](http://localhost:4200/users). O proxy de desenvolvimento encaminha `/api/**` para `127.0.0.1:8080`. O H2 grava em `backend/data/` quando iniciado nessa pasta. O projeto é para estudo local e não inclui autenticação.

## Organização do backend

| Pacote | Responsabilidade |
| --- | --- |
| `controller` | Endpoints REST, validação da entrada e respostas HTTP |
| `dto` | Contratos JSON de entrada e saída |
| `service` | Interface com as operações de usuário |
| `service.impl` | Implementação, regras do cadastro, transações e conversão para DTO |
| `model` | Entidade JPA e seus dados |
| `repository` | Acesso aos dados com Spring Data JPA |
| `config` | Configuração do bean que calcula o hash de senha |

## Contrato HTTP

| Método | Caminho | Sucesso |
| --- | --- | --- |
| GET | `/api/users` | 200 com a lista |
| GET | `/api/users/{id}` | 200 com o usuário |
| POST | `/api/users` | 201 com o usuário e o cabeçalho `Location` |
| PUT | `/api/users/{id}` | 200 com o usuário atualizado |
| DELETE | `/api/users/{id}` | 204 |

Entradas inválidas retornam 400. Um UUID válido sem usuário associado retorna 404 nas rotas por ID. POST e PUT usam `fullName`, `birthDate` (AAAA-MM-DD), `email`, `password` e `address` com `state`, `street` e `number` (string). A senha é obrigatória no POST e pode ser omitida no PUT para manter a atual.

## Estudar padrões GoF no fluxo do cadastro

Coloque breakpoints em `UserController.create` e `UserServiceImpl.create`. Ao cadastrar no Angular, acompanhe a chamada HTTP até o H2.

| Padrão | Onde observar |
| --- | --- |
| Strategy | O serviço usa a interface `PasswordEncoder`. A configuração injeta o encoder PBKDF2. |
| Proxy | O Spring aplica `@Transactional` às chamadas ao bean de serviço. Experimente lançar uma exceção de runtime depois de alterar a entidade em um PUT e confira o rollback com um GET. |
| Adapter | O `DispatcherServlet` usa um `HandlerAdapter` para invocar o método anotado no controller. |
