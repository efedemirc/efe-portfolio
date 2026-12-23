import { expect, test } from 'vitest'
import { absoluteMetaTags } from '../siteMeta'

test('adds the absolute addresses that link previews need', () => {
  const tags = absoluteMetaTags('https://example.com')

  expect(tags.map((tag) => tag.attrs)).toEqual([
    { rel: 'canonical', href: 'https://example.com/' },
    { property: 'og:url', content: 'https://example.com/' },
    { property: 'og:image', content: 'https://example.com/preview.png' },
    { property: 'og:image:width', content: '1200' },
    { property: 'og:image:height', content: '630' },
    { property: 'og:image:alt', content: 'Efe Demir Civelek, Full Stack Developer' },
    { name: 'twitter:card', content: 'summary_large_image' },
  ])
})

test('adds nothing while the address is unknown', () => {
  expect(absoluteMetaTags(undefined)).toEqual([])
  expect(absoluteMetaTags('')).toEqual([])
})

test('stops the build when the address is not a web address', () => {
  expect(() => absoluteMetaTags('example.com')).toThrow('SITE_URL')
  expect(() => absoluteMetaTags('localhost:3000')).toThrow('SITE_URL')
})
