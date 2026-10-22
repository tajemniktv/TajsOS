/* Browser-only study, deliberately isolated from production KMP and persistence. */
(() => {
  'use strict';
  const $ = (selector, root = document) => root.querySelector(selector);
  const esc = value => String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const icons = {
    logo: '<path d="M5 6h14M12 6v13M5 12h5"/>',
    home: '<rect x="3" y="3" width="7" height="7" rx="2"/><rect x="14" y="3" width="7" height="7" rx="2"/><rect x="3" y="14" width="7" height="7" rx="2"/><rect x="14" y="14" width="7" height="7" rx="2"/>',
    work: '<rect x="3" y="7" width="18" height="14" rx="3"/><path d="M8 7V4h8v3M3 12c6 4 12 4 18 0M12 12v4"/>',
    health: '<path d="M20 5c-3-3-6-1-8 1-2-2-5-4-8-1-4 4 1 9 8 15 7-6 12-11 8-15Z"/>',
    finance: '<rect x="3" y="5" width="18" height="15" rx="3"/><path d="M3 9h18M15 15h3"/>',
    people: '<circle cx="9" cy="7" r="3"/><path d="M3 21v-3a6 6 0 0 1 12 0v3M16 4a3 3 0 0 1 0 6M18 14c3 0 3 4 3 7"/>',
    book: '<path d="M12 5v16M3 3c4-1 6 0 9 2 3-2 5-3 9-2v16c-4-1-6 0-9 2-3-2-5-3-9-2Z"/>',
    task: '<rect x="3" y="3" width="18" height="18" rx="4"/><path d="m7 12 3 3 7-7"/>',
    project: '<path d="M3 6h6l2 3h10v11H3Z"/>',
    note: '<path d="M5 3h10l4 4v14H5ZM14 3v5h5M8 12h8M8 16h6"/>',
    record: '<path d="M4 20h16M6 15V9M12 15V3M18 15v-5"/>',
    inbox: '<path d="M3 13 6 4h12l3 9v7H3ZM3 13h5l2 3h4l2-3h5"/>',
    search: '<circle cx="10" cy="10" r="6"/><path d="m15 15 6 6"/>',
    plus: '<path d="M12 5v14M5 12h14"/>',
    chevron: '<path d="m9 5 7 7-7 7"/>',
    close: '<path d="m6 6 12 12M6 18 18 6"/>',
    menu: '<path d="M4 6h16M4 12h16M4 18h16"/>',
    arrow: '<path d="M19 12H5m7-7-7 7 7 7"/>',
    check: '<path d="m5 12 4 4L19 6"/>'
  };
  const icon = (name, cls = '') => `<svg class="${cls}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.65" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${icons[name] || icons.note}</svg>`;
  const titles = {atlas: 'Life atlas', journal: 'Personal journal', workspace: 'Connected workspace'};
  const storeKey = 'tajsos-ux-study-v1';
  let saved;
  try { saved = JSON.parse(sessionStorage.getItem(storeKey)); } catch { /* No storage is required to view the study. */ }
  let items = saved?.items || structuredClone(STUDY.items);
  let draft = saved?.draft || {text:'',kind:'inbox',area:'',error:''};
  let concept = 'atlas';
  let route = 'home';
  let query = '';
  let collectionFilter = 'all';
  let failNextSave = false;
  let saving = false;
  let activeItemId = null;
  let editDraft = null;
  let detailReturnFocus = null;
  let toastTimeout;
  const persist = () => { try { sessionStorage.setItem(storeKey, JSON.stringify({items,draft})); } catch { /* Study remains usable in memory. */ } };
  const itemById = id => items.find(item => item.id === id);
  const areaById = id => STUDY.areas.find(area => area.id === id);
  const capitalize = value => value.charAt(0).toUpperCase() + value.slice(1);
  const isOverdue = item => item.due && item.due < STUDY.date && !item.done;
  const kindName = kind => ({task:'Task',note:'Note',record:'Record',project:'Project',inbox:'Inbox entry'})[kind] || kind;
  const dueLabel = item => {
    if (!item.due) return '';
    const days = {'2026-10-21':'Yesterday','2026-10-22':'Today','2026-10-23':'Tomorrow','2026-10-24':'Sat, 24 Oct','2026-10-28':'Wed, 28 Oct'};
    return `${days[item.due] || item.due}${item.time ? `, ${item.time}` : ''}`;
  };
  function feedback(message) {
    $('#toast').textContent = message;
    $('#toast').classList.add('visible');
    clearTimeout(toastTimeout);
    toastTimeout = setTimeout(() => $('#toast').classList.remove('visible'), 3500);
  }
  function navButton(destination, label, glyph, extra='') {
    return `<button class="nav-button ${route === destination ? 'active' : ''}" data-route="${destination}" ${route === destination ? 'aria-current="page"' : ''}>${icon(glyph)}<span>${label}</span>${extra}</button>`;
  }
  function brand() { return `<div class="brand"><span class="brand-mark">${icon('logo')}</span>TajsOS</div>`; }
  function sidebar() {
    return `<aside class="sidebar" id="navigation">${brand()}<nav class="side-nav" aria-label="Main navigation">${navButton('home','Overview','home')}${navButton('tasks','Commitments','task')}${navButton('notes','Knowledge','book')}${navButton('inbox','Inbox','inbox')}</nav><div><p class="side-label">Life areas</p><nav class="area-nav" aria-label="Life areas">${STUDY.areas.map(a => `<button class="nav-button ${route === `area/${a.id}` ? 'active' : ''}" data-route="area/${a.id}" ${route === `area/${a.id}` ? 'aria-current="page"' : ''}><span class="area-dot" style="--area:${a.color}"></span>${a.name}</button>`).join('')}</nav></div><div class="sidebar-bottom"><span class="avatar">O</span><span>My space<small>Local profile</small></span></div></aside>`;
  }
  function topbar() {
    const routeName = route.startsWith('area/') ? areaById(route.split('/')[1])?.name : ({home:'My space',tasks:'Commitments',notes:'Knowledge',inbox:'Inbox',search:'Search'}[route]);
    return `<header class="topbar"><button class="icon-button mobile-menu" data-action="menu" aria-label="Open navigation" aria-expanded="false" aria-controls="navigation">${icon('menu')}</button>${concept === 'journal' ? `${brand()}<nav class="journal-nav" aria-label="Main navigation">${['home','tasks','notes','inbox'].map(r => `<button class="${route === r ? 'active' : ''}" data-route="${r}">${({home:'Overview',tasks:'Commitments',notes:'Knowledge',inbox:'Inbox'})[r]}</button>`).join('')}</nav>` : `<span class="breadcrumb">${esc(routeName || 'My space')}</span>`}<div class="top-actions"><button class="search-trigger" data-route="search" aria-label="Search your space">${icon('search')}<span>Find anything</span><kbd>Ctrl K</kbd></button><button class="primary" data-action="capture">${icon('plus')}Capture</button></div></header>`;
  }
  function mobileNav() {
    return `<nav class="mobile-bottom" aria-label="Mobile navigation">${[['home','Overview','home'],['tasks','Plan','task'],['notes','Notes','book'],['inbox','Inbox','inbox']].map(([r,label,glyph])=>`<button data-route="${r}" class="${route===r?'active':''}" ${route===r?'aria-current="page"':''}>${icon(glyph)}${label}</button>`).join('')}</nav>`;
  }
  function pageHeading(title, subtitle='', action='') {
    return `<div class="page-heading"><div><div class="page-date">${STUDY.dateLabel}</div><h1>${title}</h1>${subtitle?`<p>${subtitle}</p>`:''}</div>${action}</div>`;
  }
  function row(item) {
    if (!item) return '';
    const metadata = [kindName(item.kind), item.done ? 'Completed' : item.due ? `${isOverdue(item)?'Overdue · ':''}${dueLabel(item)}` : item.observed || `Updated ${item.updated}`];
    return `<button class="record-row ${item.done?'done':''}" data-open="${esc(item.id)}" aria-label="Open ${esc(item.title)}">${icon(item.done?'check':item.kind,'row-icon')}<span class="row-text"><strong>${esc(item.title)}</strong><small class="${isOverdue(item)?'overdue':''}">${esc(metadata.join(' · '))}</small></span>${icon('chevron','chevron')}</button>`;
  }
  function timeline() {
    const upcoming = items.filter(i => i.due && !i.done).sort((a,b) => a.due.localeCompare(b.due)).slice(0,3);
    return `<div class="timeline">${upcoming.map(i => `<button class="timeline-item" data-open="${esc(i.id)}"><small class="${isOverdue(i)?'overdue':''}">${isOverdue(i)?'Overdue · ':''}${esc(dueLabel(i))}</small><strong>${esc(i.title)}</strong></button>`).join('')}</div>`;
  }
  function changes() {
    return STUDY.changes.map(change => `<button class="change-row" data-open="${change.id}"><time>${change.date}</time><span>${change.text}</span></button>`).join('');
  }
  function areaSummary(area) {
    if (area.id === 'finances' && itemById('insurance').done) return {state:'The renewal decision is complete',detail:'The renewal task was completed. Spending and account balances are not connected.',updated:'Updated just now'};
    if (area.id === 'work' && itemById('review').done) return {state:'The prototype review is complete',detail:'Website refresh is still in progress. Review notes and the project remain connected.',updated:'Updated just now'};
    return area;
  }
  function atlasHome() {
    return `${pageHeading('Life overview','The latest picture across your life areas.')}<div class="overview-layout"><div><div class="section-head"><h2>Around your life</h2><span class="small muted">5 areas</span></div><div class="area-ledger">${STUDY.areas.map(a=>{const s=areaSummary(a);return `<button class="area-entry ${a.id==='learning'?'unknown':''}" data-route="area/${a.id}" aria-label="Open ${a.name}"><span class="area-symbol" style="--area:${a.color}">${icon(a.icon)}</span><span><span class="area-heading"><strong>${a.name}</strong><small>${s.updated}</small></span><span class="area-state">${s.state}</span></span>${icon('chevron','chevron')}</button>`;}).join('')}</div><section class="recent-changes"><div class="section-head"><h2>What changed</h2></div>${changes()}</section></div><aside class="overview-aside"><section class="aside-section"><div class="section-head"><h2>On the horizon</h2></div>${timeline()}<button class="quiet" data-route="tasks">All commitments</button></section><section class="aside-section"><div class="section-head"><h2>Recent note</h2></div>${row(itemById('research'))}</section><p class="coverage">This view reflects what you have recorded. An area with no recent update is not an assessment of how it is going.</p></aside></div>`;
  }
  function journalHome() {
    const reviewDone=itemById('review').done, insuranceDone=itemById('insurance').done;
    return `${pageHeading('Your life, lately')}<div class="journal-overview"><div><p class="journal-intro">${reviewDone?'The website review is complete.':'A project is ready for feedback.'} ${insuranceDone?'The renewal decision is made.':'A renewal needs a decision.'} Saturday has time set aside for a friend.</p><section class="journal-passage"><h2>Work is taking shape</h2><p><button class="inline-link" data-open="website">Website refresh</button> ${reviewDone?'has a completed review.':'has reached its first review.'} ${reviewDone?'Keep the outcome with the project.':'Your next step is to <button class="inline-link" data-open="review">review the prototype tomorrow at 10:00</button>.'} The <button class="inline-link" data-open="research">research notes</button> are ready alongside it.</p><small>Work & craft · Updated today</small></section><section class="journal-passage"><h2>Health has a recent observation</h2><p>Your <button class="inline-link" data-open="checkin">Tuesday check-in</button> recorded energy at 3 of 5. There is no observation for today. A <button class="inline-link" data-open="dentist">dental check-up</button> is booked for 28 October.</p><button class="quiet" data-route="area/health">Open Health</button></section><section class="journal-passage"><h2>${insuranceDone?'The renewal decision is made':'One money decision is waiting'}</h2><p>${insuranceDone?'The <button class="inline-link" data-open="insurance">insurance renewal task</button> is complete.':'The <button class="inline-link" data-open="insurance">home insurance renewal</button> was due yesterday.'} Your <button class="inline-link" data-open="budget">October money review</button> holds the context. No balances or spending totals are recorded.</p><small>Finances · ${insuranceDone?'Updated just now':'Updated yesterday'}</small></section><section class="journal-passage"><h2>There is time for people</h2><p><button class="inline-link" data-open="lunch">Lunch with Marta</button> is planned for Saturday at 13:00. <button class="inline-link" data-open="alex">Sending Alex the photos</button> is ${itemById('alex').done?'complete':'still on your list'}.</p><small>People · Updated 19 Oct</small></section><section class="journal-passage"><h2>Learning is an open page</h2><p>A <button class="inline-link" data-open="reading">reading list</button> is saved, but there is not enough information to describe current progress.</p><button class="quiet" data-route="area/learning">Open Learning</button></section></div><aside class="journal-aside"><h2>Coming into view</h2>${timeline()}<button class="quiet" data-route="tasks">All commitments</button><section class="recent-changes"><div class="section-head"><h2>Recent pages</h2></div>${changes()}</section><p class="coverage">These passages describe your recorded information. They do not score your wellbeing or fill in missing facts.</p></aside></div>`;
  }
  function workspaceHome() {
    return `${pageHeading('Your space','Life areas, current work and the context behind them.')}<div class="workspace-overview"><div><div class="section-head"><h2>Life areas</h2><span class="small muted">Latest recorded state</span></div><div class="workspace-table"><div class="workspace-table-head"><span>Area</span><span>Current picture</span><span>Last update</span></div>${STUDY.areas.map(a=>{const s=areaSummary(a);return `<button class="workspace-area" data-route="area/${a.id}" aria-label="Open ${a.name}"><strong><span class="area-dot" style="--area:${a.color}"></span>${a.name}</strong><span>${s.state}</span><small>${s.updated.replace('Updated ','').replace('Last check-in ','')}</small></button>`;}).join('')}</div><section class="workspace-project"><div class="section-head"><h2>Continue with context</h2><button class="quiet" data-route="notes">All knowledge</button></div>${['website','research','budget'].map(id=>row(itemById(id))).join('')}</section><section class="recent-changes"><div class="section-head"><h2>Recent changes</h2></div>${changes()}</section></div><aside class="workspace-preview"><div><div class="preview-label">Project context</div><h2>Website refresh</h2><p>The first prototype is ready. Gather feedback before choosing the final navigation.</p><button class="secondary" data-open="website">Open project</button></div><div><div class="section-head"><h2>Next commitments</h2></div>${timeline()}</div><p class="coverage">Unknown and stale information stay visible. Item counts are not a measure of how your life is going.</p></aside></div>`;
  }
  function domainView(id) {
    const area=areaById(id); if(!area) return atlasHome();
    const summary=areaSummary(area);
    const areaItems=items.filter(i=>i.area===id);
    const tasks=areaItems.filter(i=>i.kind==='task');
    const records=areaItems.filter(i=>i.kind!=='task');
    return `${pageHeading(area.name,'One place for commitments, observations and context.',`<button class="secondary" data-action="capture" data-area="${id}">${icon('plus')}Add to ${area.name}</button>`)}<section class="domain-summary" style="--area:${area.color}"><small>${summary.updated}</small><h2>${summary.state}</h2><p>${summary.detail}</p></section><div class="domain-content"><div><section class="collection-section"><div class="section-head"><h2>Commitments</h2><span class="small muted">${tasks.filter(i=>!i.done).length} open</span></div>${tasks.length?tasks.map(row).join(''):`<div class="empty"><h3>No commitments recorded</h3><p>Add a next step when you have one. An empty list does not mean this area needs attention.</p><button class="secondary" data-action="capture" data-area="${id}" data-kind="task">Add a commitment</button></div>`}</section><section class="collection-section"><div class="section-head"><h2>Notes & records</h2><span class="small muted">${records.length} items</span></div>${records.length?records.map(row).join(''):`<div class="empty"><h3>Keep the context here</h3><p>Add a note or observation to this area.</p><button class="secondary" data-action="capture" data-area="${id}" data-kind="note">Add a note</button></div>`}</section></div><aside><div class="section-head"><h2>About this picture</h2></div><p class="quiet-note">${id==='health'?'The latest observation is from 20 October. It describes that moment, not your health today.':id==='finances'?'This area contains reminders and notes. No account, income or spending data is connected.':id==='learning'?'Only a reading list is recorded. No current progress or commitment has been inferred.':'This summary comes from linked items and their recorded updates.'}</p><div class="recent-changes"><h3>Other areas</h3>${STUDY.areas.filter(a=>a.id!==id).map(a=>`<button class="nav-button" data-route="area/${a.id}"><span class="area-dot" style="--area:${a.color}"></span>${a.name}</button>`).join('')}</div><button class="quiet" data-route="home">${icon('arrow')}Back to overview</button></aside></div>`;
  }
  function collectionView(kind) {
    const name={tasks:'Commitments',notes:'Knowledge',inbox:'Inbox'}[kind];
    const description={tasks:'Intention and deadlines are shown separately.',notes:'Notes, observations and projects, connected to their life areas.',inbox:'Capture first. Give it a place when you are ready.'}[kind];
    let list=items.filter(i=>kind==='tasks'?i.kind==='task':kind==='inbox'?i.kind==='inbox':['note','record','project'].includes(i.kind));
    let filters='';
    if(kind==='tasks') {
      const options=[['all','All'],['chosen','Chosen for today'],['due','Due today'],['overdue','Overdue']];
      filters=`<div class="filter-tabs" aria-label="Commitment filter">${options.map(([id,label])=>`<button data-filter="${id}" aria-pressed="${collectionFilter===id}">${label}</button>`).join('')}</div>`;
      if(collectionFilter==='chosen') list=list.filter(i=>i.chosen&&!i.done);
      if(collectionFilter==='due') list=list.filter(i=>i.due===STUDY.date&&!i.done);
      if(collectionFilter==='overdue') list=list.filter(isOverdue);
    }
    return `${pageHeading(name,description)}${filters}${list.length?`<div class="item-list">${list.map(row).join('')}</div>`:`<div class="empty"><h2>${kind==='inbox'?'Nothing waiting in your Inbox':'No items in this view'}</h2><p>${kind==='inbox'?'Save a thought here without deciding where it belongs.':'Your other commitments remain available in All.'}</p><button class="primary" ${kind==='inbox'?'data-action="capture"':'data-filter="all"'}>${kind==='inbox'?'Capture a thought':'Show all commitments'}</button></div>`}`;
  }
  function searchResults() {
    const term=query.trim().toLowerCase();
    const matches=term?items.filter(i=>`${i.title} ${i.body} ${areaById(i.area)?.name||''}`.toLowerCase().includes(term)):items.slice(0,5);
    return `<p class="search-meta" role="status">${term?`${matches.length} ${matches.length===1?'result':'results'}`:'Start typing, or open a recent item.'}</p>${matches.length?matches.map(row).join(''):`<div class="empty"><h2>No results for “${esc(query)}”</h2><p>Try a title, a word from a note, or a life area.</p><button class="secondary" data-action="clear-search">Clear search</button></div>`}`;
  }
  function searchView() {
    return `${pageHeading('Find anything','Search titles, notes and life areas.')}<label for="search-query" class="small muted">Search your space</label><input id="search-query" class="search-field" type="search" value="${esc(query)}" placeholder="Try “insurance” or “Health”" autocomplete="off"><div id="search-results">${searchResults()}</div>`;
  }
  function render(focus=false) {
    document.body.dataset.concept=concept;
    document.title=`TajsOS — ${titles[concept]} · Design study`;
    document.querySelectorAll('[data-concept]').forEach(el=>{if(el.tagName==='BUTTON')el.setAttribute('aria-pressed',String(el.dataset.concept===concept));});
    const content=route==='home'?({atlas:atlasHome,journal:journalHome,workspace:workspaceHome})[concept]():route.startsWith('area/')?domainView(route.split('/')[1]):route==='search'?searchView():collectionView(route);
    $('#app').innerHTML=`<div class="shell">${sidebar()}<div class="main-shell">${topbar()}<main class="main" id="main" tabindex="-1">${content}</main></div></div>${mobileNav()}`;
    if(focus) { if(route==='search')$('#search-query').focus(); else $('#main').focus({preventScroll:true}); }
  }
  function navigate(destination, nextConcept=concept) {
    if(!['home','tasks','notes','inbox','search',...STUDY.areas.map(a=>`area/${a.id}`)].includes(destination)) destination='home';
    const hash=`#${nextConcept}/${destination}`;
    if(location.hash===hash)render(true);else location.hash=hash;
  }
  function syncRoute() {
    const [candidate,...parts]=location.hash.slice(1).split('/');
    concept=titles[candidate]?candidate:'atlas';
    route=parts.join('/')||'home';
    if(!['home','tasks','notes','inbox','search',...STUDY.areas.map(a=>`area/${a.id}`)].includes(route))route='home';
    render(true);
    window.scrollTo({top:0,behavior:'instant'});
  }
  function openCapture(area='',kind='') {
    if(area)draft.area=area;if(kind)draft.kind=kind;
    renderCapture();$('#capture').showModal();$('#capture-text').focus();
  }
  function renderCapture() {
    $('#capture').innerHTML=`<div class="dialog-heading"><h2 id="capture-title">Capture a thought</h2><button class="icon-button" data-action="close-capture" aria-label="Close capture" ${saving?'disabled':''}>${icon('close')}</button></div><form class="dialog-body" id="capture-form"><label for="capture-text">What would you like to keep?</label><textarea id="capture-text" class="capture-text" placeholder="A thought, a note, a next step…" required ${saving?'disabled':''}>${esc(draft.text)}</textarea><details ${draft.kind!=='inbox'||draft.area?'open':''}><summary>Add details</summary><div class="form-grid"><div><label for="capture-kind">Save as</label><select id="capture-kind" ${saving?'disabled':''}>${['inbox','task','note','record','project'].map(k=>`<option value="${k}" ${draft.kind===k?'selected':''}>${kindName(k)}</option>`).join('')}</select></div><div><label for="capture-area">Life area</label><select id="capture-area" ${saving?'disabled':''}><option value="">Choose later</option>${STUDY.areas.map(a=>`<option value="${a.id}" ${draft.area===a.id?'selected':''}>${a.name}</option>`).join('')}</select></div></div></details>${draft.error?`<div class="save-error" role="alert">${esc(draft.error)}</div>`:''}<p class="draft-note">${draft.text?'Your draft is kept if you close this window.':'You can organize it later.'}</p><div class="dialog-actions"><button type="button" class="secondary" data-action="close-capture" ${saving?'disabled':''}>Keep draft & close</button><button type="submit" class="primary" ${saving?'disabled':''}>${saving?'Saving…':draft.error?'Retry save':draft.kind==='inbox'?'Save to Inbox':`Save ${kindName(draft.kind).toLowerCase()}`}</button></div></form>`;
  }
  async function submitCapture() {
    if(saving||!draft.text.trim())return;
    saving=true;draft.error='';renderCapture();
    await new Promise(resolve=>setTimeout(resolve,350));
    if(failNextSave){failNextSave=false;saving=false;draft.error='Could not save. Your text is still here. Try again.';persist();renderCapture();$('#capture-text').focus();return;}
    const id=`capture-${Date.now()}-${Math.random().toString(36).slice(2,7)}`;
    items.unshift({id,kind:draft.kind,title:draft.text.trim().split('\n')[0],body:draft.text.trim(),area:draft.area,updated:'just now',related:[]});
    draft={text:'',kind:'inbox',area:'',error:''};saving=false;persist();$('#capture').close();render();feedback('Saved. Available in search and its collection.');
  }
  function closeCapture(){if(saving)return;persist();$('#capture').close();}
  function openItem(id) {
    const item=itemById(id);if(!item)return;
    if(!$('#item-detail').open)detailReturnFocus=document.activeElement;
    activeItemId=id;editDraft=null;renderDetail();
    if(!$('#item-detail').open)$('#item-detail').showModal();
    $('#detail-title').focus({preventScroll:true});
  }
  function renderDetail() {
    const item=itemById(activeItemId);if(!item)return;
    const area=areaById(item.area);
    $('#item-detail').innerHTML=`<div class="dialog-heading"><span class="item-kind">${icon(item.kind)}${kindName(item.kind)}</span><button class="icon-button" data-action="close-detail" aria-label="Close item">${icon('close')}</button></div><div class="dialog-body"><h2 id="detail-title" class="detail-title" tabindex="-1">${esc(item.title)}</h2><div class="detail-meta">${area?`<button class="quiet" data-item-area="${area.id}">${esc(area.name)}</button>`:'<span>No area assigned</span>'}<span>${item.observed?`Observed ${item.observed}`:item.due?`${isOverdue(item)?'Overdue · ':''}${dueLabel(item)}`:`Updated ${item.updated}`}</span>${item.done?'<span>Completed</span>':''}</div>${editDraft?`<form class="edit-form" id="edit-form"><label for="edit-title">Title</label><input id="edit-title" value="${esc(editDraft.title)}" required><label for="edit-body">Content</label><textarea id="edit-body">${esc(editDraft.body)}</textarea><div class="dialog-actions"><button type="button" class="secondary" data-action="cancel-edit">Cancel</button><button type="submit" class="primary">Save changes</button></div></form>`:`<p class="detail-body">${esc(item.body)}</p><div class="detail-footer">${item.kind==='task'?`<button class="primary" data-action="toggle-complete">${icon('check')}${item.done?'Mark incomplete':'Mark complete'}</button><button class="secondary" data-action="toggle-chosen">${item.chosen?'Remove from today':'Choose for today'}</button>`:''}<button class="secondary" data-action="edit-item">Edit ${kindName(item.kind).toLowerCase()}</button>${item.kind==='inbox'?'<button class="secondary" data-action="convert-task">Make a task</button>':''}</div>${item.related?.length?`<section class="related-section"><h3>Connected items</h3>${item.related.map(id=>row(itemById(id))).join('')}</section>`:''}`}</div>`;
  }
  function closeDetail(){editDraft=null;$('#item-detail').close();if(detailReturnFocus?.isConnected)detailReturnFocus.focus();else $('#main').focus({preventScroll:true});}
  function openGuide() {
    $('#guide').innerHTML=`<div class="dialog-heading"><h2 id="guide-title">Compare the concepts</h2><button class="icon-button" data-action="close-guide" aria-label="Close walkthrough">${icon('close')}</button></div><div class="dialog-body guide-content"><p>All three concepts use the same fictional records. Changes last for this browser tab. Nothing is sent to TajsOS or any service.</p><ol><li><strong>Read the state of your life.</strong> Find an area with a recent observation, an overdue commitment, and missing information.</li><li><strong>Follow the evidence.</strong> Open Health, then Tuesday check-in. Open the connected care notes and return.</li><li><strong>Capture and recover.</strong> Enable the simulated failure below. Capture a thought, save, then retry without retyping.</li><li><strong>Find and act.</strong> Search for insurance, open the task, edit it, and mark it complete. Return to the overview to see the changed summary.</li><li><strong>Compare the same content.</strong> Reset the sample before switching concept. Try a narrow window and keyboard navigation.</li></ol><p>Keyboard: Ctrl/Cmd K opens search. Ctrl/Cmd N opens capture. Escape closes a dialog; capture drafts are kept.</p><div class="guide-tools"><label><input type="checkbox" id="fail-next-save" ${failNextSave?'checked':''}>Simulate failure on the next capture save</label><label><input type="checkbox" id="large-text">Enlarge text to 125%</label><button class="secondary" data-action="reset-sample">Reset sample data</button><p>Prototype scope: overview, areas, commitments, knowledge, Inbox, search, capture and item details. Other production workflows are not represented here.</p></div></div>`;
    $('#large-text').checked=document.documentElement.classList.contains('large-text');
    $('#guide').showModal();
  }
  document.addEventListener('click',event=>{
    if(event.target.closest('.skip-link')){event.preventDefault();$('#main').focus();return;}
    const target=event.target.closest('button');if(!target)return;
    if(target.dataset.concept){navigate('home',target.dataset.concept);return;}
    if(target.dataset.route){navigate(target.dataset.route);return;}
    if(target.dataset.open){openItem(target.dataset.open);return;}
    if(target.dataset.itemArea){closeDetail();navigate(`area/${target.dataset.itemArea}`);return;}
    if(target.dataset.filter){collectionFilter=target.dataset.filter;render(true);return;}
    const action=target.dataset.action;
    if(action==='capture')openCapture(target.dataset.area||'',target.dataset.kind||'');
    if(action==='close-capture')closeCapture();
    if(action==='close-detail')closeDetail();
    if(action==='walkthrough')openGuide();
    if(action==='close-guide')$('#guide').close();
    if(action==='menu'){
      const open=$('#navigation').classList.toggle('is-open');target.setAttribute('aria-expanded',String(open));target.setAttribute('aria-label',open?'Close navigation':'Open navigation');
      if(open){const closeButton=document.createElement('button');closeButton.className='secondary menu-close';closeButton.textContent='Close navigation';closeButton.onclick=()=>{$('#navigation').classList.remove('is-open');closeButton.remove();target.setAttribute('aria-expanded','false');target.setAttribute('aria-label','Open navigation');target.focus();};$('#navigation').prepend(closeButton);closeButton.focus();}
    }
    if(action==='clear-search'){query='';$('#search-query').value='';$('#search-results').innerHTML=searchResults();$('#search-query').focus();}
    if(action==='edit-item'){editDraft={title:itemById(activeItemId).title,body:itemById(activeItemId).body};renderDetail();$('#edit-title').focus();}
    if(action==='cancel-edit'){editDraft=null;renderDetail();$('#detail-title').focus();}
    if(['toggle-complete','toggle-chosen','convert-task'].includes(action)){
      const item=itemById(activeItemId);
      if(action==='toggle-complete')item.done=!item.done;
      if(action==='toggle-chosen')item.chosen=!item.chosen;
      if(action==='convert-task')item.kind='task';
      item.updated='just now';persist();render();renderDetail();$('#detail-title').focus();feedback(action==='toggle-complete'?(item.done?'Marked complete.':'Marked incomplete.'):action==='toggle-chosen'?(item.chosen?'Chosen for today.':'Removed from today.'):'Converted to a task. The item identity is unchanged.');
    }
    if(action==='reset-sample'){
      items=structuredClone(STUDY.items);draft={text:'',kind:'inbox',area:'',error:''};query='';collectionFilter='all';failNextSave=false;persist();$('#guide').close();navigate('home');feedback('Sample data reset.');
    }
  });
  document.addEventListener('input',event=>{
    if(event.target.id==='search-query'){query=event.target.value;$('#search-results').innerHTML=searchResults();}
    if(event.target.id==='capture-text'){draft.text=event.target.value;draft.error='';persist();}
    if(event.target.id==='edit-title'&&editDraft)editDraft.title=event.target.value;
    if(event.target.id==='edit-body'&&editDraft)editDraft.body=event.target.value;
  });
  document.addEventListener('change',event=>{
    if(event.target.id==='capture-kind'){draft.kind=event.target.value;persist();const submit=$('#capture-form button[type=submit]');submit.textContent=draft.kind==='inbox'?'Save to Inbox':`Save ${kindName(draft.kind).toLowerCase()}`;}
    if(event.target.id==='capture-area'){draft.area=event.target.value;persist();}
    if(event.target.id==='fail-next-save')failNextSave=event.target.checked;
    if(event.target.id==='large-text')document.documentElement.classList.toggle('large-text',event.target.checked);
  });
  document.addEventListener('submit',event=>{
    if(event.target.id==='capture-form'){event.preventDefault();submitCapture();}
    if(event.target.id==='edit-form'){
      event.preventDefault();if(!editDraft.title.trim())return;
      const item=itemById(activeItemId);item.title=editDraft.title.trim();item.body=editDraft.body;item.updated='just now';editDraft=null;persist();render();renderDetail();$('#detail-title').focus();feedback('Changes saved.');
    }
  });
  document.addEventListener('keydown',event=>{
    if((event.ctrlKey||event.metaKey)&&!event.altKey&&!document.querySelector('dialog[open]')){
      if(event.key.toLowerCase()==='k'){event.preventDefault();navigate('search');}
      if(event.key.toLowerCase()==='n'){event.preventDefault();openCapture();}
    }
    if(event.key==='Escape'&&$('#navigation')?.classList.contains('is-open')){event.preventDefault();$('.menu-close')?.click();}
  });
  $('#capture').addEventListener('cancel',event=>{event.preventDefault();closeCapture();});
  $('#item-detail').addEventListener('cancel',event=>{event.preventDefault();closeDetail();});
  window.addEventListener('hashchange',syncRoute);
  syncRoute();
})();
