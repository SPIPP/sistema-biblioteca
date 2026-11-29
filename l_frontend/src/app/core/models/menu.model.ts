import { Proceso } from './proceso.model';

export interface MenuConProcesos {
  codm: number;
  nombre: string;
  procesos: Proceso[];
}