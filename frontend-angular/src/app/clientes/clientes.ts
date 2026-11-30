import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { Title } from '@angular/platform-browser';
import { Cliente, ClienteFormulario, formularioVazio } from '../models/cliente.model';
import { ClienteApiService } from '../services/cliente';
import { Nav } from '../nav/nav';

@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [CommonModule, FormsModule, Nav],
  templateUrl: './clientes.html',
  styleUrl: './clientes.css',
})
export class Clientes implements OnInit {
  // Comunicação com o Spring Boot.
  private readonly api = inject(ClienteApiService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly title = inject(Title);

  // Dados da tela.
  clientes: Cliente[] = [];
  formulario: ClienteFormulario = formularioVazio();
  editandoId: number | null = null;
  exibindoFormulario = false;
  carregando = false;
  salvando = false;
  mensagem = '';
  erro = '';
  filtro = '';

  // Carrega os clientes quando o componente inicia.
  ngOnInit(): void {
    this.title.setTitle('Clientes | Sistema de Mudanças');
    this.listar();

    if (this.route.snapshot.queryParamMap.get('novo') === '1') {
      this.novo();
      this.router.navigate([], {
        relativeTo: this.route,
        queryParams: {},
      });
    }
  }

  // Pesquisa por ID, nome, CPF, telefone ou endereço.
  get clientesFiltrados(): Cliente[] {
    const termo = this.filtro.trim().toLocaleLowerCase('pt-BR');

    if (!termo) {
      return this.clientes;
    }

    return this.clientes.filter((cliente) =>
      `${cliente.idCliente ?? ''} ${cliente.nomeCliente} ${cliente.cpf} ${cliente.telefone ?? ''} ${cliente.enderecoOrigem ?? ''}`
        .toLocaleLowerCase('pt-BR')
        .includes(termo),
    );
  }

  // GET - Consultar todos.
  listar(): void {
    this.carregando = true;
    this.erro = '';
    this.cdr.markForCheck();

    this.api.listar().subscribe({
      next: (dados: Cliente[]) => {
        this.clientes = dados ?? [];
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

  // Prepara um novo cadastro.
  novo(): void {
    this.formulario = formularioVazio();
    this.editandoId = null;
    this.exibindoFormulario = true;
    this.erro = '';
    this.mensagem = '';
    this.cdr.markForCheck();
  }

  // Prepara a edição de um cliente.
  editar(cliente: Cliente): void {
    if (cliente.idCliente == null) {
      return;
    }

    this.editandoId = cliente.idCliente;
    this.formulario = {
      nomeCliente: cliente.nomeCliente ?? '',
      cpf: cliente.cpf ?? '',
      telefone: cliente.telefone ?? '',
      enderecoOrigem: cliente.enderecoOrigem ?? '',
    };
    this.exibindoFormulario = true;
    this.erro = '';
    this.mensagem = '';
    this.cdr.markForCheck();
  }

  // Fecha o formulário e volta para a listagem.
  cancelar(): void {
    this.exibindoFormulario = false;
    this.editandoId = null;
    this.formulario = formularioVazio();
    this.erro = '';
    this.mensagem = '';
    this.cdr.markForCheck();
  }

  // POST - Cadastrar / PUT - Atualizar.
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
          ? 'Cliente cadastrado com sucesso.'
          : 'Cliente atualizado com sucesso.';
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

  // DELETE - Excluir cliente.
  excluir(cliente: Cliente): void {
    if (cliente.idCliente == null) {
      return;
    }

    if (!confirm(`Excluir o cliente ${cliente.nomeCliente}?`)) {
      return;
    }

    this.erro = '';
    this.mensagem = '';

    this.api.excluir(cliente.idCliente).subscribe({
      next: () => {
        this.mensagem = 'Cliente excluído com sucesso.';
        this.listar();
        this.cdr.markForCheck();
      },
      error: (falha: unknown) => {
        this.erro = this.descreverErro(falha);
        this.cdr.markForCheck();
      },
    });
  }

  // Traduz os erros HTTP em mensagens para o usuário.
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
      return 'Cliente não encontrado.';
    }

    if (falha.status === 409) {
      return mensagemApi || 'Conflito de dados. Confira o CPF informado.';
    }

    return `Erro HTTP ${falha.status}. Consulte o terminal do Spring Boot.`;
  }
}
