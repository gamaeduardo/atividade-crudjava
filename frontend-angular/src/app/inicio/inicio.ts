import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Title } from '@angular/platform-browser';
import { forkJoin } from 'rxjs';
import { ClienteApiService } from '../services/cliente';
import { OrcamentoApiService } from '../services/orcamento';
import { MudancaApiService } from '../services/mudanca';
import { Nav } from '../nav/nav';

@Component({
  selector: 'app-inicio',
  standalone: true,
  imports: [RouterLink, Nav],
  templateUrl: './inicio.html',
  styleUrl: './inicio.css',
})
export class Inicio implements OnInit {
  private readonly clienteApi = inject(ClienteApiService);
  private readonly orcamentoApi = inject(OrcamentoApiService);
  private readonly mudancaApi = inject(MudancaApiService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly title = inject(Title);

  totalClientes = 0;
  totalOrcamentos = 0;
  totalMudancas = 0;

  ngOnInit(): void {
    this.title.setTitle('Sistema de Mudanças');

    forkJoin({
      clientes: this.clienteApi.listar(),
      orcamentos: this.orcamentoApi.listar(),
      mudancas: this.mudancaApi.listar(),
    }).subscribe({
      next: ({ clientes, orcamentos, mudancas }) => {
        this.totalClientes = clientes?.length ?? 0;
        this.totalOrcamentos = orcamentos?.length ?? 0;
        this.totalMudancas = mudancas?.length ?? 0;
        this.cdr.markForCheck();
      },
    });
  }
}
