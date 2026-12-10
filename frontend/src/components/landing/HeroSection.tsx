import { Link } from 'react-router-dom'
import { NetworkDiagram } from './NetworkDiagram'

export function HeroSection() {
  return (
    <section className="container hero" aria-labelledby="hero-title">
      <div className="hero__text">
        <p className="eyebrow">University of Kelaniya community</p>
        <h1 id="hero-title">Find part-time jobs and internships that fit your timetable</h1>
        <p className="hero__subtitle">
          UniConnect brings students, lecturers, alumni and employers together, so you can find real
          opportunities that match your skills and your free time.
        </p>
        <div className="hero__actions">
          <Link className="btn btn--primary btn--lg" to="/register">
            Get started
          </Link>
          <a className="btn btn--secondary btn--lg" href="#how-it-works">
            See how it works
          </a>
        </div>
      </div>

      <div className="hero__visual">
        <NetworkDiagram />
      </div>
    </section>
  )
}
