export interface Ejemplar {
  codinv: number;
  disponible: number;
  estado: number;
}
export interface EjemplarRequest {
  codinv: number;
  codt: number;
}
export interface EjemplarModificarRequest {
  codinv: number;
}