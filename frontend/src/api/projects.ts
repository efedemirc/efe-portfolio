export interface Project {
  id: number
  title: string
  description: string
  technologies: string[]
  githubUrl: string | null
  year: number
}

export async function fetchProjects(signal?: AbortSignal): Promise<Project[]> {
  const response = await fetch('/api/projects', { signal })
  if (!response.ok) {
    throw new Error(`Projects request failed with status ${response.status}`)
  }
  return (await response.json()) as Project[]
}
