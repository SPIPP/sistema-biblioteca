import { environment } from '../../../environments/environment';

// ===== AQUÍ VA LA RUTA DE TU SILUETA POR DEFECTO =====
export const FOTO_DEFECTO = 'images/user-default.svg';

const TAMANO_MAXIMO_FOTO = 2 * 1024 * 1024; // 2 MB, igual que en el backend

/** URL de la foto de una persona; si no tiene, la silueta por defecto. */
export function urlFoto(foto: string | null | undefined): string {
  return foto ? `${environment.apiUrl}/public/fotos/${foto}` : FOTO_DEFECTO;
}

/** Para el evento (error) de un <img>: si la foto no carga, muestra la silueta. */
export function usarFotoPorDefecto(evento: Event): void {
  const img = evento.target as HTMLImageElement;
  if (!img.src.endsWith(FOTO_DEFECTO)) {
    img.src = FOTO_DEFECTO;
  }
}

/** Devuelve el mensaje de error si la foto no es válida, o null si está bien. */
export function validarFoto(archivo: File): string | null {
  const nombre = archivo.name.toLowerCase();
  const formatoValido = nombre.endsWith('.png') || nombre.endsWith('.jpg') || nombre.endsWith('.jpeg');

  if (!formatoValido) {
    return 'La foto debe ser un archivo .png o .jpg';
  }
  if (archivo.size > TAMANO_MAXIMO_FOTO) {
    return 'La foto no puede superar los 2 MB';
  }
  return null;
}

/** Lee la imagen elegida para mostrarla como vista previa, sin subirla. */
export function leerVistaPrevia(archivo: File, alTerminar: (url: string) => void): void {
  const lector = new FileReader();
  lector.onload = () => alTerminar(lector.result as string);
  lector.readAsDataURL(archivo);
}