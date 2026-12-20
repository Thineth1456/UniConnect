import { useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { AuthNavbar } from '../../components/AuthNavbar'
import { ChevronDownIcon, EyeIcon, EyeOffIcon } from '../../components/icons'
import { DEGREES, GRADUATION_YEARS } from '../../data/universityOptions'

interface AlumnusFormState {
  fullName: string
  email: string
  company: string
  position: string
  graduationYear: string
  degree: string
  password: string
  confirmPassword: string
}

type AlumnusFormErrors = Partial<Record<keyof AlumnusFormState, string>>

const INITIAL_FORM: AlumnusFormState = {
  fullName: '',
  email: '',
  company: '',
  position: '',
  graduationYear: '',
  degree: '',
  password: '',
  confirmPassword: '',
}

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function validateAlumnusForm(values: AlumnusFormState): AlumnusFormErrors {
  const errors: AlumnusFormErrors = {}

  if (!values.fullName.trim()) {
    errors.fullName = 'Full name is required.'
  }

  const email = values.email.trim()
  if (!email) {
    errors.email = 'Email is required.'
  } else if (!EMAIL_REGEX.test(email)) {
    errors.email = 'Enter a valid email address.'
  }

  if (!values.company.trim()) {
    errors.company = 'Current company is required.'
  }
  if (!values.position.trim()) {
    errors.position = 'Position is required.'
  }
  if (!values.graduationYear) {
    errors.graduationYear = 'Please select your graduation year.'
  }
  if (!values.degree) {
    errors.degree = 'Please select your degree.'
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

  return errors
}

export default function AlumnusSignUpPage() {
  const [form, setForm] = useState<AlumnusFormState>(INITIAL_FORM)
  const [errors, setErrors] = useState<AlumnusFormErrors>({})
  const [showPassword, setShowPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)
  const [submittedUiPreview, setSubmittedUiPreview] = useState(false)

  function updateField<K extends keyof AlumnusFormState>(field: K, value: AlumnusFormState[K]) {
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
    const nextErrors = validateAlumnusForm(form)
    setErrors(nextErrors)
    setSubmittedUiPreview(Object.keys(nextErrors).length === 0)
  }

  return (
    <div className="auth-shell">
      <AuthNavbar />

      <main className="auth-main">
        <section className="auth-card" aria-labelledby="alumnus-signup-title">
          <div className="auth-card__header">
            <h1 id="alumnus-signup-title">Sign up as Alumnus</h1>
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

              <div className={`field ${errors.email ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="email">
                  Email
                </label>
                <input
                  id="email"
                  name="email"
                  type="email"
                  autoComplete="email"
                  className="field__control"
                  placeholder="name@example.com"
                  value={form.email}
                  onChange={(e) => updateField('email', e.target.value)}
                  aria-invalid={Boolean(errors.email)}
                  aria-describedby={errors.email ? 'email-error' : undefined}
                />
                {errors.email && (
                  <span id="email-error" className="field__error">
                    {errors.email}
                  </span>
                )}
              </div>

              <div className={`field ${errors.company ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="company">
                  Current company
                </label>
                <input
                  id="company"
                  name="company"
                  type="text"
                  autoComplete="organization"
                  className="field__control"
                  placeholder="Company name"
                  value={form.company}
                  onChange={(e) => updateField('company', e.target.value)}
                  aria-invalid={Boolean(errors.company)}
                  aria-describedby={errors.company ? 'company-error' : undefined}
                />
                {errors.company && (
                  <span id="company-error" className="field__error">
                    {errors.company}
                  </span>
                )}
              </div>

              <div className={`field ${errors.position ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="position">
                  Position
                </label>
                <input
                  id="position"
                  name="position"
                  type="text"
                  autoComplete="organization-title"
                  className="field__control"
                  placeholder="Job title"
                  value={form.position}
                  onChange={(e) => updateField('position', e.target.value)}
                  aria-invalid={Boolean(errors.position)}
                  aria-describedby={errors.position ? 'position-error' : undefined}
                />
                {errors.position && (
                  <span id="position-error" className="field__error">
                    {errors.position}
                  </span>
                )}
              </div>

              <div className={`field ${errors.graduationYear ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="graduationYear">
                  Graduation year
                </label>
                <div className="select-wrap">
                  <select
                    id="graduationYear"
                    name="graduationYear"
                    className={`field__control ${!form.graduationYear ? 'field__control--placeholder' : ''}`}
                    value={form.graduationYear}
                    onChange={(e) => updateField('graduationYear', e.target.value)}
                    aria-invalid={Boolean(errors.graduationYear)}
                    aria-describedby={errors.graduationYear ? 'graduationYear-error' : undefined}
                  >
                    <option value="">Select year</option>
                    {GRADUATION_YEARS.map((year) => (
                      <option key={year} value={year}>
                        {year}
                      </option>
                    ))}
                  </select>
                  <ChevronDownIcon className="select-wrap__chevron" />
                </div>
                {errors.graduationYear && (
                  <span id="graduationYear-error" className="field__error">
                    {errors.graduationYear}
                  </span>
                )}
              </div>

              <div className={`field ${errors.degree ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="degree">
                  Degree
                </label>
                <div className="select-wrap">
                  <select
                    id="degree"
                    name="degree"
                    className={`field__control ${!form.degree ? 'field__control--placeholder' : ''}`}
                    value={form.degree}
                    onChange={(e) => updateField('degree', e.target.value)}
                    aria-invalid={Boolean(errors.degree)}
                    aria-describedby={errors.degree ? 'degree-error' : undefined}
                  >
                    <option value="">Select degree</option>
                    {DEGREES.map((degree) => (
                      <option key={degree} value={degree}>
                        {degree}
                      </option>
                    ))}
                  </select>
                  <ChevronDownIcon className="select-wrap__chevron" />
                </div>
                {errors.degree && (
                  <span id="degree-error" className="field__error">
                    {errors.degree}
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
            </div>

            <p className="auth-note">
              An administrator will review your account before you can publish.
            </p>

            {submittedUiPreview && (
              <div className="form-banner form-banner--success" role="status">
                Form looks good — alumnus registration UI is ready for backend integration.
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
