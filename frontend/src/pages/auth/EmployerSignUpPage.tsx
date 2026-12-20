import { useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { AuthNavbar } from '../../components/AuthNavbar'
import { EyeIcon, EyeOffIcon } from '../../components/icons'

interface EmployerFormState {
  representativeName: string
  email: string
  password: string
  confirmPassword: string
  companyName: string
  contactNumber: string
}

type EmployerFormErrors = Partial<Record<keyof EmployerFormState, string>>

const INITIAL_FORM: EmployerFormState = {
  representativeName: '',
  email: '',
  password: '',
  confirmPassword: '',
  companyName: '',
  contactNumber: '',
}

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function validateEmployerForm(values: EmployerFormState): EmployerFormErrors {
  const errors: EmployerFormErrors = {}

  if (!values.representativeName.trim()) {
    errors.representativeName = 'Representative name is required.'
  }

  const email = values.email.trim()
  if (!email) {
    errors.email = 'Email is required.'
  } else if (!EMAIL_REGEX.test(email)) {
    errors.email = 'Enter a valid email address.'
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

  if (!values.companyName.trim()) {
    errors.companyName = 'Company name is required.'
  }

  if (!values.contactNumber.trim()) {
    errors.contactNumber = 'Contact number is required.'
  }

  return errors
}

export default function EmployerSignUpPage() {
  const [form, setForm] = useState<EmployerFormState>(INITIAL_FORM)
  const [errors, setErrors] = useState<EmployerFormErrors>({})
  const [showPassword, setShowPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)
  const [submittedUiPreview, setSubmittedUiPreview] = useState(false)

  function updateField<K extends keyof EmployerFormState>(field: K, value: EmployerFormState[K]) {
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
    const nextErrors = validateEmployerForm(form)
    setErrors(nextErrors)
    setSubmittedUiPreview(Object.keys(nextErrors).length === 0)
  }

  return (
    <div className="auth-shell">
      <AuthNavbar />

      <main className="auth-main">
        <section className="auth-card" aria-labelledby="employer-signup-title">
          <div className="auth-card__header">
            <h1 id="employer-signup-title">Sign up as Employer</h1>
            <p className="auth-card__subtitle">Fill in your details to create an account.</p>
          </div>

          <form className="auth-form" onSubmit={handleSubmit} noValidate>
            <div className="form-grid">
              <div className={`field ${errors.representativeName ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="representativeName">
                  Representative name
                </label>
                <input
                  id="representativeName"
                  name="representativeName"
                  type="text"
                  autoComplete="name"
                  className="field__control"
                  placeholder="Full name"
                  value={form.representativeName}
                  onChange={(e) => updateField('representativeName', e.target.value)}
                  aria-invalid={Boolean(errors.representativeName)}
                  aria-describedby={errors.representativeName ? 'representativeName-error' : undefined}
                />
                {errors.representativeName && (
                  <span id="representativeName-error" className="field__error">
                    {errors.representativeName}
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
                  inputMode="email"
                  className="field__control"
                  placeholder="name@company.com"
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

              <div className={`field ${errors.companyName ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="companyName">
                  Company name
                </label>
                <input
                  id="companyName"
                  name="companyName"
                  type="text"
                  autoComplete="organization"
                  className="field__control"
                  placeholder="Company name"
                  value={form.companyName}
                  onChange={(e) => updateField('companyName', e.target.value)}
                  aria-invalid={Boolean(errors.companyName)}
                  aria-describedby={errors.companyName ? 'companyName-error' : undefined}
                />
                {errors.companyName && (
                  <span id="companyName-error" className="field__error">
                    {errors.companyName}
                  </span>
                )}
              </div>

              <div className={`field ${errors.contactNumber ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="contactNumber">
                  Contact number
                </label>
                <input
                  id="contactNumber"
                  name="contactNumber"
                  type="tel"
                  autoComplete="tel"
                  inputMode="tel"
                  className="field__control"
                  placeholder="+94 ..."
                  value={form.contactNumber}
                  onChange={(e) => updateField('contactNumber', e.target.value)}
                  aria-invalid={Boolean(errors.contactNumber)}
                  aria-describedby={errors.contactNumber ? 'contactNumber-error' : undefined}
                />
                {errors.contactNumber && (
                  <span id="contactNumber-error" className="field__error">
                    {errors.contactNumber}
                  </span>
                )}
              </div>
            </div>

            <p className="auth-note">
              An administrator will review your account before you can publish.
            </p>

            {submittedUiPreview && (
              <div className="form-banner form-banner--success" role="status">
                Form looks good — employer registration UI is ready for backend integration.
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
