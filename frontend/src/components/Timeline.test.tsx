import { render, screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import Timeline from './Timeline'

test('draws bars and years at their place in time', () => {
  const job = {
    id: 1,
    companyName: 'Company',
    jobTitle: 'Intern',
    location: null,
    startDate: '2025-11-01',
    endDate: '2026-02-28',
    highlights: [],
  }
  const degree = {
    id: 1,
    degree: 'B.Sc.',
    institution: 'University',
    location: null,
    startDate: '2025-07-01',
    endDate: '2026-06-30',
  }
  render(<Timeline jobs={[job]} education={[degree]} />)

  const list = screen.getByRole('list', { name: 'Education and work by date' })
  expect(list).toHaveAttribute('role', 'list') // Safari drops the list role when the bullets are hidden
  // months before, during and after the entry
  const [degreeRow, jobRow] = screen.getAllByRole('listitem')
  expect(degreeRow.style.gridTemplateColumns).toBe('minmax(0px, 0fr) minmax(0px, 12fr) minmax(0px, 0fr)')
  expect(jobRow.style.gridTemplateColumns).toBe('minmax(0px, 4fr) minmax(0px, 4fr) minmax(0px, 4fr)')
  expect(screen.getByText('2026').style.left).toBe('50%')
})
