// Representa os dados que chegam da API Spring Boot.
export interface Mudanca {
  idMudanca?: number;
  idOrcamento: number;
  dataMudanca: string;
  status: number;
  observacoes?: string;
}

// O formulário usa null enquanto o usuário não seleciona/preenche.
export interface MudancaFormulario {
  idOrcamento: number | null;
  dataMudanca: string;
  status: number | null;
  observacoes: string;
}

// Define os valores iniciais de um novo cadastro.
export function formularioVazio(): MudancaFormulario {
  return {
    idOrcamento: null,
    dataMudanca: '',
    status: null,
    observacoes: '',
  };
}
