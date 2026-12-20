import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getVacancies, type ApiVacancy } from '../services/vacancies'
import { ApiError, getSession } from '../services/api'
import { getMyApplications, submitApplication } from '../services/applications'
import { AppNavbar } from '../components/AppNavbar'
import { ChevronDownIcon } from '../components/icons'

type VacancyType = 'Part-time' | 'Internship' | 'Temporary'
type VacancyGlyph = 'leaf' | 'book' | 'wave' | 'coffee' | 'briefcase'
type SortOption = 'highest_pay' | 'newest'

interface VacancyItem {
  id: string
  title: string
  company: string
  type: VacancyType
  location: string
  workMode: string
  hourlyPayLkr: number | null
  payLabel: string
  schedule: string
  fitsTimetable: boolean

  skills: string[]
  description: string
  color: string
  glyph: VacancyGlyph
  createdOrder: number
}

const VACANCY_TYPES: VacancyType[] = ['Part-time', 'Internship', 'Temporary']
const GLYPH_PALETTE: Array<{ color: string; glyph: VacancyGlyph }> = [
  { color: '#2E8B57', glyph: 'leaf' },
  { color: '#A94438', glyph: 'book' },
  { color: '#2B6CB0', glyph: 'wave' },
  { color: '#9C6631', glyph: 'coffee' },
  { color: '#4F46E5', glyph: 'briefcase' },
]

function mapApiVacancy(raw: ApiVacancy, index: number): VacancyItem {
  const palette = GLYPH_PALETTE[index % GLYPH_PALETTE.length]

  const rawType = (raw.employmentType ?? '').toUpperCase()

  const type: VacancyType =
    rawType === 'INTERNSHIP' ? 'Internship' :
    rawType === 'TEMPORARY' ? 'Temporary' : 'Part-time'

  const salary =
    typeof raw.salary === 'number' && Number.isFinite(raw.salary) && raw.salary >= 0
      ? raw.salary
      : null

  const period = (raw.salaryPeriod ?? '').trim().toUpperCase()
  const hoursPerWeek = raw.hoursPerWeek

  const monthly = period === 'MONTH' || period === 'MONTHLY'
  const hourly = period === 'HOUR' || period === 'HOURLY'

  let hourlyPayLkr: number | null = null

  if (salary !== null) {
    if (hourly) {
      hourlyPayLkr = salary
    } else if (monthly && hoursPerWeek > 0) {
      hourlyPayLkr = Math.round(salary / (hoursPerWeek * 52 / 12))
    }
  }

  const payLabel = salary === null
    ? 'Salary not specified'
    : `LKR ${salary.toLocaleString()}${monthly ? '/mo' : hourly ? '/hr' : period ? ` / ${period.toLowerCase()}` : ' (period not specified)'}`

  const workMode = raw.workMode
    ? raw.workMode.charAt(0).toUpperCase() + raw.workMode.slice(1).toLowerCase()
    : 'Not specified'

  const createdTime = Date.parse(raw.createdAt)

  return {
    id: raw.id,
    title: raw.title?.trim() || 'Untitled vacancy',
    company: raw.companyName?.trim() || 'Company not specified',
    type,
    location: raw.location?.trim() || 'Not specified',
    workMode,
    hourlyPayLkr,
    payLabel,
    schedule: hoursPerWeek > 0
      ? `${hoursPerWeek} hrs/week`
      : 'Hours not specified',
    fitsTimetable: false,
    skills: Array.isArray(raw.requiredSkills) ? raw.requiredSkills : [],
    description: raw.description?.trim() || 'No description provided.',
    color: palette.color,
    glyph: palette.glyph,
    createdOrder: Number.isFinite(createdTime) ? createdTime : 0,
  }
}

function parsePayRange(input: string): { min: number | null; max: number | null } {
  const numbers = input
    .match(/\d[\d,]*/g)
    ?.map((n) => Number(n.replace(/,/g, '')))
    .filter((n) => Number.isFinite(n))

  if (!numbers || numbers.length === 0) return { min: null, max: null }
  if (numbers.length === 1) return { min: numbers[0], max: null }
  const [first, second] = numbers
  return first <= second ? { min: first, max: second } : { min: second, max: first }
}

