import { apiRequest } from './api'
import type { JobApplication } from './applications'

export type EmployerReviewStatus =
  | 'UNDER_REVIEW'
  | 'SHORTLISTED'
  | 'REJECTED'
  | 'HIRED'

const BASE = '/employer/applications'

export function getApplicationsForVacancy(
  vacancyId: string,
  signal?: AbortSignal,
): Promise<JobApplication[]> {
  return apiRequest<JobApplication[]>(
    `${BASE}/vacancy/${encodeURIComponent(vacancyId)}`,
    { signal },
  )
}

export function updateApplicationStatus(
  applicationId: string,
  status: EmployerReviewStatus,
): Promise<JobApplication> {
  return apiRequest<JobApplication>(
    `${BASE}/${encodeURIComponent(applicationId)}/status`,
    {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    },
  )
}