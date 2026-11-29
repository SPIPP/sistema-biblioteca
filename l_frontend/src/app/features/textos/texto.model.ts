export interface TextoLista {
  codt: number;
  titulo: string;
  area: string;
  editorial: string;
  tipos: string;
  estado: number;
}

export interface AutorOpcion {
  coda: number;
  apellidosNombres: string;
}

export interface TextoDetalle {
  codt: number;
  titulo: string;
  resumen: string | null;
  isbn: string | null;
  edicion: number | null;
  fechapub: string | null; // "2020-05-17"
  coda: number;
  area: string;
  code: number;
  editorial: string;
  estado: number;
  codtipo: number | null;
  tipo: string | null;
  conDocumento: boolean;
  documento: string | null;
  autores: AutorOpcion[];
}

// Opciones de las listas desplegables (vienen de /api/textos/opciones)
export interface AreaOpcion {
  coda: number;
  nombre: string;
  estado: number;
}

export interface EditorialOpcion {
  code: number;
  nombre: string;
  estado: number;
}

export interface TipoOpcion {
  codtipo: number;
  nombre: string;
  estado: number;
  conDocumento: boolean;
}

export interface TextoOpciones {
  areas: AreaOpcion[];
  editoriales: EditorialOpcion[];
  tipos: TipoOpcion[];
}
export interface TextoRequest {
  titulo: string;
  resumen: string | null;
  isbn: string | null;
  edicion: number | null;
  fechapub: string | null; // "2020-05-17"
  coda: number;
  code: number;
  codtipo: number;
  autores: number[];
}