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
  profile?: () => Response
  experience?: () => Response
  projects?: () => Response
  skills?: () => Response
  education?: () => Response
  languages?: () => Response
}

const empty = () => Response.json([])

const defaultProfile = () => Response.json(profile)

function stubApi({
  profile = defaultProfile,
  experience = empty,
  projects = empty,
  skills = empty,
  education = empty,
  languages = empty,
}: Api) {
  const responses: Record<string, () => Response> = {
    '/api/profile': profile,
    '/api/experience': experience,
    '/api/projects': projects,
    '/api/skills': skills,
    '/api/education': education,
    '/api/languages': languages,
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
    expect(fetchStub).toHaveBeenCalledWith('/api/skills', expect.anything())
    expect(fetchStub).toHaveBeenCalledWith('/api/education', expect.anything())
    expect(fetchStub).toHaveBeenCalledWith('/api/languages', expect.anything())
  })
  await act(async () => {}) // let the responses reach the components
  expect(screen.queryByText('Experience')).not.toBeInTheDocument()
  expect(screen.queryByText('Projects')).not.toBeInTheDocument()
  expect(screen.queryByText('Skills')).not.toBeInTheDocument()
  expect(screen.queryByText('Education')).not.toBeInTheDocument()
  expect(screen.queryByText('Languages')).not.toBeInTheDocument()
})

