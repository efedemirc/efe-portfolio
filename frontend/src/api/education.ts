export interface Education {
  id: number
  degree: string
  institution: string
  location: string | null
  startDate: string
  endDate: string | null
}

export async function fetchEducation(signal?: AbortSignal): Promise<Education[]> {
  const response = await fetch('/api/education', { signal })
  if (!response.ok) {
    throw new Error(`Education request failed with status ${response.status}`)
  }
  return (await response.json()) as Education[]
}