function VacancyGlyphIcon({ glyph }: { glyph: VacancyGlyph }) {
  if (glyph === 'leaf') {
    return (
      <svg width="26" height="26" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
        <path d="M17 8C8 10 5.9 16.17 3.82 21.34l1.89.66l.95-2.3c.48.17.98.3 1.34.3C19 20 22 3 22 3c-1 2-8 2.25-13 3.25S2 11.5 2 13.5s1.75 3.75 1.75 3.75C7 8 17 8 17 8Z" />
      </svg>
    )
  }
  if (glyph === 'book') {
    return (
      <svg width="26" height="26" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
        <path d="M2 4v14a2 2 0 0 0 2 2h6a2 2 0 0 1 2 2v-16a2 2 0 0 0-2-2H2Zm18 0h-6a2 2 0 0 0-2 2v16a2 2 0 0 1 2-2h6a2 2 0 0 0 2-2V4Z" />
      </svg>
    )
  }
  if (glyph === 'wave') {
    return (
      <svg
        width="26"
        height="26"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        strokeWidth="2.4"
        strokeLinecap="round"
        aria-hidden="true"
      >
        <path d="M3 8c3-2 6-2 9 0s6 2 9 0" />
        <path d="M3 13c3-2 6-2 9 0s6 2 9 0" />
        <path d="M3 18c3-2 6-2 9 0s6 2 9 0" />
      </svg>
    )
  }
  if (glyph === 'coffee') {
    return (
      <svg width="26" height="26" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
        <path d="M4 11h12v4a5 5 0 0 1-5 5H9a5 5 0 0 1-5-5v-4Zm12 1h2a2.5 2.5 0 0 1 0 5h-2v-5ZM7.5 4.5c0 1.2 1 1.8 1 3M11.5 4.5c0 1.2 1 1.8 1 3" />
        <path
          d="M8 4.5c0 1 .9 1.6.9 2.7M12 4.5c0 1 .9 1.6.9 2.7"
          stroke="currentColor"
          strokeWidth="1.8"
          strokeLinecap="round"
          fill="none"
        />
      </svg>
    )
  }
  return (
    <svg
      width="24"
      height="24"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2.1"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      <rect x="2" y="7" width="20" height="14" rx="2" />
      <path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16" />
    </svg>
  )
}

