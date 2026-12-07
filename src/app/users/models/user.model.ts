export interface ApiMessage {
  category: 'INFO' | 'WARN' | 'ERROR';
  code: string | null;
  text: string;
}

export interface ApiSingleResponse<T> {
  data: T;
  message: ApiMessage;
}

export interface ApiListResponse<T> {
  data: T[];
  total: number;
  message: ApiMessage;
}

export interface UserPayload {
  nome: string;
  dataNascimento: string;
  email: string;
  senha?: string;
  uf: string;
  logradouro: string;
  numero: string;
}

export interface User {
  id: number;
  nome: string;
  dataNascimento: string;
  email: string;
  uf: string;
  logradouro: string;
  numero: string;
  dataCriacao: string;
  dataAtualizacao: string;
}
