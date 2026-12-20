import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { AppNavbar } from '../components/AppNavbar'
import { ApiError } from '../services/api'
import {
  createVacancyDraft,
  getMyVacancy,
  updateVacancyDraft,
  type EmployerVacancyRequest,
  type ManagedVacancy,
} from '../services/employerVacancies'

const BASE = '/employer/vacancies'

const emptyForm = {
  title: '',
  description: '',
  employmentType: '',
  workMode: '',
  location: '',
  salary: '',
  salaryPeriod: '',
  hoursPerWeek: '',
  requiredSkills: '',
  targetDepartment: '',
  targetDegree: '',
  targetBatch: '',
  applicationDeadline: '',
}

type FormState = typeof emptyForm

function toLocalDateTime(value?: string | null): string {
  if (!value) return ''

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) return ''

  const localDate = new Date(
    date.getTime() - date.getTimezoneOffset() * 60000,
  )

  return localDate.toISOString().slice(0, 19)
}

function toForm(vacancy: ManagedVacancy): FormState {
  const period = (vacancy.salaryPeriod || '').toUpperCase()

  return {
    title: vacancy.title || '',
    description: vacancy.description || '',
    employmentType: vacancy.employmentType || '',
    workMode: vacancy.workMode || '',
    location: vacancy.location || '',
    salary: vacancy.salary == null ? '' : String(vacancy.salary),
    salaryPeriod:
      period === 'MONTH' ? 'MONTHLY' :
      period === 'HOUR' ? 'HOURLY' : period,
    hoursPerWeek:
      vacancy.hoursPerWeek == null
        ? ''
        : String(vacancy.hoursPerWeek),
    requiredSkills: (vacancy.requiredSkills || []).join(', '),
    targetDepartment: vacancy.targetDepartment || '',
    targetDegree: vacancy.targetDegree || '',
    targetBatch: vacancy.targetBatch || '',
    applicationDeadline: toLocalDateTime(
      vacancy.applicationDeadline,
    ),
  }
}

function optionalText(value: string): string | null {
  return value.trim() || null
}

