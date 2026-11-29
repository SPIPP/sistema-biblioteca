const TAMANO_MAXIMO_DOCUMENTO = 20 * 1024 * 1024; // 20 MB, igual que en el backend

/** Devuelve el mensaje de error si el documento no es válido, o null si está bien. */
export function validarDocumento(archivo: File): string | null {
  if (!archivo.name.toLowerCase().endsWith('.pdf')) {
    return 'El documento debe ser un archivo PDF';
  }
  if (archivo.size > TAMANO_MAXIMO_DOCUMENTO) {
    return 'El documento no puede superar los 20 MB';
  }
  return null;
}