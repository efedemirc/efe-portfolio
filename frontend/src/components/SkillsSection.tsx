import { fetchSkills, type SkillCategory } from '../api/skills'
import { useApi } from '../hooks/useApi'

export default function SkillsSection() {
  const state = useApi(fetchSkills)

  if (state.status === 'loading' || (state.status === 'ready' && state.data.length === 0)) {
    return null
  }

  return (
    <section aria-labelledby="skills-heading">
      <h2 id="skills-heading">Skills</h2>
      {state.status === 'error' ? (
        <p className="muted">Skills could not be loaded.</p>
      ) : (
        <div>
          {state.data.map((category) => (
            <Category key={category.id} category={category} />
          ))}
        </div>
      )}
    </section>
  )
}

function Category({ category }: { category: SkillCategory }) {
  const headingId = `skill-category-${category.id}`

  return (
    <div className="skill-category">
      <h3 id={headingId}>{category.name}</h3>
      <ul className="tags" role="list" aria-labelledby={headingId}>
        {category.skills.map((skill) => (
          <li key={skill}>{skill}</li>
        ))}
      </ul>
    </div>
  )
}
