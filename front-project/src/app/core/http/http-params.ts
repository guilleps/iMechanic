import { HttpParams } from '@angular/common/http';

type ParamValue = string | number | boolean | null | undefined;

/** Construye HttpParams ignorando los valores vacíos (null, undefined o texto en blanco). */
export function toHttpParams(values: Record<string, ParamValue>): HttpParams {
  let params = new HttpParams();
  for (const [key, value] of Object.entries(values)) {
    if (value === null || value === undefined) {
      continue;
    }
    const text = String(value).trim();
    if (text !== '') {
      params = params.set(key, text);
    }
  }
  return params;
}
