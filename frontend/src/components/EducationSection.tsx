import { fetchEducation, type Education } from '../api/education'
import { useApi } from '../hooks/useApi'
import { formatMonthYear } from '../utils/dates'

export default function EducationSection() {
  const state = useApi(fetchEducation)

  if (state.status === 'loading' || (state.status === 'ready' && state.data.length === 0)) {
    return null
  }

  return (
    <section aria-labelledby="education-heading">
      <h2 id="education-heading">Education</h2>
      {state.status === 'error' ? (
        <p className="muted">Education could not be loaded.</p>
      ) : (
        state.data.map((education) => <Degree key={education.id} education={education} />)
      )}
    </section>
  )
}

function Degree({ education }: { education: Education }) {
  return (
    <article className="entry">
      <div className="entry-header">
        <h3>{education.degree}</h3>
        <p className="muted">
          {formatMonthYear(education.startDate)} -{' '}
          {education.endDate ? formatMonthYear(education.endDate) : 'Present'}
        </p>
      </div>
      <p className="muted">
        {education.institution}
        {education.location && `, ${education.location}`}
      </p>
    </article>
  )
}
