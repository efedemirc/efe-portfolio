import { fetchExperience, type Experience } from '../api/experience'
import { useApi } from '../hooks/useApi'
import { formatMonthYear } from '../utils/dates'

export default function ExperienceSection() {
  const state = useApi(fetchExperience)

  if (state.status === 'loading' || (state.status === 'ready' && state.data.length === 0)) {
    return null
  }

  return (
    <section aria-labelledby="experience-heading">
      <h2 id="experience-heading">Experience</h2>
      {state.status === 'error' ? (
        <p className="muted">Experience could not be loaded.</p>
      ) : (
        state.data.map((job) => <Job key={job.id} job={job} />)
      )}
    </section>
  )
}

function Job({ job }: { job: Experience }) {
  return (
    <article className="entry">
      <div className="entry-header">
        <h3>{job.jobTitle}</h3>
        <p className="muted">
          {formatMonthYear(job.startDate)} - {job.endDate ? formatMonthYear(job.endDate) : 'Present'}
        </p>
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
