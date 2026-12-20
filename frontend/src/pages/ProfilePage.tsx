import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { AppNavbar } from '../components/AppNavbar'

const SKILLS = ['Python', 'React', 'SQL', 'Communication', 'Excel']

const CVS = [
  { name: 'CV_General.pdf', updated: 'Updated 12 Oct' },
  { name: 'CV_Internship.pdf', updated: 'Updated 2 Nov' },
]

export default function ProfilePage() {
  const [openToRecommendations, setOpenToRecommendations] = useState(true)
  const navigate = useNavigate()

  return (
    <div className="auth-shell">
      <AppNavbar />

      <main className="container profile-main">
        <div className="profile-layout">
          <aside className="profile-card profile-sidebar" aria-label="Student profile summary">
            <div className="profile-avatar" aria-hidden="true">
              <svg width="88" height="88" viewBox="0 0 88 88" fill="none">
                <circle cx="44" cy="44" r="44" fill="#3B4D70" />
                <circle cx="44" cy="34" r="14" fill="#E0A882" />
                <path
                  d="M30 30c0-9 6-15 14-15s14 6 14 15c-2-5-7-8-14-8s-12 3-14 8Z"
                  fill="#2C221E"
                />
                <circle cx="39" cy="34" r="1.6" fill="#1F1B18" />
                <circle cx="49" cy="34" r="1.6" fill="#1F1B18" />
                <path
                  d="M40 40c1.3 1.5 2.6 2 4 2s2.7-.5 4-2"
                  stroke="#1F1B18"
                  strokeWidth="1.8"
                  strokeLinecap="round"
                />
                <path
                  d="M19 79c3-14 13-21 25-21s22 7 25 21"
                  fill="#5C749E"
                />
              </svg>
            </div>

            <h1 className="profile-sidebar__name">Nimal Perera</h1>
            <p className="profile-sidebar__meta">BSc Computer Science - Batch 2022</p>
            <span className="profile-role-badge">Student</span>

            <div className="profile-toggle-row">
              <button
                type="button"
                role="switch"
                aria-checked={openToRecommendations}
                aria-label="Open to recommendations"
                className={`switch ${openToRecommendations ? 'switch--on' : ''}`}
                onClick={() => setOpenToRecommendations((prev) => !prev)}
              >
                <span className="switch__thumb" />
              </button>
              <span>Open to recommendations</span>
            </div>

            <button
              type="button"
              className="btn btn--primary btn--lg profile-sidebar__edit"
              onClick={() => navigate('/profile/edit')}
            >
              Edit profile
            </button>
          </aside>

          <div className="profile-content">
            <section className="profile-card" aria-labelledby="profile-about-title">
              <h2 id="profile-about-title" className="profile-card__title">
                About
              </h2>
              <p className="profile-card__body">
                Third-year student interested in web development and customer service.
                <br />
                Available on weekends and some weekday evenings.
              </p>
            </section>

            <section className="profile-card" aria-labelledby="profile-skills-title">
              <h2 id="profile-skills-title" className="profile-card__title">
                Skills
              </h2>
              <div className="skills-list">
                {SKILLS.map((skill) => (
                  <span key={skill} className="skill-chip">
                    {skill}
                  </span>
                ))}
              </div>
            </section>

            <section className="profile-card" aria-labelledby="profile-cvs-title">
              <h2 id="profile-cvs-title" className="profile-card__title">
                CVs
              </h2>
              <div className="cv-list">
                {CVS.map((cv) => (
                  <div key={cv.name} className="cv-row">
                    <span className="cv-row__name">{cv.name}</span>
                    <span className="cv-row__date">{cv.updated}</span>
                    <button type="button" className="btn btn--secondary cv-row__btn">
                      View
                    </button>
                  </div>
                ))}
              </div>
            </section>

            <section className="profile-card" aria-labelledby="profile-preferences-title">
              <h2 id="profile-preferences-title" className="profile-card__title">
                Preferences
              </h2>
              <p className="profile-card__body">
                Expected pay: LKR 1,200 / hour Preferred type: Part-time
              </p>
            </section>
          </div>
        </div>
      </main>
    </div>
  )
}
