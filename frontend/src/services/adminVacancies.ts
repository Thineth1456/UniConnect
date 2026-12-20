import { apiRequest } from './api'
import type { ManagedVacancy } from './employerVacancies'

const BASE = '/admin/vacancies'

export function getPendingVacancies(
  signal?: AbortSignal,
): Promise<ManagedVacancy[]> {
  return apiRequest<ManagedVacancy[]>(
    `${BASE}/pending`,
    { signal },
  )
}

export function approveVacancy(
  id: string,
): Promise<ManagedVacancy> {
  return apiRequest<ManagedVacancy>(
    `${BASE}/${encodeURIComponent(id)}/approve`,
    { method: 'POST' },
  )
}

export function rejectVacancy(
  id: string,
): Promise<ManagedVacancy> {
  return apiRequest<ManagedVacancy>(
    `${BASE}/${encodeURIComponent(id)}/reject`,
    { method: 'POST' },
  )
}