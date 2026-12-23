import { expect, test } from 'vitest'
import type { Education } from '../api/education'
import type { Experience } from '../api/experience'
import { buildTimeline } from './timeline'

const today = new Date('2026-12-23T12:00:00Z')

const degree = (startDate: string, endDate: string | null): Education => ({
  id: 1,
  degree: 'B.Sc. Testing',
  institution: 'Test University',
  location: null,
  startDate,
  endDate,
})

const job = (id: number, jobTitle: string, startDate: string, endDate: string | null): Experience => ({
  id,
  companyName: 'Company',
  jobTitle,
  location: null,
  startDate,
  endDate,
  highlights: [],
})

test('places every entry by month, oldest first', () => {
  const timeline = buildTimeline(
    [job(2, 'Working Student', '2026-04-01', '2026-10-31'), job(1, 'Intern', '2025-09-01', '2026-02-28')],
    [degree('2023-09-01', '2026-09-30')],
    today,
  )

  expect(timeline?.months).toBe(38) // Sep 2023 to Oct 2026, both included
  expect(timeline?.entries.map(({ kind, start, length }) => [kind, start, length])).toEqual([
    ['education', 0, 37],
    ['job', 24, 6],
    ['latest-job', 31, 7],
  ])
  expect(timeline?.years).toEqual([
    { year: 2024, start: 4 },
    { year: 2025, start: 16 },
    { year: 2026, start: 28 },
  ])
})

test('names a job by its short title and company', () => {
  const timeline = buildTimeline([job(1, 'Intern, Workflow', '2026-01-01', '2026-02-28')], [], today)

  expect(timeline?.entries[0].label).toBe('Intern, Company')
})

test('puts the label into a wide bar and otherwise on the side with more room', () => {
  const timeline = buildTimeline(
    [job(1, 'Early', '2024-01-01', '2024-02-28'), job(2, 'Late', '2025-11-01', '2025-12-31')],
    [degree('2024-01-01', '2025-12-31')],
    today,
  )

  expect(timeline?.entries.map(({ labelPosition }) => labelPosition)).toEqual(['inside', 'after', 'before'])
})

test('draws an open end up to the current month', () => {
  const timeline = buildTimeline([job(1, 'Developer', '2026-11-01', null)], [], today)

  expect(timeline?.months).toBe(2)
})

test('gives an open job that starts in the future one month', () => {
  const timeline = buildTimeline([job(1, 'Developer', '2027-02-01', null)], [], today)

  expect(timeline?.months).toBe(1)
  expect(timeline?.entries[0]).toMatchObject({ start: 0, length: 1 })
})

test('names at most five years', () => {
  const timeline = buildTimeline([job(1, 'Developer', '2010-01-01', null)], [], today)

  expect(timeline?.years.map(({ year }) => year)).toEqual([2010, 2014, 2018, 2022])
})

test('leaves out a year that has no room for its label', () => {
  const timeline = buildTimeline([job(1, 'Developer', '2025-06-01', '2027-01-31')], [], today)

  expect(timeline?.years).toEqual([{ year: 2026, start: 7 }])
})

test('names the first year when no January has room', () => {
  const timeline = buildTimeline([job(1, 'Developer', '2026-04-01', '2026-10-31')], [], today)

  expect(timeline?.years).toEqual([{ year: 2026, start: 0 }])
})

test('puts the label inside from half of the timeline on', () => {
  const positionFor = (endDate: string) =>
    buildTimeline([job(1, 'Job', '2024-01-01', endDate)], [degree('2024-01-01', '2025-12-31')], today)?.entries.find(
      ({ kind }) => kind === 'latest-job',
    )?.labelPosition

  expect(positionFor('2024-12-31')).toBe('inside') // 12 of 24 months
  expect(positionFor('2024-11-30')).toBe('after')
})

test('is empty without entries', () => {
  expect(buildTimeline([], [], today)).toBeNull()
})