function VacancyForm({ id }: { id?: string }) {
  const navigate = useNavigate()

  const [form, setForm] = useState<FormState>({...emptyForm})
  const [isLoading, setIsLoading] = useState(Boolean(id))
  const [isSaving, setIsSaving] = useState(false)
  const [loadError, setLoadError] = useState('')
  const [error, setError] = useState('')
  const [companyName, setCompanyName] = useState('')
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    if (!id) return

    const controller = new AbortController()

    getMyVacancy(id, controller.signal)
      .then((vacancy) => {
        if (controller.signal.aborted) return

        if (vacancy.status !== 'DRAFT') {
          setLoadError('Only draft vacancies can be edited.')
          return
        }

        setForm(toForm(vacancy))
        setCompanyName(vacancy.companyName || '')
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

        setLoadError(
          requestError instanceof Error
            ? requestError.message
            : 'Unable to load vacancy.',
        )
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setIsLoading(false)
        }
      })

    return () => controller.abort()
  }, [id, navigate, reloadKey])

  function updateField(
    name: keyof FormState,
    value: string,
  ) {
    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))
  }

  function retry() {
    setLoadError('')
    setIsLoading(true)
    setReloadKey((value) => value + 1)
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (isSaving || isLoading || loadError) return

    setError('')

    const salary =
      form.salary.trim() === ''
        ? null
        : Number(form.salary)

    const hours =
      form.hoursPerWeek.trim() === ''
        ? null
        : Number(form.hoursPerWeek)

    if (
      salary !== null &&
      (!Number.isFinite(salary) || salary < 0)
    ) {
      setError('Salary must be a non-negative number.')
      return
    }

    if (
      hours !== null &&
      (!Number.isInteger(hours) || hours < 1 || hours > 2147483647)
    ) {
      setError('Hours per week must be a positive whole number.')
      return
    }

    const employmentType =
      form.employmentType === 'INTERNSHIP' ||
      form.employmentType === 'PART_TIME'
        ? form.employmentType
        : null

    const workMode =
      form.workMode === 'ONSITE' ||
      form.workMode === 'REMOTE' ||
      form.workMode === 'HYBRID'
        ? form.workMode
        : null

    if (form.employmentType && !employmentType) {
      setError('Select a valid employment type.')
      return
    }

    if (form.workMode && !workMode) {
      setError('Select a valid work mode.')
      return
    }

    const deadline = form.applicationDeadline
      ? new Date(form.applicationDeadline)
      : null

    if (deadline && Number.isNaN(deadline.getTime())) {
      setError('Select a valid application deadline.')
      return
    }

    const request: EmployerVacancyRequest = {
      title: optionalText(form.title),
      description: optionalText(form.description),
      employmentType,
      workMode,
      location: optionalText(form.location),
      salary,
      salaryPeriod: optionalText(form.salaryPeriod),
      hoursPerWeek: hours,
      requiredSkills: [
        ...new Set(
          form.requiredSkills
            .split(',')
            .map((skill) => skill.trim())
            .filter(Boolean),
        ),
      ],
      targetDepartment: optionalText(form.targetDepartment),
      targetDegree: optionalText(form.targetDegree),
      targetBatch: optionalText(form.targetBatch),
      applicationDeadline: deadline
        ? deadline.toISOString()
        : null,
    }

    setIsSaving(true)

    try {
      if (id) {
        await updateVacancyDraft(id, request)
      } else {
        await createVacancyDraft(request)
      }

      navigate(BASE, { replace: true })
    } catch (requestError) {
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
          : 'Unable to save vacancy draft.',
      )
    } finally {
      setIsSaving(false)
    }
  }

  return (
    <div className="auth-shell">
      <AppNavbar />

      <main className="container profile-main">
        <h1 className="dashboard-title">
          {id ? 'Edit vacancy draft' : 'Create vacancy'}
        </h1>

        <p>
          Save your vacancy as a draft before submitting it for approval.
        </p>

        {isLoading ? (
          <section className="profile-card" role="status">
            Loading vacancy...
          </section>
        ) : loadError ? (
          <section className="profile-card" role="alert">
            <p className="field__error">{loadError}</p>

            <div className="profile-actions">
              <button
                type="button"
                className="btn btn--secondary"
                onClick={retry}
              >
                Retry
              </button>

              <Link to={BASE} className="btn btn--secondary">
                Back to vacancies
              </Link>
            </div>
          </section>
        ) : (
          <form className="auth-form" onSubmit={handleSubmit}>
            <section className="profile-card">
              <h2 className="profile-card__title">
                Vacancy details
              </h2>

              {companyName && (
                <p className="job-card__company">
                  {companyName}
                </p>
              )}

              <div className="profile-card__body">
                <div className="form-grid">
                  <div className="field field--full">
                    <label className="field__label" htmlFor="title">
                      Vacancy title
                    </label>

                    <input
                      id="title"
                      className="field__control"
                      value={form.title}
                      placeholder="e.g. Software Engineering Intern"
                      disabled={isSaving}
                      onChange={(e) => updateField('title', e.target.value)}
                    />
                  </div>

                  <div className="field field--full">
                    <label className="field__label" htmlFor="description">
                      Job description
                    </label>

                    <textarea
                      id="description"
                      className="field__control field__textarea"
                      rows={5}
                      value={form.description}
                      disabled={isSaving}
                      onChange={(e) => updateField('description', e.target.value)}
                    />
                  </div>

                  <div className="field">
                    <label className="field__label" htmlFor="employmentType">
                      Employment type
                    </label>

                    <select
                      id="employmentType"
                      className="field__control"
                      value={form.employmentType}
                      disabled={isSaving}
                      onChange={(e) => updateField('employmentType', e.target.value)}
                    >
                      <option value="">Select employment type</option>
                      <option value="INTERNSHIP">Internship</option>
                      <option value="PART_TIME">Part-time</option>
                    </select>
                  </div>

                  <div className="field">
                    <label className="field__label" htmlFor="workMode">
                      Work mode
                    </label>

                    <select
                      id="workMode"
                      className="field__control"
                      value={form.workMode}
                      disabled={isSaving}
                      onChange={(e) => updateField('workMode', e.target.value)}
                    >
                      <option value="">Select work mode</option>
                      <option value="ONSITE">Onsite</option>
                      <option value="REMOTE">Remote</option>
                      <option value="HYBRID">Hybrid</option>
                    </select>
                  </div>

                  <div className="field">
                    <label className="field__label" htmlFor="location">
                      Location
                    </label>

                    <input
                      id="location"
                      className="field__control"
                      value={form.location}
                      disabled={isSaving}
                      onChange={(e) => updateField('location', e.target.value)}
                    />
                  </div>

                  <div className="field">
                    <label className="field__label" htmlFor="applicationDeadline">
                      Application deadline
                    </label>

                    <input
                      id="applicationDeadline"
                      type="datetime-local"
                      step="1"
                      className="field__control"
                      value={form.applicationDeadline}
                      disabled={isSaving}
                      onChange={(e) => updateField('applicationDeadline', e.target.value)}
                    />
                  </div>
                </div>
              </div>
            </section>

            <section className="profile-card">
              <h2 className="profile-card__title">
                Salary and working hours
              </h2>

              <div className="profile-card__body">
                <div className="form-grid">
                  <div className="field">
                    <label className="field__label" htmlFor="salary">
                      Salary (LKR)
                    </label>

                    <input
                      id="salary"
                      type="number"
                      min="0"
                      step="0.01"
                      className="field__control"
                      value={form.salary}
                      disabled={isSaving}
                      onChange={(e) => updateField('salary', e.target.value)}
                    />
                  </div>

                  <div className="field">
                    <label className="field__label" htmlFor="salaryPeriod">
                      Salary period
                    </label>

                    <select
                      id="salaryPeriod"
                      className="field__control"
                      value={form.salaryPeriod}
                      disabled={isSaving}
                      onChange={(e) => updateField('salaryPeriod', e.target.value)}
                    >
                      <option value="">Select salary period</option>
                      <option value="MONTHLY">Monthly</option>
                      <option value="HOURLY">Hourly</option>
                      {form.salaryPeriod &&
                        !['MONTHLY', 'HOURLY'].includes(form.salaryPeriod) && (
                          <option value={form.salaryPeriod}>
                            {form.salaryPeriod}
                          </option>
                        )}
                    </select>
                  </div>

                  <div className="field">
                    <label className="field__label" htmlFor="hoursPerWeek">
                      Hours per week
                    </label>

                    <input
                      id="hoursPerWeek"
                      type="number"
                      min="1"
                      step="1"
                      className="field__control"
                      value={form.hoursPerWeek}
                      disabled={isSaving}
                      onChange={(e) => updateField('hoursPerWeek', e.target.value)}
                    />
                  </div>
                </div>
              </div>
            </section>

            <section className="profile-card">
              <h2 className="profile-card__title">
                Skills and target students
              </h2>

              <div className="profile-card__body">
                <div className="form-grid">
                  <div className="field field--full">
                    <label className="field__label" htmlFor="requiredSkills">
                      Required skills
                    </label>

                    <input
                      id="requiredSkills"
                      className="field__control"
                      placeholder="Java, React, MongoDB"
                      value={form.requiredSkills}
                      disabled={isSaving}
                      onChange={(e) => updateField('requiredSkills', e.target.value)}
                    />

                    <small>Separate skills with commas.</small>
                  </div>

                  {([
                    ['targetDepartment', 'Target department'],
                    ['targetDegree', 'Target degree'],
                    ['targetBatch', 'Target batch'],
                  ] as const).map(([name, label]) => (
                    <div className="field" key={name}>
                      <label className="field__label" htmlFor={name}>
                        {label}
                      </label>

                      <input
                        id={name}
                        className="field__control"
                        value={form[name]}
                        disabled={isSaving}
                        onChange={(e) => updateField(name, e.target.value)}
                      />
                    </div>
                  ))}
                </div>
              </div>
            </section>

            {error && (
              <p className="field__error" role="alert">
                {error}
              </p>
            )}

            <div className="profile-actions">
              <button
                type="submit"
                className="btn btn--primary"
                disabled={isSaving}
              >
                {isSaving ? 'Saving...' : 'Save draft'}
              </button>

              <button
                type="button"
                className="btn btn--secondary"
                disabled={isSaving}
                onClick={() => navigate(BASE)}
              >
                Cancel
              </button>
            </div>
          </form>
        )}
      </main>
    </div>
  )
}

export default function EmployerVacancyFormPage() {
  const { id } = useParams<{ id: string }>()

  return <VacancyForm key={id || 'new'} id={id} />
}