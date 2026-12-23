import { fetchProfile } from './api/profile'
import ContactSection from './components/ContactSection'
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
        <a className="button" href="/api/cv.pdf">
          Download CV (PDF)
        </a>
      </header>

      <section>
        <h2>About</h2>
        <p>{profile.summary}</p>
      </section>

      <ExperienceSection />

      <ProjectsSection />

      <SkillsSection />

      <ContactSection profile={profile} />
    </main>
  )
}
