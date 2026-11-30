# Estudo de caso — Sistema de Mudanças

## 1. Descrição do caso

O **Sistema de Mudanças** é um estudo de caso de uma empresa de mudanças
residenciais e comerciais. O sistema controla três cadastros integrados:

| Entidade      | Responsabilidade                    | Principais campos                                  |
| ------------- | ----------------------------------- | -------------------------------------------------- |
| **Cliente**   | Pessoa que contrata a mudança       | nome, CPF, telefone, endereço de origem            |
| **Orçamento** | Proposta de mudança para um cliente | cliente, endereço de destino, valor estimado, data |
| **Mudança**   | Execução de um orçamento aprovado   | orçamento, data, status, observações               |

### Regras de negócio mantidas

- O CPF do cliente é único; CPF repetido retorna **409 Conflict**.
- Um orçamento só pode ser cadastrado para um cliente existente.
- Uma mudança só pode ser cadastrada para um orçamento existente.
- Os status da mudança são: **1 = Agendada**, **2 = Em andamento**,
  **3 = Concluída** e **4 = Cancelada**.
- A exclusão de cliente ou orçamento com dependentes é tratada pelo banco
  (`ON DELETE CASCADE` no script MySQL).

## 2. Objetivo da evolução

Consolidar o back-end Spring Boot existente com uma nova interface com o
**Angular 22**, sem alterar as classes Java já funcionais:

- manter a API REST e o banco MySQL/H2;
- manter as telas **Thymeleaf na porta 8080**;
- criar a interface **Angular na porta 4200** consumindo a mesma api;

## 3. Arquitetura

```text
Navegador
├── http://localhost:8080  -> Thymeleaf (Spring Boot)
└── http://localhost:4200  -> Angular 22
                                 |
                                 | proxy /clienteapi /orcamentoapi /mudancaapi
                                 v
                          http://127.0.0.1:8080
                                 |
                          Controllers REST
                                 |
                          Services / Repositories
                                 |
                          MySQL 8 (ou H2 em memória)
```

| Aplicação            | Porta | Tecnologia                                             |
| -------------------- | ----- | ------------------------------------------------------ |
| Back-end + Thymeleaf | 8080  | Spring Boot 4, Spring Data JPA, Lombok, Thymeleaf      |
| Front-end            | 4200  | Angular 22 standalone, Router, HttpClient, FormsModule |
| Banco padrão         | —     | H2 em memória                                          |
| Banco opcional       | 3306  | MySQL 8                                                |

A interface Angular mantém o **mesmo design das telas Thymeleaf**: o arquivo
`api/src/main/resources/static/css/estilos.css` foi copiado para
`frontend-angular/src/styles.css` e o mesmo menu, cabeçalho, painéis, tabelas,
formulários e mensagens são usados nas quatro telas.

## 4. Lombok

As entidades `ClienteEntity`, `OrcamentoEntity` e `MudancaEntity` usam
`@Getter` e `@Setter` do Lombok. Os construtores sem argumentos continuam
explícitos porque são exigidos pelo JPA e pelo Jackson.

O `pom.xml` configura o Lombok no `maven-compiler-plugin`:

```xml
<annotationProcessorPaths>
  <path>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <version>${lombok.version}</version>
  </path>
</annotationProcessorPaths>
```

O build foi validado com:

```bash
cd api
./mvnw -DskipTests package
```

## 5. Evidências do Postman

As coleções estão em [`postman/`](postman/):

- [`SistemaMudancas.postman_collection.json`](postman/SistemaMudancas.postman_collection.json)
  — coleção simples do projeto;
- [`SistemaMudancas-CRUD.postman_collection.json`](postman/SistemaMudancas-CRUD.postman_collection.json)
  — coleção autoexecutável, com captura de IDs e exclusão na ordem inversa;
- [`newman-report.json`](postman/newman-report.json) — relatório da execução.

Comando utilizado:

```bash
npx newman run docs/postman/SistemaMudancas-CRUD.postman_collection.json \
  --reporters cli,json \
  --reporter-json-export docs/postman/newman-report.json
```

Resultado da execução:

| Métrica                | Resultado |
| ---------------------- | --------- |
| Requisições executadas | **15**    |
| Falhas                 | **0**     |
| Scripts de teste       | **15**    |
| Asserções              | **27**    |
| Tempo total            | ~1,6 s    |

Sequência validada:

| #   | Requisição                  | Status         |
| --- | --------------------------- | -------------- |
| 1   | `POST /clienteapi`          | 201 Created    |
| 2   | `GET /clienteapi`           | 200 OK         |
| 3   | `GET /clienteapi/{id}`      | 200 OK         |
| 4   | `PUT /clienteapi/{id}`      | 200 OK         |
| 5   | `POST /orcamentoapi`        | 201 Created    |
| 6   | `GET /orcamentoapi`         | 200 OK         |
| 7   | `GET /orcamentoapi/{id}`    | 200 OK         |
| 8   | `PUT /orcamentoapi/{id}`    | 200 OK         |
| 9   | `POST /mudancaapi`          | 201 Created    |
| 10  | `GET /mudancaapi`           | 200 OK         |
| 11  | `GET /mudancaapi/{id}`      | 200 OK         |
| 12  | `PUT /mudancaapi/{id}`      | 200 OK         |
| 13  | `DELETE /mudancaapi/{id}`   | 204 No Content |
| 14  | `DELETE /orcamentoapi/{id}` | 204 No Content |
| 15  | `DELETE /clienteapi/{id}`   | 204 No Content |

