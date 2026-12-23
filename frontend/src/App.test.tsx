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

const project = {
  id: 1,
  title: 'First Project',
  description: 'What it does',
  technologies: ['Java', 'React'],
  githubUrl: 'https://github.com/example/first',
}

const projectWithoutLink = {
  id: 2,
  title: 'Second Project',
  description: 'Something else',
  technologies: ['Python'],
  githubUrl: null,
}

interface Api {
  experience?: () => Response
  projects?: () => Response
}

function stubApi({ experience = () => Response.json([]), projects = () => Response.json([]) }: Api) {
  const responses: Record<string, () => Response> = {
    '/api/profile': () => Response.json(profile),
    '/api/experience': experience,
    '/api/projects': projects,
  }
  const fetchStub = vi.fn((url: string) => Promise.resolve(responses[url]()))
  vi.stubGlobal('fetch', fetchStub)
  return fetchStub
}

test('lists jobs in API order with dates and highlights', async () => {
  stubApi({ experience: () => Response.json([currentJob, pastJob]) })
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
  stubApi({ experience: () => new Response(null, { status: 500 }) })
  render(<App />)

  expect(await screen.findByText('Experience could not be loaded.')).toBeVisible()
  expect(screen.getByRole('heading', { name: 'Test Person' })).toBeVisible()
})

test('leaves out sections without content', async () => {
  const fetchStub = stubApi({})
  render(<App />)

  await screen.findByRole('heading', { name: 'Test Person' })
  await waitFor(() => {
    expect(fetchStub).toHaveBeenCalledWith('/api/experience', expect.anything())
    expect(fetchStub).toHaveBeenCalledWith('/api/projects', expect.anything())
  })
  await act(async () => {}) // let the responses reach the components
  expect(screen.queryByText('Experience')).not.toBeInTheDocument()
  expect(screen.queryByText('Projects')).not.toBeInTheDocument()
})

test('lists projects in API order with technologies and a GitHub link', async () => {
  stubApi({ projects: () => Response.json([project, projectWithoutLink]) })
  render(<App />)

  const section = await screen.findByRole('region', { name: 'Projects' })
  const [first, second] = within(section).getAllByRole('article')

  expect(within(first).getByRole('heading', { name: 'First Project' })).toBeVisible()
  expect(first).toHaveTextContent('What it does')
  expect(within(first).getAllByRole('listitem').map((item) => item.textContent)).toEqual(['Java', 'React'])
  expect(within(first).getByRole('link', { name: 'First Project on GitHub' })).toHaveAttribute(
    'href',
    'https://github.com/example/first',
  )
  expect(within(second).getByRole('heading', { name: 'Second Project' })).toBeVisible()
  expect(within(second).queryByRole('link')).not.toBeInTheDocument()
})

test('keeps the other sections visible when projects fail to load', async () => {
  vi.spyOn(console, 'error').mockImplementation(() => {})
  stubApi({
    experience: () => Response.json([pastJob]),
    projects: () => new Response(null, { status: 500 }),
  })
  render(<App />)

  expect(await screen.findByText('Projects could not be loaded.')).toBeVisible()
  expect(await screen.findByRole('region', { name: 'Experience' })).toBeVisible()
  expect(screen.getByRole('heading', { name: 'Test Person' })).toBeVisible()
})
