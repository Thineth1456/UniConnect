import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { AppNavbar } from '../components/AppNavbar'
import { BriefcaseIcon } from '../components/icons'
import { ApiError, getSession } from '../services/api'
import {
  getMyVacancies,
  type ManagedVacancy,
} from '../services/employerVacancies'

const statusLabels = {
  DRAFT: 'Draft',
  PENDING_APPROVAL: 'Pending approval',
  APPROVED: 'Approved',
  REJECTED: 'Rejected',
  CLOSED: 'Closed',
} as const

export default function EmployerDashboardPage() {
  const navigate = useNavigate()
  const session = getSession()

  const [vacancies, setVacancies] = useState<ManagedVacancy[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    const controller = new AbortController()

    getMyVacancies(controller.signal)
      .then((data) => {
        if (!controller.signal.aborted) {
          setVacancies(data)
        }
      })
      .catch((requestError: unknown) => {
        if (controller.signal.aborted) return

        if (
          requestError instanceof ApiError &&
          requestError.status === 401
        ) {
          navigate('/login', { replace: true })
          return
        }

        setError(
          requestError instanceof Error
            ? requestError.message
            : 'Unable to load vacancies.',
        )
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setIsLoading(false)
        }
      })

    return () => controller.abort()
  }, [navigate, reloadKey])

  function retry() {
    setError('')
    setIsLoading(true)
    setReloadKey((value) => value + 1)
  }

  const pendingCount = vacancies.filter(
    (vacancy) => vacancy.status === 'PENDING_APPROVAL',
  ).length

  const approvedCount = vacancies.filter(
    (vacancy) => vacancy.status === 'APPROVED',
  ).length

  const recentVacancies = [...vacancies]
    .sort(
      (first, second) =>
        new Date(second.createdAt || 0).getTime() -
        new Date(first.createdAt || 0).getTime(),
    )
    .slice(0, 5)

  return (
    <div className="auth-shell">
      <AppNavbar />

      <main className="container profile-main">
        <h1 className="dashboard-title">
          Employer Dashboard
        </h1>

        <p>
          Welcome, {session?.user.name || 'Employer'}.
        </p>

        <div className="profile-actions">
          <Link
            to="/employer/vacancies"
            className="btn btn--primary"
          >
            Manage vacancies
          </Link>

          <Link
            to="/employer/applications"
            className="btn btn--secondary"
          >
            Review applications
          </Link>
        </div>

        {isLoading ? (
          <section className="profile-card" role="status">
            Loading your vacancies...
          </section>
        ) : error ? (
          <section className="profile-card" role="alert">
            <p className="field__error">{error}</p>

            <button
              type="button"
              className="btn btn--secondary"
              onClick={retry}
            >
              Retry
            </button>
          </section>
        ) : (
          <>
            <div className="kpi-grid">
              <article className="kpi-card">
                <p className="kpi-card__label">
                  Total vacancies
                </p>
                <p className="kpi-card__value">
                  {vacancies.length}
                </p>
              </article>

              <article className="kpi-card">
                <p className="kpi-card__label">
                  Pending approval
                </p>
                <p className="kpi-card__value">
                  {pendingCount}
                </p>
              </article>

              <article className="kpi-card">
                <p className="kpi-card__label">
                  Approved vacancies
                </p>
                <p className="kpi-card__value">
                  {approvedCount}
                </p>
              </article>
            </div>

            <div className="dashboard-grid">
              <section className="profile-card">
                <h2 className="profile-card__title">
                  Recent vacancies
                </h2>

                <div className="profile-card__body">
                  {recentVacancies.length === 0 ? (
                    <p>
                      You have not created any vacancies yet.
                    </p>
                  ) : (
                    <div className="job-list">
                      {recentVacancies.map((vacancy) => (
                        <article
                          key={vacancy.id}
                          className="job-card"
                        >
                          <div className="job-card__icon">
                            <BriefcaseIcon />
                          </div>

                          <div>
                            <h3 className="job-card__title">
                              {vacancy.title || 'Untitled draft'}
                            </h3>

                            <p className="job-card__company">
                              {vacancy.companyName || 'Your organization'}
                            </p>

                            <p className="job-card__meta">
                              {[
                                vacancy.employmentType?.replace(/_/g, ' '),
                                vacancy.workMode,
                                vacancy.location,
                              ].filter(Boolean).join(' · ')}
                            </p>
                          </div>

                          <div className="job-card__actions">
                            <span className="match-pill">
                              {statusLabels[vacancy.status] || vacancy.status}
                            </span>

                            {vacancy.status === 'APPROVED' && (
                              <Link
                                className="btn btn--secondary"
                                to={`/employer/applications?vacancyId=${encodeURIComponent(vacancy.id)}`}
                              >
                                Applications
                              </Link>
                            )}
                          </div>
                        </article>
                      ))}
                    </div>
                  )}

                  <Link
                    to="/employer/vacancies"
                    className="btn btn--secondary"
                  >
                    View all vacancies
                  </Link>
                </div>
              </section>

              <aside className="dashboard-aside">
                <section className="profile-card">
                  <h2 className="profile-card__title">
                    Vacancy status summary
                  </h2>

                  <div className="profile-card__body">
                    <div className="status-list">
                      {Object.entries(statusLabels).map(
                        ([status, label]) => (
                          <div
                            className="status-row"
                            key={status}
                          >
                            <span className="status-row__label">
                              {label}
                            </span>

                            <span className="status-row__value">
                              {vacancies.filter(
                                (vacancy) => vacancy.status === status,
                              ).length}
                            </span>
                          </div>
                        ),
                      )}
                    </div>
                  </div>
                </section>
              </aside>
            </div>
          </>
        )}
      </main>
    </div>
  )
}