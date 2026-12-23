import type { Education } from '../api/education'
import type { Experience } from '../api/experience'

export interface TimelineEntry {
  key: string
  kind: 'education' | 'job' | 'latest-job'
  label: string
  startDate: string
  endDate: string | null
  /** Months from the beginning of the timeline. */
  start: number
  /** In months, the first and the last month are both included. */
  length: number
  labelPosition: 'before' | 'inside' | 'after'
}

export interface Timeline {
  months: number
  years: { year: number; start: number }[]
  /** Oldest first. */
  entries: TimelineEntry[]
}

const MAX_YEARS = 5
/** Part of the width that a year label needs on a small phone. */
const YEAR_LABEL_WIDTH = 0.17

export function buildTimeline(jobs: Experience[], education: Education[], today: Date): Timeline | null {
  const sources = [
    ...education.map((item) => ({ ...item, kind: 'education' as const, label: item.degree })),
    ...jobs.map((item) => ({
      ...item,
      kind: 'job' as const,
      // "Working Student, Full Stack Development" is too long next to a bar
      label: `${item.jobTitle.split(',')[0]}, ${item.companyName}`,
    })),
  ].sort((a, b) => a.startDate.localeCompare(b.startDate))

  if (sources.length === 0) {
    return null
  }

  const currentMonth = monthNumber(today)
  const spans = sources.map(({ startDate, endDate }) => {
    const first = monthNumber(new Date(startDate))
    const last = endDate ? monthNumber(new Date(endDate)) : Math.max(first, currentMonth)
    return { first, last }
  })
  const firstMonth = spans[0].first
  const lastMonth = Math.max(...spans.map(({ last }) => last))
  const months = lastMonth - firstMonth + 1
  const latestJob = sources.findLast(({ kind }) => kind === 'job')

  return {
    months,
    years: yearsBetween(firstMonth, lastMonth),
    entries: sources.map((source, index) => {
      const start = spans[index].first - firstMonth
      const length = spans[index].last - spans[index].first + 1
      return {
        key: `${source.kind}-${source.id}`,
        kind: source === latestJob ? 'latest-job' : source.kind,
        label: source.label,
        startDate: source.startDate,
        endDate: source.endDate,
        start,
        length,
        labelPosition: labelPosition(start, length, months),
      }
    }),
  }
}

/** Counts all months since year 0, so two dates can simply be subtracted. */
function monthNumber(date: Date): number {
  return date.getUTCFullYear() * 12 + date.getUTCMonth()
}

function labelPosition(start: number, length: number, months: number): TimelineEntry['labelPosition'] {
  if (length >= months / 2) {
    return 'inside'
  }
  const roomAfter = months - start - length
  return start >= roomAfter ? 'before' : 'after'
}

function yearsBetween(firstMonth: number, lastMonth: number): Timeline['years'] {
  const years = []
  for (let year = Math.ceil(firstMonth / 12); year * 12 <= lastMonth; year++) {
    years.push({ year, start: year * 12 - firstMonth })
  }
  const step = Math.ceil(years.length / MAX_YEARS)
  const months = lastMonth - firstMonth + 1
  const labels = years.filter(
    ({ start }, index) => index % step === 0 && (months - start) / months >= YEAR_LABEL_WIDTH,
  )
  return labels.length > 0 ? labels : [{ year: Math.floor(firstMonth / 12), start: 0 }]
}
