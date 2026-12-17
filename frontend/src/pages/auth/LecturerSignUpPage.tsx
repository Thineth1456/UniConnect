import { useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { AuthNavbar } from '../../components/AuthNavbar'
import { ChevronDownIcon, EyeIcon, EyeOffIcon } from '../../components/icons'
import { getDepartmentsForFaculty } from '../../data/universityOptions'

interface LecturerFormState {
  fullName: string
  staffEmail: string
  password: string
  confirmPassword: string
  department: string
}

type LecturerFormErrors = Partial<Record<keyof LecturerFormState, string>>

const INITIAL_FORM: LecturerFormState = {
  fullName: '',
  staffEmail: '',
  password: '',
  confirmPassword: '',
  department: '',
}

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const ALL_DEPARTMENTS = getDepartmentsForFaculty('')

function validateLecturerForm(values: LecturerFormState): LecturerFormErrors {
  const errors: LecturerFormErrors = {}

  if (!values.fullName.trim()) {
    errors.fullName = 'Full name is required.'
  }

  const email = values.staffEmail.trim()
  if (!email) {
    errors.staffEmail = 'Staff email is required.'
  } else if (!EMAIL_REGEX.test(email)) {
    errors.staffEmail = 'Enter a valid staff email address.'
  }

  if (!values.password) {
    errors.password = 'Password is required.'
  } else if (values.password.length < 8) {
    errors.password = 'Password must be at least 8 characters.'
  }

  if (!values.confirmPassword) {
    errors.confirmPassword = 'Please confirm your password.'
  } else if (values.confirmPassword !== values.password) {
    errors.confirmPassword = 'Passwords do not match.'
  }

  if (!values.department) {
    errors.department = 'Please select your department.'
  }

  return errors
}

export default function LecturerSignUpPage() {
  const [form, setForm] = useState<LecturerFormState>(INITIAL_FORM)
  const [errors, setErrors] = useState<LecturerFormErrors>({})
  const [showPassword, setShowPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)
  const [submittedUiPreview, setSubmittedUiPreview] = useState(false)

  function updateField<K extends keyof LecturerFormState>(field: K, value: LecturerFormState[K]) {
    setForm((prev) => ({ ...prev, [field]: value }))
    setSubmittedUiPreview(false)
    setErrors((prev) => {
      if (!prev[field]) return prev
      const next = { ...prev }
      delete next[field]
      return next
    })
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const nextErrors = validateLecturerForm(form)
    setErrors(nextErrors)
    setSubmittedUiPreview(Object.keys(nextErrors).length === 0)
  }

  return (
    <div className="auth-shell">
      <AuthNavbar />

      <main className="auth-main">
        <section className="auth-card" aria-labelledby="lecturer-signup-title">
          <div className="auth-card__header">
            <h1 id="lecturer-signup-title">Sign up as Lecturer</h1>
            <p className="auth-card__subtitle">Fill in your details to create an account.</p>
          </div>

          <form className="auth-form" onSubmit={handleSubmit} noValidate>
            <div className="form-grid">
              <div className={`field ${errors.fullName ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="fullName">
                  Full name
                </label>
                <input
                  id="fullName"
                  name="fullName"
                  type="text"
                  autoComplete="name"
                  className="field__control"
                  placeholder="Full name"
                  value={form.fullName}
                  onChange={(e) => updateField('fullName', e.target.value)}
                  aria-invalid={Boolean(errors.fullName)}
                  aria-describedby={errors.fullName ? 'fullName-error' : undefined}
                />
                {errors.fullName && (
                  <span id="fullName-error" className="field__error">
                    {errors.fullName}
                  </span>
                )}
              </div>

              <div className={`field ${errors.staffEmail ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="staffEmail">
                  Staff email
                </label>
                <input
                  id="staffEmail"
                  name="staffEmail"
                  type="email"
                  autoComplete="email"
                  inputMode="email"
                  className="field__control"
                  placeholder="name@kln.ac.lk"
                  value={form.staffEmail}
                  onChange={(e) => updateField('staffEmail', e.target.value)}
                  aria-invalid={Boolean(errors.staffEmail)}
                  aria-describedby={errors.staffEmail ? 'staffEmail-error' : undefined}
                />
                {errors.staffEmail && (
                  <span id="staffEmail-error" className="field__error">
                    {errors.staffEmail}
                  </span>
                )}
              </div>

              <div className={`field ${errors.password ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="password">
                  Password
                </label>
                <div className="password-wrap">
                  <input
                    id="password"
                    name="password"
                    type={showPassword ? 'text' : 'password'}
                    autoComplete="new-password"
                    className="field__control"
                    placeholder="At least 8 characters"
                    value={form.password}
                    onChange={(e) => updateField('password', e.target.value)}
                    aria-invalid={Boolean(errors.password)}
                    aria-describedby={errors.password ? 'password-error' : undefined}
                  />
                  <button
                    type="button"
                    className="password-toggle"
                    onClick={() => setShowPassword((prev) => !prev)}
                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                  >
                    {showPassword ? <EyeOffIcon /> : <EyeIcon />}
                  </button>
                </div>
                {errors.password && (
                  <span id="password-error" className="field__error">
                    {errors.password}
                  </span>
                )}
              </div>

              <div className={`field ${errors.confirmPassword ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="confirmPassword">
                  Confirm password
                </label>
                <div className="password-wrap">
                  <input
                    id="confirmPassword"
                    name="confirmPassword"
                    type={showConfirmPassword ? 'text' : 'password'}
                    autoComplete="new-password"
                    className="field__control"
                    placeholder="Repeat password"
                    value={form.confirmPassword}
                    onChange={(e) => updateField('confirmPassword', e.target.value)}
                    aria-invalid={Boolean(errors.confirmPassword)}
                    aria-describedby={errors.confirmPassword ? 'confirmPassword-error' : undefined}
                  />
                  <button
                    type="button"
                    className="password-toggle"
                    onClick={() => setShowConfirmPassword((prev) => !prev)}
                    aria-label={showConfirmPassword ? 'Hide confirm password' : 'Show confirm password'}
                  >
                    {showConfirmPassword ? <EyeOffIcon /> : <EyeIcon />}
                  </button>
                </div>
                {errors.confirmPassword && (
                  <span id="confirmPassword-error" className="field__error">
                    {errors.confirmPassword}
                  </span>
                )}
              </div>

              <div className={`field field--full ${errors.department ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="department">
                  Department
                </label>
                <div className="select-wrap">
                  <select
                    id="department"
                    name="department"
                    className={`field__control ${!form.department ? 'field__control--placeholder' : ''}`}
                    value={form.department}
                    onChange={(e) => updateField('department', e.target.value)}
                    aria-invalid={Boolean(errors.department)}
                    aria-describedby={errors.department ? 'department-error' : undefined}
                  >
                    <option value="">Select department</option>
                    {ALL_DEPARTMENTS.map((department) => (
                      <option key={department} value={department}>
                        {department}
                      </option>
                    ))}
                  </select>
                  <ChevronDownIcon className="select-wrap__chevron" />
                </div>
                {errors.department && (
                  <span id="department-error" className="field__error">
                    {errors.department}
                  </span>
                )}
              </div>
            </div>

            <p className="auth-note">
              An administrator will review your account before you can publish.
            </p>

            {submittedUiPreview && (
              <div className="form-banner form-banner--success" role="status">
                Form looks good — lecturer registration UI is ready for backend integration.
              </div>
            )}

            <button type="submit" className="btn btn--primary btn--lg auth-submit">
              Register
            </button>

            <div className="auth-card__footer">
              <p className="auth-switch">
                Already have an account? <Link to="/login">Sign in</Link>
              </p>
            </div>
          </form>
        </section>
      </main>
    </div>
  )
}
