import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { AppNavbar } from '../components/AppNavbar'
import { ApiError } from '../services/api'
import type {
  ManagedVacancy,
} from '../services/employerVacancies'
import {
  getPendingVacancies,
  approveVacancy,
  rejectVacancy,
} from '../services/adminVacancies'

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

  return Number.isNaN(date.getTime())
    ? 'Not specified'
    : date.toLocaleDateString('en-GB', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
      })
}

function formatSalary(vacancy: ManagedVacancy): string {
  if (vacancy.salary == null) return 'Not specified'

  const salary = `LKR ${vacancy.salary.toLocaleString()}`

  if (!vacancy.salaryPeriod) return salary

  return `${salary} / ${formatText(vacancy.salaryPeriod)}`
}

export default function AdminVacanciesPage() {
  const navigate = useNavigate()

  const [vacancies, setVacancies] = useState<ManagedVacancy[]>([])
  const [search, setSearch] = useState('')
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [reloadKey, setReloadKey] = useState(0)

  const [pendingAction, setPendingAction] = useState<{
    id: string
    title: string
    type: 'APPROVE' | 'REJECT'
  } | null>(null)

  const [isProcessing, setIsProcessing] = useState(false)
  const [actionError, setActionError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')

  useEffect(() => {
    const controller = new AbortController()

    getPendingVacancies(controller.signal)
      .then((data) => {
        if (!controller.signal.aborted) {
          setVacancies(
            data.filter(
              (vacancy) => vacancy.status === 'PENDING_APPROVAL',
            ),
          )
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
            : 'Unable to load pending vacancies.',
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
    if (isProcessing) return

    setError('')
    setActionError('')
    setPendingAction(null)
    setIsLoading(true)
    setReloadKey((value) => value + 1)
  }

  function requestAction(
    vacancy: ManagedVacancy,
    type: 'APPROVE' | 'REJECT',
  ) {
    if (
      isProcessing ||
      vacancy.status !== 'PENDING_APPROVAL'
    ) return

    setActionError('')
    setSuccessMessage('')

    setPendingAction({
      id: vacancy.id,
      title: vacancy.title || 'Untitled vacancy',
      type,
    })
  }

  async function confirmAction() {
    if (!pendingAction || isProcessing) return

    const action = pendingAction

    setIsProcessing(true)
    setActionError('')

    try {
      const updated =
        action.type === 'APPROVE'
          ? await approveVacancy(action.id)
          : await rejectVacancy(action.id)

      const expectedStatus =
        action.type === 'APPROVE'
          ? 'APPROVED'
          : 'REJECTED'

      if (updated.status !== expectedStatus) {
        throw new Error(
          'Unexpected vacancy status. Refresh the approval list.',
        )
      }

      setVacancies((previous) =>
        previous.filter(
          (vacancy) => vacancy.id !== updated.id,
        ),
      )

      setSuccessMessage(
        action.type === 'APPROVE'
          ? `${action.title} was approved successfully.`
          : `${action.title} was rejected successfully.`,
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
          : 'Unable to complete vacancy approval action.',
      )
    } finally {
      setIsProcessing(false)
    }
  }

  const query = search.trim().toLowerCase()

  const filteredVacancies = vacancies.filter(
    (vacancy) =>
      !query ||
      [
        vacancy.title,
        vacancy.companyName,
        vacancy.location,
        vacancy.employmentType,
        vacancy.workMode,
      ].some(
        (value) => value?.toLowerCase().includes(query),
      ),
  )

  return (
    <div className="auth-shell">
      <AppNavbar />

      <main className="container profile-main">
        <h1 className="dashboard-title">
          Vacancy approvals
        </h1>

        <p>
          Review employer vacancies before making them available to students.
        </p>

        {isLoading ? (
          <section className="profile-card" role="status">
            Loading pending vacancies...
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
            <section className="kpi-card">
              <p className="kpi-card__label">
                Pending vacancies
              </p>

              <p className="kpi-card__value">
                {vacancies.length}
              </p>
            </section>

            <section className="profile-card">
              <div className="form-grid">
                <div className="field">
                  <label
                    className="field__label"
                    htmlFor="admin-vacancy-search"
                  >
                    Search pending vacancies
                  </label>

                  <input
                    id="admin-vacancy-search"
                    type="search"
                    className="field__control"
                    placeholder="Search title, organization or location"
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                  />
                </div>
              </div>

              <div className="profile-actions">
                <button
                  type="button"
                  className="btn btn--secondary"
                  disabled={isProcessing}
                  onClick={retry}
                >
                  Refresh list
                </button>
              </div>
            </section>

            {successMessage && (
              <div
                className="form-banner--success"
                role="status"
              >
                {successMessage}
              </div>
            )}

            <h2 className="dashboard-section__title">
              Pending approval ({filteredVacancies.length})
            </h2>

            {filteredVacancies.length === 0 ? (
              <section className="profile-card">
                <p>
                  {vacancies.length === 0
                    ? 'No vacancies are waiting for approval.'
                    : 'No vacancies match your search.'}
                </p>

                {vacancies.length > 0 && (
                  <button
                    type="button"
                    className="btn btn--secondary"
                    onClick={() => setSearch('')}
                  >
                    Clear search
                  </button>
                )}
              </section>
            ) : (
              filteredVacancies.map((vacancy) => (
                <article
                  key={vacancy.id}
                  className="profile-card"
                >
                  <h3 className="profile-card__title">
                    {vacancy.title || 'Untitled vacancy'}
                  </h3>

                  <p className="job-card__company">
                    {vacancy.companyName || 'Organization not specified'}
                  </p>

                  <div className="profile-card__body">
                    <div className="status-list">
                      {[
                        ['Status', 'Pending approval'],
                        ['Employment type', formatText(vacancy.employmentType)],
                        ['Work mode', formatText(vacancy.workMode)],
                        ['Location', vacancy.location || 'Not specified'],
                        ['Salary', formatSalary(vacancy)],
                        [
                          'Hours per week',
                          vacancy.hoursPerWeek == null
                            ? 'Not specified'
                            : String(vacancy.hoursPerWeek),
                        ],
                        [
                          'Application deadline',
                          formatDate(vacancy.applicationDeadline),
                        ],
                        [
                          'Target department',
                          vacancy.targetDepartment || 'Not specified',
                        ],
                        [
                          'Target degree',
                          vacancy.targetDegree || 'Not specified',
                        ],
                        [
                          'Target batch',
                          vacancy.targetBatch || 'Not specified',
                        ],
                        ['Employer ID', vacancy.postedByUserId],
                      ].map(([label, value]) => (
                        <div className="status-row" key={label}>
                          <span className="status-row__label">
                            {label}
                          </span>

                          <span
                            className="status-row__value"
                            style={{ overflowWrap: 'anywhere' }}
                          >
                            {value}
                          </span>
                        </div>
                      ))}
                    </div>

                    <h4>Job description</h4>

                    <p style={{
                      whiteSpace: 'pre-wrap',
                      overflowWrap: 'anywhere',
                    }}>
                      {vacancy.description || 'No description provided.'}
                    </p>

                    <h4>Required skills</h4>

                    {vacancy.requiredSkills?.length ? (
                      <div className="skills-list">
                        {vacancy.requiredSkills.map((skill, index) => (
                          <span
                            key={`${skill}-${index}`}
                            className="skill-chip"
                          >
                            {skill}
                          </span>
                        ))}
                      </div>
                    ) : (
                      <p>No required skills specified.</p>
                    )}

                    {pendingAction?.id === vacancy.id ? (
                      <section
                        className="profile-card"
                        aria-label="Confirm vacancy decision"
                      >
                        <p>
                          {pendingAction.type === 'APPROVE'
                            ? 'Approve this vacancy and make it available to eligible students?'
                            : 'Reject this vacancy? It will not be available to students.'}
                        </p>

                        {actionError && (
                          <p
                            className="field__error"
                            role="alert"
                          >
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
                              : pendingAction.type === 'APPROVE'
                                ? 'Confirm approval'
                                : 'Confirm rejection'}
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
                      </section>
                    ) : (
                      <div className="profile-actions">
                        <button
                          type="button"
                          className="btn btn--primary"
                          disabled={
                            isProcessing || Boolean(pendingAction)
                          }
                          onClick={() =>
                            requestAction(vacancy, 'APPROVE')
                          }
                        >
                          Approve vacancy
                        </button>

                        <button
                          type="button"
                          className="btn btn--secondary"
                          disabled={
                            isProcessing || Boolean(pendingAction)
                          }
                          onClick={() =>
                            requestAction(vacancy, 'REJECT')
                          }
                        >
                          Reject vacancy
                        </button>
                      </div>
                    )}
                  </div>
                </article>
              ))
            )}
          </>
        )}
      </main>
    </div>
  )
}