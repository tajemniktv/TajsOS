// Execute through the CUA browser runtime; this module never launches a browser.
// The same locator calls can be adapted to an existing Playwright page by a maintainer.
export async function validateConcept(tab, key, name, verify, screenshot) {
  const ui = tab.playwright;
  const detail = ui.locator('#item-detail');
  const capture = ui.locator('#capture');
  const button = text => ui.getByRole('button', {name:text, exact:true});
  const detailButton = text => detail.getByRole('button', {name:text, exact:true});
  const mainText = () => ui.locator('#main').innerText();
  const check = async (name, condition) => verify(`${key}: ${name}`, await condition);
  const reset = async () => {
    await button('Walkthrough').click();
    await button('Reset sample data').click();
  };
  await button(name).click();
  await reset();
  await button('Open Health').click();
  await ui.getByRole('heading', {name:'Health', exact:true}).waitFor({state:'visible'});
  await check('domain shows observation date', (await mainText()).includes('20 October'));
  await button('Open Tuesday check-in').click();
  await check('summary opens source record', detail.getByRole('heading', {name:'Tuesday check-in', exact:true}).isVisible());
  await screenshot(`${key}-detail`);
  await detailButton('Open Care notes').click();
  await check('related item opens', detail.getByRole('heading', {name:'Care notes', exact:true}).isVisible());
  await detailButton('Close item').click();
  await check('closing detail retains domain', (await tab.url()).endsWith('/area/health'));
  await screenshot(`${key}-health`);
  await button('Walkthrough').click();
  await ui.getByLabel('Simulate failure on the next capture save').check();
  await button('Close walkthrough').click();
  await ui.locator('#main').press('Control+n');
  await check('capture shortcut focuses input', ui.evaluate(() => document.activeElement?.id === 'capture-text'));
  await ui.getByLabel('What would you like to keep?').fill(`A ${key} thought worth keeping`);
  await capture.getByRole('button', {name:'Save to Inbox', exact:true}).click();
  await capture.getByRole('button', {name:'Retry save', exact:true}).waitFor({state:'visible'});
  await check('failed save retains draft', (await ui.evaluate(() => document.querySelector('#capture-text').value)) === `A ${key} thought worth keeping`);
  await screenshot(`${key}-capture-failure`);
  await capture.getByRole('button', {name:'Retry save', exact:true}).click();
  await capture.waitFor({state:'hidden'});
  await ui.locator('#main').press('Control+k');
  await check('search shortcut focuses input', ui.evaluate(() => document.activeElement?.id === 'search-query'));
  await ui.getByRole('searchbox', {name:'Search your space', exact:true}).fill(`A ${key} thought worth keeping`);
  await check('retry creates one searchable item', (await button(`Open A ${key} thought worth keeping`).count()) === 1);
  await button(`Open A ${key} thought worth keeping`).click();
  await detailButton('Make a task').click();
  await check('triage preserves title', detail.getByRole('heading', {name:`A ${key} thought worth keeping`, exact:true}).isVisible());
  await detailButton('Choose for today').click();
  await detailButton('Edit task').click();
  await ui.getByLabel('Title', {exact:true}).fill(`Edited ${key} task`);
  await ui.getByLabel('Content', {exact:true}).fill('A revised note with its context intact.');
  await detailButton('Save changes').click();
  await check('edited title survives', detail.getByRole('heading', {name:`Edited ${key} task`, exact:true}).isVisible());
  await check('edited body survives', detail.getByText('A revised note with its context intact.', {exact:true}).isVisible());
  await detailButton('Mark complete').click();
  await check('completion exposes reversal', detailButton('Mark incomplete').isVisible());
  await detailButton('Mark incomplete').click();
  await check('reversal restores incomplete state', detailButton('Mark complete').isVisible());
  await detailButton('Close item').click();
  await reset();
  await button('Search your space').click();
  await ui.getByRole('searchbox', {name:'Search your space', exact:true}).fill('insurance');
  await button('Open Decide on home insurance renewal').click();
  await detailButton('Mark complete').click();
  await detailButton('Close item').click();
  await button(name).click();
  await check('completion changes overview summary', (await mainText()).includes(key === 'journal' ? 'The renewal decision is made' : 'The renewal decision is complete'));
  await reset();
  await ui.locator('#main').press('Control+n');
  await ui.getByLabel('What would you like to keep?').fill('A draft kept across dismissal');
  await ui.getByLabel('What would you like to keep?').press('Escape');
  await check('Escape closes capture', !(await capture.isVisible()));
  await ui.locator('#main').press('Control+n');
  await check('dismissal preserves draft', (await ui.evaluate(() => document.querySelector('#capture-text').value)) === 'A draft kept across dismissal');
  await ui.getByLabel('What would you like to keep?').press('Escape');
  await button(name).click();
  // Use the content route, not hidden mobile navigation or sidebar duplicates.
  if (key === 'journal') await ui.locator('.journal-nav').getByRole('button', {name:'Commitments', exact:true}).click();
  else await ui.locator('.side-nav').getByRole('button', {name:'Commitments', exact:true}).click();
  await button('Chosen for today').click();
  await check('chosen task can be due tomorrow', button('Open Review the website prototype').isVisible());
  await button('Due today').click();
  await check('due today does not include tomorrow', !(await button('Open Review the website prototype').isVisible()));
  await button('Overdue').click();
  await check('overdue retains renewal task', button('Open Decide on home insurance renewal').isVisible());
  await reset();
  await screenshot(`${key}-home`);
}

