import type { Education } from '../api/education'
import type { Experience } from '../api/experience'
import type { Project } from '../api/projects'
import type { ApiState } from '../hooks/useApi'
import { formatPeriod } from '../utils/dates'
import { buildTimeline, type TimelineEntry } from '../utils/timeline'

interface TimelineProps {
  experience: ApiState<Experience[]>
  education: ApiState<Education[]>
  projects: ApiState<Project[]>
}

export default function Timeline({ experience, education, projects }: TimelineProps) {
  const years = buildTimeline(loaded(experience), loaded(education), loaded(projects))
  const missing = Object.entries({ Experience: experience, Education: education, Projects: projects })
    .filter(([, { status }]) => status === 'error')
    .map(([name]) => name)

  if (years.length === 0 && missing.length === 0) {
    return null
  }

  return (
    <section className="timeline" aria-label="Work, education and projects">
      {missing.map((name) => (
        <p key={name} className="muted">
          {name} could not be loaded.
        </p>
      ))}
      {years.map(({ year, entries }) => (
        <div key={year} className="timeline-year">
          <h2>{year}</h2>
          <div>
            {entries.map((entry) => (
              <article key={`${entry.kind}-${entry.item.id}`} className={`timeline-entry ${entry.kind}`}>
                <Entry entry={entry} />
              </article>
            ))}
          </div>
        </div>
      ))}
    </section>
  )
}

function loaded<T>(state: ApiState<T[]>): T[] {
  return state.status === 'ready' ? state.data : []
}

function Entry({ entry }: { entry: TimelineEntry }) {
  switch (entry.kind) {
    case 'job':
      return <Job job={entry.item} />
    case 'education':
      return <Degree education={entry.item} />
    case 'project':
      return <ProjectEntry project={entry.item} />
  }
}

function Job({ job }: { job: Experience }) {
  return (
    <>
      <h3>{job.jobTitle}</h3>
      <p className="muted">{formatPeriod(job.startDate, job.endDate)}</p>
      <p className="muted">
        {job.companyName}
        {job.location && `, ${job.location}`}
      </p>
      <ul className="highlights">
        {job.highlights.map((highlight) => (
          <li key={highlight}>{highlight}</li>
        ))}
      </ul>
    </>
  )
}

function Degree({ education }: { education: Education }) {
  return (
    <>
      <h3>{education.degree}</h3>
      <p className="muted">{formatPeriod(education.startDate, education.endDate)}</p>
      <p className="muted">
        {education.institution}
        {education.location && `, ${education.location}`}
      </p>
    </>
  )
}

function ProjectEntry({ project }: { project: Project }) {
  return (
    <>
      <h3>{project.title}</h3>
      <p className="muted">Project</p>
      <p className="project-description">{project.description}</p>
      <ul className="tags" role="list" aria-label="Technologies">
        {project.technologies.map((technology) => (
          <li key={technology}>{technology}</li>
        ))}
      </ul>
      {project.githubUrl && (
        <a
          href={project.githubUrl}
          target="_blank"
          rel="noreferrer"
          aria-label={`View on GitHub: ${project.title}`}
        >
          View on GitHub
        </a>
      )}
    </>
  )
}
