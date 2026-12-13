import { useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { AuthNavbar } from '../../components/AuthNavbar'
import { ChevronDownIcon, EyeIcon, EyeOffIcon } from '../../components/icons'
import {
  BATCHES,
  FACULTIES,
  getDepartmentsForFaculty,
} from '../../data/universityOptions'

interface StudentFormState {
  fullName: string
  studentId: string
  faculty: string
  department: string
  batch: string
  email: string
  password: string
  confirmPassword: string
}

type StudentFormErrors = Partial<Record<keyof StudentFormState, string>>

const INITIAL_FORM: StudentFormState = {
  fullName: '',
  studentId: '',
  faculty: '',
  department: '',
  batch: '',
  email: '',
  password: '',
  confirmPassword: '',
}

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function validateStudentForm(values: StudentFormState): StudentFormErrors {
  const errors: StudentFormErrors = {}

  if (!values.fullName.trim()) {
    errors.fullName = 'Full name is required.'
  }
  if (!values.studentId.trim()) {
    errors.studentId = 'Student ID is required.'
  }
  if (!values.faculty) {
    errors.faculty = 'Please select your faculty.'
  }
  if (!values.department) {
    errors.department = 'Please select your department.'
  }
  if (!values.batch) {
    errors.batch = 'Please select your batch.'
  }

  const email = values.email.trim()
  if (!email) {
    errors.email = 'University email is required.'
  } else if (!EMAIL_REGEX.test(email)) {
    errors.email = 'Enter a valid university email address.'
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

export default function StudentSignUpPage() {
  const [form, setForm] = useState<StudentFormState>(INITIAL_FORM)
  const [errors, setErrors] = useState<StudentFormErrors>({})
  const [showPassword, setShowPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)
  const [submittedUiPreview, setSubmittedUiPreview] = useState(false)

  const departments = getDepartmentsForFaculty(form.faculty)

  function updateField<K extends keyof StudentFormState>(field: K, value: StudentFormState[K]) {
    setForm((prev) => {
      const next = { ...prev, [field]: value }
      if (field === 'faculty') {
        const allowed = getDepartmentsForFaculty(value)
        if (!allowed.includes(prev.department)) {
          next.department = ''
        }
      }
      return next
    })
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
    const nextErrors = validateStudentForm(form)
    setErrors(nextErrors)
    setSubmittedUiPreview(Object.keys(nextErrors).length === 0)
  }

  return (
    <div className="auth-shell">
      <AuthNavbar />

      <main className="auth-main">
        <section className="auth-card" aria-labelledby="student-signup-title">
          <div className="auth-card__header">
            <h1 id="student-signup-title">Sign up as Student</h1>
            <p className="auth-card__subtitle">
              Use your university email or student ID to verify.
            </p>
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
                  placeholder="Nimal Perera"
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

              <div className={`field ${errors.studentId ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="studentId">
                  Student ID
                </label>
                <input
                  id="studentId"
                  name="studentId"
                  type="text"
                  className="field__control"
                  placeholder="XX/20XX/XXX"
                  value={form.studentId}
                  onChange={(e) => updateField('studentId', e.target.value)}
                  aria-invalid={Boolean(errors.studentId)}
                  aria-describedby={errors.studentId ? 'studentId-error' : undefined}
                />
                {errors.studentId && (
                  <span id="studentId-error" className="field__error">
                    {errors.studentId}
                  </span>
                )}
              </div>

              <div className={`field ${errors.faculty ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="faculty">
                  Faculty
                </label>
                <div className="select-wrap">
                  <select
                    id="faculty"
                    name="faculty"
                    className={`field__control ${!form.faculty ? 'field__control--placeholder' : ''}`}
                    value={form.faculty}
                    onChange={(e) => updateField('faculty', e.target.value)}
                    aria-invalid={Boolean(errors.faculty)}
                    aria-describedby={errors.faculty ? 'faculty-error' : undefined}
                  >
                    <option value="">Select faculty</option>
                    {FACULTIES.map((faculty) => (
                      <option key={faculty.name} value={faculty.name}>
                        {faculty.name}
                      </option>
                    ))}
                  </select>
                  <ChevronDownIcon className="select-wrap__chevron" />
                </div>
                {errors.faculty && (
                  <span id="faculty-error" className="field__error">
                    {errors.faculty}
                  </span>
                )}
              </div>

              <div className={`field ${errors.department ? 'field--error' : ''}`}>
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
                    {departments.map((department) => (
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

              <div className={`field ${errors.batch ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="batch">
                  Batch
                </label>
                <div className="select-wrap">
                  <select
                    id="batch"
                    name="batch"
                    className={`field__control ${!form.batch ? 'field__control--placeholder' : ''}`}
                    value={form.batch}
                    onChange={(e) => updateField('batch', e.target.value)}
                    aria-invalid={Boolean(errors.batch)}
                    aria-describedby={errors.batch ? 'batch-error' : undefined}
                  >
                    <option value="">Select batch</option>
                    {BATCHES.map((batch) => (
                      <option key={batch} value={batch}>
                        {batch}
                      </option>
                    ))}
                  </select>
                  <ChevronDownIcon className="select-wrap__chevron" />
                </div>
                {errors.batch && (
                  <span id="batch-error" className="field__error">
                    {errors.batch}
                  </span>
                )}
              </div>

              <div className={`field ${errors.email ? 'field--error' : ''}`}>
                <label className="field__label" htmlFor="email">
                  University email
                </label>
                <input
                  id="email"
                  name="email"
                  type="email"
                  autoComplete="email"
                  className="field__control"
                  placeholder="name@kln.ac.lk"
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
            </div>

            {submittedUiPreview && (
              <div className="form-banner form-banner--success" role="status">
                Form looks good — student registration UI is ready for backend integration.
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
