import { act, render, screen, waitFor, within } from '@testing-library/react'
import { expect, test, vi } from 'vitest'
import App from './App'

const profile = {
  fullName: 'Test Person',
  headline: 'Developer',
  summary: 'Summary text',
  location: null,
  email: null,
  githubUrl: null,
  linkedinUrl: null,
}

const currentJob = {
  id: 2,
  companyName: 'New Company',
  jobTitle: 'Developer',
  location: 'Potsdam, Germany',
  startDate: '2026-04-01',
  endDate: null,
  highlights: ['Built the first thing', 'Built the second thing'],
}

const pastJob = {
  id: 1,
  companyName: 'Old Company',
  jobTitle: 'Intern',
  location: null,
  startDate: '2025-09-01',
  endDate: '2026-02-28',
  highlights: ['Learned a lot'],
}

function stubApi(experience: () => Response) {
  const fetchStub = vi.fn((url: string) =>
    Promise.resolve(url === '/api/profile' ? Response.json(profile) : experience()),
  )
  vi.stubGlobal('fetch', fetchStub)
  return fetchStub
}

test('lists jobs in API order with dates and highlights', async () => {
  stubApi(() => Response.json([currentJob, pastJob]))
  render(<App />)

  const section = await screen.findByRole('region', { name: 'Experience' })
  const jobs = within(section).getAllByRole('article')

  expect(jobs).toHaveLength(2)
  expect(jobs[0]).toHaveTextContent('New Company')
  expect(jobs[0]).toHaveTextContent('Apr 2026 - Present')
  expect(within(jobs[0]).getAllByRole('listitem').map((item) => item.textContent)).toEqual([
    'Built the first thing',
    'Built the second thing',
  ])
  expect(jobs[1]).toHaveTextContent('Old Company')
  expect(jobs[1]).toHaveTextContent('Sep 2025 - Feb 2026')
})

test('keeps the profile visible when experience fails to load', async () => {
  vi.spyOn(console, 'error').mockImplementation(() => {})
  stubApi(() => new Response(null, { status: 500 }))
  render(<App />)

  expect(await screen.findByText('Experience could not be loaded.')).toBeVisible()
  expect(screen.getByRole('heading', { name: 'Test Person' })).toBeVisible()
})

test('leaves the section out when there is no experience', async () => {
  const fetchStub = stubApi(() => Response.json([]))
  render(<App />)

  await screen.findByRole('heading', { name: 'Test Person' })
  await waitFor(() => expect(fetchStub).toHaveBeenCalledWith('/api/experience', expect.anything()))
  await act(async () => {}) // let the response reach the component
  expect(screen.queryByText('Experience')).not.toBeInTheDocument()
})
