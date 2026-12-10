/* Pisca · démonstration de la charte du mouvement (mouvement.md §4).
 * Ressorts : variables CSS --ease-* / --dur-* (et --ease-std-* pour la version réduite),
 * chorégraphie : window.PISCA_MOTION.choreography. Aucune durée propre. */
(() => {
  'use strict';
  const MO = window.PISCA_MOTION, CH = MO.choreography, HA = MO.haptics, PAL = window.PISCA_PALETTES;
  const $ = (s, r = document) => r.querySelector(s);
  const root = $('#root');
  const q = new URLSearchParams(location.search);
  let R = q.get('reduit') === '1' || matchMedia('(prefers-reduced-motion: reduce)').matches;
  const st = { theme: q.get('theme') === 'dark' ? 'dark' : 'light', palette: q.get('couleurs') || PAL.default };

  /* Un ressort : sa durée et sa courbe, lues dans tokens.css. En version réduite, un ressort
     spatial devient le ressort standard sans rebond (mouvement.md §2). */
  const css = (n) => getComputedStyle(document.documentElement).getPropertyValue(n).trim();
  function spring(name) {
    const kebab = name.replace(/[A-Z]/g, (m) => `-${m.toLowerCase()}`);
    const std = R && /spatial/i.test(name) ? `std-${kebab}` : kebab;
    return { duration: parseFloat(css(`--dur-${std}`)), easing: css(`--ease-${std}`), fill: 'both' };
  }
  const play = (el, frames, name, extra = {}) => el.animate(frames, { ...spring(name), ...extra });
  const wait = (ms) => new Promise((r) => setTimeout(r, ms));

  // Retour haptique : vibration réelle quand le navigateur sait la faire, et un témoin visuel.
  function haptic(tile, kind) {
    const pattern = { confirm: [12], reject: [20, 40, 20], tick: [6], longPress: [30] }[kind];
    if (navigator.vibrate && navigator.userActivation?.hasBeenActive) navigator.vibrate(pattern);
    const h = $('.hap', tile); if (!h) return;
    h.textContent = `haptique : ${HA[kind]}`;
    h.animate([{ opacity: 1 }, { opacity: 1, offset: 0.7 }, { opacity: 0 }], { duration: CH.celebrationMaxMs, fill: 'both' });
  }

  /* ── M13 : chiffres qui roulent ── */
  const fmt = (n) => Math.round(n).toLocaleString('fr-FR').replace(/\s/g, ' ');
  function setRoll(el, value, suffix = '') {
    el.dataset.v = value; el.dataset.s = suffix;
    el.innerHTML = `<span class="roll">${[...(fmt(value) + suffix)].map((c) => `<span class="dg"><span>${c}</span></span>`).join('')}</span>`;
  }
  function roll(el, to) {
    const from = +el.dataset.v, suffix = el.dataset.s || '';
    const a = [...(fmt(from) + suffix)], b = [...(fmt(to) + suffix)];
    el.dataset.v = to;
    const big = Math.abs(to - from) > Math.abs(from) * 100 || a.length !== b.length;
    if (R || big) { // fondu enchaîné (M13 : un écart de plus de deux ordres ne défile pas)
      setRoll(el, to, suffix); play(el, [{ opacity: 0 }, { opacity: 1 }], 'defaultEffects'); el.dataset.v = to; return;
    }
    const up = to > from;
    const span = $('.roll', el);
    span.innerHTML = b.map((c, i) => `<span class="dg"><span>${c}</span>${c !== a[i] ? `<span class="out">${a[i]}</span>` : ''}</span>`).join('');
    const opt = { ...spring('defaultEffects'), duration: Math.min(CH.countMaxMs, spring('defaultEffects').duration * 2) };
    [...span.children].forEach((dg, i) => {
      const out = $('.out', dg); if (!out) return;
      const inn = dg.firstElementChild, d = up ? 1 : -1;
      inn.animate([{ transform: `translateY(${100 * d}%)` }, { transform: 'none' }], { ...opt, delay: i * CH.staggerMs / 3 });
      out.animate([{ transform: 'none', opacity: 1 }, { transform: `translateY(${-100 * d}%)`, opacity: 0 }], { ...opt, delay: i * CH.staggerMs / 3 }).finished.then(() => out.remove());
    });
  }

  /* ── M7 / M9 : carte → fiche, retour prédictif ── */
  const detail = $('#detail'), back = $('#back');
  let from = null;
  async function openCard(card) {
    from = card;
    $('#d-title').textContent = $('b', card).textContent;
    detail.classList.add('on');
    back.disabled = false; back.value = 0;
    const s = detail.parentElement.getBoundingClientRect(), c = card.getBoundingClientRect();
    const sx = c.width / s.width, sy = c.height / s.height, tx = c.left - s.left, ty = c.top - s.top;
    detail.style.transformOrigin = '0 0';
    if (R) { play(detail, [{ opacity: 0 }, { opacity: 1 }], 'defaultEffects'); return; }
    play(detail, [{ transform: `translate(${tx}px, ${ty}px) scale(${sx}, ${sy})` }, { transform: 'none' }], 'defaultSpatial');
    [...detail.children].slice(1).forEach((el, i) => play(el, [{ opacity: 0, transform: `translateY(${CH.riseDp}px)` }, { opacity: 1, transform: 'none' }], 'defaultSpatial', { delay: Math.min(i, CH.staggerMaxItems) * CH.staggerMs + spring('defaultEffects').duration / 2 }));
  }
  async function closeCard() {
    if (!from) return;
    const s = detail.parentElement.getBoundingClientRect(), c = from.getBoundingClientRect();
    const sx = c.width / s.width, sy = c.height / s.height, tx = c.left - s.left, ty = c.top - s.top;
    const cur = getComputedStyle(detail).transform;
    detail.getAnimations().forEach((a) => a.cancel());
    const anim = R ? play(detail, [{ opacity: 1 }, { opacity: 0 }], 'defaultEffects')
      : play(detail, [{ transform: cur === 'none' ? 'none' : cur, borderRadius: getComputedStyle(detail).borderRadius }, { transform: `translate(${tx}px, ${ty}px) scale(${sx}, ${sy})` }], 'defaultSpatial');
    await anim.finished;
    detail.classList.remove('on'); detail.style.transform = ''; anim.cancel();
    back.value = 0; back.disabled = true; from = null;
  }
  // Pendant le geste : l'écran suit le doigt, de 1 à backScaleMin (en réduit : il glisse sans réduire).
  back.addEventListener('input', () => {
    const p = back.value / 100;
    detail.getAnimations().forEach((a) => a.cancel());
    detail.style.transformOrigin = 'center';
    detail.style.transform = R ? `translateX(${p * 30}%)` : `scale(${1 - (1 - CH.backScaleMin) * p}) translateX(${p * 8}%)`;
    detail.style.borderRadius = R ? '' : `calc(var(--shape-large) + ${p} * var(--sp-8))`;
  });
  back.addEventListener('change', async () => {
    const p = back.value / 100;
    if (p > 0.5) { detail.style.transformOrigin = '0 0'; await closeCard(); detail.style.borderRadius = ''; return; }
    const cur = detail.style.transform;
    detail.style.transform = ''; detail.style.borderRadius = '';
    play(detail, [{ transform: cur }, { transform: 'none' }], 'defaultSpatial', { fill: 'none' });
    back.value = 0;
  });
  $('#t-nav .cards').addEventListener('click', (e) => { const c = e.target.closest('.bcard'); if (c) openCard(c); });
  $('#d-back').addEventListener('click', () => { detail.style.transformOrigin = '0 0'; closeCard(); });

  /* ── M1 : Nourri ── */
  const feed = $('#feed'), feedNext = $('#feed-next');
  let fed = false;
  feed.addEventListener('pointerdown', () => { if (!fed) play(feed, [{ transform: 'none' }, { transform: `scale(${CH.pressScale})` }], 'fastEffects'); });
  feed.addEventListener('click', () => {
    if (fed) return;
    fed = true;
    feed.getAnimations().forEach((x) => x.cancel());
    const w0 = feed.offsetWidth;
    feed.classList.add('done');
    feed.innerHTML = 'Nourri ✓ <small>12 h 04 · 1 850 F</small>';
    const w1 = feed.offsetWidth;
    haptic($('#t-feed'), 'confirm');
    play(feed, R ? [{ opacity: 0.6 }, { opacity: 1 }] : [{ width: `${w0}px`, transform: `scale(${CH.pressScale})` }, { width: `${w1}px`, transform: 'none' }], R ? 'defaultEffects' : 'fastSpatial', { fill: 'none' });
    feedNext.textContent = 'Prochain repas : 16 h';
    play(feedNext, [{ opacity: 0 }, { opacity: 1 }], 'defaultEffects');
  });
  $('#feed-undo').addEventListener('click', () => {
    if (!fed) return;
    fed = false; haptic($('#t-feed'), 'tick');
    const w0 = feed.offsetWidth;
    feed.classList.remove('done'); feed.textContent = 'Nourri · Bac 1';
    const w1 = feed.offsetWidth;
    play(feed, R ? [{ opacity: 0.6 }, { opacity: 1 }] : [{ width: `${w0}px` }, { width: `${w1}px` }], R ? 'defaultEffects' : 'fastSpatial', { fill: 'none' });
    feedNext.textContent = 'Repas de 12 h à donner';
  });

  /* ── M11 / M2 : mort ── */
  const eff = $('#n-eff'), val = $('#n-val'), delta = $('#dead-delta');
  setRoll(eff, 1240); setRoll(val, 2418000, ' F');
  function showDelta(text) {
    delta.textContent = text;
    const r = val.getBoundingClientRect(), s = val.parentElement.getBoundingClientRect();
    delta.style.left = `${r.right - s.left}px`; delta.style.top = `${r.top - s.top}px`;
    if (R) { delta.animate([{ opacity: 1 }, { opacity: 1, offset: 0.9 }, { opacity: 0 }], { duration: CH.ambientLoopMs / 2, fill: 'both' }); return; }
    play(delta, [{ opacity: 0, transform: 'translateY(0)' }, { opacity: 1, transform: `translateY(-${CH.riseDp}px)`, offset: 0.4 }, { opacity: 0, transform: `translateY(-${CH.riseDp * 2}px)` }], 'slowSpatial', { duration: CH.celebrationMaxMs * 1.5 });
  }
  $('#dead-go').addEventListener('click', () => { haptic($('#t-dead'), 'confirm'); roll(eff, +eff.dataset.v - 2); roll(val, +val.dataset.v - 2900); showDelta('−2 900 F'); });
  $('#dead-undo').addEventListener('click', () => { if (+eff.dataset.v >= 1240) return; haptic($('#t-dead'), 'tick'); roll(eff, +eff.dataset.v + 2); roll(val, +val.dataset.v + 2900); });

  /* ── M12 / M14 : vente, dépense ── */
  const cash = $('#n-cash'), coin = $('#coin'), gauge = $('#gauge');
  setRoll(cash, 72000, ' F');
  $('#sale-go').addEventListener('click', async () => {
    haptic($('#t-sale'), 'confirm');
    if (!R) {
      const r = cash.getBoundingClientRect(), s = cash.parentElement.getBoundingClientRect();
      coin.style.left = `${r.left - s.left + r.width / 2}px`; coin.style.top = `${r.top - s.top}px`;
      const fall = coin.animate([{ opacity: 1, transform: `translateY(-${CH.riseDp * 4}px) rotate(-45deg)` }, { opacity: 1, transform: 'translateY(0) rotate(-45deg)' }],
        { duration: spring('defaultSpatial').duration, easing: 'cubic-bezier(.55,0,1,.45)', fill: 'none' }); // chute : une loi physique
      await fall.finished;
    }
    roll(cash, +cash.dataset.v + 24000);
    play(cash, [{ transform: 'scale(1.06)' }, { transform: 'none' }], 'fastSpatial');
  });
  let cost = 0.4;
  $('#cost-go').addEventListener('click', () => {
    haptic($('#t-sale'), 'confirm');
    const i = $('i', gauge), w0 = cost; cost = Math.min(1, cost + 0.18);
    i.style.width = `${cost * 100}%`;
    play(i, [{ width: `${w0 * 100}%` }, { width: `${cost * 100}%` }], 'slowSpatial', { fill: 'none' });
    gauge.classList.toggle('warn', cost > 0.8);
    $('#cost-l').textContent = cost > 0.8 ? 'Coût de l’aliment : au-dessus du prévu' : 'Coût de l’aliment ce mois';
    if (cost >= 1) cost = 0.4;
  });

  /* ── M3 / M15 : pesée, eau ── */
  const w = $('#n-w'), band = $('#band i');
  setRoll(w, 175, ' g');
  $('#weigh-go').addEventListener('click', () => {
    haptic($('#t-weigh'), 'confirm');
    roll(w, 182);
    const from = { left: '10%', right: '10%' }, to = { left: '52%', right: '28%' };
    Object.assign(band.style, to);
    play(band, [from, to], 'slowSpatial', { fill: 'none' });
  });
  async function waterTo(v, warn) {
    const water = $('#water'), rip = $('#ripple');
    haptic($('#t-weigh'), warn ? 'reject' : 'confirm');
    $('#water-v').textContent = `O₂ ${v} mg/L`;
    water.classList.toggle('warn', warn);
    play(water, [{ filter: 'saturate(0.6)' }, { filter: 'none' }], 'slowEffects', { fill: 'none' });
    if (!R) play(rip, [{ opacity: 0.9, transform: 'scale(1)' }, { opacity: 0, transform: 'scale(9)' }], 'slowEffects', { duration: CH.celebrationMaxMs, fill: 'both' });
  }
  $('#water-ok').addEventListener('click', () => waterTo('6,4', false));
  $('#water-low').addEventListener('click', () => waterTo('2,8', true));

  /* ── M17 / M18 : chargement, état vide ── */
  const list = $('#list');
  async function load(ms) {
    list.innerHTML = '';
    let shown = false;
    const sk = setTimeout(() => { shown = true; list.innerHTML = '<div class="sk"></div>'.repeat(3); }, CH.skeletonDelayMs);
    await wait(ms); clearTimeout(sk);
    list.innerHTML = ['Vente · Mme Ngo · 24 000 F', 'Nourri · Bac 1 · 12 h 04', 'Mort · Bac 2 · 1'].map((t) => `<div class="li">${t}</div>`).join('');
    [...list.children].forEach((el, i) => play(el, R ? [{ opacity: 0 }, { opacity: 1 }] : [{ opacity: 0, transform: `translateY(${CH.riseDp}px)` }, { opacity: 1, transform: 'none' }], R ? 'defaultEffects' : 'defaultSpatial', { delay: Math.min(i, CH.staggerMaxItems) * CH.staggerMs }));
    list.dataset.note = shown ? 'squelettes montrés' : 'aucun squelette';
  }
  $('#load-fast').addEventListener('click', () => load(120));
  $('#load-slow').addEventListener('click', () => load(1200));
  $('#load-empty').addEventListener('click', () => {
    list.innerHTML = `<svg class="live" viewBox="0 0 280 120" aria-hidden="true"><path class="surf" id="e-surf"/><path class="fish" id="e-fish" d="M0 0c8-6 20-6 26 0c-6 6-18 6-26 0zM26 0l8-6v12z"/></svg><div class="empty-t"><b>Aucun bac pour l’instant</b><span>Ajoutez un premier bac pour suivre ses repas et ses ventes.</span></div>`;
    ambient((t, live) => {
      const surf = $('#e-surf'), fish = $('#e-fish'); if (!surf) return false;
      let d = 'M0 120V50'; for (let x = 0; x <= 280; x += 10) d += `L${x} ${50 + (live ? Math.sin(x / 30 + t / 500) * 4 : 0)}`;
      surf.setAttribute('d', `${d}V120Z`);
      const p = live ? (t % CH.ambientLoopMs) / CH.ambientLoopMs : 0.5;
      fish.setAttribute('transform', `translate(${-30 + p * 330} ${85 + Math.sin(p * 6.28) * 6})`);
      return true;
    });
  });

  /* Ambiance : ambientLoops boucles, puis figée ; en version réduite, figée d'emblée. */
  const ambients = new Set();
  function ambient(draw) {
    const t0 = performance.now(), end = CH.ambientLoops * CH.ambientLoopMs;
    const a = { draw };
    ambients.add(a);
    const step = (now) => {
      if (!ambients.has(a)) return;
      const t = now - t0, live = !R && t < end;
      if (draw(live ? t : end, live) === false) { ambients.delete(a); return; }
      if (live) requestAnimationFrame(step); else ambients.delete(a);
    };
    requestAnimationFrame(step);
    return a;
  }

  /* ── M16 : célébrations ── */
  $('#lot-go').addEventListener('click', () => {
    const lot = $('#lot'), stamp = $('#stamp');
    haptic($('#t-party'), 'confirm');
    play(stamp, R ? [{ opacity: 0 }, { opacity: 1 }] : [{ opacity: 0, transform: 'scale(1.8) rotate(-8deg)' }, { opacity: 1, transform: 'rotate(-4deg)' }], R ? 'defaultEffects' : 'fastSpatial');
    if (R) return;
    $$('.drop', lot).forEach((d) => d.remove());
    for (let i = 0; i < 9; i++) {
      const d = document.createElement('span'); d.className = 'coin drop'; lot.appendChild(d);
      const a = (i / 8) * Math.PI, rx = Math.cos(a) * CH.riseDp * 5, ry = -Math.sin(a) * CH.riseDp * 3;
      d.style.left = '50%'; d.style.top = '50%';
      d.animate([{ opacity: 1, transform: 'translate(0,0) rotate(-45deg) scale(.6)' }, { opacity: 1, transform: `translate(${rx}px, ${ry}px) rotate(-45deg)`, offset: 0.5 }, { opacity: 0, transform: `translate(${rx * 1.1}px, ${ry + CH.riseDp * 3}px) rotate(-45deg) scale(.7)` }],
        { duration: CH.celebrationMaxMs, easing: spring('slowEffects').easing, fill: 'both' }).finished.then(() => d.remove());
    }
  });
  $('#debt-go').addEventListener('click', async () => {
    const debt = $('#debt'), i = $('#debt-i'), check = $('#check');
    haptic($('#t-party'), 'confirm');
    i.style.width = '100%'; debt.classList.add('ok'); $('#debt-v').textContent = 'soldée';
    if (!R) await play(i, [{ width: '70%' }, { width: '100%' }], 'slowSpatial', { fill: 'none' }).finished;
    check.animate([{ strokeDashoffset: 30 }, { strokeDashoffset: 0 }], { ...spring('defaultEffects'), duration: R ? 0 : spring('defaultEffects').duration * 2 });
  });
  const $$ = (s, r = document) => [...r.querySelectorAll(s)];

  /* ── M19 / M20 : jumeau du bac ── */
  const twin = $('#twin');
  let level = 0.55;
  twin.innerHTML = '<rect class="deep" x="0" y="0" width="320" height="200"/><path class="surf" id="tw-surf"/>' +
    Array.from({ length: 12 }, (_, k) => `<path class="fish" id="tw-f${k}" d="M0 0c5-4 13-4 17 0c-4 4-12 4-17 0zM17 0l6-4v8z"/>`).join('') +
    Array.from({ length: 6 }, (_, k) => `<circle class="bub" id="tw-b${k}" r="${2 + (k % 3)}"/>`).join('');
  function drawTwin(t, live) {
    const top = 200 - level * 200;
    let d = `M0 200V${top}`; for (let x = 0; x <= 320; x += 10) d += `L${x} ${top + (live ? Math.sin(x / 40 + t / 700) * 3 : 0)}`;
    $('#tw-surf').setAttribute('d', `${d}V200Z`);
    for (let k = 0; k < 12; k++) {
      const sp = 0.6 + (k % 4) * 0.15, dir = k % 2 ? 1 : -1, p = ((t / CH.ambientLoopMs) * sp + k / 12) % 1;
      const x = dir > 0 ? -25 + p * 370 : 345 - p * 370, y = top + 18 + ((k * 37) % Math.max(20, 180 - top - 10));
      $(`#tw-f${k}`).setAttribute('transform', `translate(${x} ${y}) scale(${dir} 1)`);
    }
    for (let k = 0; k < 6; k++) {
      const p = ((t / (CH.ambientLoopMs / 2)) + k / 6) % 1, b = $(`#tw-b${k}`);
      b.setAttribute('cx', 290 + Math.sin(p * 9 + k) * 4); b.setAttribute('cy', 195 - p * (195 - top)); b.setAttribute('opacity', live ? 1 - p : 0);
    }
    return true;
  }
  let twinAmb = null;
  const wake = () => { if (twinAmb) ambients.delete(twinAmb); twinAmb = ambient(drawTwin); };
  $('#twin-go').addEventListener('click', wake);
  $('#twin-up').addEventListener('click', () => {
    // Le niveau suit la saisie (M20) : animation de la valeur, l'ambiance reprend autour.
    const l0 = level, l1 = level > 0.75 ? 0.45 : level + 0.15, holder = document.createElement('i');
    if (R) { level = l1; drawTwin(0, false); return; }
    const anim = holder.animate([{ opacity: l0 }, { opacity: l1 }], { ...spring('slowSpatial'), fill: 'forwards' });
    const f = () => { level = +getComputedStyle(holder).opacity; if (anim.playState === 'running') requestAnimationFrame(f); else level = l1; };
    document.body.appendChild(holder); holder.style.display = 'none';
    anim.finished.then(() => holder.remove());
    requestAnimationFrame(f); wake();
  });

  /* ── M21 : palette ── */
  const sws = $('#sws');
  sws.innerHTML = PAL.list.filter((p) => p.id !== 'dynamic').map((p) => `<button type="button" data-p="${p.id}" data-palette="${p.id}" data-theme="${st.theme}" aria-label="${p.label}" aria-pressed="${p.id === st.palette}"></button>`).join('');
  sws.addEventListener('click', (e) => {
    const b = e.target.closest('button[data-p]'); if (!b) return;
    const r = b.getBoundingClientRect(), x = r.left + r.width / 2, y = r.top + r.height / 2;
    const swap = () => { st.palette = b.dataset.p; applyTheme(); };
    if (R || !document.startViewTransition) { swap(); return; }
    const vt = document.startViewTransition(swap);
    vt.ready.then(() => {
      const far = Math.hypot(Math.max(x, innerWidth - x), Math.max(y, innerHeight - y));
      document.documentElement.animate({ clipPath: [`circle(0 at ${x}px ${y}px)`, `circle(${far}px at ${x}px ${y}px)`] },
        { ...spring('defaultSpatial'), fill: 'none', pseudoElement: '::view-transition-new(root)' });
    });
  });

  /* ── Page ── */
  function applyTheme() {
    root.dataset.theme = st.theme; root.dataset.palette = st.palette;
    $$('button[data-p]', sws).forEach((b) => { b.dataset.theme = st.theme; b.setAttribute('aria-pressed', String(b.dataset.p === st.palette)); });
    document.body.classList.toggle('reduce', R);
    const p = new URLSearchParams({ theme: st.theme, couleurs: st.palette }); if (R) p.set('reduit', '1');
    history.replaceState(null, '', `?${p}`);
    controls();
  }
  function controls() {
    $('#ctl').innerHTML = `<div class="demo-seg" role="group" aria-label="Thème"><button type="button" data-t="light" aria-pressed="${st.theme === 'light'}">Clair</button><button type="button" data-t="dark" aria-pressed="${st.theme === 'dark'}">Sombre</button></div>
      <div class="demo-seg" role="group" aria-label="Animations"><button type="button" data-r="0" aria-pressed="${!R}">Animations</button><button type="button" data-r="1" aria-pressed="${R}">Réduire les animations</button></div>`;
  }
  $('#ctl').addEventListener('click', (e) => {
    const t = e.target.closest('[data-t]'), r = e.target.closest('[data-r]');
    if (t) st.theme = t.dataset.t;
    if (r) R = r.dataset.r === '1';
    if (t || r) { applyTheme(); wake(); }
  });
  applyTheme();
  wake();
})();
