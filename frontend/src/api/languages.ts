export interface Language {
  id: number
  name: string
  level: string
}

export async function fetchLanguages(signal?: AbortSignal): Promise<Language[]> {
  const response = await fetch('/api/languages', { signal })
  if (!response.ok) {
    throw new Error(`Languages request failed with status ${response.status}`)
  }
  return (await response.json()) as Language[]
}
