export interface Pagina<T> {
  contenido: T[];
  pagina: number;
  totalPaginas: number;
  totalElementos: number;
  tamanoPagina: number;
}