import { AppNavbar } from '../components/AppNavbar'

const KPI_CARDS = [
  { label: 'Applications', value: '4' },
  { label: 'Pending referrals', value: '2' },
  { label: 'Free hours per week', value: '18' },
]

const RECOMMENDATIONS = [
  {
    title: 'Delivery Assistant',
    company: 'FreshMart Pvt Ltd',
    meta: 'LKR 1,200/hr | Sat-Sun 9am-2pm',
    match: '85% match',
    color: '#2E8B57',
    glyph: 'leaf',
  },
  {
    title: 'Library Assistant',
    company: 'Univ. Library',
    meta: 'LKR 900/hr | Mon-Wed 4pm-6pm',
    match: '78% match',
    color: '#A94438',
    glyph: 'book',
  },
  {
    title: 'Social Media Intern',
    company: 'BrightWave',
    meta: 'LKR 25,000/mo | Flexible',
    match: '72% match',
    color: '#2B6CB0',
    glyph: 'wave',
  },
] as const

const APPLICATION_STATUS = [
  { label: 'Submitted', count: 2 },
  { label: 'Shortlisted', count: 1 },
  { label: 'Interviewed', count: 1 },
  { label: 'Selected', count: 0 },
]

const PENDING_REFERRALS = [
  {
    title: 'Referral: Software Intern',
    from: 'from an alumnus at TechNova',
    initials: 'TN',
  },
  {
    title: 'Referral: QA Trainee',
    from: 'from an alumna at BrightWave',
    initials: 'BW',
  },
]

function JobGlyph({ glyph }: { glyph: 'leaf' | 'book' | 'wave' }) {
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

export default function StudentDashboardPage() {
  return (
    <div className="auth-shell">
      <AppNavbar />

      <main className="container profile-main">
        <h1 className="dashboard-title">Welcome back, Nimal</h1>

        <section className="kpi-grid" aria-label="Key metrics">
          {KPI_CARDS.map((card) => (
            <div key={card.label} className="kpi-card">
              <div className="kpi-card__label">{card.label}</div>
              <div className="kpi-card__value">{card.value}</div>
            </div>
          ))}
        </section>

        <div className="dashboard-grid">
          <section aria-labelledby="recommended-title">
            <h2 id="recommended-title" className="dashboard-section__title">
              Recommended for you
            </h2>
            <div className="job-list">
              {RECOMMENDATIONS.map((job) => (
                <article key={job.title} className="job-card">
                  <div
                    className="job-card__icon"
                    style={{ backgroundColor: job.color }}
                    aria-hidden="true"
                  >
                    <JobGlyph glyph={job.glyph} />
                  </div>

                  <div>
                    <h3 className="job-card__title">{job.title}</h3>
                    <p className="job-card__company">{job.company}</p>
                    <p className="job-card__meta">{job.meta}</p>
                  </div>

                  <div className="job-card__actions">
                    <span className="match-pill">{job.match}</span>
                    <button type="button" className="btn btn--secondary job-card__view">
                      View
                    </button>
                  </div>
                </article>
              ))}
            </div>
          </section>

          <aside className="dashboard-aside" aria-label="Applications and referrals">
            <section className="profile-card" aria-labelledby="application-status-title">
              <h2 id="application-status-title" className="profile-card__title">
                Application status
              </h2>
              <div className="status-list">
                {APPLICATION_STATUS.map((item) => (
                  <div key={item.label} className="status-row">
                    <span className="status-row__label">{item.label}</span>
                    <span className="status-row__value">{item.count}</span>
                  </div>
                ))}
              </div>
            </section>

            <section className="profile-card" aria-labelledby="pending-referrals-title">
              <h2 id="pending-referrals-title" className="profile-card__title">
                Pending referrals
              </h2>
              <div className="referral-list">
                {PENDING_REFERRALS.map((referral) => (
                  <div key={referral.title} className="referral-item">
                    <span className="referral-item__avatar" aria-hidden="true">
                      {referral.initials}
                    </span>
                    <div>
                      <div className="referral-item__title">{referral.title}</div>
                      <div className="referral-item__sub">{referral.from}</div>
                    </div>
                  </div>
                ))}
              </div>
              <button type="button" className="btn btn--secondary referral-inbox-btn">
                Open referral inbox
              </button>
            </section>
          </aside>
        </div>
      </main>
    </div>
  )
}
