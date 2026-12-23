import { expect, test, vi } from 'vitest'
import { formatMonthYear } from './dates'

test('shows month and year without the day', () => {
  expect(formatMonthYear('2026-10-02')).toBe('Oct 2026')
})

test('keeps the month for visitors west of UTC', async () => {
  vi.stubEnv('TZ', 'America/Los_Angeles')
  // The formatter is created on import, so load the module again in the new time zone.
  vi.resetModules()
  const { formatMonthYear } = await import('./dates')
  // Guard: proves the time zone is active, local time is still in March here.
  expect(new Date('2026-04-01').getMonth()).toBe(2)

  expect(formatMonthYear('2026-04-01')).toBe('Apr 2026')
})
