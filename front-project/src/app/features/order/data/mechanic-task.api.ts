import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { DEFAULT_PAGE_SIZE, Page } from '../../../core/http/api.types';
import { toHttpParams } from '../../../core/http/http-params';
import { Evidence, MechanicProfile, MechanicTask, MechanicTaskSummary } from './order.models';
import { evidenceForm } from './workshop-order.api';

/** Trabajo del mecánico (MechanicTaskController): cada servicio asignado es una tarea. */
@Injectable({ providedIn: 'root' })
export class MechanicTaskApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/mechanic';

  profile(): Observable<MechanicProfile> {
    return this.http.get<MechanicProfile>(`${this.url}/profile`);
  }

  /** Pendientes y en progreso. */
  openTasks(): Observable<MechanicTaskSummary[]> {
    return this.http.get<MechanicTaskSummary[]>(`${this.url}/tasks`);
  }

  completedTasks(page = 0, size = DEFAULT_PAGE_SIZE): Observable<Page<MechanicTaskSummary>> {
    return this.http.get<Page<MechanicTaskSummary>>(`${this.url}/tasks/completed`, {
      params: toHttpParams({ page, size }),
    });
  }

  get(id: number): Observable<MechanicTask> {
    return this.http.get<MechanicTask>(`${this.url}/tasks/${id}`);
  }

  start(id: number): Observable<MechanicTask> {
    return this.http.post<MechanicTask>(`${this.url}/tasks/${id}/start`, null);
  }

  setStep(id: number, stepId: number, completed: boolean): Observable<MechanicTask> {
    return this.http.patch<MechanicTask>(`${this.url}/tasks/${id}/steps/${stepId}`, { completed });
  }

  complete(id: number): Observable<MechanicTask> {
    return this.http.post<MechanicTask>(`${this.url}/tasks/${id}/complete`, null);
  }

  addEvidence(id: number, file: File, description: string | null): Observable<Evidence> {
    return this.http.post<Evidence>(`${this.url}/tasks/${id}/evidences`, evidenceForm(file), {
      params: toHttpParams({ description }),
    });
  }

  deleteEvidence(id: number, evidenceId: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/tasks/${id}/evidences/${evidenceId}`);
  }
}