test('lists projects in API order with technologies and a GitHub link', async () => {
  stubApi({ projects: () => Response.json([project, projectWithoutLink]) })
  render(<App />)

  const section = await screen.findByRole('region', { name: 'Projects' })
  const [first, second] = within(section).getAllByRole('article')

  expect(within(first).getByRole('heading', { name: 'First Project' })).toBeVisible()
  expect(first).toHaveTextContent('What it does')
  expect(within(first).getAllByRole('listitem').map((item) => item.textContent)).toEqual(['Java', 'React'])
  expect(within(first).getByRole('link', { name: 'View on GitHub: First Project' })).toHaveAttribute(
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

test('lists skills under their category in API order', async () => {
  stubApi({
    skills: () =>
      Response.json([
        { id: 1, name: 'Tools and Testing', skills: ['Git', 'Docker'] },
        { id: 2, name: 'Languages', skills: ['Java'] },
      ]),
  })
  render(<App />)

  const section = await screen.findByRole('region', { name: 'Skills' })
  const headings = within(section).getAllByRole('heading', { level: 3 })
  expect(headings.map((heading) => heading.textContent)).toEqual(['Tools and Testing', 'Languages'])

  const tools = within(section).getByRole('list', { name: 'Tools and Testing' })
  expect(within(tools).getAllByRole('listitem').map((item) => item.textContent)).toEqual(['Git', 'Docker'])
  const languages = within(section).getByRole('list', { name: 'Languages' })
  expect(within(languages).getAllByRole('listitem').map((item) => item.textContent)).toEqual(['Java'])
})

test('keeps the other sections visible when skills fail to load', async () => {
  vi.spyOn(console, 'error').mockImplementation(() => {})
  stubApi({
    projects: () => Response.json([project]),
    skills: () => new Response(null, { status: 500 }),
  })
  render(<App />)

  expect(await screen.findByText('Skills could not be loaded.')).toBeVisible()
  expect(await screen.findByRole('region', { name: 'Projects' })).toBeVisible()
  expect(screen.getByRole('heading', { name: 'Test Person' })).toBeVisible()
})

test('shows degrees with school and dates', async () => {
  stubApi({
    education: () =>
      Response.json([
        {
          id: 1,
          degree: 'B.Sc. Testing',
          institution: 'Test University',
          location: 'Potsdam, Germany',
          startDate: '2023-09-01',
          endDate: '2026-09-30',
        },
        {
          id: 2,
          degree: 'M.Sc. Testing',
          institution: 'Other University',
          location: null,
          startDate: '2026-10-01',
          endDate: null,
        },
      ]),
  })
  render(<App />)

  const section = await screen.findByRole('region', { name: 'Education' })
  expect(within(section).getByRole('heading', { name: 'B.Sc. Testing' })).toBeVisible()
  expect(section).toHaveTextContent('Test University, Potsdam, Germany')
  expect(section).toHaveTextContent('Sep 2023 - Sep 2026')
  expect(section).toHaveTextContent('Oct 2026 - Present')
  expect(within(section).getByText('Other University')).toBeVisible()
})

test('shows spoken languages with their level in API order', async () => {
  stubApi({
    languages: () =>
      Response.json([
        { id: 2, name: 'Turkish', level: 'Native' },
        { id: 1, name: 'English', level: 'C1' },
      ]),
  })
  render(<App />)

  const section = await screen.findByRole('region', { name: 'Languages' })
  expect(within(section).getAllByRole('term').map((term) => term.textContent)).toEqual(['Turkish', 'English'])
  expect(within(section).getAllByRole('definition').map((level) => level.textContent)).toEqual(['Native', 'C1'])
})

test('keeps the page usable when education and languages fail to load', async () => {
  vi.spyOn(console, 'error').mockImplementation(() => {})
  const failed = () => new Response(null, { status: 500 })
  stubApi({ education: failed, languages: failed })
  render(<App />)

  expect(await screen.findByText('Education could not be loaded.')).toBeVisible()
  expect(await screen.findByText('Languages could not be loaded.')).toBeVisible()
  expect(screen.getByRole('heading', { name: 'Test Person' })).toBeVisible()
})

test('offers the CV next to the name', async () => {
  stubApi({})
  render(<App />)

  const header = await screen.findByRole('banner')
  expect(within(header).getByRole('link', { name: 'Download CV (PDF)' })).toHaveAttribute(
    'href',
    '/api/cv.pdf',
  )
})

const degree = {
  id: 1,
  degree: 'B.Sc. Testing',
  institution: 'Test University',
  location: null,
  startDate: '2023-09-01',
  endDate: '2026-09-30',
}

test('starts with a timeline of education and work', async () => {
  const fetchStub = stubApi({
    experience: () => Response.json([pastJob]),
    education: () => Response.json([degree]),
  })
  render(<App />)

  const timeline = await screen.findByRole('list', { name: 'Education and work by date' })
  expect(within(timeline).getAllByRole('listitem').map((item) => item.textContent)).toEqual([
    'B.Sc. Testing, Sep 2023 - Sep 2026',
    'Intern, Old Company, Sep 2025 - Feb 2026',
  ])
  expect(fetchStub.mock.calls.filter(([url]) => url === '/api/experience')).toHaveLength(1)
})

test('waits for the timeline before it shows the page', async () => {
  const fetchStub = stubApi({ projects: () => Response.json([project]) })
  const respond = fetchStub.getMockImplementation()!
  let answer = () => {}
  fetchStub.mockImplementation((url) =>
    url === '/api/education'
      ? new Promise((resolve) => {
          answer = () => resolve(Response.json([degree]))
        })
      : respond(url),
  )
  render(<App />)

  await act(async () => {}) // let the other responses reach the page
  expect(screen.getByText('Loading…')).toBeVisible()

  answer()
  expect(await screen.findByRole('heading', { name: 'Test Person' })).toBeVisible()
})

test('leaves out the timeline when a part of it is missing', async () => {
  vi.spyOn(console, 'error').mockImplementation(() => {})
  stubApi({
    experience: () => Response.json([pastJob]),
    education: () => new Response(null, { status: 500 }),
  })
  render(<App />)

  expect(await screen.findByText('Education could not be loaded.')).toBeVisible()
  expect(screen.queryByRole('list', { name: 'Education and work by date' })).not.toBeInTheDocument()
})

test('ends with the contact details from the profile', async () => {
  stubApi({ profile: () => Response.json({ ...profile, email: 'person@example.com' }) })
  render(<App />)

  const section = await screen.findByRole('region', { name: 'Contact' })
  expect(within(section).getByRole('link', { name: 'person@example.com' })).toBeVisible()
})
