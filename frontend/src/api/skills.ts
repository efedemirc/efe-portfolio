export interface SkillCategory {
  id: number
  name: string
  skills: string[]
}

export async function fetchSkills(signal?: AbortSignal): Promise<SkillCategory[]> {
  const response = await fetch('/api/skills', { signal })
  if (!response.ok) {
    throw new Error(`Skills request failed with status ${response.status}`)
  }
  return (await response.json()) as SkillCategory[]
}
