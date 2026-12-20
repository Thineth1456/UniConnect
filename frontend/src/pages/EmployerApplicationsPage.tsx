import { useEffect, useState } from 'react'
import {
  Link,
  useNavigate,
  useSearchParams,
} from 'react-router-dom'
import { AppNavbar } from '../components/AppNavbar'
import { ApiError } from '../services/api'
import type {
  ApplicationStatus,
  JobApplication,
} from '../services/applications'
import {
  getMyVacancies,
  type ManagedVacancy,
} from '../services/employerVacancies'
import {
  getApplicationsForVacancy,
  updateApplicationStatus,
  type EmployerReviewStatus,
} from '../services/employerApplications'

const STATUS_LABELS: Record<ApplicationStatus, string> = {
  SUBMITTED: 'Submitted',
  UNDER_REVIEW: 'Under review',
  SHORTLISTED: 'Shortlisted',
  REJECTED: 'Rejected',
  WITHDRAWN: 'Withdrawn',
  HIRED: 'Hired',
}

const ACTION_LABELS: Record<EmployerReviewStatus, string> = {
  UNDER_REVIEW: 'Start review',
  SHORTLISTED: 'Shortlist',
  REJECTED: 'Reject',
  HIRED: 'Hire',
}

const TRANSITIONS: Record<ApplicationStatus, EmployerReviewStatus[]> = {
  SUBMITTED: ['UNDER_REVIEW', 'REJECTED'],
  UNDER_REVIEW: ['SHORTLISTED', 'REJECTED'],
  SHORTLISTED: ['HIRED', 'REJECTED'],
  REJECTED: [],
  WITHDRAWN: [],
  HIRED: [],
}

function formatDate(value: string): string {
  const date = new Date(value)

  return Number.isNaN(date.getTime())
    ? 'Not specified'
    : date.toLocaleDateString('en-GB', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
      })
}

function safeCvUrl(value?: string | null): string | null {
  if (!value) return null

  try {
    const url = new URL(value)

    return url.protocol === 'https:' ||
      url.protocol === 'http:'
      ? url.href
      : null
  } catch {
    return null
  }
}

