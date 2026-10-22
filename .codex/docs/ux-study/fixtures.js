/* Synthetic shared fixture. No account, database, telemetry or network connection. */
window.STUDY = Object.freeze({
  date: '2026-10-22',
  dateLabel: 'Thursday, 22 October',
  areas: [
    { id: 'work', name: 'Work & craft', icon: 'work', color: '#247366', updated: 'Updated today', state: 'A prototype ready for review', detail: 'Website refresh has reached its first review. The portfolio case study is also in progress.', ids: ['website', 'portfolio', 'review', 'research'] },
    { id: 'health', name: 'Health', icon: 'health', color: '#467493', updated: 'Last check-in 20 Oct', state: 'One recent check-in', detail: 'Energy was recorded as 3 of 5 on Tuesday. There is no check-in for today.', ids: ['checkin', 'dentist', 'care'] },
    { id: 'finances', name: 'Finances', icon: 'finance', color: '#967341', updated: 'Updated yesterday', state: 'A renewal needs a decision', detail: 'Home insurance renewal is overdue. Spending and account balances are not connected.', ids: ['insurance', 'budget'] },
    { id: 'people', name: 'People', icon: 'people', color: '#8b6380', updated: 'Updated 19 Oct', state: 'Time with people this weekend', detail: 'Lunch with Marta is planned for Saturday. A message to Alex is still open.', ids: ['lunch', 'alex'] },
    { id: 'learning', name: 'Learning', icon: 'book', color: '#737f5b', updated: 'No recent update', state: 'Not enough information yet', detail: 'One reading note is saved. No current learning commitment or progress update is recorded.', ids: ['reading'] }
  ],
  items: [
    { id: 'website', kind: 'project', title: 'Website refresh', area: 'work', updated: '22 Oct', state: 'In progress', body: 'The first prototype is ready. Gather feedback before choosing the final navigation.\n\nNext milestone: review the prototype with Sam.', related: ['review', 'research'] },
    { id: 'portfolio', kind: 'project', title: 'Portfolio case study', area: 'work', updated: '18 Oct', state: 'In progress', body: 'Turn the research into a concise account of the decisions behind the website. No deadline has been set.', related: ['website', 'research'] },
    { id: 'review', kind: 'task', title: 'Review the website prototype', area: 'work', updated: '22 Oct', due: '2026-10-23', time: '10:00', chosen: true, project: 'website', body: 'Review navigation, first impressions and the contact flow with Sam. Capture the decisions in the project.', related: ['website', 'research'] },
    { id: 'research', kind: 'note', title: 'What people need from the website', area: 'work', updated: '21 Oct', body: 'Visitors want to understand the work, see a relevant example, and find a clear way to get in touch.\n\nKeep the navigation predictable and the case studies concise.', related: ['website'] },
    { id: 'checkin', kind: 'record', title: 'Tuesday check-in', area: 'health', updated: '20 Oct', observed: '20 Oct, 19:10', body: 'Energy: 3 of 5\nMood: 4 of 5\nSleep: 7 hours\n\nA quieter afternoon helped. These are self-reported observations, not a current health assessment.', related: ['care'] },
    { id: 'dentist', kind: 'task', title: 'Dental check-up', area: 'health', updated: '20 Oct', due: '2026-10-28', time: '09:30', body: 'Routine appointment. Bring the previous treatment notes.', related: ['care'] },
    { id: 'care', kind: 'note', title: 'Care notes', area: 'health', updated: '18 Oct', body: 'Questions for the next appointment:\n• Ask about the sensitivity on the left side.\n• Confirm the next routine check-up.', related: ['dentist', 'checkin'] },
    { id: 'insurance', kind: 'task', title: 'Decide on home insurance renewal', area: 'finances', updated: '21 Oct', due: '2026-10-21', chosen: false, body: 'Compare the renewal terms with last year and decide whether to renew. The reminder was due yesterday; the policy itself has not been marked expired.', related: ['budget'] },
    { id: 'budget', kind: 'note', title: 'October money review', area: 'finances', updated: '21 Oct', body: 'Review the upcoming insurance renewal and subscription dates.\n\nNo account balances or spending totals have been entered. Do not infer financial wellbeing from task counts.', related: ['insurance'] },
    { id: 'lunch', kind: 'task', title: 'Lunch with Marta', area: 'people', updated: '19 Oct', due: '2026-10-24', time: '13:00', body: 'Meet at the usual café. Check the booking on Friday.', related: [] },
    { id: 'alex', kind: 'task', title: 'Send Alex the photos', area: 'people', updated: '19 Oct', chosen: true, body: 'Choose a few photos from the walk and send them over.', related: [] },
    { id: 'reading', kind: 'note', title: 'Reading list', area: 'learning', updated: '02 Oct', body: 'A place for books and ideas to return to. No reading goal or progress has been recorded yet.', related: [] }
  ],
  changes: [
    { id: 'website', date: 'Today', text: 'Website refresh moved to prototype review', area: 'work' },
    { id: 'budget', date: 'Yesterday', text: 'October money review was updated', area: 'finances' },
    { id: 'checkin', date: 'Tuesday', text: 'Energy, mood and sleep were recorded', area: 'health' }
  ]
});
