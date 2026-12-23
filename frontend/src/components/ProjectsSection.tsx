import { fetchProjects, type Project } from '../api/projects'
import { useApi } from '../hooks/useApi'

export default function ProjectsSection() {
  const state = useApi(fetchProjects)

  if (state.status === 'loading' || (state.status === 'ready' && state.data.length === 0)) {
    return null
  }

  return (
    <section aria-labelledby="projects-heading">
      <h2 id="projects-heading">Projects</h2>
      {state.status === 'error' ? (
        <p className="muted">Projects could not be loaded.</p>
      ) : (
        <div>
          {state.data.map((project) => <ProjectEntry key={project.id} project={project} />)}
        </div>
      )}
    </section>
  )
}

function ProjectEntry({ project }: { project: Project }) {
  return (
    <article className="entry">
      <h3>{project.title}</h3>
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
    </article>
  )
}
