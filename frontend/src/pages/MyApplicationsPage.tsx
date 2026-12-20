import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { AppNavbar } from '../components/AppNavbar'
import { ApiError } from '../services/api'
import {
  getMyApplications,
  type JobApplication,
  type ApplicationStatus,
} from '../services/applications'
import {
  getVacancies,
  type ApiVacancy,
} from '../services/vacancies'

const STATUS_LABELS: Record<ApplicationStatus, string> = {
  SUBMITTED: 'Submitted',
  UNDER_REVIEW: 'Under review',
  SHORTLISTED: 'Shortlisted',
  REJECTED: 'Rejected',
  WITHDRAWN: 'Withdrawn',
  HIRED: 'Hired',
}

const IN_PROGRESS = [
  'SUBMITTED',
  'UNDER_REVIEW',
  'SHORTLISTED',
]

function formatDate(value: string): string {
  const date = new Date(value)

  return Number.isNaN(date.getTime())
    ? 'Not available'
    : date.toLocaleString('en-LK')
}

export default function MyApplicationsPage() {
  const navigate = useNavigate()

  const [applications, setApplications] = useState<JobApplication[]>([])
  const [vacancies, setVacancies] = useState<ApiVacancy[]>([])
  const [filter, setFilter] = useState('ALL')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [vacancyWarning, setVacancyWarning] = useState('')
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    let cancelled = false

    async function loadApplications() {
      setLoading(true)
      setError('')
      setVacancyWarning('')

      try {
        const results = await Promise.allSettled([
          getMyApplications(controller.signal),
          getVacancies(controller.signal),
        ])

        if (cancelled) return

        const applicationResult = results[0]
        const vacancyResult = results[1]

        if (applicationResult.status === 'rejected') {
          throw applicationResult.reason
        }

        if (!Array.isArray(applicationResult.value)) {
          throw new Error('Invalid application history response.')
        }

        setApplications(applicationResult.value)

        if (
          vacancyResult.status === 'fulfilled' &&
          Array.isArray(vacancyResult.value)
        ) {
          setVacancies(vacancyResult.value)
        } else {
          setVacancies([])

          if (
            vacancyResult.status === 'rejected' &&
            vacancyResult.reason instanceof ApiError &&
            vacancyResult.reason.status === 401
          ) {
            navigate('/login', { replace: true })
            return
          }

          setVacancyWarning(
            'Some vacancy information is temporarily unavailable.',
          )
        }
      } catch (err) {
        if (cancelled) return

        if (err instanceof ApiError && err.status === 401) {
          navigate('/login', { replace: true })
          return
        }

        setError(
          err instanceof Error
            ? err.message
            : 'Unable to load your applications.',
        )
      } finally {
        if (!cancelled) setLoading(false)
      }
    }

    void loadApplications()

    return () => {
      cancelled = true
      controller.abort()
    }
  }, [navigate, reloadKey])

  const total = applications.length

  const inProgress = applications.filter(
    (application) => IN_PROGRESS.includes(application.status),
  ).length

  const hired = applications.filter(
    (application) => application.status === 'HIRED',
  ).length

  const filteredApplications = applications
    .filter(
      (application) =>
        filter === 'ALL' || application.status === filter,
    )
    .sort(
      (a, b) =>
        Date.parse(b.appliedAt) - Date.parse(a.appliedAt),
    )

  const vacancyById = new Map(
    vacancies.map((vacancy) => [vacancy.id, vacancy]),
  )

  return (
    <div className="auth-shell">
      <AppNavbar />

      <main className="container profile-main">
        <div className="vacancies-results__header">
          <h1>My Applications</h1>

          <button
            type="button"
            className="btn btn--secondary"
            disabled={loading}
            onClick={() => setReloadKey((value) => value + 1)}
          >
            Refresh
          </button>
        </div>

        {loading ? (
          <section className="profile-card" role="status">
            <p>Loading your applications...</p>
          </section>
        ) : error ? (
          <section className="profile-card" role="alert">
            <p className="field__error">{error}</p>

            <button
              type="button"
              className="btn btn--secondary"
              onClick={() => setReloadKey((value) => value + 1)}
            >
              Try again
            </button>
          </section>
        ) : (
          <>
            <section
              className="profile-card"
              aria-label="Application summary"
              style={{
                display: 'grid',
                gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))',
                gap: '1rem',
                marginBottom: '1rem',
              }}
            >
              <div>
                <p>Total applications</p>
                <h2>{total}</h2>
              </div>

              <div>
                <p>In progress</p>
                <h2>{inProgress}</h2>
              </div>

              <div>
                <p>Hired</p>
                <h2>{hired}</h2>
              </div>
            </section>

            {vacancyWarning && (
              <p role="status">{vacancyWarning}</p>
            )}

            <div className="vacancies-results__header">
              <label htmlFor="application-filter">
                Filter by status
              </label>

              <select
                id="application-filter"
                className="field__control filter-control"
                value={filter}
                onChange={(event) => setFilter(event.target.value)}
              >
                <option value="ALL">All applications</option>

                {Object.entries(STATUS_LABELS).map(
                  ([value, label]) => (
                    <option key={value} value={value}>
                      {label}
                    </option>
                  ),
                )}
              </select>
            </div>

            {filteredApplications.length === 0 ? (
              <section className="profile-card vacancies-empty">
                <p>
                  {total === 0
                    ? 'You have not submitted any applications yet.'
                    : 'No applications match this status.'}
                </p>

                <Link
                  to="/vacancies"
                  className="btn btn--primary"
                >
                  Browse vacancies
                </Link>
              </section>
            ) : (
              <div className="job-list">
                {filteredApplications.map((application) => {
                  const vacancy = vacancyById.get(
                    application.vacancyId,
                  )

                  return (
                    <article
                      key={application.id}
                      className="profile-card"
                    >
                      <div className="vacancies-results__header">
                        <div>
                          <h2 className="job-card__title">
                            {vacancy?.title || 'Vacancy details unavailable'}
                          </h2>

                          <p className="job-card__company">
                            {vacancy?.companyName ||
                              `Vacancy ID: ${application.vacancyId}`}
                          </p>
                        </div>

                        <span className="match-pill">
                          {STATUS_LABELS[application.status] ||
                            application.status}
                        </span>
                      </div>

                      <p className="job-card__meta">
                        Applied: {formatDate(application.appliedAt)}
                      </p>

                      <p className="job-card__meta">
                        Updated: {formatDate(application.updatedAt)}
                      </p>

                      {(application.coverLetter || application.cvUrl) && (
                        <details>
                          <summary>Application details</summary>

                          {application.cvUrl && (
                            <p>CV URL: {application.cvUrl}</p>
                          )}

                          {application.coverLetter && (
                            <p style={{ whiteSpace: 'pre-wrap' }}>
                              {application.coverLetter}
                            </p>
                          )}
                        </details>
                      )}
                    </article>
                  )
                })}
              </div>
            )}
          </>
        )}
      </main>
    </div>
  )
}