## 6. Evidências das telas Thymeleaf (8080)

### Lista de clientes

![Clientes no Thymeleaf](telas/thymeleaf-clientes-8080.png)

### Lista de orçamentos

![Orçamentos no Thymeleaf](telas/thymeleaf-orcamentos-8080.png)

### Lista de mudanças

![Mudanças no Thymeleaf](telas/thymeleaf-mudancas-8080.png)

### Tela inicial

![Início no Thymeleaf](telas/thymeleaf-inicio-8080.png)

### Formulário de cliente

![Formulário de cliente no Thymeleaf](telas/thymeleaf-cliente-form-8080.png)

### Formulário de orçamento

![Formulário de orçamento no Thymeleaf](telas/thymeleaf-orcamento-form-8080.png)

### Formulário de mudança

![Formulário de mudança no Thymeleaf](telas/thymeleaf-mudanca-form-8080.png)

## 7. Evidências da interface Angular (4200)

A interface Angular reproduz as mesmas telas, com os mesmos estilos, menus e
opções do Thymeleaf. As rotas são `/` (Início), `/clientes`, `/orcamentos` e
`/mudancas`.

### Tela inicial

![Início no Angular](telas/angular-inicio-4200.png)

### Lista de clientes

![Clientes no Angular](telas/angular-clientes-4200.png)

### Lista de orçamentos

![Orçamentos no Angular](telas/angular-orcamentos-4200.png)

### Lista de mudanças

![Mudanças no Angular](telas/angular-mudancas-4200.png)

### Filtro local

O filtro pesquisa por ID, nome, CPF, telefone ou endereço sem chamar a API
novamente.

![Filtro no Angular](telas/angular-filtro-4200.png)

### Cadastro de cliente (CREATE)

![Formulário de cadastro no Angular](telas/angular-cadastro-4200.png)

Após salvar, o Angular envia `POST /clienteapi` e atualiza a lista:

![Cliente cadastrado no Angular](telas/angular-cadastro-sucesso-4200.png)

### Edição de cliente (UPDATE)

![Formulário de edição no Angular](telas/angular-edicao-4200.png)

Após salvar, o Angular envia `PUT /clienteapi/{id}`:

![Cliente atualizado no Angular](telas/angular-edicao-sucesso-4200.png)

### Exclusão de cliente (DELETE)

Após confirmar, o Angular envia `DELETE /clienteapi/{id}`:

![Cliente excluído no Angular](telas/angular-exclusao-sucesso-4200.png)

### Formulários de orçamento e mudança

Os formulários de orçamento e mudança também seguem o padrão do Thymeleaf,
carregando os clientes e os orçamentos existentes nos campos de seleção:

![Formulário de orçamento no Angular](telas/angular-orcamento-form-4200.png)

![Formulário de mudança no Angular](telas/angular-mudanca-form-4200.png)

## 8. Roteiro para reproduzir

### Back-end

```bash
cd api
./mvnw spring-boot:run
```

- Thymeleaf: <http://localhost:8080/clientes>
- API: <http://localhost:8080/clienteapi>

### Front-end

Em outro terminal:

```bash
cd frontend-angular
npm install
npm start
```

- Angular: <http://127.0.0.1:4200>

O `proxy.conf.json` encaminha `/clienteapi`, `/orcamentoapi` e `/mudancaapi`
para `http://127.0.0.1:8080`, evitando problemas de CORS durante o
desenvolvimento.

## 9. Estrutura da entrega

```text
sistemamudancas/
├── api/                          # Spring Boot completo
│   ├── database/sistemamudancas.sql
│   ├── src/main/java/...
│   ├── src/main/resources/templates/
│   └── pom.xml
├── frontend-angular/             # Angular 22 (sem node_modules)
│   ├── proxy.conf.json
│   └── src/
│       ├── styles.css            # CSS idêntico ao do Thymeleaf
│       └── app/
│           ├── app.routes.ts
│           ├── nav/              # menu compartilhado
│           ├── inicio/           # cartões com totais
│           ├── clientes/         # CRUD de clientes
│           ├── orcamentos/       # CRUD de orçamentos
│           ├── mudancas/         # CRUD de mudanças
│           ├── models/
│           └── services/
├── docs/
│   ├── README.md
│   ├── postman/
│   └── telas/
└── README.md
```

## 10. Considerações

- As classes Java da API não foram alteradas nesta etapa como o senhor pediu e o Angular consome os
  mesmos endpoints já usados no Postman e no Thymeleaf.
- A interface Angular implementa o CRUD completo de **clientes**,
  **orçamentos** e **mudanças**, além da tela **Início**, seguindo o mesmo
  padrão visual, os mesmos menus e as mesmas opções das telas Thymeleaf.
- O `styles.css` do Angular é uma cópia do CSS do Thymeleaf, por isso
  as duas interfaces têm a mesma aparência.
