import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { AuthNavbar } from '../../components/AuthNavbar'
import { EyeIcon, EyeOffIcon } from '../../components/icons'

const DEMO_EMAIL = 'demo@kln.ac.lk'
const DEMO_PASSWORD = 'demo1234'

interface SignInFormState {
  email: string
  password: string
}

type SignInFormErrors = Partial<Record<keyof SignInFormState, string>>

const INITIAL_FORM: SignInFormState = {
  email: '',
  password: '',
}

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function validateSignInForm(values: SignInFormState): SignInFormErrors {
  const errors: SignInFormErrors = {}

  const email = values.email.trim()
  if (!email) {
    errors.email = 'Email is required.'
  } else if (!EMAIL_REGEX.test(email)) {
    errors.email = 'Enter a valid email address.'
  }

  if (!values.password) {
    errors.password = 'Password is required.'
  }

  return errors
}

export default function SignInPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState<SignInFormState>(INITIAL_FORM)
  const [errors, setErrors] = useState<SignInFormErrors>({})
  const [authError, setAuthError] = useState('')
  const [showPassword, setShowPassword] = useState(false)

  function updateField<K extends keyof SignInFormState>(field: K, value: SignInFormState[K]) {
    setForm((prev) => ({ ...prev, [field]: value }))
    setAuthError('')
    setErrors((prev) => {
      if (!prev[field]) return prev
      const next = { ...prev }
      delete next[field]
      return next
    })
  }

  function handleFillDemo() {
    setForm({ email: DEMO_EMAIL, password: DEMO_PASSWORD })
    setErrors({})
    setAuthError('')
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const nextErrors = validateSignInForm(form)
    setErrors(nextErrors)
    if (Object.keys(nextErrors).length > 0) return

    if (form.email.trim().toLowerCase() === DEMO_EMAIL && form.password === DEMO_PASSWORD) {
      navigate('/dashboard')
      return
    }

    setAuthError(`Invalid demo credentials. Use ${DEMO_EMAIL} / ${DEMO_PASSWORD}.`)
  }

  return (
    <div className="auth-shell">
      <AuthNavbar actionLabel="Sign up" actionTo="/register" />

      <main className="auth-main">
        <section className="auth-card auth-card--narrow" aria-labelledby="signin-title">
          <div className="auth-card__header">
            <h1 id="signin-title">Sign in</h1>
            <p className="auth-card__subtitle">Enter your email and password to continue.</p>
          </div>

          <form className="auth-form" onSubmit={handleSubmit} noValidate>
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

            <div className={`field ${errors.password ? 'field--error' : ''}`}>
              <label className="field__label" htmlFor="password">
                Password
              </label>
              <div className="password-wrap">
                <input
                  id="password"
                  name="password"
                  type={showPassword ? 'text' : 'password'}
                  autoComplete="current-password"
                  className="field__control"
                  placeholder="Enter your password"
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

            {authError && (
              <div className="field__error" role="alert">
                {authError}
              </div>
            )}

            <button type="submit" className="btn btn--primary btn--lg auth-submit">
              Sign in
            </button>

            <div className="auth-card__footer">
              <p className="auth-note">
                Demo: <strong>{DEMO_EMAIL}</strong> / <strong>{DEMO_PASSWORD}</strong>{' '}
                <button
                  type="button"
                  className="skill-chip__remove"
                  onClick={handleFillDemo}
                >
                  (Fill)
                </button>
              </p>
              <p className="auth-switch">
                Don&apos;t have an account? <Link to="/register">Sign up</Link>
              </p>
            </div>
          </form>
        </section>
      </main>
    </div>
  )
}
