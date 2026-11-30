import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Orcamento, OrcamentoFormulario } from '../models/orcamento.model';

// Disponibiliza o Service para os componentes da aplicação.
@Injectable({ providedIn: 'root' })
export class OrcamentoApiService {
  private readonly http = inject(HttpClient);
  private readonly url = '/orcamentoapi';

  // GET: listar todos.
  listar(): Observable<Orcamento[]> {
    return this.http.get<Orcamento[]>(this.url);
  }

  // GET: consultar pelo identificador.
  buscarPorId(id: number): Observable<Orcamento> {
    return this.http.get<Orcamento>(`${this.url}/${id}`);
  }

  // POST: cadastrar.
  cadastrar(orcamento: OrcamentoFormulario): Observable<Orcamento> {
    return this.http.post<Orcamento>(this.url, orcamento);
  }

  // PUT: atualizar pelo identificador.
  atualizar(id: number, orcamento: OrcamentoFormulario): Observable<Orcamento> {
    return this.http.put<Orcamento>(`${this.url}/${id}`, orcamento);
  }

  // DELETE: excluir pelo identificador.
  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
