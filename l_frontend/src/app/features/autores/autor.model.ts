export interface Autor {
  coda: number;
  apellidosNombres: string;
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: string | null;
  estado: number;
}

export interface AutorRequest {
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: string | null;
}