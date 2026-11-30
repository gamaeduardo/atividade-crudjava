import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Mudanca, MudancaFormulario } from '../models/mudanca.model';

// Disponibiliza o Service para os componentes da aplicação.
@Injectable({ providedIn: 'root' })
export class MudancaApiService {
  private readonly http = inject(HttpClient);
  private readonly url = '/mudancaapi';

  // GET: listar todos.
  listar(): Observable<Mudanca[]> {
    return this.http.get<Mudanca[]>(this.url);
  }

  // GET: consultar pelo identificador.
  buscarPorId(id: number): Observable<Mudanca> {
    return this.http.get<Mudanca>(`${this.url}/${id}`);
  }

  // POST: cadastrar.
  cadastrar(mudanca: MudancaFormulario): Observable<Mudanca> {
    return this.http.post<Mudanca>(this.url, mudanca);
  }

  // PUT: atualizar pelo identificador.
  atualizar(id: number, mudanca: MudancaFormulario): Observable<Mudanca> {
    return this.http.put<Mudanca>(`${this.url}/${id}`, mudanca);
  }

  // DELETE: excluir pelo identificador.
  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
