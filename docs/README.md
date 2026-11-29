# Estudo de caso — Sistema de Mudanças

## 1. Descrição do caso

O **Sistema de Mudanças** é um estudo de caso de uma empresa de mudanças
residenciais e comerciais. O sistema controla três cadastros integrados:

| Entidade | Responsabilidade | Principais campos |
|----------|------------------|-------------------|
| **Cliente** | Pessoa que contrata a mudança | nome, CPF, telefone, endereço de origem |
| **Orçamento** | Proposta de mudança para um cliente | cliente, endereço de destino, valor estimado, data |
| **Mudança** | Execução de um orçamento aprovado | orçamento, data, status, observações |

### Regras de negócio mantidas

- O CPF do cliente é único; CPF repetido retorna **409 Conflict**.
- Um orçamento só pode ser cadastrado para um cliente existente.
- Uma mudança só pode ser cadastrada para um orçamento existente.
- Os status da mudança são: **1 = Agendada**, **2 = Em andamento**,
  **3 = Concluída** e **4 = Cancelada**.
- A exclusão de cliente ou orçamento com dependentes é tratada pelo banco
  (`ON DELETE CASCADE` no script MySQL).

## 2. Objetivo da evolução

Consolidar o back-end Spring Boot existente com uma nova interface
**Angular 22**, sem alterar as classes Java já funcionais:

- manter a API REST e o banco MySQL/H2;
- manter as telas **Thymeleaf na porta 8080**;
- criar a interface **Angular na porta 4200** consumindo a API REST;
- documentar os testes do Postman e os prints das duas interfaces.

## 3. Arquitetura

```text
Navegador
├── http://localhost:8080  -> Thymeleaf (Spring Boot)
└── http://localhost:4200  -> Angular 22
                                 |
                                 | proxy /clienteapi
                                 v
                          http://127.0.0.1:8080
                                 |
                          Controllers REST
                                 |
                          Services / Repositories
                                 |
                          MySQL 8 (ou H2 em memória)
```

| Aplicação | Porta | Tecnologia |
|-----------|-------|------------|
| Back-end + Thymeleaf | 8080 | Spring Boot 4, Spring Data JPA, Lombok, Thymeleaf |
| Front-end | 4200 | Angular 22 standalone, HttpClient, FormsModule |
| Banco padrão | — | H2 em memória |
| Banco opcional | 3306 | MySQL 8 |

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

| Métrica | Resultado |
|---------|-----------|
| Requisições executadas | **15** |
| Falhas | **0** |
| Scripts de teste | **15** |
| Asserções | **27** |
| Tempo total | ~1,6 s |

Sequência validada:

| # | Requisição | Status |
|---|------------|--------|
| 1 | `POST /clienteapi` | 201 Created |
| 2 | `GET /clienteapi` | 200 OK |
| 3 | `GET /clienteapi/{id}` | 200 OK |
| 4 | `PUT /clienteapi/{id}` | 200 OK |
| 5 | `POST /orcamentoapi` | 201 Created |
| 6 | `GET /orcamentoapi` | 200 OK |
| 7 | `GET /orcamentoapi/{id}` | 200 OK |
| 8 | `PUT /orcamentoapi/{id}` | 200 OK |
| 9 | `POST /mudancaapi` | 201 Created |
| 10 | `GET /mudancaapi` | 200 OK |
| 11 | `GET /mudancaapi/{id}` | 200 OK |
| 12 | `PUT /mudancaapi/{id}` | 200 OK |
| 13 | `DELETE /mudancaapi/{id}` | 204 No Content |
| 14 | `DELETE /orcamentoapi/{id}` | 204 No Content |
| 15 | `DELETE /clienteapi/{id}` | 204 No Content |

O relatório completo, com tempos e corpos de resposta, está em
[`postman/newman-report.json`](postman/newman-report.json).

## 6. Evidências das telas Thymeleaf (8080)

### Lista de clientes

![Clientes no Thymeleaf](telas/thymeleaf-clientes-8080.png)

### Lista de orçamentos

![Orçamentos no Thymeleaf](telas/thymeleaf-orcamentos-8080.png)

### Lista de mudanças

![Mudanças no Thymeleaf](telas/thymeleaf-mudancas-8080.png)

### Formulário de cliente

![Formulário de cliente no Thymeleaf](telas/thymeleaf-cliente-form-8080.png)

## 7. Evidências da tela Angular (4200)

### Listagem inicial

![Lista de clientes no Angular](telas/angular-clientes-4200.png)

### Filtro local

O filtro pesquisa por ID, nome, CPF, telefone ou endereço sem chamar a API
novamente.

![Filtro no Angular](telas/angular-filtro-4200.png)

### Cadastro (CREATE)

![Formulário de cadastro no Angular](telas/angular-cadastro-4200.png)

Após salvar, o Angular envia `POST /clienteapi` e atualiza a lista:

![Cliente cadastrado no Angular](telas/angular-cadastro-sucesso-4200.png)

### Edição (UPDATE)

![Formulário de edição no Angular](telas/angular-edicao-4200.png)

Após salvar, o Angular envia `PUT /clienteapi/{id}`:

![Cliente atualizado no Angular](telas/angular-edicao-sucesso-4200.png)

### Exclusão (DELETE)

Após confirmar, o Angular envia `DELETE /clienteapi/{id}`:

![Cliente excluído no Angular](telas/angular-exclusao-sucesso-4200.png)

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

O `proxy.conf.json` encaminha `/clienteapi` para `http://127.0.0.1:8080`,
evitando problemas de CORS durante o desenvolvimento.

### Postman/newman

```bash
npx newman run docs/postman/SistemaMudancas-CRUD.postman_collection.json
```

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
│   └── src/app/
│       ├── models/cliente.model.ts
│       ├── services/cliente.ts
│       └── clientes/
│           ├── clientes.ts
│           ├── clientes.html
│           └── clientes.css
├── docs/
│   ├── README.md
│   ├── postman/
│   └── telas/
└── README.md
```

## 10. Considerações

- As classes Java da API não foram alteradas nesta etapa; o Angular consome os
  mesmos endpoints já usados pelo Postman e pelo Thymeleaf.
- A interface Angular implementa o CRUD completo de **clientes**, seguindo o
  mesmo padrão visual e didático das telas Thymeleaf.
- Os cadastros de orçamentos e mudanças continuam disponíveis na API REST e nas
  telas Thymeleaf; o mesmo padrão de Model/Service/Component pode ser replicado
  para essas entidades.
- O `node_modules` não faz parte da entrega; ele é recriado com `npm install`.
