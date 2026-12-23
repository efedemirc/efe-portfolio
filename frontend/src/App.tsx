import { fetchProfile } from './api/profile'
import ExperienceSection from './components/ExperienceSection'
import ProjectsSection from './components/ProjectsSection'
import SkillsSection from './components/SkillsSection'
import { useApi } from './hooks/useApi'

export default function App() {
  const state = useApi(fetchProfile)

  if (state.status === 'loading') {
    return <main className="page centered">Loading…</main>
  }

  if (state.status === 'error') {
    return (
      <main className="page centered">
        <p>The site could not reach its API. Please try again in a moment.</p>
      </main>
    )
  }

  const profile = state.data

  return (
    <main className="page">
      <header className="hero">
        <h1>{profile.fullName}</h1>
        <p className="headline">{profile.headline}</p>
        {profile.location && <p className="muted">{profile.location}</p>}
      </header>

      <section>
        <h2>About</h2>
        <p>{profile.summary}</p>
      </section>

      <ExperienceSection />

      <ProjectsSection />

      <SkillsSection />

      <nav className="links" aria-label="Contact and profiles">
        {profile.email && <a href={`mailto:${profile.email}`}>Email</a>}
        {profile.githubUrl && (
          <a href={profile.githubUrl} target="_blank" rel="noreferrer">
            GitHub
          </a>
        )}
        {profile.linkedinUrl && (
          <a href={profile.linkedinUrl} target="_blank" rel="noreferrer">
            LinkedIn
          </a>
        )}
      </nav>
    </main>
  )
}
