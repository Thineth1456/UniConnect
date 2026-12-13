const steps = [
  {
    title: 'Create your profile',
    text: 'Sign up with your university details and add your skills and CV.',
  },
  {
    title: 'Add your timetable',
    text: 'Mark your lectures and exams so we know when you are free.',
  },
  {
    title: 'See your matches',
    text: 'Browse vacancies with a match score and the reasons behind it.',
  },
  {
    title: 'Apply or get referred',
    text: 'Apply directly, or accept a referral from a lecturer or alumnus.',
  },
]

export function HowItWorks() {
  return (
    <section id="how-it-works" className="section section--subtle" aria-labelledby="how-title">
      <div className="container">
        <div className="section__head">
          <h2 id="how-title">How it works</h2>
          <p>Four simple steps from sign up to your first opportunity.</p>
        </div>

        <ol className="grid grid--4 steps">
          {steps.map((step, index) => (
            <li key={step.title} className="step">
              <span className="step__number" aria-hidden="true">
                {index + 1}
              </span>
              <h3>{step.title}</h3>
              <p>{step.text}</p>
            </li>
          ))}
        </ol>
      </div>
    </section>
  )
}
