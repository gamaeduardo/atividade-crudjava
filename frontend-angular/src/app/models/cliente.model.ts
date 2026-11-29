// Representa os dados que chegam da API Spring Boot.
export interface Cliente {
  idCliente?: number;
  nomeCliente: string;
  cpf: string;
  telefone?: string;
  enderecoOrigem?: string;
}

// O formulário não envia o ID, que é gerado pelo banco de dados.
export type ClienteFormulario = Omit<Cliente, 'idCliente'>;

// Define os valores iniciais de um novo cadastro.
export function formularioVazio(): ClienteFormulario {
  return {
    nomeCliente: '',
    cpf: '',
    telefone: '',
    enderecoOrigem: '',
  };
}
