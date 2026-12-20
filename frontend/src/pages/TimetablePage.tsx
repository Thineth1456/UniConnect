import { useEffect, useMemo, useState } from 'react'
import { AppNavbar } from '../components/AppNavbar'

const DAYS = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'] as const
const HOURS = [
  '08:00',
  '09:00',
  '10:00',
  '11:00',
  '12:00',
  '13:00',
  '14:00',
  '15:00',
  '16:00',
  '17:00',
] as const

const INITIAL_LECTURES = new Set([
  'Mon-09:00',
  'Mon-10:00',
  'Tue-10:00',
  'Tue-11:00',
  'Wed-08:00',
  'Wed-09:00',
  'Thu-12:00',
  'Thu-13:00',
  'Fri-09:00',
  'Fri-10:00',
])

function formatHourEnd(hour: string): string {
  const numeric = Number(hour.slice(0, 2)) + 1
  return `${String(numeric).padStart(2, '0')}:00`
}

function computeFreeSummary(lectures: Set<string>): string[] {
  const lines: string[] = []

  for (const day of ['Mon', 'Tue', 'Wed', 'Thu', 'Fri'] as const) {
    const freeIndices: number[] = []
    HOURS.forEach((hour, idx) => {
      if (!lectures.has(`${day}-${hour}`)) {
        freeIndices.push(idx)
      }
    })

    if (freeIndices.length === HOURS.length) {
      lines.push(`${day} all day`)
      continue
    }

    if (freeIndices.length === 0) continue

    // Find the longest contiguous free block for a clean summary
    let bestStart = freeIndices[0]
    let bestLen = 1
    let curStart = freeIndices[0]
    let curLen = 1

    for (let i = 1; i < freeIndices.length; i++) {
      if (freeIndices[i] === freeIndices[i - 1] + 1) {
        curLen += 1
        if (curLen > bestLen) {
          bestLen = curLen
          bestStart = curStart
        }
      } else {
        curStart = freeIndices[i]
        curLen = 1
      }
    }

    const startHour = HOURS[bestStart]
    const endHour = formatHourEnd(HOURS[bestStart + bestLen - 1])
    lines.push(`${day} ${startHour} - ${endHour}`)
  }

  const satFree = HOURS.every((h) => !lectures.has(`Sat-${h}`))
  const sunFree = HOURS.every((h) => !lectures.has(`Sun-${h}`))
  if (satFree && sunFree) {
    lines.push('Sat - Sun all day')
  }

  return lines
}

export default function TimetablePage() {
  const [lectures, setLectures] = useState<Set<string>>(() => new Set(INITIAL_LECTURES))
  const [dragMode, setDragMode] = useState<'add' | 'remove' | null>(null)
  const [blockedDates, setBlockedDates] = useState<string[]>(['10 Dec - 22 Dec (exams)'])
  const [addingBlocked, setAddingBlocked] = useState(false)
  const [newBlocked, setNewBlocked] = useState('')
  const [savedBanner, setSavedBanner] = useState(false)

  useEffect(() => {
    function stopDrag() {
      setDragMode(null)
    }
    window.addEventListener('mouseup', stopDrag)
    return () => window.removeEventListener('mouseup', stopDrag)
  }, [])

  const freeSummary = useMemo(() => computeFreeSummary(lectures), [lectures])

  function applySlot(key: string, mode: 'add' | 'remove') {
    setLectures((prev) => {
      const next = new Set(prev)
      if (mode === 'add') {
        next.add(key)
      } else {
        next.delete(key)
      }
      return next
    })
    setSavedBanner(false)
  }

  function handleSlotMouseDown(key: string) {
    const mode = lectures.has(key) ? 'remove' : 'add'
    setDragMode(mode)
    applySlot(key, mode)
  }

  function handleSlotMouseEnter(key: string) {
    if (!dragMode) return
    applySlot(key, dragMode)
  }

  function handleAddBlocked() {
    const trimmed = newBlocked.trim()
    if (!trimmed) return
    setBlockedDates((prev) => [...prev, trimmed])
    setNewBlocked('')
    setAddingBlocked(false)
    setSavedBanner(false)
  }

  return (
    <div className="auth-shell">
      <AppNavbar />

      <main className="container profile-main">
        <div className="timetable-header">
          <div>
            <h1 className="timetable-title">Timetable and availability</h1>
            <p className="timetable-subtitle">
              Click or drag to mark your lecture slots. Free time is calculated for you.
            </p>
          </div>

          <div className="timetable-legend" aria-label="Timetable legend">
            <span className="legend-item">
              <span className="legend-swatch legend-swatch--lecture" aria-hidden="true" />
              Lecture
            </span>
            <span className="legend-item">
              <span className="legend-swatch legend-swatch--free" aria-hidden="true" />
              Free
            </span>
          </div>
        </div>

        <div className="timetable-layout">
          <div className="timetable-scroll">
            <table className="timetable-grid" aria-label="Weekly lecture timetable">
              <thead>
                <tr>
                  <th scope="col" aria-label="Time" />
                  {DAYS.map((day) => (
                    <th key={day} scope="col">
                      {day}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {HOURS.map((hour) => (
                  <tr key={hour}>
                    <td className="timetable-grid__time">{hour}</td>
                    {DAYS.map((day) => {
                      const key = `${day}-${hour}`
                      const isLecture = lectures.has(key)
                      return (
                        <td key={key}>
                          <button
                            type="button"
                            className={`timetable-slot ${isLecture ? 'timetable-slot--lecture' : ''}`}
                            onMouseDown={() => handleSlotMouseDown(key)}
                            onMouseEnter={() => handleSlotMouseEnter(key)}
                            aria-pressed={isLecture}
                            aria-label={`${day} ${hour} ${isLecture ? 'Lecture' : 'Free'}`}
                          >
                            {isLecture ? 'Lecture' : ''}
                          </button>
                        </td>
                      )
                    })}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <aside className="dashboard-aside" aria-label="Calculated availability and blocked dates">
            <section className="profile-card" aria-labelledby="free-slots-title">
              <h2 id="free-slots-title" className="profile-card__title">
                Free slots (calculated)
              </h2>
              <div className="free-slots-list">
                {freeSummary.map((line) => (
                  <div key={line}>{line}</div>
                ))}
              </div>
            </section>

            <section className="profile-card" aria-labelledby="blocked-dates-title">
              <h2 id="blocked-dates-title" className="profile-card__title">
                Exam and blocked dates
              </h2>
              <div className="blocked-list">
                {blockedDates.map((item) => (
                  <div key={item}>{item}</div>
                ))}
              </div>

              {addingBlocked && (
                <div className="blocked-add-row">
                  <input
                    type="text"
                    className="field__control"
                    placeholder="e.g. 15 Jan - 20 Jan"
                    value={newBlocked}
                    onChange={(e) => setNewBlocked(e.target.value)}
                  />
                  <button type="button" className="btn btn--primary" onClick={handleAddBlocked}>
                    Add
                  </button>
                </div>
              )}

              <button
                type="button"
                className="btn btn--secondary referral-inbox-btn"
                onClick={() => setAddingBlocked((prev) => !prev)}
              >
                + Add period or date
              </button>
            </section>

            {savedBanner && (
              <div className="form-banner form-banner--success" role="status">
                Timetable UI updated — ready for backend integration.
              </div>
            )}

            <button
              type="button"
              className="btn btn--primary btn--lg auth-submit"
              onClick={() => setSavedBanner(true)}
            >
              Save timetable
            </button>
          </aside>
        </div>
      </main>
    </div>
  )
}
