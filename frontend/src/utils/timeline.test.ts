import { expect, test, vi } from 'vitest'
import type { Education } from '../api/education'
import type { Experience } from '../api/experience'
import type { Project } from '../api/projects'
import { buildTimeline } from './timeline'

const job = (id: number, startDate: string): Experience => ({
  id,
  companyName: 'Company',
  jobTitle: `Job ${id}`,
  location: null,
  startDate,
  endDate: null,
  highlights: [],
})

const degree = (id: number, startDate: string): Education => ({
  id,
  degree: `Degree ${id}`,
  institution: 'University',
  location: null,
  startDate,
  endDate: null,
})

const project = (id: number, year: number): Project => ({
  id,
  title: `Project ${id}`,
  description: '',
  technologies: [],
  githubUrl: null,
  year,
})

const summary = (...sources: Parameters<typeof buildTimeline>) =>
  buildTimeline(...sources).map(({ year, entries }) => [year, ...entries.map(({ kind, item }) => `${kind} ${item.id}`)])

test('groups everything by the year it started, newest first', () => {
  expect(summary([job(1, '2025-09-01'), job(2, '2026-04-01')], [degree(1, '2023-09-01')], [project(1, 2025)])).toEqual([
    [2026, 'job 2'],
    [2025, 'job 1', 'project 1'],
    [2023, 'education 1'],
  ])
})

test('puts work and education by date before the projects of a year', () => {
  expect(summary([job(1, '2026-01-01'), job(2, '2026-11-01')], [degree(1, '2026-09-01')], [project(1, 2026)])).toEqual([
    [2026, 'job 2', 'education 1', 'job 1', 'project 1'],
  ])
})

test('puts the project that was added last first within a year', () => {
  expect(summary([], [], [project(1, 2026), project(3, 2026), project(2, 2026)])).toEqual([
    [2026, 'project 3', 'project 2', 'project 1'],
  ])
})

test('keeps the first of January in its year west of UTC', () => {
  vi.stubEnv('TZ', 'America/New_York')
  expect(new Date('2026-01-01').getFullYear()).toBe(2025) // the trap

  expect(summary([job(1, '2026-01-01')], [], [])).toEqual([[2026, 'job 1']])
})

test('is empty without entries', () => {
  expect(summary([], [], [])).toEqual([])
})
