# Sistema de Mudanças

Sistema CRUD de **clientes**, **orçamentos** e **mudanças** desenvolvido com
**Spring Boot 4 + Spring Data JPA + Thymeleaf**.

> Esta pasta contém o back-end (porta 8080). A interface Angular 22 está em
> [`../frontend-angular`](../frontend-angular) e roda na porta 4200.

O projeto possui:

- API REST completa para testes no Postman;
- telas HTML/CSS (Thymeleaf) para cadastrar, listar, editar e excluir;
- banco H2 em memória para rodar sem configuração;
- script SQL para MySQL;
- coleção Postman pronta para importar.

---

## 1. Requisitos

- Java 25 ou superior (o projeto está configurado para Java 25);
- Maven Wrapper incluído no projeto (`mvnw`).

---

## 2. Como executar

Na pasta `api`:

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

Acesse:

- Página inicial: <http://localhost:8080>
- Clientes: <http://localhost:8080/clientes>
- Orçamentos: <http://localhost:8080/orcamentos>
- Mudanças: <http://localhost:8080/mudancas>

O banco padrão é o **H2 em memória**. Os dados são apagados quando a aplicação
é encerrada.

### Console do H2

Acesse <http://localhost:8080/h2-console> e informe:

| Campo    | Valor                              |
|----------|------------------------------------|
| JDBC URL | `jdbc:h2:mem:sistemamudancas`      |
| Usuário  | `sa`                               |
| Senha    | *(vazia)*                          |

---

## 3. Banco de dados MySQL (opcional)

O script está em [`database/sistemamudancas.sql`](database/sistemamudancas.sql).
Ele cria o banco, as três tabelas, os relacionamentos e dados de exemplo.

```bash
mysql -u root -p < database/sistemamudancas.sql
```

Ajuste usuário e senha em
[`src/main/resources/application-mysql.properties`](src/main/resources/application-mysql.properties)
e inicie com o profile `mysql`:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

Também é possível iniciar pelo jar:

```bash
./mvnw clean package
java -jar target/sistemamudancas-0.0.1-SNAPSHOT.jar --spring.profiles.active=mysql
```

---

## 4. API REST (Postman)

Base: `http://localhost:8080`

### Clientes

| Método | Endpoint              | Descrição                    |
|--------|-----------------------|------------------------------|
| POST   | `/clienteapi`         | Cria um cliente              |
| GET    | `/clienteapi`         | Lista todos os clientes      |
| GET    | `/clienteapi/{id}`    | Busca cliente por ID         |
| PUT    | `/clienteapi/{id}`    | Atualiza cliente por ID      |
| DELETE | `/clienteapi/{id}`    | Exclui cliente por ID        |

Exemplo de JSON para **POST/PUT**:

```json
{
  "nomeCliente": "Ana Souza",
  "cpf": "12345678901",
  "telefone": "(11) 99999-1111",
  "enderecoOrigem": "Rua das Flores, 100 - São Paulo/SP"
}
```

### Orçamentos

| Método | Endpoint               | Descrição                    |
|--------|------------------------|------------------------------|
| POST   | `/orcamentoapi`        | Cria um orçamento            |
| GET    | `/orcamentoapi`        | Lista todos os orçamentos    |
| GET    | `/orcamentoapi/{id}`   | Busca orçamento por ID       |
| PUT    | `/orcamentoapi/{id}`   | Atualiza orçamento por ID    |
| DELETE | `/orcamentoapi/{id}`   | Exclui orçamento por ID      |

Exemplo de JSON para **POST/PUT**:

```json
{
  "idCliente": 1,
  "enderecoDestino": "Rua Nova, 45 - Campinas/SP",
  "valorEstimado": 1200.00,
  "dataOrcamento": "2026-12-01T09:00:00"
}
```

> O `idCliente` precisa existir. Cadastre um cliente antes.

### Mudanças

| Método | Endpoint              | Descrição                    |
|--------|-----------------------|------------------------------|
| POST   | `/mudancaapi`         | Cria uma mudança             |
| GET    | `/mudancaapi`         | Lista todas as mudanças      |
| GET    | `/mudancaapi/{id}`    | Busca mudança por ID         |
| PUT    | `/mudancaapi/{id}`    | Atualiza mudança por ID      |
| DELETE | `/mudancaapi/{id}`    | Exclui mudança por ID        |

