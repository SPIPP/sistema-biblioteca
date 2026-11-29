export interface PersonalLista {
  codper: number;
  apellidosNombres: string;
  foto: string | null;
  tipoper: string;
  estado: number;
  tieneAcceso: boolean;
}

export interface PersonalDetalle {
  codper: number;
  cedula: string | null;
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: string;
  tipoper: string;
  foto: string | null;
  estado: number;
  telefonos: string[];
  login: string | null;
}

export interface PersonalRequest {
  cedula: string | null;
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: string;
  tipoper: string;
  telefonos: string[];
}

export interface AsignarAccesoRequest {
  login: string;
  password: string;
}

export interface CambiarPasswordRequest {
  password: string;
}
