import assert from 'node:assert/strict';
import {mkdir} from 'node:fs/promises';
import {fileURLToPath} from 'node:url';
import {createServer} from 'vite';
import {chromium} from 'playwright-core';

const root = fileURLToPath(new URL('../', import.meta.url));
const server = await createServer({root, server: {host: '127.0.0.1', port: 0, open: false}});
const browser = await chromium.launch(process.env.CHROMIUM_PATH ? {executablePath: process.env.CHROMIUM_PATH} : {});
let checks = 0;
// Material Next's Android preview draws the shell in a shadow root: `.sheet` is its surface, and what a sheet
// contains is the screen's own content, slotted as [slot="overlay"].
const SCREENS = ['quick-tools', 'numbers', 'play', 'onboarding', 'settings', 'settings-display', 'settings-theme', 'settings-privacy', 'settings-permissions', 'settings-ads', 'settings-diagnostics', 'settings-advanced', 'settings-about', 'help', 'support'];
const SHEET = 'mnw-android-screen .sheet';
const SHEET_CONTENT = 'mnw-android-screen > [slot="overlay"]';
try {
  await server.listen();
  const base = `http://127.0.0.1:${server.httpServer.address().port}`;
  await mkdir(new URL('../captures/', import.meta.url), {recursive: true});
  for (const width of [360, 1280]) {
    const page = await browser.newPage({viewport: {width, height: 900}});
    const errors = [];
    page.on('pageerror', e => errors.push(e.message));
    await page.goto(base);
    await page.locator('mnw-screen-card').first().waitFor();
    assert.equal(await page.locator('mnw-screen-card').count(), SCREENS.length);
    assert.deepEqual(await page.locator('[data-screen]').evaluateAll(nodes => nodes.map(node => node.dataset.screen)), SCREENS);
    assert.equal(await page.locator('mnw-marketing-shell .catalog-header, mnw-marketing-shell [aria-label="Filter screens"]').count(), 0);
    assert.equal(await page.locator('mnw-device-frame').count(), 0);
    assert.equal(await page.locator('mnw-android-screen').count(), SCREENS.length);
    // A marketing page: no footer, no drawer, no menu button.
    assert.equal(await page.locator('mnw-site-footer, .g-footer').count(), 0);
    const shell = page.locator('mnw-marketing-shell mnw-app-shell');
    assert.equal(await shell.evaluate(el => el.navigationMode), 'none');
    assert.equal(await shell.locator('.drawer').isVisible(), false);
    assert.equal(await shell.locator('.bar > md-icon-button.leading').count(), 0);
    assert.equal(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth + 1), true);
    await page.screenshot({path: fileURLToPath(new URL(`../captures/gallery-${width}.png`, import.meta.url))});
    assert.deepEqual(errors, []);
    await page.close();
    checks++;
  }
  {
    // Opening a screen and going back stays in one page.
    const page = await browser.newPage({viewport: {width: 1280, height: 900}});
    await page.goto(base);
    await page.locator('mnw-screen-card').first().waitFor();
    await page.evaluate(() => { window.__hub = true; });
    const href = await page.locator('mnw-screen-card').first().getAttribute('href');
    assert.match(href, /[?&]id=quick-tools/);
    await page.locator('mnw-screen-card').first().locator('md-filled-button, a').last().click();
    await page.locator('mnw-prototype-layout').waitFor();
    assert.equal(await page.evaluate(() => window.__hub), true);
    await page.locator('mnw-screen-inspector').locator('.back').click();
    await page.locator('mnw-marketing-shell').waitFor();
    assert.equal(await page.evaluate(() => window.__hub && !location.search), true);
    await page.goForward();
    await page.locator('mnw-prototype-layout').waitFor();
    assert.equal(await page.evaluate(() => window.__hub), true);
    await page.close();
    checks++;
  }
  const page = await browser.newPage({viewport: {width: 1280, height: 1000}});
  const errors = [];
  page.on('pageerror', e => errors.push(e.message));
  for (const id of SCREENS) {
    for (const window of ['phone', 'fold', 'desktop']) {
      for (const theme of ['light', 'dark']) {
        await page.goto(`${base}/screen.html?id=${id}&window=${window}&theme=${theme}&frame=device&panel=none`);
        await page.locator('html[data-ready]').waitFor();
        assert.equal(await page.locator('mnw-android-screen').count(), 1);
        const expected = {phone: [430, 957], fold: [852, 883], desktop: [1218, 720]}[window];
        const size = await page.locator('mnw-android-screen').evaluate(el => [el.offsetWidth, el.offsetHeight]);
        assert.deepEqual(size, expected, `${id} ${window} ${theme}`);
        const images = await page.locator('mnw-device-frame img').evaluateAll(async images => {
          await Promise.all(images.map(image => image.decode()));
          return images.every(image => image.naturalWidth > 0);
        });
        assert.equal(images, true);
        checks++;
      }
    }
  }
  // A missing mask hides a dial without causing a page error.
  {
    const checkMask = async (dial, filename) => {
      const mask = await dial.evaluate(el => getComputedStyle(el).maskImage);
      const match = /^url\("(.*)"\)$/.exec(mask);
      assert.ok(match, `Expected a dial mask, got ${mask}`);
      assert.equal(new URL(match[1]).pathname, `/shapes/${filename}`);
      await page.evaluate(async url => {
        const image = new Image();
        image.src = url;
        await image.decode();
      }, match[1]);
    };
    await page.goto(`${base}/screen.html?id=quick-tools&panel=none`);
    const compass = page.getByRole('button', {name: /^Compass,/});
    const bubbleLevel = page.getByRole('button', {name: /^Bubble level,/});
    await checkMask(compass.locator('.qt-live__face'), '8-sided-cookie.svg');
    await checkMask(bubbleLevel.locator('.qt-live__face'), '16-sided-cookie.svg');
    await bubbleLevel.click();
    await page.locator(SHEET_CONTENT).locator('.tk-level').waitFor();
    checks++;
  }
  // Bubble Level: each direction turns level on its own, the vial keeps the card's cookie, and the phone may stand on an edge.
  {
    const show = async (state) => {
      await page.goto(`${base}/screen.html?id=quick-tools&panel=none&state=${encodeURIComponent(JSON.stringify({activeToolId: 'bubble_level', ...state}))}`);
      await page.locator('.tk-level').waitFor();
    };
    const readings = () => page.locator('.tk-level__readings > div > span').allInnerTexts();
    const level = () => page.locator('.tk-level__readings > div, .tk-level__glass').evaluateAll(parts => parts.map(part => part.hasAttribute('data-level')));
    await show({levelRoll: 0.5, levelPitch: 45});
    assert.deepEqual(await readings(), ['0.5°', '45.0°']);
    assert.deepEqual(await level(), [true, false, false, true, false]);
    assert.deepEqual(await page.locator('.tk-level__readings md-icon').allInnerTexts(), ['swap_horiz', 'swap_vert']);
    for (const [unit, texts] of [['Percent', ['0.9%', '100.0%']], ['mm/m', ['9 mm/m', '1000 mm/m']], ['in/ft', ['0.10 in/ft', '12.00 in/ft']]]) {
      await page.getByRole('radio', {name: unit}).check();
      assert.deepEqual(await readings(), texts);
    }
    checks++;
    assert.deepEqual(await page.locator('.tk-level input').evaluateAll(inputs => inputs.map(input => input.type)), Array(4).fill('radio'));
    // The units are one row of connected buttons.
    assert.equal(new Set(await page.locator('.tk-level .tk-group label').evaluateAll(units => units.map(unit => { const box = unit.getBoundingClientRect(); return `${box.top} ${box.height}`; }))).size, 1);
    assert.equal(await page.locator('.tk-level .tk-group label').first().evaluate(unit => unit.offsetHeight), 40);
    assert.match(await page.locator('.tk-level__glasses mask image').getAttribute('href'), /16-sided-cookie\.svg$/);
    await show({levelRoll: 6, levelPitch: 0, levelStanding: true});
    assert.deepEqual(await readings(), ['6.0°', '0.0°']);
    assert.equal(await page.locator('.tk-level__glass[data-standing]').count(), 1);
    checks++;
  }
  // Chance uses Compose range controls and six-sided dice.
  for (const window of ['phone', 'fold', 'desktop']) {
    for (const theme of ['light', 'dark']) {
      await page.goto(`${base}/screen.html?id=play&window=${window}&theme=${theme}&panel=none`);
      await page.locator('.qt-chance').first().waitFor();
      assert.equal(await page.locator('.qt-chance').count(), 3);
      for (const id of ['random_number', 'dice_roll', 'coin_flip']) {
        await page.locator(`[data-tool="${id}"] .qt-live__label`).click();
        await page.locator(SHEET).waitFor();
        const sheet = page.locator(SHEET_CONTENT);
        if (id === 'random_number') {
          await sheet.locator('md-outlined-segmented-button[label="1–2"]').click();
          await sheet.locator('md-filled-button').filter({hasText:'Generate'}).click();
          assert.match(await sheet.locator('.chance-number').innerText(), /^[12]$/);
          await sheet.locator('md-filled-text-field').first().locator('input').fill('3');
          await page.waitForFunction(() => document.querySelector('.chance-body md-filled-button')?.disabled === true);
          assert.equal(await sheet.locator('md-filled-button').filter({hasText:'Generate'}).evaluate(el => el.disabled), true);
          assert.equal(await sheet.locator('[role="alert"]').count(), 1);
        } else {
          assert.equal(await sheet.locator('[aria-label="Die sides"]').count(), 0);
          const action = sheet.locator('md-filled-button');
          await action.click();
          await page.waitForFunction(() => !document.querySelector('.chance-body md-filled-button')?.disabled);
          assert.match(await sheet.locator('[role="img"]').getAttribute('aria-label'), id === 'dice_roll' ? /^Die showing [1-6]$/ : /^(Heads|Tails)$/);
        }
        await sheet.locator('[aria-label="Close"]').click();
        checks++;
      }
    }
  }
  // Direct object taps animate in the widget; the surrounding card opens a stable sheet.
  for (const id of ['dice_roll','coin_flip']) {
    await page.goto(`${base}/screen.html?id=play&panel=none`);
    const card = page.locator(`[data-tool="${id}"]`);
    await card.locator('.qt-chance__play').click();
    assert.equal(await page.locator(SHEET).count(),0);
    await page.waitForFunction(id=>!document.querySelector(`[data-tool="${id}"]`).dataset.tossing,id);
    await card.locator('.qt-live__label').click();
    const surface = page.locator(SHEET);
    await surface.waitFor();
    await page.waitForFunction(()=>document.querySelector('mnw-android-screen').shadowRoot.querySelector('.sheet').getAnimations().every(a=>a.playState==='finished'));
    const sheet = page.locator(SHEET_CONTENT);
    for(let repeat=0;repeat<2;repeat++) {
      const before=await surface.boundingBox();
      await sheet.locator('.chance-body md-filled-button').click();
      const samples=await surface.evaluate(el=>new Promise(resolve=>{
        const host=el.getRootNode().host;
        const heights=[];const sample=()=>{heights.push(el.getBoundingClientRect().height);if(host.querySelector('[data-tossing]'))requestAnimationFrame(sample);else resolve(heights);};sample();
      }));
      assert.ok(samples.every(h=>Math.abs(h-before.height)<1),'sheet height remains stable during motion');
      assert.equal(await sheet.locator('.chance-body [data-tossing]').count(),0);
    }
    checks++;
  }
  {
    const waterPage=await browser.newPage({viewport:{width:1280,height:1100}});
    await waterPage.addInitScript(()=>{window.__audio={started:0,stopped:0,closed:0,frequency:0};window.AudioContext=class{destination={};createOscillator(){const frequency={value:0};return {frequency,connect(){},start(){window.__audio.started++;window.__audio.frequency=frequency.value;},stop(){window.__audio.stopped++;}};}createGain(){return {gain:{value:0},connect(){}};}resume(){return Promise.resolve();}close(){window.__audio.closed++;return Promise.resolve();}};});
    await waterPage.clock.install();
    await waterPage.goto(`${base}/screen.html?id=quick-tools&panel=none`);
    assert.equal(await waterPage.locator('.qt-chance').count(),0);
    await waterPage.locator('[data-tool="water_eject"]').click();
    const action=waterPage.locator('.water-eject md-filled-button');
    assert.equal(await waterPage.evaluate(()=>window.__audio.started),0);
    await action.click();assert.equal(await waterPage.evaluate(()=>window.__audio.frequency),165);
    await action.click();assert.equal(await waterPage.evaluate(()=>window.__audio.closed),1);
    await action.click();await waterPage.clock.fastForward(31000);
    assert.equal(await waterPage.evaluate(()=>window.__audio.closed),2);
    await action.click();await waterPage.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
    await waterPage.waitForFunction(()=>window.__audio.closed===3);
    await waterPage.close();checks++;
  }
  {
    const bellPage = await browser.newPage({viewport: {width: 1280, height: 1100}, reducedMotion: 'reduce'});
    await bellPage.addInitScript(() => {
      window.bellAudio = {opened: 0, closed: 0, strikes: [], stopped: 0};
      const BrowserAudioContext = window.AudioContext;
      window.AudioContext = class extends BrowserAudioContext {
        constructor() {
          super();
          window.bellAudio.opened++;
        }
        createBufferSource() {
          const source = super.createBufferSource();
          const start = source.start.bind(source);
          const stop = source.stop.bind(source);
          source.start = (...args) => {
            window.bellAudio.strikes.push({detune: source.detune.value, duration: source.buffer.duration});
            return start(...args);
          };
          source.stop = (...args) => {
            window.bellAudio.stopped++;
            return stop(...args);
          };
          return source;
        }
        close() {
          window.bellAudio.closed++;
          return super.close();
        }
      };
    });
    await bellPage.clock.install();
    const bellUrl = `${base}/screen.html?id=play`;
    await bellPage.goto(`${base}/screen.html?id=quick-tools&panel=none`);
    await bellPage.locator('[data-tool="water_eject"]').waitFor();
    assert.equal(await bellPage.locator('[data-tool="bell"]').count(), 0);
    await bellPage.goto(`${bellUrl}&panel=none&state=${encodeURIComponent(JSON.stringify({searchQuery: 'bell'}))}`);
    await bellPage.locator('.ws-result[data-tool="bell"]').waitFor();
    assert.equal(await bellPage.locator('.ws-result').count(), 1);
    assert.equal(await bellPage.getByRole('heading', {name: 'Chance'}).count(), 0);
    await bellPage.goto(bellUrl);
    await bellPage.getByRole('heading', {name: 'Toys'}).waitFor();
    await bellPage.locator('[data-tool="bell"]').click();
    const bell = bellPage.locator('.tk-bell');
    const status = bell.locator('.tk-bell__visual').getByRole('status');
    const ringing = bellPage.locator('.tk-bell[data-ringing="true"]');
    const bellHeader = bellPage.locator(SHEET_CONTENT).locator('.tk-sheet-title-row');
    assert.equal(await bellHeader.getByRole('heading', {name: 'Bell'}).count(), 1);
    assert.equal(await bellHeader.locator('.tk-sheet-sub').textContent(), 'Shake your phone to ring the bell.');
    assert.equal(await bellPage.evaluate(() => window.bellAudio.opened), 0);

    const simulate = bellPage.locator('mnw-screen-inspector').getByText('Simulate shake', {exact: true});
    await simulate.click();
    await ringing.waitFor();
    assert.equal(await bell.locator('.tk-bell__face').evaluate(el => el.getAnimations({subtree: true}).length), 0);
    const reducedWave = await bell.locator('.tk-bell__waves').evaluate(el => ({
      animations: el.getAnimations({subtree: true}).length,
      inner: Number(getComputedStyle(el.querySelector('.tk-bell__wave--inner[data-slot="0"]')).opacity),
      outer: Number(getComputedStyle(el.querySelector('.tk-bell__wave--outer[data-slot="0"]')).opacity),
      secondary: Number(getComputedStyle(el.querySelector('.tk-bell__wave--inner[data-slot="1"]')).opacity),
    }));
    assert.deepEqual(reducedWave, {animations: 0, inner: 0.75, outer: 0.45, secondary: 0});
    assert.equal(await status.getAttribute('data-visible'), 'false');
    assert.equal(await status.evaluate(el => getComputedStyle(el).clipPath), 'inset(50%)');
    await bellPage.clock.fastForward(1800);
    await ringing.waitFor({state: 'hidden'});
    assert.equal(await bellPage.evaluate(() => window.bellAudio.closed), 0);

    const ring = bell.getByRole('button', {name: 'Ring bell'});
    await ring.focus();
    await bellPage.keyboard.press('Enter');
    await ringing.waitFor();
    await ring.evaluate(el => {
      for (let tap = 0; tap < 4; tap++) el.click();
    });
    await bellPage.waitForFunction(() => window.bellAudio.strikes.length === 6);
    const audio = await bellPage.evaluate(() => window.bellAudio);
    assert.equal(audio.opened, 1);
    assert.ok(audio.stopped >= 1);
    assert.ok(audio.strikes.every(({duration}) => duration > 1.4 && duration < 1.6));
    assert.deepEqual(audio.strikes.map(({detune}) => detune), [-9, 9, -9, 9, -9, 9]);
    await bellPage.locator(SHEET_CONTENT).getByRole('button', {name: 'Close'}).click();
    await bellPage.waitForFunction(() => window.bellAudio.closed === 1);

    const bellStateUrl = state => `${bellUrl}&panel=none&state=${encodeURIComponent(JSON.stringify({activeToolId: 'bell', ...state}))}`;
    await bellPage.goto(bellStateUrl({bellMotionAvailable: false}));
    await bellHeader.getByText('Shake detection is unavailable on this device.').waitFor();
    await ring.click();
    await ringing.waitFor();

    await bellPage.goto(bellStateUrl({bellCapture: true}));
    await ringing.waitFor();
    await bellPage.clock.fastForward(600);
    assert.equal(await status.textContent(), 'Ringing');
    assert.equal(await bellPage.evaluate(() => window.bellAudio.opened), 0);
    await bellPage.emulateMedia({reducedMotion: 'no-preference'});
    for (const window of ['phone', 'fold', 'desktop']) {
      for (const theme of ['light', 'dark']) {
        await bellPage.goto(`${bellStateUrl({})}&window=${window}&theme=${theme}`);
        await ring.click();
        await ringing.waitFor();
        const face = bell.locator('.tk-bell__face');
        const timings = await bell.evaluate(el => {
          const animatedParts = [
            el.querySelector('.tk-bell__face md-icon'),
            el.querySelector('.tk-bell__mask'),
            ...el.querySelectorAll('.tk-bell__wave'),
          ];
          return animatedParts.flatMap(part => part.getAnimations()).map(animation => ({
            id: animation.id,
            duration: animation.effect.getTiming().duration,
            delay: animation.effect.getTiming().delay,
            lateImpact: animation.effect.getKeyframes().some(frame => frame.offset > 0.55 && frame.offset < 0.59),
            staggeredLateImpact: animation.effect.getKeyframes().some(frame => frame.offset > 0.58 && frame.offset < 0.64),
          }));
        });
        assert.deepEqual(timings.map(({id}) => id), [
          'bell-swing',
          'bell-mask',
          'bell-wave-outer-0',
          'bell-wave-outer-1',
          'bell-wave-inner-0',
          'bell-wave-inner-1',
        ]);
        assert.equal(await bellHeader.locator('.tk-shape-badge').evaluate(el => el.getAnimations({subtree: true}).length), 0);
        assert.ok(timings.every(({duration, delay}) =>
          duration > 1490 && duration < 1520 && delay === timings[0].delay));
        assert.ok(timings.find(({id}) => id === 'bell-swing')?.lateImpact);
        assert.ok(timings.find(({id}) => id === 'bell-mask')?.lateImpact);
        assert.ok(timings.find(({id}) => id === 'bell-wave-inner-1')?.lateImpact);
        assert.ok(timings.find(({id}) => id === 'bell-wave-outer-1')?.staggeredLateImpact);
        const sheetBounds = await bellPage.locator(SHEET).boundingBox();
        const faceBounds = await face.boundingBox();
        assert.ok(faceBounds.x >= sheetBounds.x && faceBounds.x + faceBounds.width <= sheetBounds.x + sheetBounds.width);
        checks++;
      }
    }
    await bellPage.close();
    checks++;
  }
  {
    const playPage=await browser.newPage({viewport:{width:1280,height:1100},reducedMotion:'reduce',hasTouch:true});
    await playPage.goto(`${base}/screen.html?id=play&panel=none`);
    await playPage.locator('[data-tool="decision_wheel"]').click();
    await playPage.locator('.wheel-body md-filled-button').click();
    await playPage.waitForFunction(()=>['Option 1','Option 2'].includes(document.querySelector('.wheel-result')?.textContent.trim()));
    assert.equal(await playPage.locator('.wheel-body md-chip-set').count(),0);
    await playPage.locator('.wheel-body md-outlined-text-field').locator('textarea').fill('Only one');
    assert.equal(await playPage.locator('.wheel-body md-filled-button').evaluate(el=>el.disabled),true);
    await playPage.locator('.wheel-body md-outlined-text-field').locator('textarea').fill('Alpha\nBeta');
    await playPage.locator('.wheel-body md-filled-button').click();
    await playPage.waitForFunction(()=>['Alpha','Beta'].includes(document.querySelector('.wheel-result')?.textContent.trim()));
    await playPage.locator('.wheel-body md-outlined-text-field').locator('textarea').fill(Array.from({length:13},(_,i)=>String(i)).join('\n'));
    assert.equal(await playPage.locator('.wheel-body md-filled-button').evaluate(el=>el.disabled),true);
    checks++;
    for(const scroll of [0,100,200,300,400]) {
      await playPage.goto(`${base}/?id=quick-tools`);
      await playPage.locator('mnw-android-screen').evaluate((el,y)=>{el.shadowRoot.querySelector('.content').scrollTop=y;},scroll);
      await playPage.getByRole('button',{name:'Play & Decide',exact:true}).tap();
      await playPage.waitForURL(/id=play/);
      assert.equal(await playPage.locator('.tk-sheet-title').count(),0,'tab tap cannot open SOS');
      checks++;
    }
    await playPage.close();
  }
  {
    await page.goto(`${base}/screen.html?id=quick-tools&panel=none&state=${encodeURIComponent(JSON.stringify({activeToolId:'morse_sos'}))}`);
    // One message field, prefilled with SOS; no SOS/Morse mode switch.
    assert.equal(await page.locator('.sos-body md-outlined-segmented-button').count(),0,'Morse & SOS has no mode switch');
    const field=page.locator('md-outlined-text-field[label="Message"]');
    const title=async()=>(await page.locator('.sos-signal strong').innerText()).trim();
    const code=async()=>(await page.locator('.sos-code-panel .tk-morse').innerText()).replace(/\u2060/g,'').trim();
    assert.equal(await field.evaluate(el=>el.value),'SOS');
    assert.equal(await title(),'SOS');
    assert.equal(await code(),'\u00B7\u00B7\u00B7 \u2212\u2212\u2212 \u00B7\u00B7\u00B7');
    await page.locator('.sos-primary').click();
    assert.equal(await page.locator('.sos-signal').getAttribute('data-active'),'true');
    await page.locator('.sos-primary').click();
    for (const spelling of ['s.o.s.','S O S']) {
      await field.locator('input').fill(spelling);
      assert.equal(await title(),'SOS',`${spelling} is SOS`);
      assert.equal(await field.evaluate(el=>el.value),spelling,'the field keeps what was typed');
    }
    await field.locator('input').fill('Send SOS');
    assert.equal(await title(),'Morse message','a message containing SOS is not SOS');
    await field.locator('input').fill('Hi!');
    assert.equal(await field.evaluate(el=>el.error),true);
    assert.equal(await page.locator('.sos-primary').evaluate(el=>el.disabled),true,'an unsupported message cannot start');
    await field.locator('[aria-label="Clear message"]').click();
    assert.equal(await field.evaluate(el=>el.value),'');
    assert.equal(await page.locator('.sos-primary').evaluate(el=>el.disabled),true,'an empty message cannot start');
    await field.locator('input').fill('HELP1');
    assert.equal(await code(),'\u00B7\u00B7\u00B7\u00B7 \u00B7 \u00B7\u2212\u00B7\u00B7 \u00B7\u2212\u2212\u00B7 \u00B7\u2212\u2212\u2212\u2212');
    await page.locator('.sos-primary').click();
    assert.equal(await field.evaluate(el=>el.disabled),true);
    assert.equal(await field.locator('[aria-label="Clear message"]').count(),0,'no clear action while flashing');
    await page.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
    checks++;
  }
  // Material Colors is the last tools section, then More apps ends the page; the colours sheet names every role with
  // the hex the palette gives it.
  await page.goto(`${base}/screen.html?id=quick-tools&panel=none`);
  await page.locator('.qt-colors').waitFor();
  assert.equal(await page.locator('.qt-section:not(.qt-more-apps)').last().locator('.qt-colors').count(), 1);
  assert.equal(await page.locator('.qt-section').last().evaluate(el => el.classList.contains('qt-more-apps')), true);
  assert.equal(await page.locator('.qt-app-card').count(), 2);
    await page.goto(base + '/screen.html?' + new URLSearchParams({id: 'quick-tools', panel: 'none', state: JSON.stringify({moreApps: []})}));
    await page.locator('.qt-colors').waitFor();
    assert.equal(await page.locator('.qt-more-apps').count(), 0);
    assert.equal(await page.locator('.qt-section').last().locator('.qt-colors').count(), 1);
    checks++;
    await page.goto(base + '/screen.html?id=quick-tools&panel=none');
    await page.locator('.qt-colors').waitFor();
  await page.locator('.qt-colors').click();
  await page.waitForFunction(() => document.querySelectorAll('.mc-swatch .mc-swatch__hex').length === 12 && [...document.querySelectorAll('.mc-swatch__hex')].every((el) => /^#[0-9A-F]{8}$/.test(el.textContent)));
  checks++;
    assert.equal(await page.locator('button.mc-swatch').count(), 12);
    await page.context().grantPermissions(['clipboard-read', 'clipboard-write']);
    const primaryHex = await page.locator('.mc-swatch__hex').first().textContent();
    await page.locator('.mc-swatch').first().press('Enter');
    await page.waitForFunction(hex => document.querySelector('.mc-sheet__feedback').textContent === `Copied ${hex}`, primaryHex);
    assert.equal(await page.evaluate(() => navigator.clipboard.readText()), primaryHex);
    // The component must reflow inside a narrow sheet, independent of the preview's fixed phone frame.
    for (const width of [320, 411, 430, 560]) {
      await page.locator('.mc-sheet').evaluate((el, width) => { el.style.width = `${width}px`; }, width);
      assert.equal(await page.locator('.mc-sheet__body').evaluate(el => el.scrollWidth <= el.clientWidth + 1), true);
      assert.equal(await page.locator('.mc-swatch').evaluateAll(nodes => nodes.every(el => el.scrollWidth <= el.clientWidth + 1)), true);
      checks++;
    }
    await page.locator('.mc-sheet').evaluate(el => { el.style.width = ''; });
    await page.locator(SHEET).evaluate(el => Promise.all(el.getAnimations().map(a => a.finished)));
    const sheetY = (await page.locator('.mc-sheet').boundingBox()).y;
    const headerY = (await page.locator('.mc-sheet > .tk-sheet-title-row').boundingBox()).y;
    assert.equal(headerY, sheetY);
    await page.locator('.mc-sheet__body').evaluate(el => { el.scrollTop = el.scrollHeight; });
    await page.locator('.mc-swatch').last().scrollIntoViewIfNeeded();
    assert.equal((await page.locator('.mc-sheet > .tk-sheet-title-row').boundingBox()).y, headerY);
    assert.equal((await page.locator('.mc-sheet').boundingBox()).y, sheetY);
    checks++;
    // Android's five system palettes follow, each from white to black, and the button to the Paint Chips widget says
    // when a home screen refuses it.
    assert.deepEqual(await page.locator('.mc-strip').evaluateAll(strips => strips.map(strip => [strip.children.length, strip.firstElementChild.querySelector('.mc-swatch__hex').textContent, strip.lastElementChild.querySelector('.mc-swatch__hex').textContent])),
      Array.from({length: 5}, () => [13, '#FFFFFFFF', '#FF000000']));
    await page.locator('.mc-sheet').getByText('Add Paint Chips widget').click();
    await page.waitForFunction(() => document.querySelector('.mc-sheet__feedback').textContent === "Your home screen couldn't add the widget");
    checks++;
    for (const theme of ['light', 'dark']) {
      const state = encodeURIComponent(JSON.stringify({activeToolId: 'material_colors'}));
      await page.goto(`${base}/screen.html?id=quick-tools&panel=none&theme=${theme}&state=${state}`);
      await page.waitForFunction(() => [...document.querySelectorAll('.mc-swatch .mc-swatch__hex')].length === 12 && [...document.querySelectorAll('.mc-swatch__hex')].every(el => /^#[0-9A-F]{8}$/.test(el.textContent)));
      // Both black and white labels must meet normal-text contrast on the real scheme colours.
      const contrast = await page.locator('.mc-swatch, .mc-tone').evaluateAll(nodes => {
        const channels = css => {
          const ctx = document.createElement('canvas').getContext('2d');
          ctx.fillStyle = css; ctx.fillRect(0, 0, 1, 1);
          return [...ctx.getImageData(0, 0, 1, 1).data];
        };
        const luminance = rgb => {
          const [r, g, b] = rgb.map(v => {
            const c = v / 255; return c <= .04045 ? c / 12.92 : ((c + .055) / 1.055) ** 2.4;
          });
          return .2126 * r + .7152 * g + .0722 * b;
        };
        return nodes.every(el => {
          const style = getComputedStyle(el);
          const [r, g, b, a] = channels(style.backgroundColor);
          const surface = channels(getComputedStyle(el.closest('.mc-sheet')).backgroundColor);
          const bg = luminance([r, g, b].map((v, i) => v * a / 255 + surface[i] * (1 - a / 255)));
          const ink = luminance(channels(style.color));
          return (Math.max(bg, ink) + .05) / (Math.min(bg, ink) + .05) >= 4.5;
        });
      });
      assert.equal(contrast, true, `${theme} swatch text contrast`);
      checks++;
    }
  await page.goto(`${base}/screen.html?id=numbers&panel=none`);
  await page.locator('.numbers-card').first().waitFor();
  assert.equal(await page.locator('h2').filter({hasText:'Chance'}).count(), 0);
  checks++;
  // Overview actions do not open a sheet, and its summaries follow edits made in the tools.
  for (const window of ['phone', 'fold', 'desktop']) {
    await page.goto(`${base}/screen.html?id=numbers&window=${window}&panel=none&state=${encodeURIComponent(JSON.stringify({counterValue: 0}))}`);
    const counter = page.locator('[data-tool="counter"]');
    await counter.locator('[aria-label="Add"]').click();
    assert.equal((await counter.locator('.mw-count').innerText()).trim(), '1');
    assert.equal(await page.locator('[role="dialog"]').count(), 0);
    await counter.locator('[aria-label="Subtract"]').click();
    assert.equal((await counter.locator('.mw-count').innerText()).trim(), '0');
    assert.equal(await counter.locator('[aria-label="Subtract"]').evaluate(el => el.disabled), true);
    await counter.locator('.mw-open').focus();
    await page.keyboard.press('Enter');
    await page.locator('.measure-counter .measure-counter__value').waitFor();
    await page.locator('.measure-actions md-filled-button').click();
    await page.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
    assert.equal((await counter.locator('.mw-count').innerText()).trim(), '1');
    await page.locator('[data-tool="unit_converter"] .mw-open').click();
    await page.locator('.measure-conversion-row md-outlined-text-field').first().locator('input').fill('2');
    await page.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
    assert.match(await page.locator('.mw-conversion').innerText(), /2\s*m[\s\S]*200\s*cm/);
    await page.locator('[data-tool="bill_splitter"] .mw-open').click();
    await page.locator('md-outlined-text-field[label="Bill amount"]').locator('input').fill('200');
    await page.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
    assert.equal((await page.locator('.mw-share strong').innerText()).trim(), '$57.50');
    checks++;
  }
  // The reaction card only opens; its Start action opens and begins a timed round.
  await page.goto(`${base}/screen.html?id=numbers&panel=none`);
  const reactionCard = page.locator('[data-tool="reaction_test"]');
  await reactionCard.locator('.mw-open').click();
  await page.locator('.measure-reaction__pad--idle').waitFor();
  await page.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
  await reactionCard.locator('md-filled-tonal-button').click();
  await page.locator('.measure-reaction__pad--waiting').waitFor();
  await page.locator('.measure-reaction__pad--signal').waitFor({timeout: 7000});
  await page.locator('.measure-reaction__pad').click();
  await page.locator('.measure-reaction__pad--result').waitFor();
  assert.equal(await page.locator('.measure-history-chips md-assist-chip').count(), 1);
  await page.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
  await reactionCard.locator('md-filled-tonal-button').focus();
  await page.keyboard.press('Enter');
  await page.locator('.measure-reaction__pad--waiting').waitFor();
  await page.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
  await reactionCard.locator('.mw-open').click();
  await page.locator('.measure-reaction__pad--idle').waitFor();
  await page.waitForTimeout(5200);
  assert.equal(await page.locator('.measure-reaction__pad--idle').count(), 1, 'closing cancels the running round');
  await page.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
  checks++;
  // Counter keeps its weighted shape and single-row controls as the count grows.
  for (const width of [320, 360, 430, 852]) {
    const sizes = [];
    for (const count of [0, 999, 1000000, 2147483647]) {
      sizes.push(await page.evaluate(async ({width, count}) => {
        const api = await import('/src/embed.js');
        await api.setup();
        const target = document.createElement('div');
        document.body.append(target);
        try {
          await api.mount(target, 'numbers', {counterValue: count}, {window: {width, height: 957, system: 'android'}, frame: false});
          const number = target.querySelector('.mw-count');
          const minus = target.querySelector('.mw-counter-panel > md-outlined-icon-button');
          const plus = target.querySelector('.mw-counter-panel > md-filled-icon-button');
          const style = getComputedStyle(number), bounds = number.getBoundingClientRect();
          const range = document.createRange(); range.selectNodeContents(number);
          return {fits: range.getBoundingClientRect().width <= number.clientWidth - parseFloat(style.paddingLeft) - parseFloat(style.paddingRight),
            startGap: bounds.left - minus.getBoundingClientRect().right, endGap: plus.getBoundingClientRect().left - bounds.right,
            font: parseFloat(style.fontSize), height: bounds.height};
        } finally { target.remove(); }
      }, {width, count}));
    }
    for (const size of sizes) {
      assert.ok(size.fits, 'counter digits fit inside the shape');
      assert.ok(Math.abs(size.startGap - 8) < 1 && Math.abs(size.endGap - 8) < 1, 'shape fills space between controls');
      assert.equal(size.height, sizes[0].height, 'shape height stays fixed');
    }
    assert.ok(sizes[3].font <= sizes[0].font, 'larger counts never grow the font');
    checks++;
  }
  // Currency and optional tip are shared by the sheet and overview.
  await page.goto(`${base}/screen.html?id=numbers&panel=none`);
  for (const [currency, withTip, withoutTip] of [['USD','$28.75','$25.00'],['EUR','€28.75','€25.00'],['GBP','£28.75','£25.00'],['RON','28.75 lei','25.00 lei'],['JPY','¥29','¥25'],['INR','₹28.75','₹25.00']]) {
    await page.locator('[data-tool="bill_splitter"] .mw-open').click();
    const picker = page.locator('.bill-currency');
    await picker.click();
    await page.locator('.bill-currency-wrap md-menu-item').filter({hasText: currency}).click();
    const checkbox = page.locator('.bill-tip-toggle md-checkbox');
    if (!await checkbox.evaluate(el => el.checked)) await checkbox.click();
    assert.equal((await page.locator('.measure-bill > strong').innerText()).trim(), withTip);
    await checkbox.click();
    assert.equal((await page.locator('.measure-bill > strong').innerText()).trim(), withoutTip);
    assert.equal(await page.locator('.bill-tip-expansion').evaluate(el => el.inert), true);
    await page.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
    assert.equal((await page.locator('.mw-share strong').innerText()).trim(), withoutTip);
    assert.match(await page.locator('[data-tool="bill_splitter"] .mw-detail').innerText(), /No tip/);
    checks++;
  }
  await page.goto(`${base}/screen.html?id=numbers&panel=none`);
  // Every tab searches the tools of all tabs, and a result opens its tool in place.
  const search = page.getByRole('searchbox', {name:'Search tools'});
  for (const [query, ids] of [['RULER',['ruler']],['tip',['bill_splitter']],['reflex',['reaction_test']],['digits',['digit_counter']],['heads',['coin_flip']],['flash',['flash_dimmer']],['zzzz',[]]]) {
    await search.fill(query);
    assert.deepEqual(await page.locator('.ws-result').evaluateAll(nodes=>nodes.map(n=>n.dataset.tool)),ids);
    assert.equal(await page.locator('.qt-section').count(),0);
    assert.equal(await page.locator('.nf').count(),ids.length?0:1);
  }
  // Without results the page names the search and offers the tab's tools, a misspelt one first; each opens in place.
  const offered = () => page.locator('.tk-suggestions button').evaluateAll(nodes=>nodes.map(n=>n.dataset.tool));
  assert.match(await page.locator('.nf-text').innerText(),/No tool matches “zzzz”/);
  assert.deepEqual(await offered(),['ruler','protractor','unit_converter','bill_splitter']);
  await search.fill('compss');
  assert.deepEqual(await offered(),['compass','ruler','protractor','unit_converter']);
  // The page is in the middle of the screen, with and without its ad.
  const middleOf = (view) => view.locator('.nf-page').evaluate((el) => {
    const page = el.getBoundingClientRect(), nf = el.querySelector('.nf').getBoundingClientRect();
    return {above: nf.top - page.top, below: page.bottom - nf.bottom};
  });
  const assertCentered = ({above, below}) =>
    assert.ok(above >= 16 && Math.abs(above - below) < 2, `nothing found is centered: ${above} above, ${below} below`);
  assertCentered(await middleOf(page));
  checks++;
  await page.locator('.tk-suggestions button').first().click();
  await page.locator(SHEET_CONTENT).getByRole('heading',{name:'Compass'}).waitFor();
  await page.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
  await search.fill('heads');
  await page.locator('.ws-result').click();
  await page.locator(SHEET_CONTENT).getByRole('heading',{name:'Coin Flip'}).waitFor();
  await page.locator(SHEET_CONTENT).locator('[aria-label="Close"]').click();
  assert.equal(await page.locator('.ws-result').count(),1);
  await search.fill('');
  assert.deepEqual(await page.locator('.mw-widget').evaluateAll(nodes=>nodes.map(n=>n.dataset.tool)),['ruler','protractor','unit_converter','bill_splitter','counter','digit_counter','reaction_test']);
  checks++;
  // The states a tab can be in. Only Quick Tools waits for its catalogue; on the others just the search does.
  {
    const show = async (id, state) => {
      await page.goto(`${base}/screen.html?id=${id}&panel=none&state=${encodeURIComponent(JSON.stringify(state))}`);
      await page.locator('html[data-ready]').waitFor();
    };
    await show('quick-tools', {phase: 'loading'});
    await page.locator('mnw-android-screen mnw-loading-indicator').waitFor();
    await show('quick-tools', {phase: 'error'});
    await page.getByText('Failed to load Quick Tools').waitFor();
    await page.getByText('Try again').click();
    await page.locator('.qt-live').first().waitFor();
    await show('quick-tools', {phase: 'empty'});
    await page.locator('.ws-empty-card').waitFor();
    assert.equal(await page.locator('.qt-app-card').count(), 2);
    await show('play', {phase: 'loading'});
    await page.locator('.play-wheel-card').waitFor();
    await show('play', {phase: 'loading', searchQuery: 'dice'});
    await page.locator('mnw-android-screen mnw-loading-indicator').waitFor();
    checks++;
  }
  // Every section title and card comes in once its tab opens, one after another, and none when motion is reduced.
  for (const reducedMotion of ['no-preference', 'reduce']) {
    const motionPage = await browser.newPage({viewport: {width: 1280, height: 1000}, reducedMotion});
    await motionPage.addInitScript(() => {
      window.entered = new Set();
      const animate = Element.prototype.animate;
      Element.prototype.animate = function (keyframes, options) {
        if (this.matches('.qt-section__title, [data-tool]')) window.entered.add(this.dataset.tool ?? this.textContent.trim());
        return animate.call(this, keyframes, options);
      };
    });
    for (const [id, name, tool] of [['quick-tools', 'Sensors', 'compass'], ['numbers', 'Length & angle', 'ruler'], ['play', 'Chance', 'decision_wheel']]) {
      await motionPage.goto(`${base}/screen.html?id=${id}&panel=none`);
      await motionPage.locator(`[data-tool="${tool}"]`).waitFor();
      if (reducedMotion === 'reduce') {
        await motionPage.waitForTimeout(400);
        assert.equal(await motionPage.evaluate(() => window.entered.size), 0, `${id} stays still`);
      } else {
        await motionPage.waitForFunction(([name, tool]) => [...window.entered].some(text => text.endsWith(name)) && window.entered.has(tool), [name, tool], {timeout: 5000});
      }
    }
    await motionPage.close();
    checks++;
  }
  // App Toolkit's own pages open from the drawer and the menu.
  for (const [state, name, heading] of [[{drawerOpen: true}, 'Settings', 'Settings'], [{drawerOpen: true}, 'Help & feedback', 'Help'], [{overflowOpen: true}, 'Support the app', 'Support']]) {
    await page.goto(`${base}/?id=quick-tools&state=${encodeURIComponent(JSON.stringify(state))}`);
    const entry = page.locator('mnw-android-screen').getByText(name, {exact: true});
    await entry.waitFor();
    await entry.click();
    await page.waitForURL(url => new URL(url).searchParams.get('id') === heading.toLowerCase());
    checks++;
  }
  // Compose Measure presentations at every supported window and theme.
  for(const window of ['phone','fold','desktop']) for(const theme of ['light','dark']) {
    for(const activeSheet of ['ruler','protractor','counter','digit_counter','bill_splitter','unit_converter','reaction_test']) {
      await page.goto(`${base}/screen.html?id=numbers&window=${window}&theme=${theme}&panel=none&state=${encodeURIComponent(JSON.stringify({activeSheet}))}`);
      await page.locator('[role="dialog"]').waitFor();
      if(activeSheet==='ruler') {assert.equal(await page.locator(SHEET).count(),0);assert.equal(await page.locator('mnw-android-screen .fullscreen').count(),1);assert.equal(await page.locator('.measure-ruler__settings[inert]').count(),1);assert.equal(await page.locator('.measure-ruler__readings > div').count(),2);}
      if(activeSheet==='protractor') { assert.equal(await page.locator(SHEET).count(),0); assert.equal(await page.locator('mnw-android-screen .fullscreen').count(),1); }
      if(activeSheet==='counter') assert.equal(await page.locator('[aria-label="Step increment"]').count(),0);
      checks++;
    }
  }
  const openMeasure=async(activeSheet,extra={})=>{
    await page.goto(`${base}/screen.html?id=numbers&panel=none&state=${encodeURIComponent(JSON.stringify({activeSheet,...extra}))}`);
    await page.locator('[role="dialog"]').waitFor();
  };
  await openMeasure('counter',{counterValue:0});
  assert.equal(await page.locator('[aria-label="Decrease"]').evaluate(el=>el.disabled),true);
  await page.locator('.measure-actions md-filled-button').click();
  await page.waitForFunction(()=>document.querySelector('.measure-counter .measure-counter__value').textContent.trim()==='1');
  await page.locator('.measure-actions md-outlined-button').click();
  await page.waitForFunction(()=>document.querySelector('.measure-counter .measure-counter__value').textContent.trim()==='0');checks++;
  // Digit Counter counts the digits of any script, and nothing else.
  await openMeasure('digit_counter',{digitText:''});
  const digits=()=>page.locator('.tk-digits__result').evaluate(el=>[el.querySelector('.tk-digits__total').textContent.replace(/\s+/g,' ').trim(),[...el.querySelectorAll('li')].map(li=>li.firstElementChild.textContent).join('')]);
  assert.deepEqual(await digits(),['0 digits','0000000000']);
  for(const [text,total,counts] of [['7','1 digit','0000000100'],['Room 12, floor 1½','3 digits','0210000000'],['٣٠٣ ९ 𝟗','5 digits','1002000002']]) {
    await page.locator('.tk-digits textarea').fill(text);
    assert.deepEqual(await digits(),[total,counts]);
  }
  await page.locator('.tk-digits [aria-label="Clear"]').click();
  assert.deepEqual(await digits(),['0 digits','0000000000']);checks++;
  // Simple reads the real centimetres and inches, each from zero to its own line, until the two are synced.
  await openMeasure('ruler');
  // The rulers unfold from the edges: how far each one is out, start edge first.
  const rulersOut=(...reach)=>page.waitForFunction(reach=>{
    const inset=getComputedStyle(document.querySelector('.measure-ruler__panel'));
    const wide=document.querySelector('.measure-ruler').hasAttribute('data-landscape');
    return [wide?inset.top:inset.left,wide?inset.bottom:inset.right].every((side,i)=>Math.abs(parseFloat(side)-reach[i])<.5);
  },reach);
  await rulersOut(88,88);
  const rulerBox=await page.locator('.measure-ruler__scale').boundingBox();
  const rulerReads=(unit,fraction,scale=1)=>page.waitForFunction(([unit,fraction,scale])=>{
    const inches=document.querySelector('.measure-ruler__scale').clientHeight*fraction/160/scale;
    return Math.abs(parseFloat(document.querySelector(`.measure-ruler__readings [data-unit="${unit}"]`)?.textContent)-(unit==='metric'?inches*2.54:inches))<0.02;
  },[unit,fraction,scale]);
  const dragRuler=async(side,fraction)=>{
    await page.mouse.move(rulerBox.x+(side==='left'?8:rulerBox.width-8),rulerBox.y+rulerBox.height*fraction);
    await page.mouse.down();await page.mouse.up();
  };
  await dragRuler('left',.25);
  await dragRuler('right',.75);
  await rulerReads('metric',.25);await rulerReads('imperial',.75);checks++;
  // Only the rulers can be dragged: a press between them changes nothing, and neither does moving on over a ruler.
  await page.mouse.move(rulerBox.x+rulerBox.width/2,rulerBox.y+rulerBox.height*.4);
  await page.mouse.down();
  await page.mouse.move(rulerBox.x+rulerBox.width/2,rulerBox.y+rulerBox.height*.6);
  await page.mouse.move(rulerBox.x+8,rulerBox.y+rulerBox.height*.6);
  await page.mouse.up();
  await rulerReads('metric',.25);await rulerReads('imperial',.75);
  // A drag that started on a ruler goes on when the finger leaves it.
  await page.mouse.move(rulerBox.x+80,rulerBox.y+rulerBox.height*.4);
  await page.mouse.down();
  await page.mouse.move(rulerBox.x+rulerBox.width/2,rulerBox.y+rulerBox.height*.25,{steps:4});
  await page.mouse.up();
  await rulerReads('metric',.25);await rulerReads('imperial',.75);checks++;
  await page.locator('.measure-ruler__sync md-checkbox').click();
  await rulerReads('imperial',.25);
  await dragRuler('right',.6);
  await rulerReads('metric',.6);await rulerReads('imperial',.6);
  await page.locator('.measure-ruler__sync md-checkbox').click();
  // The ruler moved last stays, and the other comes to it, whichever side it is on.
  await dragRuler('right',.3);
  await page.locator('.measure-ruler__sync md-checkbox').click();
  await rulerReads('metric',.3);await rulerReads('imperial',.3);
  await page.locator('.measure-ruler__sync md-checkbox').click();
  await dragRuler('right',.6);
  await dragRuler('left',.5);
  await rulerReads('metric',.5);await rulerReads('imperial',.6);checks++;
  // No line runs through a number or past its scale, wherever it stops.
  const crossed=await page.evaluate(async()=>{
    const {rulerDialog}=await import('/src/kit/ruler.js');const {render,html}=await import('/node_modules/lit/index.js');
    const target=document.createElement('div');target.style.cssText='position:fixed;inset:0;width:430px;height:957px';document.body.append(target);
    const found=[];
    for(let marker=0;marker<=1;marker+=.004) {
      render(rulerDialog({rulerWidth:430,rulerHeight:957,rulerMarker:marker,rulerInchMarker:1-marker},undefined,html``),target);
      const texts=[...target.querySelectorAll('text')].map(el=>el.getBoundingClientRect());
      const panel=target.querySelector('.measure-ruler__panel').getBoundingClientRect();
      for(const line of target.querySelectorAll('.measure-ruler__scale line:not([stroke="currentColor"])')) {
        const box=line.getBoundingClientRect();
        if(texts.some(text=>box.left<text.right&&box.right>text.left&&box.bottom>text.top+3&&box.top<text.bottom-3)) found.push(marker);
        if(box.right>panel.left+1&&box.left<panel.right-1) found.push(marker);
      }
    }
    target.remove();
    return found;
  });
  assert.deepEqual(crossed,[]);checks++;
  await page.getByRole('radio',{name:'Advanced'}).check();
  await page.locator('.measure-ruler__panel[data-advanced] .tk-slider--range').first().waitFor();
  assert.equal(await page.locator('.measure-ruler__panel .tk-slider--range').count(),2);
  // Another unit folds one ruler away and unfolds the other, and what lies between them stretches along, frame by frame.
  const pickInPage=async ([name,side])=>{
    [...document.querySelectorAll('.measure-ruler .tk-group label')].find(label=>label.textContent.trim()===name).click();
    const reach=[];
    for(let frame=0;frame<40;frame++){await new Promise(requestAnimationFrame);reach.push(parseFloat(getComputedStyle(document.querySelector('.measure-ruler__panel'))[side]));}
    return reach;
  };
  assert.ok((await page.evaluate(pickInPage,['cm','right'])).filter(right=>right>1&&right<87).length>3);
  await rulersOut(88,0);
  await page.waitForFunction(()=>document.querySelectorAll('.measure-ruler__strip').length===1);checks++;
  // On its own it keeps its line in place too, and only the reading changes.
  const readingNow=()=>page.locator('.measure-ruler__readings [data-open] [data-unit]').first().textContent().then(parseFloat);
  const centimetres=await readingNow();
  // On the same side the ruler stays open, whether its unit changes or its zero goes to the other end and back.
  for(const name of ['in','Bottom','Top']) assert.deepEqual([...new Set(await page.evaluate(pickInPage,[name,'left']))],[88]);
  await page.waitForFunction(()=>[...document.querySelectorAll('.measure-ruler__scale text')].filter(el=>el.getAttribute('opacity')!=='0').map(el=>el.textContent).join()==='in,1,2,3,4,5');
  await page.waitForFunction(inches=>Math.abs(parseFloat(document.querySelector('.measure-ruler__readings [data-open] [data-unit]').textContent)-inches)<.011,centimetres/2.54);checks++;
  await page.waitForFunction(()=>document.querySelectorAll('.measure-ruler__readings [data-open]').length===1&&document.querySelector('.measure-ruler__readings [data-open] [data-unit="imperial"]'));
  // Calibrating rescales the ruler itself, so the slider stays where it is: nothing in the panel grows.
  const calibration=page.locator('.measure-ruler .tk-slider').last();
  await calibration.locator('input').focus();
  await calibration.scrollIntoViewIfNeeded();
  const calibrationTop=(await calibration.boundingBox()).y;
  await page.keyboard.press('End');
  await page.waitForFunction(()=>document.querySelector('.measure-ruler [aria-label="Calibration"]').value==='2');
  assert.equal((await calibration.boundingBox()).y,calibrationTop);checks++;
  // Simple keeps both units at their real size, whatever Advanced was set to.
  await page.getByRole('radio',{name:'Simple'}).check();
  await rulerReads('metric',.5);await rulerReads('imperial',.6);checks++;
  // Wide windows have the rulers above and below, and the space between them changes nothing there either.
  await page.goto(`${base}/screen.html?id=numbers&panel=none&window=desktop&state=${encodeURIComponent(JSON.stringify({activeSheet:'ruler'}))}`);
  await page.locator('[role="dialog"]').waitFor();
  await rulersOut(88,88);
  const wideBox=await page.locator('.measure-ruler__scale').boundingBox();
  const wideReading=()=>page.locator('.measure-ruler__readings').innerText();
  const wideBefore=await wideReading();
  await page.mouse.click(wideBox.x+wideBox.width*.8,wideBox.y+wideBox.height/2);
  assert.equal(await wideReading(),wideBefore);
  await page.mouse.click(wideBox.x+wideBox.width*.25,wideBox.y+8);
  await page.waitForFunction(before=>document.querySelector('.measure-ruler__readings').innerText!==before,wideBefore);
  await page.locator('.measure-ruler [aria-label="Close"]').click();
  assert.equal(await page.locator('[role="dialog"]').count(),0);checks++;
  // A reader who wants less motion gets every change at once.
  await page.emulateMedia({reducedMotion:'reduce'});
  await openMeasure('ruler',{rulerAdvanced:true});
  await rulersOut(88,88);
  assert.deepEqual([...new Set(await page.evaluate(pickInPage,['cm','right']))],[0]);
  await page.emulateMedia({reducedMotion:null});checks++;
  // Two range lines at the far end can still be pulled apart: a press before them takes the start line.
  await openMeasure('ruler',{rulerAdvanced:true,rulerStart:1,rulerEnd:1});
  await rulersOut(88,88);
  await rulerReads('metric',0);
  await dragRuler('left',.4);
  await rulerReads('metric',.6);checks++;
  await openMeasure('protractor');
  await page.locator('.measure-body .tk-slider input').focus();
  await page.keyboard.press('ArrowRight');
  await page.waitForFunction(()=>document.querySelector('.measure-display').textContent.includes('46'));checks++;
  const dial = page.locator('.measure-protractor');
  const geometry = await dial.evaluate(el => ({box: el.getBoundingClientRect().toJSON(), width: el.viewBox.baseVal.width, height: el.viewBox.baseVal.height}));
  const centerY = Math.max(140,(geometry.height-204)/2);
  await page.mouse.click(geometry.box.x + 100 * geometry.box.width / geometry.width, geometry.box.y + centerY * geometry.box.height / geometry.height);
  await page.waitForFunction(()=>document.querySelector('.measure-display').textContent.includes('90'));
  await page.locator('[aria-label="Set angle to 180 degrees"]').click();
  assert.equal((await page.locator('.protractor-kind').innerText()).trim(),'Straight');
  await page.locator('.measure-protractor-dialog [aria-label="Close"]').click();
  assert.equal(await page.locator('[role="dialog"]').count(),0);
  checks++;
  await openMeasure('bill_splitter',{billAmount:'10.00',tipPercent:15,splitPeople:'3'});
  assert.equal((await page.locator('.measure-bill > strong').innerText()).replaceAll(',',''),'$3.84');
  await page.locator('md-outlined-text-field').first().locator('input').fill('1.999');
  await page.locator('.chance-error').waitFor();
  assert.equal(await page.locator('.measure-bill').count(),0);checks++;
  await openMeasure('unit_converter',{converterCategory:'Temperature',converterFrom:'Celsius',converterTo:'Fahrenheit',converterInput:'0'});
  assert.equal(await page.locator('.measure-conversion-row md-outlined-text-field').nth(1).evaluate(el=>el.value),'32');
  await page.locator('.measure-conversion-row md-outlined-text-field').nth(1).locator('input').fill('212');
  await page.waitForFunction(()=>document.querySelector('.measure-conversion-row md-outlined-text-field').value==='100');checks++;
  await page.locator('[aria-label="Swap units"]').click();
  assert.deepEqual(await page.locator('.measure-conversion-row md-outlined-text-field').evaluateAll(nodes=>nodes.map(n=>n.value)),['212','100']);
  await page.locator('.measure-conversion-row md-outlined-text-field').first().locator('input').fill('32');
  await page.waitForFunction(()=>document.querySelectorAll('.measure-conversion-row md-outlined-text-field')[1].value==='0');
  checks++;
  const unitSelect = page.locator('.measure-unit-picker md-outlined-select').first();
  await unitSelect.click();
  await unitSelect.locator('md-select-option').filter({hasText:'Kelvin'}).click();
  assert.equal(await unitSelect.evaluate(el=>el.value),'Kelvin');
  await page.locator('.converter-swap').hover();
  await page.locator('.converter-swap').click();
  await page.mouse.move(0,0);
  assert.equal(await page.locator('.converter-swap').evaluate(el=>el.matches(':active')),false);
  checks++;
  await openMeasure('reaction_test',{reactionBest:0,reactionAverage:0});
  await page.locator('.measure-actions md-filled-button').click();
  await page.locator('.measure-reaction__pad--waiting').click();
  await page.locator('.measure-reaction__pad--early').waitFor();
  await page.locator('.measure-actions md-filled-button').click();
  await page.locator('.measure-reaction__pad--signal').waitFor({timeout:7000});
  await page.locator('.measure-reaction__pad--signal').click();
  await page.locator('.measure-reaction__pad--result').waitFor();
  assert.equal(await page.locator('.measure-history-chips md-assist-chip').count(),1);checks++;
  await page.goto(`${base}/screen.html?id=numbers&theme=light`);
  await page.locator('html[data-ready]').waitFor();
  assert.equal(await page.locator('mnw-device-frame').count(), 1);
  await page.locator('.numbers-card').first().click();
  await page.locator('.measure-ruler').waitFor();
  assert.equal(await page.locator('.measure-ruler').isVisible(), true);
  checks++;
  await page.goto(`${base}/screen.html?id=numbers&mode=compare&compare=theme`);
  await page.locator('html[data-ready]').waitFor();
  assert.equal(await page.locator('mnw-android-screen').count(), 2);
  checks++;
  for (const file of ['motion', 'specs']) {
    await page.goto(`${base}/${file}.html`);
    await page.locator('mnw-app-shell').waitFor();
    assert.equal(await page.locator('mnw-app-shell').evaluate(el => el.navigationMode), 'none');
    assert.equal(await page.locator('mnw-app-shell').evaluate(el => el.leading), 'back');
    assert.equal(await page.locator('mnw-site-footer').count(), 0);
    checks++;
  }
  // Exercise the public embed API without a separate test-only product page.
  await page.goto(`${base}/screen.html?id=numbers&panel=none`);
  const embedded = await page.evaluate(async () => {
    const api = await import('/src/embed.js');
    await api.setup();
    const target = document.createElement('div');
    document.body.replaceChildren(target);
    await api.mount(target, 'numbers', {activeSheet: 'counter'}, {frame: true, window: 'fold'});
    const shell = target.querySelector('mnw-android-screen');
    return {screen: !!shell, sheet: !!shell?.shadowRoot.querySelector('.sheet'), frame: target.querySelector('mnw-device-frame')?.device};
  });
  assert.deepEqual(embedded, {screen: true, sheet: true, frame: 'pixel_9_pro_fold'});
  checks++;
  // One identity names the app everywhere: the drawer header, the hub and the pickers read it, and a host that
  // moves the asset base (Remotion's staticFile root) moves the drawer's mark with it.
  {
    const identity = await page.evaluate(async () => {
      const api = await import('/src/embed.js');
      const {PRODUCT_CONFIG} = await import('/src/config/product.js');
      const {PALETTES} = await import('/src/controls.js');
      const header = async (assetBase) => {
        await api.setup({assetBase});
        const target = document.createElement('div');
        document.body.replaceChildren(target);
        await api.mount(target, 'numbers', {drawerOpen: true}, {frame: false, window: 'phone'});
        const el = target.querySelector('mnw-android-screen').shadowRoot.querySelector('.drawer__header');
        return {name: el.textContent.trim(), logo: el.querySelector('img').getAttribute('src')};
      };
      const moved = await header('/kit-base/');
      const home = await header('/');
      return {
        moved, home,
        name: api.IDENTITY.config.name,
        product: PRODUCT_CONFIG.name === api.IDENTITY.config.name && PRODUCT_CONFIG.icon === '/logos/icon.svg',
        palettes: PALETTES === api.IDENTITY.palettes,
        typeface: getComputedStyle(document.documentElement).getPropertyValue('--md-ref-typeface-plain').trim(),
      };
    });
    assert.deepEqual(identity, {
      moved: {name: 'App Toolkit', logo: '/kit-base/logos/app_logo.svg'},
      home: {name: 'App Toolkit', logo: '/logos/app_logo.svg'},
      name: 'App Toolkit',
      product: true,
      palettes: true,
      typeface: '"Google Sans Flex", system-ui, sans-serif',
    });
    checks++;
  }
  // Videos mount screens without set(): every preset, every sheet and the navigation surfaces must render
  // without errors, including tools that measure themselves after rendering (Ruler, Protractor).
  {
    const failures = await page.evaluate(async () => {
      const api = await import('/src/embed.js');
      const failures = [];
      const states = [];
      for (const screen of api.SCREENS) {
        const presets = screen.controls?.filter((c) => c.type === 'presets').flatMap((c) => c.options.map(([, patch]) => patch)) ?? [];
        for (const patch of [{}, ...presets, {drawerOpen: true}, {railOpen: true}, {overflowOpen: true}]) states.push([screen.id, patch]);
      }
      for (const activeSheet of ['ruler', 'protractor', 'counter', 'digit_counter', 'bill_splitter', 'unit_converter', 'reaction_test']) states.push(['numbers', {activeSheet}]);
      for (const activeToolId of ['compass', 'bubble_level', 'flash_dimmer', 'morse_sos', 'breathing', 'water_eject']) states.push(['quick-tools', {activeToolId}]);
      for(const activeToolId of ['random_number','dice_roll','coin_flip','decision_wheel']) states.push(['play',{activeToolId}]);
      const onError = (e) => failures.push(String(e.message ?? e.reason));
      addEventListener('error', onError);
      addEventListener('unhandledrejection', onError);
      for (const [id, state] of states) {
        for (const window of ['phone', 'fold']) {
          const target = document.createElement('div');
          document.body.replaceChildren(target);
          try {
            await api.mount(target, id, state, {frame: false, window});
            // Let measurement callbacks (requestAnimationFrame) run, as a video frame would.
            await new Promise((r) => requestAnimationFrame(() => requestAnimationFrame(r)));
            const shell = target.querySelector('mnw-android-screen');
            if (!shell || shell.interactive) failures.push(`${id} ${JSON.stringify(state)} ${window}: no static shell`);
          } catch (e) {
            failures.push(`${id} ${JSON.stringify(state)} ${window}: ${e.message}`);
          }
        }
      }
      removeEventListener('error', onError);
      removeEventListener('unhandledrejection', onError);
      return failures;
    });
    assert.deepEqual(failures, []);
    checks++;
  }
  {
    const landscape = await page.evaluate(async()=>{
      const api=await import('/src/embed.js');await api.setup();const target=document.createElement('div');document.body.append(target);
      try {await api.mount(target,'numbers',{activeSheet:'protractor'},{window:{width:957,height:430,system:'android'},frame:false});
        const dialog=target.querySelector('.measure-protractor-dialog'),controls=dialog.querySelector('.measure-protractor-controls'),bounds=dialog.getBoundingClientRect(),box=controls.getBoundingClientRect();
        return {landscape:dialog.hasAttribute('data-landscape'),badges:dialog.querySelectorAll('.tk-sheet-title-row .tk-shape-badge').length,inside:box.right<=bounds.right&&box.bottom<=bounds.bottom&&box.top>=bounds.top};
      }finally{target.remove();}
    });
    assert.deepEqual(landscape,{landscape:true,badges:1,inside:true});checks++;
  }
  // Without set() nothing measures the page: the ruler's scale and the protractor still have to be drawn
  // at their real size, or a capture shows the wrong millimetres.
  for (const window of ['phone', 'fold', 'desktop']) {
    const sizes = await page.evaluate(async (window) => {
      const api = await import('/src/embed.js');
      const measure = async (activeSheet, selector) => {
        const target = document.createElement('div');
        document.body.replaceChildren(target);
        await api.mount(target, 'numbers', {activeSheet}, {frame: false, window});
        const el = target.querySelector(selector);
        const [, , w, h] = el.getAttribute('viewBox').split(' ').map(Number);
        return {drawn: [w, h], shown: [el.clientWidth, el.clientHeight]};
      };
      return {ruler: await measure('ruler', '.measure-ruler__scale'), protractor: await measure('protractor', '.measure-protractor')};
    }, window);
    assert.ok(Math.abs(sizes.ruler.drawn[1] - sizes.ruler.shown[1]) < 1, `${window}: ruler drawn ${sizes.ruler.drawn[1]}px tall, shown ${sizes.ruler.shown[1]}px`);
    assert.ok(Math.abs(sizes.protractor.drawn[0] - sizes.protractor.shown[0]) < 1, `${window}: protractor drawn ${sizes.protractor.drawn[0]}px wide, shown ${sizes.protractor.shown[0]}px`);
    checks++;
  }
  assert.deepEqual(errors, []);
  await page.close();
  // Every overview uses the same ad preview. Search results and clean captures have none, and a search that
  // finds nothing ends with an ad of its own.
  {
    const adPage = await browser.newPage({viewport: {width: 430, height: 1000}});
    const adErrors = [];
    adPage.on('pageerror', error => adErrors.push(error.message));
    for (const theme of ['light', 'dark']) {
      for (const id of ['quick-tools', 'numbers', 'play']) {
        for (const mode of ['on', 'off', 'search', 'nothing']) {
          const params = new URLSearchParams({id, theme, window: 'phone', frame: 'none', panel: 'none'});
          if (mode !== 'off') params.set('ads', 'on');
          if (mode === 'search') params.set('state', JSON.stringify({searchQuery: id === 'numbers' ? 'unit' : id === 'play' ? 'dice' : 'compass'}));
          if (mode === 'nothing') params.set('state', JSON.stringify({searchQuery: 'zzzz'}));
          await adPage.goto(base + '/screen.html?' + params);
          await adPage.locator('mnw-android-screen').waitFor();
          assert.equal(await adPage.locator('[data-native-ad]').count(), mode === 'on' || mode === 'nothing' ? 1 : 0, id + ' ' + theme + ' ' + mode);
          if (mode === 'nothing') {
            assert.equal(await adPage.locator('.nf > :last-child[data-native-ad]').count(), 1, `${id}: the ad ends the page`);
            assertCentered(await middleOf(adPage));
          }
          if (mode === 'on') {
            const order = await adPage.locator('[data-native-ad]').evaluate(el => ({
              before: el.previousElementSibling?.querySelector('h2')?.textContent ?? '',
              after: el.nextElementSibling?.querySelector('h2')?.textContent ?? '',
            }));
            assert.match(order.before, id === 'numbers' ? /Convert & split/ : id === 'play' ? /Chance/ : /Light & signals/);
            if (id === 'numbers') assert.match(order.after, /Count & time/);
              if (id === 'quick-tools') assert.match(order.after, /Hardware & sound/);
          }
          checks++;
        }
      }
    }
    assert.deepEqual(adErrors, []);
    await adPage.close();
  }
  // Every tool card draws in its own tonal colours (src/kit/tool-cards.css, from ToolCardDefaults.kt), light
  // and dark, and the ad draws in the sponsored ones; hover keeps the card's tone.
  {
    const cardPage = await browser.newPage({viewport: {width: 430, height: 1400}});
    const cardErrors = [];
    cardPage.on('pageerror', error => cardErrors.push(error.message));
    const CARDS = {
      'quick-tools': [
        ['[data-accent="teal"]:has(.qt-live__label)', 'teal'],
        ['[data-tool="flash_dimmer"]', 'gold'],
        ['[data-tool="morse_sos"]', 'red'],
        ['[data-tool="water_eject"]', 'blue'],
        ['.qt-breathe', 'orange'],
        ['.qt-colors', 'gold'],
      ],
      numbers: [
        ['[data-tool="ruler"]', 'gold'],
        ['[data-tool="protractor"]', 'gold'],
        ['[data-tool="unit_converter"]', 'magenta'],
        ['[data-tool="bill_splitter"]', 'magenta'],
        ['[data-tool="counter"]', 'gold'],
        ['[data-tool="reaction_test"]', 'gold'],
      ],
      play: [
        ['.play-wheel-card', 'gold'],
        ['.qt-chance[data-tool="random_number"]', 'gold'],
        ['.qt-chance[data-tool="coin_flip"]', 'gold'],
        ['.qt-chance[data-tool="dice_roll"]', 'gold'],
        ['.play-bell-card', 'gold'],
      ],
    };
    const SECTION_ICONS = {
      'quick-tools': [
        ['Sensors', 'teal'],
        ['Light & signals', 'gold'],
        ['Sponsored content', 'sponsored'],
        ['Hardware & sound', 'blue'],
        ['Wellbeing', 'orange'],
        ['Colors', 'gold'],
      ],
      numbers: [
        ['Length & angle', 'gold'],
        ['Convert & split', 'magenta'],
        ['Sponsored content', 'sponsored'],
        ['Count & time', 'gold'],
      ],
      play: [
        ['Chance', 'gold'],
        ['Sponsored content', 'sponsored'],
        ['Toys', 'gold'],
      ],
    };
    for (const theme of ['light', 'dark']) {
      for (const [id, cards] of Object.entries(CARDS)) {
        const params = new URLSearchParams({id, theme, window: 'phone', frame: 'none', panel: 'none', ads: 'on'});
        await cardPage.goto(base + '/screen.html?' + params);
        await cardPage.locator('mnw-android-screen').waitFor();
        for (const [selector, accent] of cards) {
          const card = cardPage.locator(selector).first();
          await card.waitFor();
          const colours = await card.evaluate((el, accent) => {
            // Resolve a token to the rgb() string the browser would draw.
            const probe = document.createElement('i');
            el.append(probe);
            const resolve = (token) => {
              probe.style.color = `var(${token})`;
              return getComputedStyle(probe).color;
            };
            const style = getComputedStyle(el);
            const result = {
              background: style.backgroundColor,
              color: style.color,
              container: resolve(`--tk-${accent}-card-container`),
              onContainer: resolve(`--tk-${accent}-card-on-container`),
              cardContainer: resolve('--tk-card-container'),
            };
            probe.remove();
            return result;
          }, accent);
          assert.equal(colours.cardContainer, colours.container, `${id} ${theme} ${selector} resolves ${accent}`);
          assert.equal(colours.background, colours.container, `${id} ${theme} ${selector} background`);
          assert.equal(colours.color, colours.onContainer, `${id} ${theme} ${selector} text`);
        }
        // Hover lays the card's text colour over the card instead of switching to a neutral surface.
        const [selector] = cards[0];
        const card = cardPage.locator(selector).first();
        const before = await card.evaluate(el => getComputedStyle(el).backgroundColor);
        await card.hover({position: {x: 8, y: 8}});
        await cardPage.waitForTimeout(250);
        const hovered = await card.evaluate(el => getComputedStyle(el).backgroundColor);
        assert.notEqual(hovered, before, `${id} ${theme} hover`);
        assert.match(hovered, /^(rgb|color)\(/);
        await cardPage.mouse.move(0, 0);
        // The ad is sponsored content, not a tool card.
        const ad = await cardPage.locator('.qt-ad').evaluate(el => {
          const probe = document.createElement('i');
          el.append(probe);
          probe.style.color = 'var(--tk-sponsored-card-container)';
          const sponsored = getComputedStyle(probe).color;
          probe.remove();
          return {background: getComputedStyle(el).backgroundColor, sponsored};
        });
        assert.equal(ad.background, ad.sponsored, `${id} ${theme} ad`);
        for (const [heading, accent] of SECTION_ICONS[id]) {
          const icon = cardPage.locator('.qt-section__title', {hasText: heading}).locator('md-icon').first();
          await icon.waitFor();
          const iconColours = await icon.evaluate((el, accent) => {
            const probe = document.createElement('i');
            el.parentElement.append(probe);
            probe.style.color = `var(--tk-${accent}-content)`;
            const expected = getComputedStyle(probe).color;
            probe.remove();
            return {actual: getComputedStyle(el).color, expected};
          }, accent);
          assert.equal(iconColours.actual, iconColours.expected, `${id} ${theme} section "${heading}" icon (${accent})`);
        }
        checks++;
      }
      // Chance notes are the card's own accent, not the Compass teal.
      await cardPage.goto(base + '/screen.html?' + new URLSearchParams({id: 'play', theme, window: 'phone', frame: 'none', panel: 'none'}));
      const note = await cardPage.locator('.qt-chance .qt-live__note').first().evaluate(el => {
        const probe = document.createElement('i');
        el.append(probe);
        probe.style.color = 'var(--tk-gold-content)';
        const gold = getComputedStyle(probe).color;
        probe.remove();
        return {note: getComputedStyle(el).color, gold};
      });
      assert.equal(note.note, note.gold, `play ${theme} chance note`);
      // The Compass sheet takes the teal of the card that opened it.
      await cardPage.goto(base + '/screen.html?' + new URLSearchParams({id: 'quick-tools', theme, window: 'phone', frame: 'none', panel: 'none'}));
      await cardPage.getByRole('button', {name: /^Compass,/}).click();
      assert.equal(await cardPage.locator('mnw-android-screen > [slot="overlay"] .tk-sheet-content').getAttribute('data-accent'), 'teal');
      // The Unit Converter sheet takes the pink of the card that opened it.
      await cardPage.goto(base + '/screen.html?' + new URLSearchParams({id: 'numbers', theme, window: 'phone', frame: 'none', panel: 'none'}));
      await cardPage.getByRole('button', {name: 'Unit Converter'}).click();
      assert.equal(await cardPage.locator('mnw-android-screen > [slot="overlay"] .tk-sheet-content').getAttribute('data-accent'), 'magenta');
      checks++;
    }
    assert.deepEqual(cardErrors, []);
    await cardPage.close();
  }
  console.log(`${checks} marketing UI checks passed`);
} finally {
  await browser.close();
  await server.close();
}
