import { fetchLanguages } from '../api/languages'
import { useApi } from '../hooks/useApi'

export default function LanguagesSection() {
  const state = useApi(fetchLanguages)

  if (state.status === 'loading' || (state.status === 'ready' && state.data.length === 0)) {
    return null
  }

  return (
    <section aria-labelledby="languages-heading">
      <h2 id="languages-heading">Languages</h2>
      {state.status === 'error' ? (
        <p className="muted">Languages could not be loaded.</p>
      ) : (
        <dl className="facts">
          {state.data.map((language) => (
            <div key={language.id}>
              <dt>{language.name}</dt>
              <dd>{language.level}</dd>
            </div>
          ))}
        </dl>
      )}
    </section>
  )
}
