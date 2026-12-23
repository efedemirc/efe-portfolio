import type { Profile } from '../api/profile'

export default function ContactSection({ profile }: { profile: Profile }) {
  const { email, githubUrl, linkedinUrl } = profile

  if (!email && !githubUrl && !linkedinUrl) {
    return null
  }

  return (
    <section aria-labelledby="contact-heading">
      <h2 id="contact-heading">Contact</h2>
      {/* The address is written out because a mailto link does nothing without a mail app. */}
      {email && (
        <p className="contact-email">
          <a href={`mailto:${email}`}>{email}</a>
        </p>
      )}
      {(githubUrl || linkedinUrl) && (
        <dl className="contact-profiles">
          {githubUrl && <ProfileLink label="GitHub" url={githubUrl} />}
          {linkedinUrl && <ProfileLink label="LinkedIn" url={linkedinUrl} />}
        </dl>
      )}
    </section>
  )
}

function ProfileLink({ label, url }: { label: string; url: string }) {
  return (
    <div>
      <dt>{label}</dt>
      <dd>
        <a href={url} target="_blank" rel="noreferrer">
          {readableUrl(url)}
        </a>
      </dd>
    </div>
  )
}

/** https://www.example.com/me/ becomes example.com/me */
function readableUrl(url: string): string {
  return url.replace(/^https?:\/\/(www\.)?/, '').replace(/\/$/, '')
}
