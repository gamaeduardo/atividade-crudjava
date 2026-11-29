import {
  ApplicationConfig,
  provideBrowserGlobalErrorListeners,
} from '@angular/core';
// Permite realizar requisições HTTP para o Spring Boot.
import { provideHttpClient, withFetch } from '@angular/common/http';

// Configuração principal da aplicação Angular.
export const appConfig: ApplicationConfig = {
  providers: [
    // Configura o tratamento global de erros.
    provideBrowserGlobalErrorListeners(),
    // Habilita a comunicação HTTP com a API REST na porta 8080.
    provideHttpClient(withFetch()),
  ],
};
