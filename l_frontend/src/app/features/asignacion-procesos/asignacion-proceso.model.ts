export type FiltroAsignacion = 'todos' | 'si' | 'no';

export interface ProcesoAsignacion {
  codp: number;
  nombre: string;
  asignado: boolean;
}