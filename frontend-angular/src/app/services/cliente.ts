import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Cliente, ClienteFormulario } from '../models/cliente.model';

// Disponibiliza o Service para os componentes da aplicação.
@Injectable({ providedIn: 'root' })
export class ClienteApiService {
  private readonly http = inject(HttpClient);
  private readonly url = '/clienteapi';

  // GET: listar todos.
  listar(): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(this.url);
  }

  // GET: consultar pelo identificador.
  buscarPorId(id: number): Observable<Cliente> {
    return this.http.get<Cliente>(`${this.url}/${id}`);
  }

  // POST: cadastrar.
  cadastrar(cliente: ClienteFormulario): Observable<Cliente> {
    return this.http.post<Cliente>(this.url, cliente);
  }

  // PUT: atualizar pelo identificador.
  atualizar(id: number, cliente: ClienteFormulario): Observable<Cliente> {
    return this.http.put<Cliente>(`${this.url}/${id}`, cliente);
  }

  // DELETE: excluir pelo identificador.
  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
