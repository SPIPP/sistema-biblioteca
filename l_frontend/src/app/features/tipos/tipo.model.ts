export interface Tipo {
  codtipo: number;
  nombre: string;
  estado: number;
  conDocumento: boolean;
}

export interface TipoRequest {
  nombre: string;
  conDocumento: boolean;
}