Exemplo de JSON para **POST/PUT**:

```json
{
  "idOrcamento": 1,
  "dataMudanca": "2026-12-10T08:00:00",
  "status": 1,
  "observacoes": "Mudança residencial. Levar caixas já embaladas."
}
```

Status possíveis:

| Código | Descrição    |
|--------|--------------|
| 1      | Agendada     |
| 2      | Em andamento |
| 3      | Concluída    |
| 4      | Cancelada    |

> O `idOrcamento` precisa existir. Cadastre um orçamento antes.

### Códigos de resposta

| Código | Significado                                      |
|--------|--------------------------------------------------|
| 200    | Consulta/atualização realizada                   |
| 201    | Registro criado                                  |
| 204    | Registro excluído                                |
| 400    | Cliente/orçamento informado não existe           |
| 404    | Registro não encontrado                          |
| 409    | Dados duplicados/inválidos (ex.: CPF repetido)   |

### Coleção Postman

Importe o arquivo
[`../docs/postman/SistemaMudancas.postman_collection.json`](../docs/postman/SistemaMudancas.postman_collection.json)
no Postman. A variável `baseUrl` já aponta para `http://localhost:8080`.

A coleção autoexecutável
[`../docs/postman/SistemaMudancas-CRUD.postman_collection.json`](../docs/postman/SistemaMudancas-CRUD.postman_collection.json)
cria cliente, orçamento e mudança, captura os IDs e exclui na ordem inversa.
Ela pode ser executada no Postman Runner ou pelo newman.

---

## 5. Telas Thymeleaf

As telas usam os mesmos `Services` da API REST:

| Tela                  | Endereço              |
|-----------------------|-----------------------|
| Página inicial        | `/`                   |
| Lista de clientes     | `/clientes`           |
| Novo cliente          | `/clientes/novo`      |
| Editar cliente        | `/clientes/editar/{id}` |
| Lista de orçamentos   | `/orcamentos`         |
| Novo orçamento        | `/orcamentos/novo`    |
| Editar orçamento      | `/orcamentos/editar/{id}` |
| Lista de mudanças     | `/mudancas`           |
| Nova mudança          | `/mudancas/novo`      |
| Editar mudança        | `/mudancas/editar/{id}` |

O CSS fica em `src/main/resources/static/css/estilos.css` e os templates em
`src/main/resources/templates`.

---

## 6. Estrutura do projeto

```text
api/
├── database/
│   └── sistemamudancas.sql          # script MySQL
├── src/main/java/com/fatec/sistemamudancas/
│   ├── controller/
│   │   ├── ClienteController.java   # API REST
│   │   ├── OrcamentoController.java
│   │   ├── MudancaController.java
│   │   ├── ApiExceptionHandler.java
│   │   └── pagina/                  # controllers das telas
│   ├── entity/
│   │   ├── ClienteEntity.java
│   │   ├── OrcamentoEntity.java
│   │   └── MudancaEntity.java
│   ├── repository/
│   ├── service/
│   └── SistemamudancasApplication.java
└── src/main/resources/
    ├── application.properties
    ├── application-mysql.properties
    ├── static/css/estilos.css
    └── templates/
        ├── index.html
        ├── clientes.html
        ├── cliente-form.html
        ├── orcamentos.html
        ├── orcamento-form.html
        ├── mudancas.html
        ├── mudanca-form.html
        └── fragments/nav.html
```

---

## 7. Observações

- As três entidades/tabelas do sistema são `cliente`, `orcamento` e `mudanca`.
- Os relacionamentos são feitos pelos campos `idCliente` e `idOrcamento`,
  exatamente como nos modelos existentes.
- O script SQL usa `ON DELETE CASCADE` para manter a integridade ao excluir um
  cliente ou orçamento que possua registros dependentes.
- Em caso de CPF duplicado, a API retorna **409 Conflict** com uma mensagem
  explicativa.
