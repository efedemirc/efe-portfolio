import { render, screen, within } from '@testing-library/react'
import { expect, test } from 'vitest'
import type { Profile } from '../api/profile'
import ContactSection from './ContactSection'

const profile: Profile = {
  fullName: 'Test Person',
  headline: 'Developer',
  summary: 'Summary text',
  location: null,
  email: 'person@example.com',
  githubUrl: 'https://github.com/person',
  linkedinUrl: 'https://www.linkedin.com/in/person/',
}

test('shows the email address itself as a mailto link', () => {
  render(<ContactSection profile={profile} />)

  const section = screen.getByRole('region', { name: 'Contact' })
  expect(within(section).getByRole('link', { name: 'person@example.com' })).toHaveAttribute(
    'href',
    'mailto:person@example.com',
  )
})

test('shows readable profile addresses and keeps the full link targets', () => {
  render(<ContactSection profile={profile} />)

  expect(screen.getByText('GitHub')).toBeVisible()
  expect(screen.getByRole('link', { name: 'github.com/person' })).toHaveAttribute(
    'href',
    'https://github.com/person',
  )
  expect(screen.getByText('LinkedIn')).toBeVisible()
  expect(screen.getByRole('link', { name: 'linkedin.com/in/person' })).toHaveAttribute(
    'href',
    'https://www.linkedin.com/in/person/',
  )
})

test('leaves out what is missing', () => {
  render(<ContactSection profile={{ ...profile, email: null, linkedinUrl: null }} />)

  expect(screen.getAllByRole('link')).toHaveLength(1)
  expect(screen.getByRole('link', { name: 'github.com/person' })).toBeVisible()
  expect(screen.queryByText('LinkedIn')).not.toBeInTheDocument()
})

test('renders nothing without any contact details', () => {
  const { container } = render(
    <ContactSection profile={{ ...profile, email: null, githubUrl: null, linkedinUrl: null }} />,
  )

  expect(container).toBeEmptyDOMElement()
})
