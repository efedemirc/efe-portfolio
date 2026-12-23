import type { Education } from '../api/education'
import type { Experience } from '../api/experience'
import type { Project } from '../api/projects'

export type TimelineEntry =
  | { kind: 'job'; item: Experience }
  | { kind: 'education'; item: Education }
  | { kind: 'project'; item: Project }

export interface TimelineYear {
  year: number
  entries: TimelineEntry[]
}

/**
 * Groups everything by the year it started, newest first. Projects only have a year, so within a
 * year they follow the entries with a date, and the project that was added last comes first.
 */
export function buildTimeline(jobs: Experience[], education: Education[], projects: Project[]): TimelineYear[] {
  const dated = [
    ...jobs.map((item) => ({ kind: 'job' as const, item })),
    ...education.map((item) => ({ kind: 'education' as const, item })),
  ].sort((a, b) => b.item.startDate.localeCompare(a.item.startDate))
  const undated = projects
    .toSorted((a, b) => b.id - a.id)
    .map((item) => ({ kind: 'project' as const, item }))

  const years = new Map<number, TimelineEntry[]>()
  for (const entry of [...dated, ...undated]) {
    const year = startYear(entry)
    years.set(year, [...(years.get(year) ?? []), entry])
  }

  return [...years].map(([year, entries]) => ({ year, entries })).sort((a, b) => b.year - a.year)
}

function startYear(entry: TimelineEntry): number {
  // ISO dates start with the year. Reading it from the text avoids time zone surprises.
  return entry.kind === 'project' ? entry.item.year : Number(entry.item.startDate.slice(0, 4))
}
