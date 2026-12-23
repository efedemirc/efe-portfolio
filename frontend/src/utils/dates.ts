// A date without a time is parsed as midnight UTC, so it must also be formatted in UTC.
// Otherwise visitors west of UTC would see the previous month for the first of a month.
const monthYear = new Intl.DateTimeFormat('en-US', {
  month: 'short',
  year: 'numeric',
  timeZone: 'UTC',
})

export function formatMonthYear(isoDate: string): string {
  return monthYear.format(new Date(isoDate))
}

/** No end date means that it is still going on. */
export function formatPeriod(startDate: string, endDate: string | null): string {
  return `${formatMonthYear(startDate)} - ${endDate ? formatMonthYear(endDate) : 'Present'}`
}