export async function inspectLayout(tab) {
  return tab.playwright.evaluate(() => {
    const root=document.documentElement;
    const visible=[...document.querySelectorAll('main button,header button')].filter(el => {
      const rect=el.getBoundingClientRect();
      return rect.width && rect.height && getComputedStyle(el).visibility !== 'hidden';
    });
    return {
      viewport:{width:innerWidth,height:innerHeight},
      horizontalOverflow:root.scrollWidth>innerWidth+1,
      mainFont:getComputedStyle(document.querySelector('main')).fontSize,
      outOfBounds:visible.filter(el=>{const r=el.getBoundingClientRect();return r.left < -1 || r.right > innerWidth+1;}).map(el=>el.textContent.trim()),
      unnamedControls:visible.filter(el=>!el.textContent.trim()&&!el.getAttribute('aria-label')).length,
      title:document.title
    };
  });
}

export async function validateResponsive(tab, viewport, verify, screenshot, layouts) {
  const ui=tab.playwright;
  const concepts=[['atlas','Life atlas'],['journal','Personal journal'],['workspace','Connected workspace']];
  const button=name=>ui.getByRole('button',{name,exact:true});
  const inspect=async(key,surface)=>{
    const result=await inspectLayout(tab);
    layouts.push({concept:key,surface,...result});
    await verify(`${key}: ${surface} stays in bounds`,!result.horizontalOverflow&&result.outOfBounds.length===0&&result.unnamedControls===0);
  };
  await viewport.set({width:1440,height:900});
  for(const [key,name] of concepts){
    await button(name).click();
    await inspect(key,'1440x900 home');
    await screenshot(`${key}-home`);
  }
  await viewport.set({width:360,height:800});
  for(const [key,name] of concepts){
    await button(name).click();
    await inspect(key,'360x800 home');
    await screenshot(`${key}-mobile-home`);
    await button('Open Health').click();
    await ui.getByRole('heading',{name:'Health',exact:true}).waitFor({state:'visible'});
    await inspect(key,'360x800 Health');
    await screenshot(`${key}-mobile-health`);
    await button('Capture').click();
    await ui.getByLabel('What would you like to keep?').fill('A thought from my phone');
    await screenshot(`${key}-mobile-capture`);
    const dialogFits=await ui.locator('#capture').evaluate(el=>{const r=el.getBoundingClientRect();return r.left>=0&&r.right<=innerWidth&&r.top>=0&&r.bottom<=innerHeight;});
    await verify(`${key}: narrow capture fits viewport`,dialogFits);
    await button('Keep draft & close').click();
    await button('Walkthrough').click();
    await ui.getByLabel('Enlarge text to 125%').check();
    await button('Close walkthrough').click();
    await inspect(key,'360x800 Health at 125% text');
    await button('Open navigation').click();
    await verify(`${key}: mobile menu exposes areas`,await ui.locator('#navigation').getByRole('button',{name:'Work & craft',exact:true}).isVisible());
    await ui.locator('#navigation').getByRole('button',{name:'Work & craft',exact:true}).click();
    await ui.getByRole('heading',{name:'Work & craft',exact:true}).waitFor({state:'visible'});
    await inspect(key,'360x800 long area name at 125% text');
    await button('Walkthrough').click();
    await ui.getByLabel('Enlarge text to 125%').uncheck();
    await button('Reset sample data').click();
  }
}
