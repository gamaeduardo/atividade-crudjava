# Postman — Sistema de Mudanças

Esta pasta reúne as coleções e o relatório de execução da API REST.

## Arquivos

| Arquivo | Descrição |
|---------|-----------|
| `SistemaMudancas.postman_collection.json` | Coleção simples, organizada por entidade, para uso manual no Postman. |
| `SistemaMudancas-CRUD.postman_collection.json` | Coleção autoexecutável, com captura de IDs em variáveis e exclusão na ordem inversa. |
| `newman-report.json` | Relatório JSON gerado pelo newman na execução da coleção autoexecutável. |

## Como importar no Postman

1. Abra o Postman.
2. Clique em **Import**.
3. Selecione `SistemaMudancas-CRUD.postman_collection.json`.
4. Confirme que a variável `baseUrl` aponta para `http://localhost:8080`.
5. Inicie a API (`cd api && ./mvnw spring-boot:run`).
6. Execute a coleção com o **Collection Runner**.

A coleção cria um cliente, um orçamento e uma mudança; guarda os IDs gerados nas
variáveis `clienteId`, `orcamentoId` e `mudancaId`; e exclui os registros na
ordem inversa. Assim, ela pode ser executada várias vezes sem depender de IDs
fixos.

## Como executar pelo newman

```bash
npx newman run docs/postman/SistemaMudancas-CRUD.postman_collection.json \
  --reporters cli,json \
  --reporter-json-export docs/postman/newman-report.json
```

## Resultado validado

```text
requests:     15
failed:        0
test-scripts: 15
assertions:   27
duration:     ~1,6 s
```

### Endpoints validados

| Método | Endpoint | Resultado |
|--------|----------|-----------|
| POST | `/clienteapi` | 201 Created |
| GET | `/clienteapi` | 200 OK |
| GET | `/clienteapi/{id}` | 200 OK |
| PUT | `/clienteapi/{id}` | 200 OK |
| POST | `/orcamentoapi` | 201 Created |
| GET | `/orcamentoapi` | 200 OK |
| GET | `/orcamentoapi/{id}` | 200 OK |
| PUT | `/orcamentoapi/{id}` | 200 OK |
| POST | `/mudancaapi` | 201 Created |
| GET | `/mudancaapi` | 200 OK |
| GET | `/mudancaapi/{id}` | 200 OK |
| PUT | `/mudancaapi/{id}` | 200 OK |
| DELETE | `/mudancaapi/{id}` | 204 No Content |
| DELETE | `/orcamentoapi/{id}` | 204 No Content |
| DELETE | `/clienteapi/{id}` | 204 No Content |

## Observação sobre a coleção simples

A coleção `SistemaMudancas.postman_collection.json` foi mantida como material
didático original. Ela usa IDs fixos (`/1`) e, por isso, deve ser executada em
um banco recém-iniciado. Para execuções repetidas e para a evidência oficial,
use a coleção `SistemaMudancas-CRUD.postman_collection.json`.
