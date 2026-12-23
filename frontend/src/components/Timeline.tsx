import { useState } from 'react'
import type { Education } from '../api/education'
import type { Experience } from '../api/experience'
import { formatPeriod } from '../utils/dates'
import { buildTimeline, type TimelineEntry } from '../utils/timeline'

export default function Timeline({ jobs, education }: { jobs: Experience[]; education: Education[] }) {
  const [today] = useState(() => new Date())
  const timeline = buildTimeline(jobs, education, today)

  if (!timeline) {
    return null
  }

  return (
    <div className="timeline">
      <div aria-hidden="true">
        {timeline.years.map(({ year, start }) => (
          <span key={year} className="timeline-year" style={{ left: `${(start / timeline.months) * 100}%` }}>
            {year}
          </span>
        ))}
      </div>
      <ol role="list" aria-label="Education and work by date">
        {timeline.entries.map((entry) => (
          <Entry key={entry.key} entry={entry} months={timeline.months} />
        ))}
      </ol>
    </div>
  )
}

function Entry({ entry, months }: { entry: TimelineEntry; months: number }) {
  const { start, length } = entry
  const columns = [start, length, months - start - length].map((size) => `minmax(0, ${size}fr)`)

  return (
    <li className={`timeline-${entry.kind}`} style={{ gridTemplateColumns: columns.join(' ') }}>
      <span className="timeline-bar" aria-hidden="true" />
      <span className={`timeline-label ${entry.labelPosition}`}>
        {entry.label}
        <span className="visually-hidden">, {formatPeriod(entry.startDate, entry.endDate)}</span>
      </span>
    </li>
  )
}
