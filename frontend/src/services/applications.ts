import { apiRequest } from './api'

export type ApplicationStatus =
  | 'SUBMITTED'
  | 'UNDER_REVIEW'
  | 'SHORTLISTED'
  | 'REJECTED'
  | 'WITHDRAWN'
  | 'HIRED'

export interface JobApplication {
  id: string
  vacancyId: string
  studentId: string
  cvUrl?: string | null
  coverLetter?: string | null
  status: ApplicationStatus
  appliedAt: string
  updatedAt: string
}

export interface SubmitApplicationRequest {
  vacancyId: string
  cvUrl?: string
  coverLetter?: string
}

export function submitApplication(
  request: SubmitApplicationRequest,
): Promise<JobApplication> {
  return apiRequest<JobApplication>('/applications', {
    method: 'POST',
    body: JSON.stringify(request),
  })
}

export function getMyApplications(
  signal?: AbortSignal,
): Promise<JobApplication[]> {
  return apiRequest<JobApplication[]>(
    '/applications/me',
    { signal },
  )
}

export function getMyApplication(
  id: string,
  signal?: AbortSignal,
): Promise<JobApplication> {
  return apiRequest<JobApplication>(
    `/applications/${encodeURIComponent(id)}`,
    { signal },
  )
}