import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ThemeToggle } from '../../components/ThemeToggle'
import {
  AlumnusIcon,
  BookOpenIcon,
  BriefcaseIcon,
  GraduationCapIcon,
} from '../../components/icons'

type AccountRole = 'STUDENT' | 'ALUMNUS' | 'LECTURER' | 'EMPLOYER'

interface RoleOption {
  id: AccountRole
  title: string
  description: string
  icon: typeof GraduationCapIcon
}

const ROLE_OPTIONS: RoleOption[] = [
  {
    id: 'STUDENT',
    title: 'Job Seeker',
    description: 'Students and graduates looking for work',
    icon: GraduationCapIcon,
  },
  {
    id: 'ALUMNUS',
    title: 'Alumnus',
    description: 'Verified graduates who refer students',
    icon: AlumnusIcon,
  },
  {
    id: 'LECTURER',
    title: 'Lecturer',
    description: 'Verified staff who publish targeted vacancies',
    icon: BookOpenIcon,
  },
  {
    id: 'EMPLOYER',
    title: 'Employer',
    description: 'Verified company staff who post vacancies',
    icon: BriefcaseIcon,
  },
]

export default function RegisterPage() {
  const [selectedRole, setSelectedRole] = useState<AccountRole>('STUDENT')
  const navigate = useNavigate()

  function handleContinue() {
    if (selectedRole === 'STUDENT') {
      navigate('/register/student')
    } else {
      navigate(`/register/job-giver?role=${selectedRole}`)
    }
  }

  return (
    <div className="auth-shell">
      <header className="navbar">
        <div className="container navbar__inner">
          <Link className="brand" to="/" aria-label="UniConnect home">
            <span className="brand__mark" aria-hidden="true">
              U
            </span>
            <span className="brand__name">UniConnect</span>
          </Link>

          <div className="navbar__actions">
            <ThemeToggle />
            <Link className="btn btn--ghost" to="/login">
              Sign in
            </Link>
          </div>
        </div>
      </header>

      <main className="auth-main">
        <div className="auth-role-wrapper">
          <div className="auth-header">
            <h1>Create your account</h1>
            <p className="auth-subtitle">Choose how you will use UniConnect</p>
          </div>

          <div className="role-grid" role="radiogroup" aria-label="Account role">
            {ROLE_OPTIONS.map((role) => {
              const Icon = role.icon
              const isSelected = selectedRole === role.id
              return (
                <button
                  key={role.id}
                  type="button"
                  role="radio"
                  aria-checked={isSelected}
                  className={`role-card ${isSelected ? 'role-card--selected' : ''}`}
                  onClick={() => setSelectedRole(role.id)}
                >
                  <span className="role-card__icon" aria-hidden="true">
                    <Icon />
                  </span>
                  <span className="role-card__title">{role.title}</span>
                  <span className="role-card__desc">{role.description}</span>
                  <span className="role-card__radio" aria-hidden="true" />
                </button>
              )
            })}
          </div>

          <div className="auth-footer-actions">
            <button
              type="button"
              className="btn btn--primary btn--lg auth-continue-btn"
              onClick={handleContinue}
            >
              Continue
            </button>
            <p className="auth-switch">
              Already have an account? <Link to="/login">Sign in</Link>
            </p>
          </div>
        </div>
      </main>
    </div>
  )
}
