export interface PrestamoLista {
  codp: number;
  fecha: string;   // "2026-11-28"
  estudiante: string;
  fini: string;
  ffin: string;
  tipopres: number;
  estado: number;
}
export interface DetallePrestamo {
  codinv: number;
  titulo: string;
  estado: number;  // 1 = prestado, 0 = devuelto
}
export const TIPOS_PRESTAMO: Record<number, string> = {
  1: 'En Sala',
  2: 'Domicilio'
};
export interface PrestamoComprobante {
  codp: number;
  fecha: string;
  ci: string;
  estudiante: string;
  fini: string;
  ffin: string;
  tipopres: number;
  estado: number;
  registradoPor: string;
  ejemplares: DetallePrestamo[];
}
export interface EstudianteOpcion {
  ci: string;
  nombre: string;
}
export interface EjemplarLibre {
  codinv: number;
  titulo: string;
}
export interface PrestamoOpciones {
  estudiantes: EstudianteOpcion[];
  ejemplares: EjemplarLibre[];
}
export interface PrestamoRequest {
  fecha: string;
  fini: string;
  ffin: string;
  tipopres: number;
  ci: string;
  ejemplares: number[];
}