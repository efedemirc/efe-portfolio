import { fetchEducation } from './api/education'
import { fetchExperience } from './api/experience'
import { fetchProfile } from './api/profile'
import ContactSection from './components/ContactSection'
import EducationSection from './components/EducationSection'
import ExperienceSection from './components/ExperienceSection'
import LanguagesSection from './components/LanguagesSection'
import ProjectsSection from './components/ProjectsSection'
import SkillsSection from './components/SkillsSection'
import Timeline from './components/Timeline'
import { useApi } from './hooks/useApi'

export default function App() {
  const state = useApi(fetchProfile)
  const experience = useApi(fetchExperience)
  const education = useApi(fetchEducation)

  // The timeline stands above the sections. Waiting for its data keeps them from jumping down later.
  if ([state, experience, education].some(({ status }) => status === 'loading')) {
    return <main className="page centered">Loading…</main>
  }

  if (state.status !== 'ready') {
    return (
      <main className="page centered">
        <p>The site could not reach its API. Please try again in a moment.</p>
      </main>
    )
  }

  const profile = state.data

  return (
    <div className="page">
      <header>
        <h1>{profile.fullName}</h1>
        <p className="headline">{profile.headline}</p>
        {profile.location && <p className="muted">{profile.location}</p>}
        <p className="summary">{profile.summary}</p>
        <a className="button" href="/api/cv.pdf">
          Download CV (PDF)
        </a>
        {experience.status === 'ready' && education.status === 'ready' && (
          <Timeline jobs={experience.data} education={education.data} />
        )}
      </header>

      <main>
        <ExperienceSection state={experience} />
        <EducationSection state={education} />
        <ProjectsSection />
        <SkillsSection />
        <LanguagesSection />
        <ContactSection profile={profile} />
      </main>
    </div>
  )
}
