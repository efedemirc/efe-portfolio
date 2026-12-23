import { useEffect, useState } from 'react'
import { fetchExperience, type Experience } from '../api/experience'
import { formatMonthYear } from '../utils/dates'

type State =
  | { status: 'loading' }
  | { status: 'error' }
  | { status: 'ready'; jobs: Experience[] }

export default function ExperienceSection() {
  const [state, setState] = useState<State>({ status: 'loading' })

  useEffect(() => {
    const controller = new AbortController()
    fetchExperience(controller.signal)
      .then((jobs) => setState({ status: 'ready', jobs }))
      .catch((error: unknown) => {
        if (!controller.signal.aborted) {
          console.error(error)
          setState({ status: 'error' })
        }
      })
    return () => controller.abort()
  }, [])

  if (state.status === 'loading' || (state.status === 'ready' && state.jobs.length === 0)) {
    return null
  }

  return (
    <section aria-labelledby="experience-heading">
      <h2 id="experience-heading">Experience</h2>
      {state.status === 'error' ? (
        <p className="muted">Experience could not be loaded.</p>
      ) : (
        state.jobs.map((job) => <Job key={job.id} job={job} />)
      )}
    </section>
  )
}

function Job({ job }: { job: Experience }) {
  return (
    <article className="job">
      <div className="job-header">
        <h3>{job.jobTitle}</h3>
        <p className="muted">
          {formatMonthYear(job.startDate)} - {job.endDate ? formatMonthYear(job.endDate) : 'Present'}
        </p>
      </div>
      <p className="muted">
        {job.companyName}
        {job.location && `, ${job.location}`}
      </p>
      <ul>
        {job.highlights.map((highlight) => (
          <li key={highlight}>{highlight}</li>
        ))}
      </ul>
    </article>
  )
}
