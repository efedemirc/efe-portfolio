import type { Education } from '../api/education'
import type { ApiState } from '../hooks/useApi'
import { formatPeriod } from '../utils/dates'

export default function EducationSection({ state }: { state: ApiState<Education[]> }) {
  if (state.status === 'loading' || (state.status === 'ready' && state.data.length === 0)) {
    return null
  }

  return (
    <section aria-labelledby="education-heading">
      <h2 id="education-heading">Education</h2>
      {state.status === 'error' ? (
        <p className="muted">Education could not be loaded.</p>
      ) : (
        <div>
          {state.data.map((education) => <Degree key={education.id} education={education} />)}
        </div>
      )}
    </section>
  )
}

function Degree({ education }: { education: Education }) {
  return (
    <article className="entry">
      <div className="entry-header">
        <h3>{education.degree}</h3>
        <p className="muted">{formatPeriod(education.startDate, education.endDate)}</p>
      </div>
      <p className="muted">
        {education.institution}
        {education.location && `, ${education.location}`}
      </p>
    </article>
  )
}
