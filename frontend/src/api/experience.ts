export interface Experience {
  id: number
  companyName: string
  jobTitle: string
  location: string | null
  /** ISO date, for example 2026-04-01 */
  startDate: string
  /** null means this is the current job */
  endDate: string | null
  highlights: string[]
}

export async function fetchExperience(signal?: AbortSignal): Promise<Experience[]> {
  const response = await fetch('/api/experience', { signal })
  if (!response.ok) {
    throw new Error(`Experience request failed with status ${response.status}`)
  }
  return (await response.json()) as Experience[]
}
