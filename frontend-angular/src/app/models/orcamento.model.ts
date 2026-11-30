// Representa os dados que chegam da API Spring Boot.
export interface Orcamento {
  idOrcamento: number;
  idCliente: number;
  enderecoDestino: string;
  valorEstimado: number;
  dataOrcamento: string;
}

// O formulário usa null enquanto o usuário não seleciona/preenche.
export interface OrcamentoFormulario {
  idCliente: number | null;
  enderecoDestino: string;
  valorEstimado: number | null;
  dataOrcamento: string;
}

// Define os valores iniciais de um novo cadastro.
export function formularioVazio(): OrcamentoFormulario {
  return {
    idCliente: null,
    enderecoDestino: '',
    valorEstimado: null,
    dataOrcamento: '',
  };
}
