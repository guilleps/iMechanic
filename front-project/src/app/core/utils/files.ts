export const IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp'];
export const MAX_IMAGE_BYTES = 10 * 1024 * 1024;

/** Valida una foto antes de subirla (el backend vuelve a validarla). Devuelve el error o null. */
export function imageFileError(file: File): string | null {
  if (!IMAGE_TYPES.includes(file.type)) {
    return 'Solo se aceptan fotos JPG, PNG o WEBP.';
  }
  if (file.size > MAX_IMAGE_BYTES) {
    return 'La foto supera los 10 MB.';
  }
  return null;
}
