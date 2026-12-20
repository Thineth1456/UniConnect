import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { AppNavbar } from '../components/AppNavbar'
import { BriefcaseIcon } from '../components/icons'
import { ApiError } from '../services/api'
import {
  getMyVacancies,
  deleteVacancyDraft,
  publishVacancy,
  type ManagedVacancy,
} from '../services/employerVacancies'

const statusLabels = {
  DRAFT: 'Draft',
  PENDING_APPROVAL: 'Pending approval',
  APPROVED: 'Approved',
  REJECTED: 'Rejected',
  CLOSED: 'Closed',
} as const

function formatText(value?: string | null): string {
  if (!value) return 'Not specified'

  return value
    .toLowerCase()
    .replace(/_/g, ' ')
    .replace(/^\w/, (letter) => letter.toUpperCase())
}

function formatDate(value?: string | null): string {
  if (!value) return 'Not specified'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return 'Not specified'
  }

  return date.toLocaleDateString('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  })
}

export default function EmployerVacanciesPage() {
  const navigate = useNavigate()

  const [vacancies, setVacancies] = useState<ManagedVacancy[]>([])
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [reloadKey, setReloadKey] = useState(0)

  const [pendingAction, setPendingAction] = useState<{
    id: string
    title: string
    type: 'DELETE' | 'PUBLISH'
  } | null>(null)

  const [isProcessing, setIsProcessing] = useState(false)
  const [actionError, setActionError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')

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
            : 'Unable to load your vacancies.',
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

  function requestAction(
    vacancy: ManagedVacancy,
    type: 'DELETE' | 'PUBLISH',
  ) {
    if (isProcessing || vacancy.status !== 'DRAFT') return

    setActionError('')
    setSuccessMessage('')

    setPendingAction({
      id: vacancy.id,
      title: vacancy.title || 'Untitled draft',
      type,
    })
  }

  async function confirmAction() {
    if (!pendingAction || isProcessing) return

    const action = pendingAction

    setIsProcessing(true)
    setActionError('')
    setSuccessMessage('')

    try {
      if (action.type === 'DELETE') {
        await deleteVacancyDraft(action.id)

        setVacancies((previous) =>
          previous.filter((vacancy) => vacancy.id !== action.id),
        )

        setSuccessMessage('Vacancy draft deleted successfully.')
      } else {
        const published = await publishVacancy(action.id)

        setVacancies((previous) =>
          previous.map((vacancy) =>
            vacancy.id === action.id
              ? published
              : vacancy,
          ),
        )

        setSuccessMessage(
          published.status === 'PENDING_APPROVAL'
            ? 'Vacancy submitted for admin approval.'
            : `Vacancy status: ${published.status}`,
        )
      }

      setPendingAction(null)
    } catch (requestError) {
      if (
        requestError instanceof ApiError &&
        requestError.status === 401
      ) {
        navigate('/login', { replace: true })
        return
      }

      setActionError(
        requestError instanceof Error
          ? requestError.message
          : 'Unable to complete vacancy action.',
      )
    } finally {
      setIsProcessing(false)
    }
  }

  const query = search.trim().toLowerCase()

  const filteredVacancies = vacancies
    .filter((vacancy) => {
      const matchesStatus =
        statusFilter === 'ALL' ||
        vacancy.status === statusFilter

      const matchesSearch =
        !query ||
        [
          vacancy.title,
          vacancy.companyName,
          vacancy.location,
        ].some((value) => value?.toLowerCase().includes(query))

      return matchesStatus && matchesSearch
    })
    .sort(
      (first, second) =>
        new Date(second.createdAt || 0).getTime() -
        new Date(first.createdAt || 0).getTime(),
    )

  return (
    <div className="auth-shell">
      <AppNavbar />

      <main className="container profile-main">
        <h1 className="dashboard-title">
          Manage vacancies
        </h1>

        <p>
          Create vacancies and track their approval status.
        </p>

        <div className="profile-actions">
          <Link
            to="/employer/vacancies/new"
            className="btn btn--primary"
          >
            Create vacancy
          </Link>

          <Link
            to="/employer/dashboard"
            className="btn btn--secondary"
          >
            Back to dashboard
          </Link>
        </div>

        <section className="profile-card">
          <div className="form-grid">
            <div className="field">
              <label
                className="field__label"
                htmlFor="employer-vacancy-search"
              >
                Search vacancies
              </label>

              <input
                id="employer-vacancy-search"
                className="field__control"
                type="search"
                placeholder="Search by title, organization or location"
                value={search}
                onChange={(event) => setSearch(event.target.value)}
              />
            </div>

            <div className="field">
              <label
                className="field__label"
                htmlFor="employer-vacancy-status"
              >
                Vacancy status
              </label>

              <select
                id="employer-vacancy-status"
                className="field__control"
                value={statusFilter}
                onChange={(event) => setStatusFilter(event.target.value)}
              >
                <option value="ALL">All statuses</option>

                {Object.entries(statusLabels).map(
                  ([status, label]) => (
                    <option key={status} value={status}>
                      {label}
                    </option>
                  ),
                )}
              </select>
            </div>
          </div>
        </section>

        {successMessage && (
          <div className="form-banner--success" role="status">
            {successMessage}
          </div>
        )}

        {pendingAction && (
          <section
            className="profile-card"
            aria-labelledby="vacancy-action-title"
          >
            <h2
              id="vacancy-action-title"
              className="profile-card__title"
            >
              {pendingAction.type === 'DELETE'
                ? 'Delete vacancy draft?'
                : 'Submit vacancy for approval?'}
            </h2>

            <div className="profile-card__body">
              <p>
                <strong>{pendingAction.title}</strong>
              </p>

              <p>
                {pendingAction.type === 'DELETE'
                  ? 'This draft will be permanently deleted.'
                  : 'The vacancy will be sent to an administrator for approval. You cannot edit it while it is pending approval.'}
              </p>

              {actionError && (
                <p className="field__error" role="alert">
                  {actionError}
                </p>
              )}

              <div className="profile-actions">
                <button
                  type="button"
                  className="btn btn--primary"
                  disabled={isProcessing}
                  onClick={confirmAction}
                >
                  {isProcessing
                    ? 'Processing...'
                    : pendingAction.type === 'DELETE'
                      ? 'Confirm delete'
                      : 'Submit for approval'}
                </button>

                <button
                  type="button"
                  className="btn btn--secondary"
                  disabled={isProcessing}
                  onClick={() => {
                    setPendingAction(null)
                    setActionError('')
                  }}
                >
                  Cancel
                </button>
              </div>
            </div>
          </section>
        )}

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
          <section className="profile-card">
            <h2 className="profile-card__title">
              Your vacancies ({filteredVacancies.length})
            </h2>

            <div className="profile-card__body">
              {filteredVacancies.length === 0 ? (
                <div className="vacancies-empty">
                  <p>
                    {vacancies.length === 0
                      ? 'You have not created any vacancies yet.'
                      : 'No vacancies match your filters.'}
                  </p>

                  {vacancies.length === 0 ? (
                    <Link
                      to="/employer/vacancies/new"
                      className="btn btn--primary"
                    >
                      Create your first vacancy
                    </Link>
                  ) : (
                    <button
                      type="button"
                      className="btn btn--secondary"
                      onClick={() => {
                        setSearch('')
                        setStatusFilter('ALL')
                      }}
                    >
                      Clear filters
                    </button>
                  )}
                </div>
              ) : (
                <div className="job-list">
                  {filteredVacancies.map((vacancy) => (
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
                          {formatText(vacancy.employmentType)}
                          {' · '}
                          {formatText(vacancy.workMode)}
                          {' · '}
                          {vacancy.location || 'Location not specified'}
                        </p>

                        <p className="job-card__meta">
                          Deadline: {formatDate(vacancy.applicationDeadline)}
                        </p>

                        {vacancy.salary != null && (
                          <p className="job-card__meta">
                            LKR {vacancy.salary.toLocaleString()}
                            {' / '}
                            {formatText(vacancy.salaryPeriod)}
                          </p>
                        )}

                        <p className="job-card__meta">
                          Status: {statusLabels[vacancy.status] || vacancy.status}
                        </p>
                      </div>

                      <div className="job-card__actions">
                        {vacancy.status === 'DRAFT' && (
                          <>
                            {!isProcessing && (
                              <Link
                                to={`/employer/vacancies/${encodeURIComponent(vacancy.id)}/edit`}
                                className="btn btn--secondary"
                              >
                                Edit draft
                              </Link>
                            )}

                            <button
                              type="button"
                              className="btn btn--primary"
                              disabled={isProcessing || Boolean(pendingAction)}
                              onClick={() => requestAction(vacancy, 'PUBLISH')}
                            >
                              Publish
                            </button>

                            <button
                              type="button"
                              className="btn btn--secondary"
                              disabled={isProcessing || Boolean(pendingAction)}
                              onClick={() => requestAction(vacancy, 'DELETE')}
                            >
                              Delete draft
                            </button>
                          </>
                        )}

                        {vacancy.status === 'APPROVED' && (
                          <Link
                            to={`/employer/applications?vacancyId=${encodeURIComponent(vacancy.id)}`}
                            className="btn btn--secondary"
                          >
                            Applications
                          </Link>
                        )}

                        {vacancy.status === 'PENDING_APPROVAL' && (
                          <span>
                            Awaiting admin approval
                          </span>
                        )}
                      </div>
                    </article>
                  ))}
                </div>
              )}
            </div>
          </section>
        )}
      </main>
    </div>
  )
}