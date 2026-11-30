import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
// Permite realizar requisições HTTP para o Spring Boot.
import { provideHttpClient, withFetch } from '@angular/common/http';
import { routes } from './app.routes';

// Configuração principal da aplicação Angular.
export const appConfig: ApplicationConfig = {
  providers: [
    // Configura o tratamento global de erros.
    provideBrowserGlobalErrorListeners(),
    // Habilita a comunicação HTTP com a API REST na porta 8080.
    provideHttpClient(withFetch()),
    // Menu e navegação entre Início, Clientes, Orçamentos e Mudanças.
    provideRouter(routes),
  ],
};