export default function VacanciesPage() {
  const navigate = useNavigate()
  const [vacancies, setVacancies] = useState<VacancyItem[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [loadError, setLoadError] = useState('')
  const [reloadKey, setReloadKey] = useState(0)
  const [searchInput, setSearchInput] = useState('')
  const [appliedSearch, setAppliedSearch] = useState('')

  // Staged filter controls
  const [selectedTypes, setSelectedTypes] = useState<Set<VacancyType>>(
    () => new Set<VacancyType>(['Part-time', 'Internship'])
  )
  const [payRangeInput, setPayRangeInput] = useState('')
  const [locationInput, setLocationInput] = useState('Any')
  const [fitsTimetableInput, setFitsTimetableInput] = useState(false)

  // Applied filters
  const [appliedFilters, setAppliedFilters] = useState({
    types: new Set<VacancyType>(['Part-time', 'Internship']),
    payRange: '',
    location: 'Any',
    fitsTimetable: false,
  })

  const [sortBy, setSortBy] = useState<SortOption>('newest')
  const [activeVacancy, setActiveVacancy] = useState<VacancyItem | null>(null)
  const isStudent = getSession()?.user.role === 'STUDENT'

  const [appliedIds, setAppliedIds] = useState<Set<string>>(() => new Set())
  const [isApplying, setIsApplying] = useState(false)
  const [isHistoryLoading, setIsHistoryLoading] = useState(isStudent)
  const [historyError, setHistoryError] = useState('')
  const [applyError, setApplyError] = useState('')
  const [cvUrl, setCvUrl] = useState('')
  const [coverLetter, setCoverLetter] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    let cancelled = false

    async function loadVacancies() {
      setIsLoading(true)
      setLoadError('')

      try {
        const data = await getVacancies(controller.signal)

        if (!Array.isArray(data)) {
          throw new Error('Invalid vacancy response.')
        }

        if (!cancelled) {
          setVacancies(
            data
              .filter((item) => item.id && item.status === 'APPROVED')
              .map(mapApiVacancy),
          )
        }
      } catch (error) {
        if (cancelled) return

        if (error instanceof ApiError && error.status === 401) {
          navigate('/login', { replace: true })
          return
        }

        setVacancies([])
        setLoadError(
          error instanceof Error
            ? error.message
            : 'Unable to load vacancies.',
        )
      } finally {
        if (!cancelled) setIsLoading(false)
      }
    }

    void loadVacancies()

    return () => {
      cancelled = true
      controller.abort()
    }
  }, [navigate, reloadKey])

  useEffect(() => {
    if (!isStudent) return

    const controller = new AbortController()
    let cancelled = false

    async function loadApplicationHistory() {
      setIsHistoryLoading(true)
      setHistoryError('')

      try {
        const applications = await getMyApplications(controller.signal)

        if (!Array.isArray(applications)) {
          throw new Error('Invalid application history response.')
        }

        if (!cancelled) {
          setAppliedIds(new Set(applications.map((item) => item.vacancyId)))
        }
      } catch (error) {
        if (cancelled) return

        if (error instanceof ApiError && error.status === 401) {
          navigate('/login', { replace: true })
          return
        }

        setHistoryError(
          error instanceof Error
            ? error.message
            : 'Unable to load application history.',
        )
      } finally {
        if (!cancelled) setIsHistoryLoading(false)
      }
    }

    void loadApplicationHistory()

    return () => {
      cancelled = true
      controller.abort()
    }
  }, [isStudent, navigate, reloadKey])

  const locations = useMemo(() => {
    const unique = new Set(vacancies.map((v) => v.location))
    return Array.from(unique).sort()
  }, [vacancies])

  const filteredVacancies = useMemo(() => {
    const query = appliedSearch.trim().toLowerCase()
    const { min, max } = parsePayRange(appliedFilters.payRange)

    const matching = vacancies.filter((item) => {
      if (appliedFilters.types.size > 0 && !appliedFilters.types.has(item.type)) {
        return false
      }
      if (appliedFilters.location !== 'Any' && item.location !== appliedFilters.location) {
        return false
      }
      if (appliedFilters.fitsTimetable && !item.fitsTimetable) {
        return false
      }
      if (min !== null && (item.hourlyPayLkr === null || item.hourlyPayLkr < min)) {
        return false
      }
      if (max !== null && (item.hourlyPayLkr === null || item.hourlyPayLkr > max)) {
        return false
      }
      if (query) {
        const haystack = [
          item.title,
          item.company,
          item.location,
          item.type,
          ...item.skills,
        ]
          .join(' ')
          .toLowerCase()
        if (!haystack.includes(query)) {
          return false
        }
      }
      return true
    })

    return [...matching].sort((a, b) => {
      if (sortBy === 'highest_pay') {
        return (b.hourlyPayLkr ?? -1) - (a.hourlyPayLkr ?? -1)
      }

      return b.createdOrder - a.createdOrder
    })
  }, [vacancies, appliedSearch, appliedFilters, sortBy])

  function toggleType(type: VacancyType) {
    setSelectedTypes((prev) => {
      const next = new Set(prev)
      if (next.has(type)) {
        next.delete(type)
      } else {
        next.add(type)
      }
      return next
    })
  }

  function handleSearchSubmit(e: React.FormEvent) {
    e.preventDefault()
    setAppliedSearch(searchInput)
  }

  function handleApplyFilters() {
    setAppliedFilters({
      types: new Set(selectedTypes),
      payRange: payRangeInput,
      location: locationInput,
      fitsTimetable: fitsTimetableInput,
    })
  }

  function handleClearAll() {
    const emptyTypes = new Set<VacancyType>()
    setSearchInput('')
    setAppliedSearch('')
    setSelectedTypes(emptyTypes)
    setPayRangeInput('')
    setLocationInput('Any')
    setFitsTimetableInput(false)
    setAppliedFilters({
      types: emptyTypes,
      payRange: '',
      location: 'Any',
      fitsTimetable: false,
    })
  }

  async function handleApplyToVacancy(id: string) {
    if (
      !isStudent ||
      isApplying ||
      isHistoryLoading ||
      historyError ||
      appliedIds.has(id)
    ) return

    setApplyError('')

    const trimmedCvUrl = cvUrl.trim()
    const trimmedCoverLetter = coverLetter.trim()

    if (trimmedCvUrl) {
      try {
        const url = new URL(trimmedCvUrl)

        if (url.protocol !== 'http:' && url.protocol !== 'https:') {
          throw new Error('Invalid URL')
        }
      } catch {
        setApplyError('Please enter a valid HTTP or HTTPS CV URL.')
        return
      }
    }

    setIsApplying(true)

    try {
      await submitApplication({
        vacancyId: id,
        cvUrl: trimmedCvUrl || undefined,
        coverLetter: trimmedCoverLetter || undefined,
      })

      setAppliedIds((previous) => {
        const next = new Set(previous)
        next.add(id)
        return next
      })

      setCvUrl('')
      setCoverLetter('')
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) {
        navigate('/login', { replace: true })
        return
      }

      setApplyError(
        error instanceof Error
          ? error.message
          : 'Unable to submit application.',
      )
    } finally {
      setIsApplying(false)
    }
  }

  return (
    <div className="auth-shell">
      <AppNavbar />

      <main className="container profile-main">
        <form className="vacancies-search" onSubmit={handleSearchSubmit} role="search">
          <input
            type="search"
            className="vacancies-search__input"
            placeholder="Search vacancies by title, company or skill"
            aria-label="Search vacancies by title, company or skill"
            value={searchInput}
            onChange={(e) => setSearchInput(e.target.value)}
          />
          <button type="submit" className="btn btn--primary vacancies-search__btn">
            Search
          </button>
        </form>

        <div className="vacancies-layout">
          <aside className="profile-card vacancies-filters" aria-label="Vacancy filters">
            <h2 className="vacancies-filters__title">Filters</h2>

            <div className="filter-group">
              <div className="filter-group__label">Type</div>
              <div className="filter-checkboxes">
                {VACANCY_TYPES.map((type) => (
                  <label key={type} className="filter-checkbox">
                    <input
                      type="checkbox"
                      checked={selectedTypes.has(type)}
                      onChange={() => toggleType(type)}
                    />
                    <span className="filter-checkbox__box" aria-hidden="true">
                      {selectedTypes.has(type) && (
                        <svg width="12" height="12" viewBox="0 0 16 16" fill="none">
                          <path
                            d="M3.5 8.5L6.5 11.5L12.5 4.5"
                            stroke="currentColor"
                            strokeWidth="2.2"
                            strokeLinecap="round"
                            strokeLinejoin="round"
                          />
                        </svg>
                      )}
                    </span>
                    <span>{type}</span>
                  </label>
                ))}
              </div>
            </div>

            <div className="filter-group">
              <label htmlFor="pay-range-input" className="filter-group__label">
                Pay range (LKR / hour)
              </label>
              <input
                id="pay-range-input"
                type="text"
                className="field__control filter-control"
                placeholder="Min - Max"
                value={payRangeInput}
                onChange={(e) => setPayRangeInput(e.target.value)}
              />
            </div>

            <div className="filter-group">
              <label htmlFor="location-select" className="filter-group__label">
                Location
              </label>
              <div className="select-wrap">
                <select
                  id="location-select"
                  className="field__control filter-control"
                  value={locationInput}
                  onChange={(e) => setLocationInput(e.target.value)}
                >
                  <option value="Any">Any location</option>
                  {locations.map((loc) => (
                    <option key={loc} value={loc}>
                      {loc}
                    </option>
                  ))}
                </select>
                <ChevronDownIcon className="select-wrap__chevron" />
              </div>
            </div>

            <label className="filter-toggle">
              <input
                type="checkbox"
                checked={fitsTimetableInput} disabled title="Timetable matching is not connected yet"
                onChange={(e) => setFitsTimetableInput(e.target.checked)}
              />
              <span className="filter-toggle__track" aria-hidden="true">
                <span className="filter-toggle__thumb" />
              </span>
              <span className="filter-toggle__text">Fits my timetable</span>
            </label>

            <button
              type="button"
              className="btn btn--primary vacancies-filters__apply"
              onClick={handleApplyFilters}
            >
              Apply filters
            </button>

            <button
              type="button"
              className="vacancies-filters__clear"
              onClick={handleClearAll}
            >
              Clear all
            </button>
          </aside>

          <section aria-label="Vacancy results">
            <div className="vacancies-results__header">
              <h1 className="vacancies-results__count">
                {filteredVacancies.length}{' '}
                {filteredVacancies.length === 1 ? 'vacancy' : 'vacancies'} found
              </h1>

              <div className="select-wrap vacancies-sort">
                <select
                  aria-label="Sort vacancies"
                  className="field__control filter-control"
                  value={sortBy}
                  onChange={(e) => setSortBy(e.target.value as SortOption)}
                >

                  <option value="highest_pay">Highest pay</option>
                  <option value="newest">Newest</option>
                </select>
                <ChevronDownIcon className="select-wrap__chevron" />
              </div>
            </div>

            {isLoading ? (
              <div className="profile-card vacancies-empty" role="status">
                <p>Loading vacancies...</p>
              </div>
            ) : loadError ? (
              <div className="profile-card vacancies-empty" role="alert">
                <p>{loadError}</p>
                <button
                  type="button"
                  className="btn btn--secondary"
                  onClick={() => setReloadKey((value) => value + 1)}
                >
                  Try again
                </button>
              </div>
            ) : filteredVacancies.length === 0 ? (
              <div className="profile-card vacancies-empty">
                <p>No vacancies match your current search or filters.</p>
                <button type="button" className="btn btn--secondary" onClick={handleClearAll}>
                  Reset filters
                </button>
              </div>
            ) : (
              <div className="job-list">
                {filteredVacancies.map((job) => (
                  <article key={job.id} className="job-card">
                    <div
                      className="job-card__icon"
                      style={{ backgroundColor: job.color }}
                      aria-hidden="true"
                    >
                      <VacancyGlyphIcon glyph={job.glyph} />
                    </div>

                    <div>
                      <h2 className="job-card__title">{job.title}</h2>
                      <p className="job-card__company">{job.company}</p>
                      <p className="job-card__meta">
                        {job.payLabel} | {job.schedule}
                      </p>
                    </div>

                    <div className="job-card__actions">

                      <button
                        type="button"
                        className="btn btn--secondary job-card__view"
                        onClick={() => {
                          setCvUrl('')
                          setCoverLetter('')
                          setApplyError('')
                          setActiveVacancy(job)
                        }}
                      >
                        View
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            )}
          </section>
        </div>
      </main>

      {activeVacancy && (
        <div
          className="vacancy-modal__backdrop"
          role="dialog"
          aria-modal="true"
          aria-labelledby="vacancy-modal-title"
          onClick={() => { if (!isApplying) setActiveVacancy(null) }}
        >
          <div className="profile-card vacancy-modal" onClick={(e) => e.stopPropagation()}>
            <div className="vacancy-modal__header">
              <div>
                <h2 id="vacancy-modal-title" className="vacancy-modal__title">
                  {activeVacancy.title}
                </h2>
                <p className="vacancy-modal__company">
                  {activeVacancy.company} · {activeVacancy.location} ({activeVacancy.workMode})
                </p>
              </div>

            </div>

            <div className="vacancy-modal__meta">
              <span>{activeVacancy.type}</span>
              <span>{activeVacancy.payLabel}</span>
              <span>{activeVacancy.schedule}</span>
            </div>

            <p className="vacancy-modal__desc">{activeVacancy.description}</p>

            {activeVacancy.skills.length > 0 && (
              <div className="vacancy-modal__skills">
                {activeVacancy.skills.map((skill) => (
                  <span key={skill} className="match-pill">
                    {skill}
                  </span>
                ))}
              </div>
            )}

            {isStudent && !appliedIds.has(activeVacancy.id) && (
              <div className="auth-form">
                <div className="field">
                  <label className="field__label" htmlFor="application-cv">
                    CV URL (optional)
                  </label>
                  <input
                    id="application-cv"
                    type="url"
                    className="field__control"
                    placeholder="https://..."
                    value={cvUrl}
                    disabled={isApplying}
                    onChange={(event) => setCvUrl(event.target.value)}
                  />
                </div>

                <div className="field">
                  <label className="field__label" htmlFor="application-cover-letter">
                    Cover letter (optional)
                  </label>
                  <textarea
                    id="application-cover-letter"
                    className="field__control"
                    rows={4}
                    value={coverLetter}
                    disabled={isApplying}
                    onChange={(event) => setCoverLetter(event.target.value)}
                  />
                </div>
              </div>
            )}

            {historyError && (
              <div role="alert" className="field__error">
                <p>{historyError}</p>
                <button
                  type="button"
                  className="btn btn--secondary"
                  onClick={() => setReloadKey((value) => value + 1)}
                >
                  Retry
                </button>
              </div>
            )}

            {applyError && (
              <p role="alert" className="field__error">
                {applyError}
              </p>
            )}

            {appliedIds.has(activeVacancy.id) && (
              <p role="status">
                You have applied for this vacancy.
              </p>
            )}

            <div className="vacancy-modal__footer">
              <button
                type="button"
                className="btn btn--secondary"
                onClick={() => { if (!isApplying) setActiveVacancy(null) }}
              >
                Close
              </button>
              <button
                type="button"
                className="btn btn--primary"
                disabled={!isStudent || isApplying || isHistoryLoading || Boolean(historyError) || appliedIds.has(activeVacancy.id)}
                onClick={() => handleApplyToVacancy(activeVacancy.id)}
              >
                {!isStudent
                  ? 'Students only'
                  : isApplying
                    ? 'Submitting...'
                    : isHistoryLoading
                      ? 'Checking history...'
                      : appliedIds.has(activeVacancy.id)
                        ? 'Applied'
                        : 'Apply now'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
