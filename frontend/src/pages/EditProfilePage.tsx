import { useRef, useState, type FormEvent, type KeyboardEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { AppNavbar } from '../components/AppNavbar'
import { ChevronDownIcon } from '../components/icons'
import { DEGREES } from '../data/universityOptions'

const BATCH_YEARS = ['2020', '2021', '2022', '2023', '2024', '2025']
const JOB_TYPES = ['Part-time', 'Internship', 'Full-time', 'Freelance']

export default function EditProfilePage() {
  const navigate = useNavigate()
  const photoInputRef = useRef<HTMLInputElement>(null)
  const cvInputRef = useRef<HTMLInputElement>(null)

  const [fullName, setFullName] = useState('Nimal Perera')
  const [degreeProgram, setDegreeProgram] = useState('BSc in Computer Science')
  const [batch, setBatch] = useState('2022')
  const [jobType, setJobType] = useState('Part-time')
  const [bio, setBio] = useState('')
  const [skillInput, setSkillInput] = useState('')
  const [skills, setSkills] = useState<string[]>([])
  const [expectedPay, setExpectedPay] = useState('1,200')
  const [openToRecommendations, setOpenToRecommendations] = useState(true)
  const [photoName, setPhotoName] = useState<string | null>(null)
  const [cvName, setCvName] = useState<string | null>(null)
  const [savedBanner, setSavedBanner] = useState(false)

  function handleSkillKeyDown(event: KeyboardEvent<HTMLInputElement>) {
    if (event.key !== 'Enter') return
    event.preventDefault()
    const trimmed = skillInput.trim()
    if (!trimmed) return
    if (!skills.some((s) => s.toLowerCase() === trimmed.toLowerCase())) {
      setSkills((prev) => [...prev, trimmed])
    }
    setSkillInput('')
    setSavedBanner(false)
  }

  function removeSkill(skillToRemove: string) {
    setSkills((prev) => prev.filter((skill) => skill !== skillToRemove))
    setSavedBanner(false)
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSavedBanner(true)
  }

  return (
    <div className="auth-shell">
      <AppNavbar />

      <main className="container profile-main">
        <div className="profile-layout">
          <aside className="profile-card profile-sidebar" aria-label="Profile photo">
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

            <input
              ref={photoInputRef}
              type="file"
              accept="image/png,image/jpeg"
              hidden
              onChange={(e) => {
                const file = e.target.files?.[0]
                if (file) setPhotoName(file.name)
              }}
            />
            <button
              type="button"
              className="btn btn--secondary profile-sidebar__edit"
              onClick={() => photoInputRef.current?.click()}
            >
              Upload photo
            </button>
            <p className="profile-upload-hint">
              {photoName ? photoName : 'JPG or PNG, max 2 MB'}
            </p>
          </aside>

          <section className="profile-card" aria-label="Edit student profile">
            <form className="auth-form" onSubmit={handleSubmit} noValidate>
              <div className="form-grid">
                <div className="field">
                  <label className="field__label" htmlFor="fullName">
                    Full name
                  </label>
                  <input
                    id="fullName"
                    type="text"
                    className="field__control"
                    placeholder="Nimal Perera"
                    value={fullName}
                    onChange={(e) => {
                      setFullName(e.target.value)
                      setSavedBanner(false)
                    }}
                  />
                </div>

                <div className="field">
                  <label className="field__label" htmlFor="degreeProgram">
                    Degree program
                  </label>
                  <div className="select-wrap">
                    <select
                      id="degreeProgram"
                      className="field__control"
                      value={degreeProgram}
                      onChange={(e) => {
                        setDegreeProgram(e.target.value)
                        setSavedBanner(false)
                      }}
                    >
                      {DEGREES.map((degree) => (
                        <option key={degree} value={degree}>
                          {degree}
                        </option>
                      ))}
                    </select>
                    <ChevronDownIcon className="select-wrap__chevron" />
                  </div>
                </div>

                <div className="field">
                  <label className="field__label" htmlFor="batch">
                    Batch
                  </label>
                  <div className="select-wrap">
                    <select
                      id="batch"
                      className="field__control"
                      value={batch}
                      onChange={(e) => {
                        setBatch(e.target.value)
                        setSavedBanner(false)
                      }}
                    >
                      {BATCH_YEARS.map((year) => (
                        <option key={year} value={year}>
                          {year}
                        </option>
                      ))}
                    </select>
                    <ChevronDownIcon className="select-wrap__chevron" />
                  </div>
                </div>

                <div className="field">
                  <label className="field__label" htmlFor="jobType">
                    Preferred job type
                  </label>
                  <div className="select-wrap">
                    <select
                      id="jobType"
                      className="field__control"
                      value={jobType}
                      onChange={(e) => {
                        setJobType(e.target.value)
                        setSavedBanner(false)
                      }}
                    >
                      {JOB_TYPES.map((type) => (
                        <option key={type} value={type}>
                          {type}
                        </option>
                      ))}
                    </select>
                    <ChevronDownIcon className="select-wrap__chevron" />
                  </div>
                </div>

                <div className="field field--full">
                  <label className="field__label" htmlFor="shortBio">
                    Short bio
                  </label>
                  <textarea
                    id="shortBio"
                    className="field__control field__textarea"
                    placeholder="Tell employers about yourself"
                    value={bio}
                    onChange={(e) => {
                      setBio(e.target.value)
                      setSavedBanner(false)
                    }}
                  />
                </div>

                <div className="field field--full">
                  <label className="field__label" htmlFor="skills">
                    Skills
                  </label>
                  <input
                    id="skills"
                    type="text"
                    className="field__control"
                    placeholder="Type a skill and press enter"
                    value={skillInput}
                    onChange={(e) => setSkillInput(e.target.value)}
                    onKeyDown={handleSkillKeyDown}
                  />
                  {skills.length > 0 && (
                    <div className="skills-list">
                      {skills.map((skill) => (
                        <span key={skill} className="skill-chip">
                          {skill}
                          <button
                            type="button"
                            className="skill-chip__remove"
                            onClick={() => removeSkill(skill)}
                            aria-label={`Remove ${skill}`}
                          >
                            &times;
                          </button>
                        </span>
                      ))}
                    </div>
                  )}
                </div>

                <div className="field">
                  <label className="field__label" htmlFor="expectedPay">
                    Expected pay (LKR per hour)
                  </label>
                  <input
                    id="expectedPay"
                    type="text"
                    inputMode="numeric"
                    className="field__control"
                    placeholder="1,200"
                    value={expectedPay}
                    onChange={(e) => {
                      setExpectedPay(e.target.value)
                      setSavedBanner(false)
                    }}
                  />
                </div>

                <div className="profile-inline-switch">
                  <button
                    type="button"
                    role="switch"
                    aria-checked={openToRecommendations}
                    aria-label="Open to recommendations"
                    className={`switch ${openToRecommendations ? 'switch--on' : ''}`}
                    onClick={() => {
                      setOpenToRecommendations((prev) => !prev)
                      setSavedBanner(false)
                    }}
                  >
                    <span className="switch__thumb" />
                  </button>
                  <span>Open to recommendations</span>
                </div>

                <div className="field field--full">
                  <span className="field__label">CV</span>
                  <input
                    ref={cvInputRef}
                    type="file"
                    accept="application/pdf,.pdf"
                    hidden
                    onChange={(e) => {
                      const file = e.target.files?.[0]
                      if (file) setCvName(file.name)
                      setSavedBanner(false)
                    }}
                  />
                  <button
                    type="button"
                    className="upload-dropzone"
                    onClick={() => cvInputRef.current?.click()}
                  >
                    <span>Upload CV (PDF)</span>
                    {cvName && <span className="upload-dropzone__meta">{cvName}</span>}
                  </button>
                </div>
              </div>

              {savedBanner && (
                <div className="form-banner form-banner--success" role="status">
                  Profile changes previewed — ready for backend integration.
                </div>
              )}

              <div className="profile-actions">
                <button type="submit" className="btn btn--primary">
                  Save changes
                </button>
                <button
                  type="button"
                  className="btn btn--secondary"
                  onClick={() => navigate('/profile')}
                >
                  Cancel
                </button>
              </div>
            </form>
          </section>
        </div>
      </main>
    </div>
  )
}
