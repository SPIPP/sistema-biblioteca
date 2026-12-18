export interface AuthResponse { fecha: string; cedula: string; user: string; token: string; username: string; }
export interface EjemplarPrestamo { codinv: number; titulo: string; estado: number; }
export interface Prestamo {
  codp: number; fecha: string; ci: string; estudiante: string; fini: string; ffin: string;
  tipopres: number; estado: number; registradoPor: string; ejemplares: EjemplarPrestamo[];
}
export const TIPOS_PRESTAMO: Record<number, string> = { 1: 'En Sala', 2: 'Domicilio' };