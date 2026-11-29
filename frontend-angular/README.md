# Frontend Angular 22 — Sistema de Mudanças

Interface Angular 22 standalone que consome a API REST do back-end Spring Boot
(`../api`) na porta 8080.

## O que está implementado

- Model `Cliente` em `src/app/models/cliente.model.ts`;
- Service `ClienteApiService` com `@Injectable({ providedIn: 'root' })` e CRUD
  completo em `src/app/services/cliente.ts`;
- Componente `Clientes` com listagem, filtro local, cadastro, edição e exclusão
  em `src/app/clientes/`;
- `HttpClient` habilitado em `src/app/app.config.ts`;
- Proxy de desenvolvimento em `proxy.conf.json`.

## Como executar

O Angular CLI 22 exige Node.js 22.22.3+, 24.15.0+ ou 26+. Se estiver usando
nvm:

```bash
nvm install 24.15.0
nvm use 24.15.0
```

Na pasta `frontend-angular`:

```bash
npm install
npm start
```

Acesse <http://127.0.0.1:4200>.

O script `start` executa:

```bash
ng serve --host 127.0.0.1 --port 4200 --proxy-config proxy.conf.json
```

O proxy encaminha as chamadas de `/clienteapi` para
`http://127.0.0.1:8080`, onde o Spring Boot deve estar rodando.

## Build de produção

```bash
npm run build
```

Os arquivos são gerados em `dist/frontend-angular`.
