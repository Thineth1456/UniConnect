import { apiRequest } from './api'

export type VacancyStatus =
  | 'DRAFT'
  | 'PENDING_APPROVAL'
  | 'APPROVED'
  | 'REJECTED'
  | 'CLOSED'

export type EmploymentType = 'PART_TIME' | 'INTERNSHIP'

export type WorkMode = 'ONSITE' | 'REMOTE' | 'HYBRID'

export interface ManagedVacancy {
  id: string
  title?: string | null
  description?: string | null
  companyName?: string | null
  employmentType?: string | null
  workMode?: string | null
  location?: string | null
  salary?: number | null
  salaryPeriod?: string | null
  hoursPerWeek?: number | null
  requiredSkills?: string[] | null
  targetDepartment?: string | null
  targetDegree?: string | null
  targetBatch?: string | null
  applicationDeadline?: string | null
  postedByUserId: string
  status: VacancyStatus
  createdAt?: string
  updatedAt?: string
}

export interface EmployerVacancyRequest {
  title?: string | null
  description?: string | null
  employmentType?: EmploymentType | null
  workMode?: WorkMode | null
  location?: string | null
  salary?: number | null
  salaryPeriod?: string | null
  hoursPerWeek?: number | null
  requiredSkills?: string[]
  targetDepartment?: string | null
  targetDegree?: string | null
  targetBatch?: string | null
  applicationDeadline?: string | null
}

const BASE = '/employer/vacancies'

export function getMyVacancies(
  signal?: AbortSignal,
): Promise<ManagedVacancy[]> {
  return apiRequest<ManagedVacancy[]>(BASE, { signal })
}

export function getMyVacancy(
  id: string,
  signal?: AbortSignal,
): Promise<ManagedVacancy> {
  return apiRequest<ManagedVacancy>(
    `${BASE}/${encodeURIComponent(id)}`,
    { signal },
  )
}

export function createVacancyDraft(
  request: EmployerVacancyRequest,
): Promise<ManagedVacancy> {
  return apiRequest<ManagedVacancy>(`${BASE}/drafts`, {
    method: 'POST',
    body: JSON.stringify(request),
  })
}

export function updateVacancyDraft(
  id: string,
  request: EmployerVacancyRequest,
): Promise<ManagedVacancy> {
  return apiRequest<ManagedVacancy>(
    `${BASE}/${encodeURIComponent(id)}/draft`,
    {
      method: 'PUT',
      body: JSON.stringify(request),
    },
  )
}

export function deleteVacancyDraft(
  id: string,
): Promise<void> {
  return apiRequest<void>(
    `${BASE}/${encodeURIComponent(id)}/draft`,
    { method: 'DELETE' },
  )
}

export function publishVacancy(
  id: string,
): Promise<ManagedVacancy> {
  return apiRequest<ManagedVacancy>(
    `${BASE}/${encodeURIComponent(id)}/publish`,
    { method: 'POST' },
  )
}