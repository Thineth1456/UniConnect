import { apiRequest } from './api'

export interface ApiVacancy {
  id: string
  title: string
  description: string
  companyName: string
  employmentType: string
  workMode: string
  location?: string
  salary: number
  salaryPeriod: string
  hoursPerWeek: number
  requiredSkills: string[]
  targetDepartment?: string
  targetDegree?: string
  targetBatch?: string
  postedByUserId: string
  status: string
  applicationDeadline?: string
  createdAt: string
  updatedAt: string
}

export function getVacancies(
  signal?: AbortSignal,
): Promise<ApiVacancy[]> {
  return apiRequest<ApiVacancy[]>('/vacancies', {
    signal,
  })
}

export function getVacancy(
  id: string,
  signal?: AbortSignal,
): Promise<ApiVacancy> {
  return apiRequest<ApiVacancy>(
    `/vacancies/${encodeURIComponent(id)}`,
    { signal },
  )
}