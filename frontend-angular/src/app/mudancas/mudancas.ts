import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { Title } from '@angular/platform-browser';
import { Mudanca, MudancaFormulario, formularioVazio } from '../models/mudanca.model';
import { Orcamento } from '../models/orcamento.model';
import { Cliente } from '../models/cliente.model';
import { MudancaApiService } from '../services/mudanca';
import { OrcamentoApiService } from '../services/orcamento';
import { ClienteApiService } from '../services/cliente';
import { Nav } from '../nav/nav';

@Component({
  selector: 'app-mudancas',
  standalone: true,
  imports: [CommonModule, FormsModule, Nav],
  templateUrl: './mudancas.html',
  styleUrl: './mudancas.css',
})
export class Mudancas implements OnInit {
  private readonly api = inject(MudancaApiService);
  private readonly orcamentoApi = inject(OrcamentoApiService);
  private readonly clienteApi = inject(ClienteApiService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly title = inject(Title);

  mudancas: Mudanca[] = [];
  orcamentos: Orcamento[] = [];
  clientes: Cliente[] = [];
  formulario: MudancaFormulario = formularioVazio();
  editandoId: number | null = null;
  exibindoFormulario = false;
  carregando = false;
  salvando = false;
  mensagem = '';
  erro = '';
  filtro = '';

  readonly statusNomes: Record<number, string> = {
    1: 'Agendada',
    2: 'Em andamento',
    3: 'Concluída',
    4: 'Cancelada',
  };

  readonly statusClasses: Record<number, string> = {
    1: 'agendada',
    2: 'andamento',
    3: 'concluida',
    4: 'cancelada',
  };

  ngOnInit(): void {
    this.title.setTitle('Mudanças | Sistema de Mudanças');
    this.carregarOrcamentos();
    this.listar();

    if (this.route.snapshot.queryParamMap.get('novo') === '1') {
      this.novo();
      this.router.navigate([], {
        relativeTo: this.route,
        queryParams: {},
      });
    }
  }

  get mudancasFiltradas(): Mudanca[] {
    const termo = this.filtro.trim().toLocaleLowerCase('pt-BR');

    if (!termo) {
      return this.mudancas;
    }

    return this.mudancas.filter((mudanca) =>
      `${mudanca.idMudanca ?? ''} ${this.descricaoOrcamento(mudanca.idOrcamento)} ${this.formatarData(mudanca.dataMudanca)} ${this.statusNome(mudanca.status)} ${mudanca.observacoes ?? ''}`
        .toLocaleLowerCase('pt-BR')
        .includes(termo),
    );
  }

  // GET - Consultar todas as mudanças.
  listar(): void {
    this.carregando = true;
    this.erro = '';
    this.cdr.markForCheck();

    this.api.listar().subscribe({
      next: (dados: Mudanca[]) => {
        this.mudancas = dados ?? [];
        this.carregando = false;
        this.cdr.markForCheck();
      },
      error: (falha: unknown) => {
        this.carregando = false;
        this.erro = this.descreverErro(falha);
        this.cdr.markForCheck();
      },
    });
  }

  // GET - Carrega orçamentos e clientes para o select e para a tabela.
  carregarOrcamentos(): void {
    this.orcamentoApi.listar().subscribe({
      next: (dados: Orcamento[]) => {
        this.orcamentos = dados ?? [];
        this.cdr.markForCheck();
      },
      error: (falha: unknown) => {
        this.erro = this.descreverErro(falha);
        this.cdr.markForCheck();
      },
    });

    this.clienteApi.listar().subscribe({
      next: (dados: Cliente[]) => {
        this.clientes = dados ?? [];
        this.cdr.markForCheck();
      },
      error: (falha: unknown) => {
        this.erro = this.descreverErro(falha);
        this.cdr.markForCheck();
      },
    });
  }

  novo(): void {
    this.formulario = formularioVazio();
    this.editandoId = null;
    this.exibindoFormulario = true;
    this.erro = '';
    this.mensagem = '';
    this.cdr.markForCheck();
  }

  editar(mudanca: Mudanca): void {
    if (mudanca.idMudanca == null) {
      return;
    }

    this.editandoId = mudanca.idMudanca;
    this.formulario = {
      idOrcamento: mudanca.idOrcamento,
      dataMudanca: (mudanca.dataMudanca ?? '').slice(0, 16),
      status: mudanca.status,
      observacoes: mudanca.observacoes ?? '',
    };
    this.exibindoFormulario = true;
    this.erro = '';
    this.mensagem = '';
    this.cdr.markForCheck();
  }

  cancelar(): void {
    this.exibindoFormulario = false;
    this.editandoId = null;
    this.formulario = formularioVazio();
    this.erro = '';
    this.mensagem = '';
    this.cdr.markForCheck();
  }

  salvar(form: NgForm): void {
    if (form.invalid || this.salvando) {
      form.control.markAllAsTouched();
      this.erro = 'Preencha os campos obrigatórios.';
      this.cdr.markForCheck();
      return;
    }

    this.salvando = true;
    this.erro = '';

    const criando = this.editandoId === null;
    const operacao = criando
      ? this.api.cadastrar(this.formulario)
      : this.api.atualizar(this.editandoId!, this.formulario);

    operacao.subscribe({
      next: () => {
        this.salvando = false;
        this.cancelar();
        this.mensagem = criando
          ? 'Mudança cadastrada com sucesso.'
          : 'Mudança atualizada com sucesso.';
        this.listar();
        this.cdr.markForCheck();
      },
      error: (falha: unknown) => {
        this.salvando = false;
        this.erro = this.descreverErro(falha);
        this.cdr.markForCheck();
      },
    });
  }

  excluir(mudanca: Mudanca): void {
    if (mudanca.idMudanca == null) {
      return;
    }

    if (!confirm('Excluir esta mudança?')) {
      return;
    }

    this.erro = '';
    this.mensagem = '';

    this.api.excluir(mudanca.idMudanca).subscribe({
      next: () => {
        this.mensagem = 'Mudança excluída com sucesso.';
        this.listar();
        this.cdr.markForCheck();
      },
      error: (falha: unknown) => {
        this.erro = this.descreverErro(falha);
        this.cdr.markForCheck();
      },
    });
  }

  descricaoOrcamento(idOrcamento: number): string {
    const orcamento = this.orcamentos.find((item) => item.idOrcamento === idOrcamento);

    if (!orcamento) {
      return `Orçamento #${idOrcamento}`;
    }

    const nome =
      this.clientes.find((item) => item.idCliente === orcamento.idCliente)?.nomeCliente ??
      `Cliente #${orcamento.idCliente}`;

    return `#${orcamento.idOrcamento} - ${nome} (${orcamento.enderecoDestino})`;
  }

  statusNome(status: number): string {
    return this.statusNomes[status] ?? `Status ${status}`;
  }

  statusClasse(status: number): string {
    return this.statusClasses[status] ?? '';
  }

  formatarData(data: string | null | undefined): string {
    return data ? data.replace('T', ' ').slice(0, 16) : '-';
  }

  private descreverErro(falha: unknown): string {
    if (!(falha instanceof HttpErrorResponse)) {
      return 'Ocorreu um erro inesperado.';
    }

    const mensagemApi = (falha.error as { mensagem?: string } | null)?.mensagem;

    if (falha.status === 0) {
      return 'Não foi possível acessar a API Spring Boot.';
    }

    if (falha.status === 400) {
      return mensagemApi || 'Dados inválidos. Confira o formulário.';
    }

    if (falha.status === 404) {
      return 'Mudança não encontrada.';
    }

    if (falha.status === 409) {
      return mensagemApi || 'Conflito de dados. Confira os campos.';
    }

    return `Erro HTTP ${falha.status}. Consulte o terminal do Spring Boot.`;
  }
}
