import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { Title } from '@angular/platform-browser';
import { Orcamento, OrcamentoFormulario, formularioVazio } from '../models/orcamento.model';
import { Cliente } from '../models/cliente.model';
import { OrcamentoApiService } from '../services/orcamento';
import { ClienteApiService } from '../services/cliente';
import { Nav } from '../nav/nav';

@Component({
  selector: 'app-orcamentos',
  standalone: true,
  imports: [CommonModule, FormsModule, Nav],
  templateUrl: './orcamentos.html',
  styleUrl: './orcamentos.css',
})
export class Orcamentos implements OnInit {
  private readonly api = inject(OrcamentoApiService);
  private readonly clienteApi = inject(ClienteApiService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly title = inject(Title);

  orcamentos: Orcamento[] = [];
  clientes: Cliente[] = [];
  formulario: OrcamentoFormulario = formularioVazio();
  editandoId: number | null = null;
  exibindoFormulario = false;
  carregando = false;
  salvando = false;
  mensagem = '';
  erro = '';
  filtro = '';

  ngOnInit(): void {
    this.title.setTitle('Orçamentos | Sistema de Mudanças');
    this.carregarClientes();
    this.listar();

    if (this.route.snapshot.queryParamMap.get('novo') === '1') {
      this.novo();
      this.router.navigate([], {
        relativeTo: this.route,
        queryParams: {},
      });
    }
  }

  get orcamentosFiltrados(): Orcamento[] {
    const termo = this.filtro.trim().toLocaleLowerCase('pt-BR');

    if (!termo) {
      return this.orcamentos;
    }

    return this.orcamentos.filter((orcamento) =>
      `${orcamento.idOrcamento ?? ''} ${this.nomeCliente(orcamento.idCliente)} ${orcamento.enderecoDestino} ${this.formatarValor(orcamento.valorEstimado)} ${this.formatarData(orcamento.dataOrcamento)}`
        .toLocaleLowerCase('pt-BR')
        .includes(termo),
    );
  }

  // GET - Consultar todos os orçamentos.
  listar(): void {
    this.carregando = true;
    this.erro = '';
    this.cdr.markForCheck();

    this.api.listar().subscribe({
      next: (dados: Orcamento[]) => {
        this.orcamentos = dados ?? [];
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

  // GET - Carrega os clientes para o select e para o nome na tabela.
  carregarClientes(): void {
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

  editar(orcamento: Orcamento): void {
    if (orcamento.idOrcamento == null) {
      return;
    }

    this.editandoId = orcamento.idOrcamento;
    this.formulario = {
      idCliente: orcamento.idCliente,
      enderecoDestino: orcamento.enderecoDestino ?? '',
      valorEstimado: orcamento.valorEstimado,
      dataOrcamento: (orcamento.dataOrcamento ?? '').slice(0, 16),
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
          ? 'Orçamento cadastrado com sucesso.'
          : 'Orçamento atualizado com sucesso.';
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

  excluir(orcamento: Orcamento): void {
    if (orcamento.idOrcamento == null) {
      return;
    }

    if (!confirm('Excluir este orçamento?')) {
      return;
    }

    this.erro = '';
    this.mensagem = '';

    this.api.excluir(orcamento.idOrcamento).subscribe({
      next: () => {
        this.mensagem = 'Orçamento excluído com sucesso.';
        this.listar();
        this.cdr.markForCheck();
      },
      error: (falha: unknown) => {
        this.erro = this.descreverErro(falha);
        this.cdr.markForCheck();
      },
    });
  }

  nomeCliente(idCliente: number): string {
    const cliente = this.clientes.find((item) => item.idCliente === idCliente);
    return cliente?.nomeCliente ?? `Cliente #${idCliente}`;
  }

  // Mesmo texto usado nas opções do select e no Thymeleaf.
  rotuloCliente(cliente: Cliente): string {
    return `#${cliente.idCliente} - ${cliente.nomeCliente} (${cliente.cpf})`;
  }

  // Mesmo formato da tela Thymeleaf: R$ 1200,00 (sem separador de milhar).
  formatarValor(valor: number | null | undefined): string {
    return `R$ ${(valor ?? 0).toFixed(2).replace('.', ',')}`;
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
      return 'Orçamento não encontrado.';
    }

    if (falha.status === 409) {
      return mensagemApi || 'Conflito de dados. Confira os campos.';
    }

    return `Erro HTTP ${falha.status}. Consulte o terminal do Spring Boot.`;
  }
}
