import type { HtmlTagDescriptor, Plugin } from 'vite'

/** Link previews need absolute addresses, and only the deployment knows the address of the site. */
export function absoluteMetaTags(siteUrl: string | undefined): HtmlTagDescriptor[] {
  if (!siteUrl) {
    return []
  }
  if (!/^https?:\/\//.test(siteUrl)) {
    throw new Error('SITE_URL must start with https:// or http://')
  }
  const home = new URL('/', siteUrl).href
  const property = (name: string, content: string): HtmlTagDescriptor => ({
    tag: 'meta',
    attrs: { property: name, content },
    injectTo: 'head',
  })

  return [
    { tag: 'link', attrs: { rel: 'canonical', href: home }, injectTo: 'head' },
    property('og:url', home),
    property('og:image', new URL('/preview.png', siteUrl).href),
    property('og:image:width', '1200'),
    property('og:image:height', '630'),
    property('og:image:alt', 'Efe Demir Civelek, Full Stack Developer'),
    { tag: 'meta', attrs: { name: 'twitter:card', content: 'summary_large_image' }, injectTo: 'head' },
  ]
}

export function siteMeta(siteUrl: string | undefined): Plugin {
  return { name: 'site-meta', transformIndexHtml: () => absoluteMetaTags(siteUrl) }
}
