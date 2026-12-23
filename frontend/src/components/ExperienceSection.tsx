import type { Experience } from '../api/experience'
import type { ApiState } from '../hooks/useApi'
import { formatPeriod } from '../utils/dates'

export default function ExperienceSection({ state }: { state: ApiState<Experience[]> }) {
  if (state.status === 'loading' || (state.status === 'ready' && state.data.length === 0)) {
    return null
  }

  return (
    <section aria-labelledby="experience-heading">
      <h2 id="experience-heading">Experience</h2>
      {state.status === 'error' ? (
        <p className="muted">Experience could not be loaded.</p>
      ) : (
        <div>
          {state.data.map((job) => <Job key={job.id} job={job} />)}
        </div>
      )}
    </section>
  )
}

function Job({ job }: { job: Experience }) {
  return (
    <article className="entry">
      <div className="entry-header">
        <h3>{job.jobTitle}</h3>
        <p className="muted">{formatPeriod(job.startDate, job.endDate)}</p>
      </div>
      <p className="muted">
        {job.companyName}
        {job.location && `, ${job.location}`}
      </p>
      <ul className="highlights">
        {job.highlights.map((highlight) => (
          <li key={highlight}>{highlight}</li>
        ))}
      </ul>
    </article>
  )
}
