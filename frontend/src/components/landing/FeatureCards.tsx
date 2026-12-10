import type { ReactNode } from 'react'
import { CalendarIcon, ShieldCheckIcon, UsersIcon } from '../icons'

interface Feature {
  icon: ReactNode
  title: string
  text: string
}

const features: Feature[] = [
  {
    icon: <CalendarIcon />,
    title: 'Fits your timetable',
    text: 'Add your lectures and exams once. UniConnect shows how well each job fits your free time.',
  },
  {
    icon: <ShieldCheckIcon />,
    title: 'Trusted opportunities',
    text: 'Lecturers, alumni and employers are verified, and every vacancy shows its pay, hours and location.',
  },
  {
    icon: <UsersIcon />,
    title: 'Alumni referrals',
    text: 'Past students can recommend you to their companies. Your CV is shared only after you accept.',
  },
]

export function FeatureCards() {
  return (
    <section id="features" className="section" aria-labelledby="features-title">
      <div className="container">
        <div className="section__head">
          <h2 id="features-title">Built around student life</h2>
          <p>Everything on UniConnect is designed for students who study and work at the same time.</p>
        </div>

        <ul className="grid grid--3">
          {features.map((feature) => (
            <li key={feature.title} className="card">
              <span className="card__icon">{feature.icon}</span>
              <h3>{feature.title}</h3>
              <p>{feature.text}</p>
            </li>
          ))}
        </ul>
      </div>
    </section>
  )
}