function VacancyApplications({
  vacancyId,
}: {
  vacancyId: string
}) {
  const navigate = useNavigate()

  const [applications, setApplications] = useState<JobApplication[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [reloadKey, setReloadKey] = useState(0)
  const [statusFilter, setStatusFilter] = useState('ALL')

  const [pendingAction, setPendingAction] = useState<{
    id: string
    status: EmployerReviewStatus
  } | null>(null)

  const [isProcessing, setIsProcessing] = useState(false)
  const [actionError, setActionError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')

  useEffect(() => {
    const controller = new AbortController()

    getApplicationsForVacancy(
      vacancyId,
      controller.signal,
    )
      .then((data) => {
        if (!controller.signal.aborted) {
          setApplications(data)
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
            : 'Unable to load applications.',
        )
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setIsLoading(false)
        }
      })

    return () => controller.abort()
  }, [vacancyId, navigate, reloadKey])

  function retry() {
    setError('')
    setIsLoading(true)
    setReloadKey((value) => value + 1)
  }

  function requestStatusChange(
    application: JobApplication,
    status: EmployerReviewStatus,
  ) {
    const allowed = TRANSITIONS[application.status] || []

    if (isProcessing || !allowed.includes(status)) return

    setActionError('')
    setSuccessMessage('')

    setPendingAction({
      id: application.id,
      status,
    })
  }

  async function confirmStatusChange() {
    if (!pendingAction || isProcessing) return

    const action = pendingAction

    const application = applications.find(
      (item) => item.id === action.id,
    )

    if (
      !application ||
      !(TRANSITIONS[application.status] || []).includes(action.status)
    ) {
      setActionError('This status transition is not available.')
      return
    }

    setIsProcessing(true)
    setActionError('')

    try {
      const updated = await updateApplicationStatus(
        action.id,
        action.status,
      )

      setApplications((previous) =>
        previous.map((item) =>
          item.id === updated.id ? updated : item,
        ),
      )

      setSuccessMessage(
        `Application status updated to ${STATUS_LABELS[updated.status] || updated.status}.`,
      )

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
          : 'Unable to update application status.',
      )
    } finally {
      setIsProcessing(false)
    }
  }

  if (isLoading) {
    return (
      <section className="profile-card" role="status">
        Loading applications...
      </section>
    )
  }

  if (error) {
    return (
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
    )
  }

  const visibleApplications = applications.filter(
    (application) =>
      statusFilter === 'ALL' ||
      application.status === statusFilter,
  )

  return (
    <>
      <div className="kpi-grid">
        <article className="kpi-card">
          <p className="kpi-card__label">Applications</p>
          <p className="kpi-card__value">
            {applications.length}
          </p>
        </article>

        <article className="kpi-card">
          <p className="kpi-card__label">Under review</p>
          <p className="kpi-card__value">
            {applications.filter(
              (item) => item.status === 'UNDER_REVIEW',
            ).length}
          </p>
        </article>

        <article className="kpi-card">
          <p className="kpi-card__label">Shortlisted</p>
          <p className="kpi-card__value">
            {applications.filter(
              (item) => item.status === 'SHORTLISTED',
            ).length}
          </p>
        </article>
      </div>

      <section className="profile-card">
        <div className="field">
          <label
            className="field__label"
            htmlFor="application-status-filter"
          >
            Application status
          </label>

          <select
            id="application-status-filter"
            className="field__control"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
          >
            <option value="ALL">All applications</option>

            {Object.entries(STATUS_LABELS).map(
              ([status, label]) => (
                <option key={status} value={status}>
                  {label}
                </option>
              ),
            )}
          </select>
        </div>
      </section>

      {successMessage && (
        <div className="form-banner--success" role="status">
          {successMessage}
        </div>
      )}

      {pendingAction && (
        <section className="profile-card">
          <h2 className="profile-card__title">
            Confirm application status change
          </h2>

          <div className="profile-card__body">
            <p>
              Application ID: {pendingAction.id}
            </p>

            <p>
              New status: {STATUS_LABELS[pendingAction.status]}
            </p>

            {['HIRED', 'REJECTED'].includes(
              pendingAction.status,
            ) && (
              <p>
                This is a final status and cannot be changed later.
              </p>
            )}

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
                onClick={confirmStatusChange}
              >
                {isProcessing ? 'Updating...' : 'Confirm'}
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

      <h2 className="dashboard-section__title">
        Applications ({visibleApplications.length})
      </h2>

      {visibleApplications.length === 0 ? (
        <section className="profile-card">
          <p>
            {applications.length === 0
              ? 'No applications have been received for this vacancy.'
              : 'No applications match the selected status.'}
          </p>
        </section>
      ) : (
        visibleApplications.map((application) => {
          const actions = TRANSITIONS[application.status] || []

          const cvUrl = safeCvUrl(application.cvUrl)

          return (
            <article
              key={application.id}
              className="profile-card"
            >
              <h3 className="profile-card__title">
                Student application
              </h3>

              <div className="profile-card__body">
                <div className="status-list">
                  <div className="status-row">
                    <span className="status-row__label">
                      Student ID
                    </span>
                    <span className="status-row__value">
                      {application.studentId}
                    </span>
                  </div>

                  <div className="status-row">
                    <span className="status-row__label">
                      Applied on
                    </span>
                    <span className="status-row__value">
                      {formatDate(application.appliedAt)}
                    </span>
                  </div>

                  <div className="status-row">
                    <span className="status-row__label">
                      Status
                    </span>
                    <span className="status-row__value">
                      {STATUS_LABELS[application.status] || application.status}
                    </span>
                  </div>
                </div>

                <h4>Cover letter</h4>

                <p style={{
                  whiteSpace: 'pre-wrap',
                  overflowWrap: 'anywhere',
                }}>
                  {application.coverLetter || 'No cover letter provided.'}
                </p>

                <h4>Curriculum vitae</h4>

                {cvUrl ? (
                  <a
                    href={cvUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="btn btn--secondary"
                  >
                    View CV (external link)
                  </a>
                ) : (
                  <p>
                    {application.cvUrl
                      ? 'CV link is not a valid HTTP or HTTPS URL.'
                      : 'No CV provided.'}
                  </p>
                )}

                {actions.length > 0 ? (
                  <div className="profile-actions">
                    {actions.map((status) => (
                      <button
                        key={status}
                        type="button"
                        className={
                          status === 'REJECTED'
                            ? 'btn btn--secondary'
                            : 'btn btn--primary'
                        }
                        disabled={
                          isProcessing || Boolean(pendingAction)
                        }
                        onClick={() =>
                          requestStatusChange(application, status)
                        }
                      >
                        {ACTION_LABELS[status]}
                      </button>
                    ))}
                  </div>
                ) : (
                  <p>No further status changes are available.</p>
                )}
              </div>
            </article>
          )
        })
      )}
    </>
  )
}

export default function EmployerApplicationsPage() {
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()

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

  const availableVacancies = vacancies.filter(
    (vacancy) =>
      vacancy.status === 'APPROVED' ||
      vacancy.status === 'CLOSED',
  )

  const requestedId = searchParams.get('vacancyId')

  const selectedId =
    requestedId === null
      ? availableVacancies[0]?.id || ''
      : availableVacancies.some(
          (vacancy) => vacancy.id === requestedId,
        )
        ? requestedId
        : ''

  function retry() {
    setError('')
    setIsLoading(true)
    setReloadKey((value) => value + 1)
  }

  return (
    <div className="auth-shell">
      <AppNavbar />

      <main className="container profile-main">
        <h1 className="dashboard-title">
          Review applications
        </h1>

        <p>
          Review student applications for your vacancies.
        </p>

        <div className="profile-actions">
          <Link
            to="/employer/vacancies"
            className="btn btn--secondary"
          >
            Manage vacancies
          </Link>
        </div>

        {isLoading ? (
          <section className="profile-card" role="status">
            Loading vacancies...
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
        ) : availableVacancies.length === 0 ? (
          <section className="profile-card">
            <p>You do not have any approved or closed vacancies.</p>
          </section>
        ) : (
          <>
            <section className="profile-card">
              <div className="field">
                <label
                  className="field__label"
                  htmlFor="application-vacancy"
                >
                  Select vacancy
                </label>

                <select
                  id="application-vacancy"
                  className="field__control"
                  value={selectedId}
                  onChange={(e) =>
                    setSearchParams({
                      vacancyId: e.target.value,
                    })
                  }
                >
                  <option value="">
                    Select one of your vacancies
                  </option>

                  {availableVacancies.map((vacancy) => (
                    <option
                      key={vacancy.id}
                      value={vacancy.id}
                    >
                      {vacancy.title || 'Untitled vacancy'}
                    </option>
                  ))}
                </select>
              </div>

              {requestedId && !selectedId && (
                <p className="field__error" role="alert">
                  This vacancy is not available in your application review list.
                </p>
              )}
            </section>

            {selectedId && (
              <VacancyApplications
                key={selectedId}
                vacancyId={selectedId}
              />
            )}
          </>
        )}
      </main>
    </div>
  )
}