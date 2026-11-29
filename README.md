# Sistema de Mudanças — Spring Boot + Angular 22

Estudo de caso de um sistema CRUD para uma empresa de mudanças, com três
entidades: **clientes**, **orçamentos** e **mudanças**.

O projeto reúne:

- **`api/`** — back-end Spring Boot 4 com Spring Data JPA, Lombok, MySQL/H2,
  API REST e telas Thymeleaf na porta **8080**;
- **`frontend-angular/`** — interface Angular 22 standalone com listagem,
  filtro, cadastro, edição e exclusão de clientes na porta **4200**;
- **`docs/`** — descrição do caso, coleções Postman, relatório de execução e
  prints das telas Thymeleaf e Angular.

## Estrutura

```text
sistemamudancas/
├── api/                          # Spring Boot + Lombok + MySQL + Thymeleaf
│   ├── database/
│   │   └── sistemamudancas.sql   # script do MySQL
│   ├── src/main/java/...         # entities, repositories, services, controllers
│   ├── src/main/resources/
│   │   ├── templates/            # telas Thymeleaf
│   │   └── static/css/           # CSS das telas Thymeleaf
│   ├── mvnw
│   └── pom.xml
├── frontend-angular/             # Angular 22 (sem node_modules no Git)
│   ├── proxy.conf.json           # /clienteapi -> http://127.0.0.1:8080
│   └── src/app/
│       ├── models/cliente.model.ts
│       ├── services/cliente.ts
│       └── clientes/             # .ts, .html e .css
├── docs/
│   ├── README.md                 # descrição do caso e evidências
│   ├── postman/                  # coleções e relatório do newman
│   └── telas/                    # prints das telas 8080 e 4200
└── README.md
```

## Requisitos

- Java 25 ou superior;
- Node.js 22.22.3+, 24.15.0+ ou 26+ (exigência do Angular CLI 22);
- MySQL 8 (opcional — o padrão é H2 em memória).

> Se estiver usando nvm, instale uma versão compatível antes de rodar o Angular:
> `nvm install 24.15.0 && nvm use 24.15.0`.

## 1. Executar o back-end (porta 8080)

```bash
cd api
chmod +x mvnw
./mvnw spring-boot:run
```

Telas Thymeleaf:

- <http://localhost:8080/>
- <http://localhost:8080/clientes>
- <http://localhost:8080/orcamentos>
- <http://localhost:8080/mudancas>

A API REST fica em:

- <http://localhost:8080/clienteapi>
- <http://localhost:8080/orcamentoapi>
- <http://localhost:8080/mudancaapi>

### MySQL (opcional)

```bash
mysql -u root -p < api/database/sistemamudancas.sql
cd api
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

Ajuste usuário e senha em `api/src/main/resources/application-mysql.properties`.

## 2. Executar o front-end Angular (porta 4200)

Em outro terminal:

```bash
cd frontend-angular
npm install
npm start
```

Acesse <http://127.0.0.1:4200>. O script `npm start` já usa o
`proxy.conf.json`, que encaminha `/clienteapi` para `http://127.0.0.1:8080`.

Para executar manualmente:

```bash
npx ng serve --host 127.0.0.1 --port 4200 --proxy-config proxy.conf.json
```

## 3. O que a tela Angular faz

| Operação | Ação na tela | Endpoint |
|----------|--------------|----------|
| READ | Abrir a lista ou clicar em **Atualizar** | `GET /clienteapi` |
| SEARCH | Digitar no campo de pesquisa | filtro local na lista |
| CREATE | **+ Novo cliente**, preencher e salvar | `POST /clienteapi` |
| UPDATE | **Editar**, alterar e salvar | `PUT /clienteapi/{id}` |
| DELETE | **Excluir** e confirmar | `DELETE /clienteapi/{id}` |

A tela segue o mesmo padrão visual das telas Thymeleaf e trata os erros 400,
404 e 409 devolvidos pela API (por exemplo, CPF duplicado).

## 4. Lombok

As entidades em `api/src/main/java/com/fatec/sistemamudancas/entity/` usam
`@Getter` e `@Setter` do Lombok, mantendo os construtores exigidos pelo JPA e
pelo Jackson. O `pom.xml` já configura o Lombok como `annotationProcessorPaths`
no `maven-compiler-plugin`.

## 5. Postman e evidências

As coleções estão em `docs/postman/`:

- `SistemaMudancas.postman_collection.json` — coleção simples do projeto;
- `SistemaMudancas-CRUD.postman_collection.json` — coleção autoexecutável que
  cria cliente, orçamento e mudança, captura os IDs e exclui na ordem inversa;
- `newman-report.json` — relatório de execução da coleção autoexecutável.

A descrição completa do caso e os prints estão em
[`docs/README.md`](docs/README.md).

## 6. Observações

- As classes Java da API não foram alteradas nesta etapa; o Angular consome os
  mesmos endpoints já usados pelo Postman e pelas telas Thymeleaf.
- O banco padrão é o H2 em memória. Para usar MySQL, execute o script e o
  profile `mysql`.
- O `node_modules` do Angular não deve ser enviado ao GitHub; o `.gitignore`
  já o ignora.
