/* Moteur commun des maquettes de directions.
   Données d'EXEMPLE (aucune donnée réelle d'Audrey). L'heure est fixée à 08:20 (horloge injectée, R7).
   Chaque direction appelle Pisca.start({ name, shells, screens }) ; le moteur gère l'appareil, le
   thème, la navigation, les saisies, l'annulation et la palette de commandes. */
(() => {
  'use strict';

  // ── Données d'exemple ──────────────────────────────────────────────
  const PRICE = 2000;          // F/kg, prix de vente moyen (exemple)
  const NOW = 8 * 60 + 20;     // 08:20
  const S = {
    bacs: {
      A: { id: 'A', name: 'Bac A', count: { est: 158, lo: 154, hi: 161 }, w: { est: 420, lo: 395, hi: 445 }, maxKg: 100, sampled: 'pesée du 2 déc.', meal: 2.2, boxes: 12 },
      B: { id: 'B', name: 'Bac B', count: { est: 127, lo: 121, hi: 131 }, w: { est: 380, lo: 330, hi: 430 }, maxKg: 100, sampled: 'pesée du 18 nov.', meal: 1.8, boxes: 10 },
    },
    stock: 21.0,               // kg de granulé 6 mm
    costPerKg: 1080,
    cash: { especes: 38500, momo: 61200, om: 12000 },
    tasks: [
      { id: 't1', at: 8 * 60, kind: 'feed', bac: 'A', done: true },
      { id: 't2', at: 8 * 60 + 15, kind: 'feed', bac: 'B', done: false },
      { id: 't3', at: 12 * 60, kind: 'water', bac: 'A', done: false, label: 'Changer 30 % de l’eau', detail: 'Bac A · environ 600 L' },
      { id: 't4', at: 17 * 60 + 30, kind: 'feed', bac: 'A', done: false },
      { id: 't5', at: 17 * 60 + 45, kind: 'feed', bac: 'B', done: false },
      { id: 't6', at: 19 * 60, kind: 'money', done: false, label: 'Encaisser Mme Ngo', detail: '4 500 F · crédit du 28 nov.' },
    ],
    sales: [
      { who: 'Mme Ngo', what: '3 poissons · 2,4 kg', amount: 4800, how: 'Espèces', when: 'hier' },
      { who: 'Restaurant Le Fleuve', what: '6 kg', amount: 12000, how: 'Crédit', when: 'lun.' },
      { who: 'Paul T.', what: '2 poissons · 1,5 kg', amount: 3000, how: 'MoMo', when: 'sam.' },
    ],
    credit: [{ who: 'Restaurant Le Fleuve', amount: 12000, age: '3 jours' }, { who: 'Mme Ngo', amount: 4500, age: '12 jours' }],
    months: [
      ['janv', 182000, 'sun'], ['févr', 151000, 'cloud'], ['mars', 96000, 'cloud'], ['avr', 41000, 'storm'], ['mai', 22000, 'storm'], ['juin', 138000, 'sun'],
      ['juil', 171000, 'sun'], ['août', 120000, 'cloud'], ['sept', 64000, 'cloud'], ['oct', 30000, 'storm'], ['nov', 88000, 'cloud'], ['déc', 111700, 'cloud'],
    ],
  };
  const MONTH_NOW = 11;

  // ── Formats (fr-FR : espace fine insécable en séparateur, espace insécable avant F) ──
  const nf = new Intl.NumberFormat('fr-FR');
  const nf1 = new Intl.NumberFormat('fr-FR', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
  const F = n => nf.format(Math.round(n)) + ' F';
  const SF = n => (n > 0 ? '+' : n < 0 ? '−' : '') + nf.format(Math.abs(Math.round(n))) + ' F';
  const KG = n => nf1.format(n) + ' kg';
  const HH = m => String(Math.floor(m / 60)).padStart(2, '0') + ':' + String(m % 60).padStart(2, '0');
  const bacKg = b => b.count.est * b.w.est / 1000;
  const bio = b => ({ est: bacKg(b), lo: b.count.lo * b.w.lo / 1000, hi: b.count.hi * b.w.hi / 1000 });
  const lotValue = () => Object.values(S.bacs).reduce((s, b) => s + bacKg(b) * PRICE, 0);
  const cashTotal = () => S.cash.especes + S.cash.momo + S.cash.om;
  const creditTotal = () => S.credit.reduce((s, c) => s + c.amount, 0);

  // ── Icônes (traits 24 px) ──────────────────────────────────────────
  const P = {
    today: '<circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M2 12h2M20 12h2M5 5l1.5 1.5M17.5 17.5 19 19M5 19l1.5-1.5M17.5 6.5 19 5"/>',
    bacs: '<path d="M3 7v9a3 3 0 0 0 3 3h12a3 3 0 0 0 3-3V7"/><path d="M5 12c2-1.5 3.5-1.5 5 0s3.5 1.5 5 0 3.5-1.5 4 0"/>',
    sales: '<path d="M3 12V4h8l9 9-8 8z"/><circle cx="7.5" cy="8.5" r="1.5"/>',
    money: '<ellipse cx="12" cy="6" rx="7" ry="3"/><path d="M5 6v6c0 1.7 3.1 3 7 3s7-1.3 7-3V6M5 12v6c0 1.7 3.1 3 7 3s7-1.3 7-3v-6"/>',
    feed: '<path d="M4 11h16a8 8 0 0 1-16 0z"/><path d="M9 7.5c0-1 1-1.5 1-2.5M13 7.5c0-1 1-1.5 1-2.5"/>',
    dead: '<path d="M3 12c2.5-3.5 6-5 9.5-5 3 0 5.5 1.5 7.5 3.5l2-2v7l-2-2c-2 2-4.5 3.5-7.5 3.5-3.5 0-7-1.5-9.5-5z"/><path d="M6 10.5l2.5 2.5M8.5 10.5 6 13"/>',
    sale: '<path d="M6 7h12l-1 12H7z"/><path d="M9 7a3 3 0 0 1 6 0"/>',
    expense: '<rect x="3" y="6" width="18" height="13" rx="2"/><path d="M3 10h18M16 15h2"/>',
    weigh: '<path d="M5 20h14l-2-11H7z"/><circle cx="12" cy="6" r="2"/><path d="M12 13l2-2"/>',
    water: '<path d="M12 3s6 6.5 6 11a6 6 0 0 1-12 0c0-4.5 6-11 6-11z"/>',
    plus: '<path d="M12 5v14M5 12h14"/>', close: '<path d="M6 6l12 12M18 6 6 18"/>',
    search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>', menu: '<path d="M4 7h16M4 12h16M4 17h10"/>',
    back: '<path d="M15 5l-7 7 7 7"/>', check: '<path d="M5 12.5l4.5 4.5L19 7"/>', chev: '<path d="M9 5l7 7-7 7"/>',
    bulb: '<path d="M9 18h6M10 21h4M12 3a6 6 0 0 0-3.5 10.9c.6.5 1 1.3 1 2.1h5c0-.8.4-1.6 1-2.1A6 6 0 0 0 12 3z"/>',
    clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>', alert: '<path d="M12 3 2 20h20z"/><path d="M12 10v4M12 17v.5"/>',
    coin: '<circle cx="12" cy="12" r="8"/><path d="M9.5 9.5h4a1.5 1.5 0 0 1 0 3h-3a1.5 1.5 0 0 0 0 3h4M12 8v1.5M12 15.5V17"/>',
    sun: '<circle cx="12" cy="12" r="4"/><path d="M12 3v2M12 19v2M3 12h2M19 12h2M5.6 5.6 7 7M17 17l1.4 1.4M5.6 18.4 7 17M17 7l1.4-1.4"/>',
    cloud: '<path d="M7 18a4 4 0 0 1 0-8 5 5 0 0 1 9.6-1A4.5 4.5 0 0 1 17 18z"/>',
    storm: '<path d="M7 15a4 4 0 0 1 0-8 5 5 0 0 1 9.6-1A4.5 4.5 0 0 1 17 15"/><path d="m12 13-2 4h4l-2 4"/>',
    bell: '<path d="M6 16V11a6 6 0 0 1 12 0v5l2 2H4z"/><path d="M10 21h4"/>', gear: '<circle cx="12" cy="12" r="3"/><path d="M12 2v3M12 19v3M4.2 4.2l2.1 2.1M17.7 17.7l2.1 2.1M2 12h3M19 12h3M4.2 19.8l2.1-2.1M17.7 6.3l2.1-2.1"/>',
    report: '<path d="M5 3h10l4 4v14H5z"/><path d="M9 13v4M12 10v7M15 14v3"/>', health: '<path d="M12 21s-8-4.5-8-11a4.5 4.5 0 0 1 8-2.8A4.5 4.5 0 0 1 20 10c0 6.5-8 11-8 11z"/>',
    panel: '<rect x="3" y="4" width="18" height="16" rx="2"/><path d="M9 4v16"/>',
    help: '<circle cx="12" cy="12" r="9"/><path d="M9.5 9.5a2.5 2.5 0 1 1 3.5 2.3c-.6.3-1 .9-1 1.6v.6M12 17v.5"/>',
  };
  const I = (n, cls = '') => `<svg class="ic ${cls}" viewBox="0 0 24 24" aria-hidden="true">${P[n] || ''}</svg>`;

  const ENTRIES = [
    { k: 'nourri', key: 'N', label: 'Nourri', ic: 'feed' , kw: 'repas nourrir aliment feed meal' },
    { k: 'mort', key: 'M', label: 'Mort', ic: 'dead' , kw: 'mortalite deces dead death' },
    { k: 'vente', key: 'V', label: 'Vente', ic: 'sale' , kw: 'vendre client sale sell' },
    { k: 'depense', key: 'D', label: 'Dépense', ic: 'expense' , kw: 'achat cout expense cost' },
    { k: 'pesee', key: 'P', label: 'Pesée', ic: 'weigh' , kw: 'peser poids weigh weight' },
    { k: 'eau', key: 'E', label: 'Eau', ic: 'water' , kw: 'oxygene temperature ph water' },
  ];
  const DEST = [
    { k: 'today', label: 'Aujourd’hui', ic: 'today' , kw: 'accueil journee today home' },
    { k: 'bacs', label: 'Bacs', ic: 'bacs' , kw: 'bassin etang tank pond' },
    { k: 'sales', label: 'Ventes', ic: 'sales' , kw: 'ventes clients sales' },
    { k: 'money', label: 'Argent', ic: 'money' , kw: 'tresorerie caisse money cash' },
  ];

  // ── Composants (HTML) ──────────────────────────────────────────────
  const taskTitle = t => t.kind === 'feed' ? `Nourrir le bac ${t.bac}` : t.label;
  const taskDetail = t => t.kind === 'feed' ? `${KG(S.bacs[t.bac].meal)} de granulé 6 mm · ${S.bacs[t.bac].boxes} boîtes` : t.detail;
  const taskState = t => t.done ? 'done' : (t.at <= NOW + 10 && !t.done ? 'now' : 'upcoming');

  function moneyText(key, value, cls = 'money-large') {
    return `<span class="money ${cls} num" data-money="${key}" aria-live="polite"><span class="v">${F(value)}</span></span>`;
  }

  function rangeFigure(bacId, what = 'count') {
    const b = S.bacs[bacId], r = b[what];
    const unit = what === 'count' ? ' poissons' : ' g';
    const span = what === 'count' ? [r.lo - 15, r.hi + 15] : [r.lo - 80, r.hi + 80];
    const pos = v => ((v - span[0]) / (span[1] - span[0]) * 100).toFixed(1) + '%';
    const wide = (r.hi - r.lo) / r.est > 0.06;
    return `<div class="range" data-range="${bacId}-${what}" data-span="${span}">
      <div class="spread"><span class="money-medium num">≈ <span data-t="est">${nf.format(r.est)}</span>${unit}</span>
        ${wide ? `<button class="pill attention" data-entry="pesee" data-bac="${bacId}" style="border:0">${I('weigh', 's')} Pèse pour préciser</button>` : ''}</div>
      <div class="rule" aria-hidden="true"><span class="band" style="left:${pos(r.lo)};width:calc(${pos(r.hi)} - ${pos(r.lo)})"></span><span class="est" style="left:${pos(r.est)}"></span></div>
      <div class="spread figure-range num mut"><span>entre <b data-t="lo">${nf.format(r.lo)}</b> et <b data-t="hi">${nf.format(r.hi)}</b></span><span>${b.sampled}</span></div>
      <span class="vh">Environ ${r.est}${unit}, entre ${r.lo} et ${r.hi}, d'après la ${b.sampled}</span>
    </div>`;
  }

  function feedButton(t) {
    const st = taskState(t);
    if (t.kind === 'water') return `<button class="feed ${t.done ? 'done' : 'upcoming compact'}" data-task-act="${t.id}" aria-label="Eau changée, ${S.bacs[t.bac].name}">${t.done ? I('check') + 'Fait' : I('water')}</button>`;
    if (t.kind === 'money') return `<button class="feed upcoming compact" data-entry="vente" aria-label="Encaisser maintenant">${I('coin')}</button>`;
    const cls = t.done ? 'done' : st === 'now' ? (t.at < NOW ? 'late' : '') : 'upcoming';
    const lbl = t.done ? I('check') + 'Nourri' : st === 'now' ? 'Nourri' : I('feed');
    if (!t.done && st !== 'now') return `<button class="feed upcoming compact" data-feed="${t.id}" aria-label="Nourrir maintenant le ${S.bacs[t.bac].name}, repas prévu à ${HH(t.at)}">${lbl}</button>`;
    return `<button class="feed ${cls}" data-feed="${t.id}" aria-label="Nourri, ${S.bacs[t.bac].name}, ${nf1.format(S.bacs[t.bac].meal)} kilos, repas de ${HH(t.at)}">${lbl}</button>`;
  }

  function taskRow(t) {
    const st = taskState(t);
    return `<div class="task ${st}" data-task="${t.id}">
      <div class="when"><div class="clock num">${HH(t.at)}</div>${st === 'now' && t.at < NOW ? `<div class="t-body-s" style="color:var(--c-tertiary)">+${NOW - t.at} min</div>` : ''}</div>
      <div><p class="t-title-m">${taskTitle(t)}</p><p class="t-body-m mut">${taskDetail(t)}</p></div>
      ${feedButton(t)}
    </div>`;
  }
  const taskList = (filter = () => true) => `<div class="stack" style="gap:4px" role="list">${S.tasks.filter(filter).map(taskRow).join('')}</div>`;

  // Deux événements à moins de 70 min l'un de l'autre se chevaucheraient : le second descend d'un couloir.
  const lane = (all, i) => { let l = 0; for (let j = i - 1; j >= 0 && all[i].at - all[j].at < 70; j--) l = 1 - lane(all, j); return l; };
  function ribbon() {
    const start = 6 * 60, end = 22 * 60, pos = m => ((m - start) / (end - start) * 100).toFixed(2) + '%';
    const icon = t => t.kind === 'feed' ? 'feed' : t.kind === 'water' ? 'water' : 'coin';
    return `<div class="ribbon" role="img" aria-label="Journée : ${S.tasks.filter(t => t.done).length} tâches faites sur ${S.tasks.length}, il est ${HH(NOW)}">
      <div class="past" style="width:${pos(NOW)}"></div>
      ${S.tasks.map((t, i, all) => `<button class="ev ${t.done ? 'done' : taskState(t) === 'now' ? 'due' : ''} ${lane(all, i) ? 'lane2' : ''}" data-ev="${t.id}" style="left:${pos(t.at)}" title="${HH(t.at)} · ${taskTitle(t)}" ${t.kind === 'feed' && !t.done ? `data-feed="${t.id}"` : ''}>${I(t.done ? 'check' : icon(t))}</button>`).join('')}
      <div class="now" style="left:${pos(NOW)}"><b class="num">${HH(NOW)}</b></div>
      <div class="hours t-body-s mut num">${[6, 9, 12, 15, 18, 21].map(h => `<span>${h} h</span>`).join('')}</div>
    </div>`;
  }

  function advisorCards(max = 2) {
    const cards = [
      { lvl: 'attention', word: 'À faire', ic: 'clock', title: 'Commande ton aliment 6 mm avant jeudi', fig: '34 000 F à prévoir', why: `Il te reste <b data-text="days">${Math.floor(S.stock / 4)}</b> jours d’aliment et ton fournisseur livre en 4 jours.`, act: 'Préparer la commande', src: 'Règle R2 · stock du jour' },
      { lvl: 'info', word: 'Conseil', ic: 'bulb', title: 'Pèse le bac B cette semaine', fig: '± 5 000 F d’incertitude', why: 'Dernière pesée il y a 22 jours : la valeur du bac B est connue à ± 5 000 F près.', act: 'Peser maintenant', entry: 'pesee', src: 'Règle R10 · pesée du 18 nov.' },
    ];
    return cards.slice(0, max).map(c => `<article class="card advisor ${c.lvl}">
      <div class="lvl t-label-s">${I(c.ic, 's')}${c.word}</div>
      <h3 class="t-title-m" style="margin:6px 0 2px">${c.title}</h3>
      <div class="money-medium num">${c.fig}</div>
      <p class="t-body-m mut" style="margin:6px 0 12px">${c.why}</p>
      <div class="row" style="gap:8px;flex-wrap:wrap"><button class="btn tonal" ${c.entry ? `data-entry="${c.entry}" data-bac="B"` : 'data-toast="Commande préparée : 2 sacs de 6 mm (maquette)"'}>${c.act}</button><button class="btn text" data-toast="Noté : ce conseil ne t’aide pas. Merci.">Pas pertinent</button></div>
      <div class="src" style="margin-top:8px">${c.src}</div>
    </article>`).join('');
  }

  function lotValueCard(hero = true) {
    const kg = Object.values(S.bacs).reduce((s, b) => s + bacKg(b), 0);
    return `<section class="card" aria-label="Valeur du lot">
      <div class="t-label-s mut"><span class="money-mark"></span>Ton lot vaut aujourd’hui</div>
      ${moneyText('lot', lotValue(), hero ? 'money-hero' : 'money-large')}
      <div class="t-body-m mut num" data-text="lotSub">${nf.format(Object.values(S.bacs).reduce((s, b) => s + b.count.est, 0))} poissons · ${KG(kg)} · à ${F(PRICE)}/kg</div>
    </section>`;
  }

  function stockCard() {
    const days = S.stock / 4;
    return `<section class="card" aria-label="Stock d'aliment">
      <div class="spread"><span class="t-title-s">Aliment 6 mm</span><span class="pill ${days < 7 ? 'attention' : 'success'}">${I(days < 7 ? 'clock' : 'check', 's')}<span data-text="days">${Math.floor(days)}</span> jours</span></div>
      <div class="money-large num" data-text="stock">${KG(S.stock)}</div>
      <div class="t-body-m mut">4,0 kg par jour pour tes deux bacs</div>
    </section>`;
  }

  function tankTwin(bacId, big = false) {
    const b = S.bacs[bacId];
    // Le niveau d'eau traduit la biomasse (effectif × poids) rapportée à la charge maximale du bac :
    // c'est elle qui porte l'incertitude réelle (sur l'effectif seul, la bande ferait 5 px).
    const H = 120, top = 18, depth = H - top - 8, m = bio(b);
    const lvl = v => top + depth * (1 - v / b.maxKg);
    const yLo = lvl(m.lo), yHi = lvl(m.hi), yEst = lvl(m.est);
    const fishes = Array.from({ length: Math.round(b.count.est / 22) }, (_, i) => {
      const x = 30 + (i * 37) % 140, y = yEst + 12 + (i * 23) % Math.max(10, (H - 14 - yEst - 12));
      return `<path class="fish" transform="translate(${x} ${y}) scale(.9)" d="M0 0c4-4 10-5 15-3l6-4-1 6 1 6-6-4c-5 2-11 1-15-1z"/>`;
    }).join('');
    return `<div class="twin" data-twin="${bacId}" role="img" aria-label="${b.name} : environ ${Math.round(m.est)} kilos de poisson, entre ${Math.round(m.lo)} et ${Math.round(m.hi)}, pour ${b.maxKg} au maximum">
      <svg viewBox="0 0 220 ${H}">
        <rect class="water" x="12" width="196" rx="10" style="y:${yEst}px;height:${H - 8 - yEst}px"/>
        <rect class="band" x="12" width="196" style="y:${yHi}px;height:${yLo - yHi}px"/>
        <line class="bandline" x1="12" x2="208" y1="${yHi}" y2="${yHi}" data-l="hi"/><line class="bandline" x1="12" x2="208" y1="${yLo}" y2="${yLo}" data-l="lo"/>
        ${fishes}
        <path class="wall" d="M10 ${top - 6}V${H - 18}a10 10 0 0 0 10 10h180a10 10 0 0 0 10-10V${top - 6}"/>
      </svg>
      ${big ? '' : ''}
    </div>`;
  }

  function bacCard(bacId, opts = {}) {
    const b = S.bacs[bacId];
    return `<article class="card" aria-label="${b.name}">
      <div class="spread"><h3 class="t-title-l">${b.name}</h3><span class="pill money"><span class="money-mark"></span><span class="num" data-text="bacValue-${bacId}">${F(bacKg(b) * PRICE)}</span></span></div>
      ${tankTwin(bacId)}
      ${rangeFigure(bacId, 'count')}
      ${opts.weight ? `<div style="margin-top:12px">${rangeFigure(bacId, 'w')}</div>` : ''}
    </article>`;
  }

  function weather() {
    return `<div class="weather" role="list" aria-label="Météo de la trésorerie sur 12 mois">${S.months.map(([m, v, w], i) =>
      `<div class="m ${w} ${i === MONTH_NOW ? 'now' : ''}" role="listitem" title="${m} : ${F(v)}">${I(w, 's')}<small>${m}</small><span class="vh">${m} : ${w === 'sun' ? 'ensoleillé' : w === 'storm' ? 'orageux' : 'nuageux'}, ${F(v)}</span></div>`).join('')}</div>
      <div class="row t-body-s mut" style="margin-top:8px;gap:16px"><span class="row" style="gap:4px">${I('sun', 's')} plus de 120 000 F</span><span class="row" style="gap:4px">${I('cloud', 's')} 45 à 120 000</span><span class="row" style="gap:4px">${I('storm', 's')} sous 45 000 : un achat d’aliment ne passe pas</span></div>`;
  }

  function costGauge() {
    const c = S.costPerKg, max = 2000, pct = c / PRICE;
    const cls = pct >= 1 ? 'risk' : pct >= .85 ? 'attention' : '';
    return `<section class="card" aria-label="Coût de revient">
      <div class="spread"><span class="t-title-s">Ton kg te revient à</span><span class="t-body-s mut">vendu ${F(PRICE)}</span></div>
      <div class="money-large num">${F(c)}<span class="t-body-m mut"> /kg</span></div>
      <div class="gauge" style="margin:14px 0 8px" role="img" aria-label="Coût ${c} francs le kilo, prix ${PRICE}, marge ${PRICE - c} francs le kilo">
        <div class="fill ${cls}" style="width:${(c / max * 100).toFixed(1)}%"><span style="width:68%"></span><span style="width:20%"></span></div>
        <div class="mark" style="left:100%"></div></div>
      <div class="spread t-body-s mut"><span>aliment 68 % · alevins 20 % · autres 12 %</span><b class="gain num">marge ${F(PRICE - c)}/kg</b></div>
    </section>`;
  }

  function cashCard() {
    const row = (k, l) => `<div class="spread" style="min-height:40px"><span class="t-body-m">${l}</span><span class="money-small num" data-money="cash-${k}"><span class="v">${F(S.cash[k])}</span></span></div>`;
    return `<section class="card" aria-label="Caisses">
      <div class="spread"><span class="t-title-s">Tes caisses</span>${moneyText('cash', cashTotal(), 'money-medium')}</div>
      ${row('especes', 'Espèces')}${row('momo', 'MoMo pro')}${row('om', 'OM pro')}
    </section>`;
  }

  function salesList() {
    return `<section class="card" aria-label="Ventes récentes"><div class="spread"><span class="t-title-s">Ventes récentes</span><button class="btn text" data-entry="vente">${I('plus', 's')}Vendre</button></div>
      <div data-list="sales">${S.sales.map(s => `<div class="spread" style="min-height:56px;border-top:1px solid var(--c-outline-variant)"><div><div class="t-title-s">${s.who}</div><div class="t-body-s mut">${s.what} · ${s.when}</div></div><div style="text-align:right"><div class="money-small num">${F(s.amount)}</div><div class="t-body-s ${s.how === 'Crédit' ? '' : 'mut'}" ${s.how === 'Crédit' ? 'style="color:var(--c-tertiary)"' : ''}>${s.how}</div></div></div>`).join('')}</div></section>`;
  }

  function creditCard() {
    return `<section class="card" aria-label="On te doit"><div class="spread"><span class="t-title-s">On te doit</span>${moneyText('credit', creditTotal(), 'money-medium')}</div>
      ${S.credit.map(c => `<div class="spread" style="min-height:56px"><div><div class="t-title-s">${c.who}</div><div class="t-body-s mut">depuis ${c.age}</div></div><button class="btn outline" data-toast="Rappel WhatsApp préparé pour ${c.who} (maquette)">Relancer</button></div>`).join('')}</section>`;
  }

  // ── État de l'interface ────────────────────────────────────────────
  let cfg, device = 'phone', theme = matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light', screen = 'today', history = [];
  const $ = (s, r = document) => r.querySelector(s), $$ = (s, r = document) => [...r.querySelectorAll(s)];
  let root, undoFn = null, toastTimer = null;

  // ── Couleurs : préférence par appareil (ici, par navigateur), appliquée sans rechargement ──
  const PAL = window.PISCA_PALETTES || { default: 'eau-profonde', list: [] };
  const PAL_KEY = 'pisca.couleurs';
  let palette = (() => { try { return localStorage.getItem(PAL_KEY) || PAL.default; } catch (e) { return PAL.default; } })();
  // Sur desktop et web, comme sur Android < 12, « Dynamique » n'existe pas : repli sur la palette par défaut.
  const dynamicAvailable = () => device === 'phone';
  const effectivePalette = () => (palette === 'dynamic' && !dynamicAvailable()) ? PAL.default : palette;
  const TY = window.PISCA_TYPE || { default: 'pisca', list: [], textScale: { steps: [1], default: 1, maxCombined: 2 } };
  const store = (k, d) => { try { return localStorage.getItem(k) ?? d; } catch (e) { return d; } };
  const keep = (k, v) => { try { localStorage.setItem(k, v); } catch (e) { /* stockage indisponible : choix gardé pour la session */ } };
  let police = store('pisca.police', TY.default);
  let textScale = +store('pisca.taille', TY.textScale.default);
  let systemScale = 1; // simulation de la taille système, dans la maquette seulement
  const combined = () => Math.min(TY.textScale.maxCombined, textScale * systemScale);
  const pct = x => `${Math.round(x * 100)} %`;
  const kb = b => `${new Intl.NumberFormat('fr-FR').format(Math.round(b / 1000))} Ko`;
  // Les polices des autres accords ne se chargent que lorsque la rubrique Apparence les montre.
  let fontsLoaded = false;
  function loadPairingFonts() {
    if (fontsLoaded) return; fontsLoaded = true;
    const fams = [...new Set(TY.list.flatMap(t => [t.display, t.text]))].filter(f => !/^(Sora|Figtree)$/.test(f));
    const l = document.createElement('link'); l.rel = 'stylesheet';
    l.href = `https://fonts.googleapis.com/css2?${fams.map(f => `family=${f.replace(/ /g, '+')}:wght@400;600;700`).join('&')}&display=swap`;
    document.head.appendChild(l);
  }
  function applyType() {
    if (!root) return;
    if (police !== TY.default) loadPairingFonts();
    root.dataset.police = police;
    root.style.setProperty('--text-scale', combined());
    $$('[data-pol]').forEach(b => b.setAttribute('aria-checked', String(b.dataset.pol === police)));
    $$('[data-size-out]').forEach(e => { e.textContent = pct(textScale); });
    $$('[data-size-note]').forEach(e => { e.innerHTML = sizeNote(); });
    $$('[data-sys]').forEach(b => b.setAttribute('aria-pressed', String(+b.dataset.sys === systemScale)));
  }
  function sizeNote() {
    const raw = textScale * systemScale, cap = raw > TY.textScale.maxCombined;
    return `Taille réelle : ${pct(textScale)} dans Pisca × ${pct(systemScale)} du téléphone = <b>${pct(combined())}</b>${cap ? ` (plafonnée à ${pct(TY.textScale.maxCombined)})` : ''}.`;
  }
  function setPolice(id) { police = id; keep('pisca.police', id); swap(() => applyType()); }
  function setTextScale(i) { textScale = TY.textScale.steps[i]; keep('pisca.taille', textScale); applyType(); }

  function applyPalette() {
    if (!root) return;
    root.dataset.palette = effectivePalette();
    $$('[data-sw-theme]').forEach(e => { e.dataset.theme = theme; });
    $$('[data-pal]').forEach(b => {
      b.setAttribute(b.getAttribute('role') === 'radio' ? 'aria-checked' : 'aria-pressed', String(b.dataset.pal === palette));
      if (b.dataset.pal === 'dynamic') b.setAttribute('aria-disabled', String(!dynamicAvailable()));
    });
    $$('[data-pal-note]').forEach(e => { e.innerHTML = paletteNote(); });
  }
  function setPalette(id) {
    if (id === 'dynamic' && !dynamicAvailable()) { toast('Dynamique : Android 12 et plus. Ici, Pisca garde Eau profonde.'); return; }
    palette = id;
    try { localStorage.setItem(PAL_KEY, id); } catch (e) { /* stockage indisponible : choix gardé pour la session */ }
    swap(applyPalette);
  }
  const palMeta = id => PAL.list.find(p => p.id === id) || PAL.list[0];
  function paletteNote() {
    const m = palMeta(palette);
    if (palette === 'dynamic' && !dynamicAvailable()) return `<b>Dynamique</b> n’est pas disponible ici : les couleurs du fond d’écran existent sur Android 12 et plus. Pisca affiche <b>${palMeta(PAL.default).label}</b>.`;
    if (palette === 'dynamic') return `<b>Dynamique</b> · ${m.terrain}. <span class="mut">Aperçu simulé avec un fond d’écran d’exemple.</span>`;
    return `<b>${m.label}</b> · ${m.terrain}.`;
  }
  // Pastille de choix (PaletteSwatch, composants.md §8). Ses couleurs viennent de la palette
  // qu'elle montre : data-palette et data-theme sont posés sur la pastille elle-même.
  const swatch = p => `<button class="swatch" role="radio" data-pal="${p.id}" aria-checked="${p.id === palette}" aria-label="${p.label}">
      <span class="sw" data-palette="${p.id}" data-sw-theme data-theme="${theme}"><i class="a"></i><i class="b"></i><i class="c"></i>${p.id === 'dynamic' ? '<i class="wp" aria-hidden="true"></i>' : ''}<i class="ok">${I('check')}</i></span>
      <span class="swl">${p.label}</span></button>`;


  // ── Recherche unique et aide (US-04, US-05 ; composants.md §9 à §11) ─
  // Données d'exemple. Dans l'app, les articles sont des ressources traduisibles (CA-05.4) et la
  // garde outillée (CA-05.3) vérifie qu'à chaque écran et à chaque réglage correspond un article.
  const norm = x => x.toLowerCase().normalize('NFD').replace(/[̀-ͯ]/g, '').replace(/[’'·:,.()«»]/g, ' ');
  function near(a, b) { // distance d'édition ≤ 1 : une faute de frappe est pardonnée
    if (Math.abs(a.length - b.length) > 1) return false;
    let i = 0, j = 0, e = 0;
    while (i < a.length && j < b.length) {
      if (a[i] === b[j]) { i++; j++; continue; }
      if (++e > 1) return false;
      if (a.length > b.length) i++; else if (b.length > a.length) j++; else { i++; j++; }
    }
    return e + (a.length - i) + (b.length - j) <= 1;
  }
  function matchScore(q, it) {
    const words = norm(`${it.label} ${it.kw || ''} ${it.hint || ''}`).split(/\s+/).filter(Boolean);
    let total = 0;
    for (const t of norm(q).split(/\s+/).filter(Boolean)) {
      let best = 0;
      for (const w of words) {
        if (w.startsWith(t)) best = Math.max(best, 3);
        else if (w.includes(t)) best = Math.max(best, 2);
        else if (t.length >= 4 && (near(t, w) || near(t, w.slice(0, t.length)))) best = Math.max(best, 1);
      }
      if (!best) return 0;
      total += best;
    }
    return total;
  }
  const SETTINGS = [
    { id: 'couleurs', label: 'Couleurs', kw: 'palette couleur dynamique colors theme', sub: 'Eau profonde' },
    { id: 'theme', label: 'Thème clair ou sombre', kw: 'sombre nuit dark light mode', sub: 'Comme le téléphone' },
    { id: 'police', label: 'Police', kw: 'typographie lettres font typeface', sub: 'Pisca' },
    { id: 'taille', label: 'Taille du texte', kw: 'grand petit agrandir lire text size zoom', sub: '100 %' },
    { id: 'animations', label: 'Animations', kw: 'mouvement reduire motion animation', sub: 'Comme le téléphone' },
    { id: 'langue', label: 'Langue', kw: 'francais anglais english language', sub: 'Français' },
    { id: 'ferme', label: 'Ma ferme', kw: 'nom entreprise lieu farm name', sub: 'Audrey Aqua Fish · Yaoundé' },
    { id: 'rappels', label: 'Rappels et notifications', kw: 'notification alarme rappel reminder', sub: 'Repas, eau, encaissements' },
    { id: 'sauvegarde', label: 'Sauvegarde', kw: 'backup restaurer copie', sub: 'Dernière : hier 21:40' },
    { id: 'abonnement', label: 'Abonnement', kw: 'licence paiement subscription', sub: 'Licence pilote' },
  ];
  const HELP_GROUPS = ['Au quotidien', 'Ventes et argent', 'Bacs et lots', 'Réglages'];
  const HELP = [
    { id: 'aujourdhui', g: 'Au quotidien', screen: 'today', ic: 'today', t: 'Lire l’écran Aujourd’hui', kw: 'today journee ruban taches',
      bref: 'Ta journée sur un seul écran : les repas à donner, l’eau à contrôler, l’argent à encaisser.',
      steps: ['Le ruban du haut montre la journée, heure par heure. Le trait vertical, c’est maintenant.', 'Chaque tâche a son bouton : touche « Nourri » quand le repas est donné.', 'Plus bas, la valeur de tes poissons et les conseils du jour.'],
      tip: 'Une tâche en retard reste en haut, en couleur d’attention, jusqu’à ce que tu la fasses ou que tu la reportes.', settings: ['rappels'], see: ['nourrir', 'recherche'] },
    { id: 'nourrir', g: 'Au quotidien', ic: 'feed', t: 'Enregistrer un repas', kw: 'nourri feed repas',
      bref: 'Un geste : « Nourri ». Pisca note l’heure, la quantité prévue et le coût du repas.',
      steps: ['Touche « Nourri » sur la tâche du bac.', 'Si tu as donné une autre quantité, touche la carte « Nourri ✓ » pour la corriger.', 'Tu t’es trompée de bac ? « Annuler » dans le message en bas, pendant quelques secondes.'],
      tip: 'Le coût du repas vient du prix de ton dernier sac d’aliment.', settings: ['rappels'], see: ['aujourdhui', 'ic'] },
    { id: 'mort', g: 'Au quotidien', ic: 'dead', t: 'Noter des poissons morts', kw: 'mort mortalite dead',
      bref: 'Noter les morts tient l’effectif juste, et donc la valeur de ton lot.',
      steps: ['Bouton + puis « Mort », ou la touche M sur ordinateur.', 'Choisis le bac et le nombre.', 'Enregistre : l’effectif et la valeur du lot se mettent à jour.'],
      tip: 'Beaucoup de morts d’un coup ? Contrôle l’oxygène de l’eau tout de suite.', see: ['eau'] },
    { id: 'pesee', g: 'Bacs et lots', ic: 'weigh', t: 'Peser un échantillon', kw: 'pesee poids weigh',
      bref: 'Une pesée de quelques poissons suffit à resserrer l’estimation du poids de tout le bac.',
      steps: ['Pêche 10 à 20 poissons au hasard.', 'Pèse-les ensemble, puis compte-les.', 'Saisis le poids total et le nombre : Pisca calcule le poids moyen.'],
      tip: 'Plus la pesée est récente, plus la fourchette du jumeau est étroite.', see: ['bacs', 'valeur'] },
    { id: 'eau', g: 'Au quotidien', ic: 'water', t: 'Contrôler l’eau', kw: 'oxygene temperature ph water',
      bref: 'L’oxygène, la température et le pH disent si tes poissons vont bien.',
      steps: ['Bouton + puis « Eau ».', 'Saisis la mesure de ton kit ou de ta sonde.', 'Hors seuil, Pisca te dit quoi faire, en priorité.'], see: ['mort'] },
    { id: 'vente', g: 'Ventes et argent', screen: 'sales', ic: 'sale', t: 'Enregistrer une vente et émettre un reçu', kw: 'vente recu sale receipt client',
      bref: 'Une vente enregistrée donne un reçu numéroté, à partager par message ou à imprimer.',
      steps: ['Bouton + puis « Vente ».', 'Choisis le client, le poids et le prix.', 'Indique comment il paie : espèces, Mobile Money ou crédit.', 'Touche « Émettre le reçu ».'],
      tip: 'Un reçu émis ne s’efface pas : en cas d’erreur, Pisca l’annule et le garde, pour que tes comptes restent justes.', see: ['credit', 'igs'] },
    { id: 'credit', g: 'Ventes et argent', ic: 'coin', t: 'Suivre une vente à crédit', kw: 'credit dette debt',
      bref: 'Qui te doit combien, et depuis quand.',
      steps: ['Une vente « à crédit » s’ajoute à la liste des crédits.', 'À chaque versement, touche le client puis « Encaisser ».', 'Une dette soldée disparaît de la liste et reste dans l’historique.'], see: ['vente'] },
    { id: 'argent', g: 'Ventes et argent', screen: 'money', ic: 'money', t: 'Lire la météo de trésorerie', kw: 'tresorerie meteo cash flow',
      bref: 'Le soleil, les nuages et l’orage annoncent les mois où l’argent manquera.',
      steps: ['Chaque mois montre ce qui reste en caisse une fois les dépenses prévues payées.', 'Un orage, c’est un mois où il faudra puiser dans l’épargne.', 'Touche un mois pour voir ce qui pèse.'], see: ['valeur'] },
    { id: 'bacs', g: 'Bacs et lots', screen: 'bacs', ic: 'bacs', t: 'Comprendre la fiche d’un bac', kw: 'bac jumeau tank twin',
      bref: 'Le jumeau du bac montre l’effectif, le poids et l’eau, avec leur marge d’incertitude.',
      steps: ['La bande claire autour du chiffre est la fourchette : le vrai chiffre est très probablement dedans.', 'Une pesée récente la resserre.', 'Touche le jumeau pour voir l’historique du bac.'], see: ['pesee', 'densite'] },
    { id: 'reglages', g: 'Réglages', screen: 'settings', ic: 'gear', t: 'Choisir ses couleurs et ses réglages', kw: 'parametres settings couleurs',
      bref: 'Les couleurs, la police, la taille du texte et les rappels se règlent ici.',
      steps: ['Paramètres, puis Couleurs : choisis l’une des cinq palettes.', 'L’argent, les alertes, la réussite et l’eau gardent toujours leurs couleurs.'], settings: ['couleurs', 'police', 'animations'], see: ['recherche'] },
    { id: 'recherche', g: 'Réglages', ic: 'search', t: 'Tout retrouver avec la recherche', kw: 'recherche search chercher',
      bref: 'Une seule recherche trouve une fonction, un réglage, un bac, un client, une vente ou un article d’aide.',
      steps: ['Touche la loupe en haut de l’écran, ou Ctrl+K sur ordinateur.', 'Tape quelques lettres : les fautes et les accents sont pardonnés.', 'Un réglage trouvé s’ouvre et s’allume, pour que tu le voies tout de suite.'], see: ['reglages'] },
  ];
  const GLOSSARY = [
    ['IC', 'indice de consommation', 'Les kilos d’aliment qu’il faut pour faire un kilo de poisson. Plus il est bas, mieux c’est.', 'ic'],
    ['Densité', 'densite', 'Le nombre de poissons par mètre cube d’eau. Trop dense, l’oxygène manque.', 'densite'],
    ['Valeur sur pied', 'valeur', 'Ce que vaudraient tes poissons si tu les vendais aujourd’hui, au prix moyen.', 'valeur'],
    ['IGS', 'impot general synthetique', 'L’impôt général synthétique des petites entreprises au Cameroun. Pisca prépare les chiffres, sans remplacer ton déclarant.', 'igs'],
  ];
  let article = 'aujourdhui', highlight = null, searchQ = '', lastResults = [];
  const helpFor = scr => (HELP.find(h => h.screen === scr) || HELP[0]).id;
  function searchIndex() {
    const people = [...new Set([...S.sales.map(x => x.who), ...S.credit.map(c => c.who)])];
    return [
      ...ENTRIES.map(e => ({ g: 'Actions', label: `Saisir : ${e.label}`, kw: e.kw, ic: e.ic, key: e.key, run: () => openEntry(e.k) })),
      ...DEST.map(d => ({ g: 'Actions', label: `Aller à ${d.label}`, kw: d.kw, ic: d.ic, run: () => goTo(d.k) })),
      ...SETTINGS.map(x => ({ g: 'Réglages', label: x.label, kw: x.kw, ic: 'gear', hint: 'Paramètres', run: () => goTo('settings', x.id) })),
      ...Object.values(S.bacs).map(b => ({ g: 'Données', label: b.name, kw: 'bac tank', ic: 'bacs', hint: `${b.count.est} poissons`, run: () => goTo('bacs') })),
      ...people.map(n => ({ g: 'Données', label: n, kw: 'client customer', ic: 'sales', hint: 'Client', run: () => goTo('sales') })),
      ...S.sales.map(x => ({ g: 'Données', label: `Vente à ${x.who}`, kw: `vente sale ${x.how}`, ic: 'sale', hint: `${F(x.amount)} · ${x.when}`, run: () => goTo('sales') })),
      ...HELP.map(h => ({ g: 'Aide', label: h.t, kw: h.kw, ic: 'help', hint: h.g, run: () => openArticle(h.id) })),
      ...GLOSSARY.map(([w, kw, , id]) => ({ g: 'Aide', label: `${w} : définition`, kw, ic: 'help', hint: 'Glossaire', run: () => openArticle(`g-${id}`) })),
    ];
  }
  const GROUPS = ['Actions', 'Réglages', 'Données', 'Aide'];
  function searchResults(q) {
    const idx = searchIndex();
    if (!q.trim()) return [...idx.filter(it => it.g === 'Actions').slice(0, ENTRIES.length), ...idx.filter(it => it.g === 'Aide').slice(0, 3)];
    const scored = idx.map(it => ({ it, sc: matchScore(q, it) })).filter(x => x.sc > 0).sort((a, b) => b.sc - a.sc);
    return GROUPS.flatMap(g => scored.filter(x => x.it.g === g).slice(0, 5).map(x => x.it));
  }
  const esc = x => x.replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
  function resultsHTML(q) {
    lastResults = searchResults(q);
    if (!lastResults.length) return `<p class="t-body-m mut sres-none">Rien trouvé pour « ${esc(q)} ». Essaie un autre mot, ou <button class="linkbtn" data-nav="help">ouvre l’Aide</button>.</p>`;
    let html = '', g = null;
    lastResults.forEach((it, i) => {
      if (it.g !== g) { g = it.g; html += `<h3 class="sres-g t-label-l">${q.trim() ? g : g === 'Aide' ? 'Aide utile' : 'Saisir ou aller'}</h3>`; }
      html += `<button class="sres-it" data-si="${i}">${I(it.ic)}<span class="t-body-l">${esc(it.label)}</span>${it.hint ? `<span class="t-body-s mut">${esc(it.hint)}</span>` : ''}${it.key ? `<kbd>${it.key}</kbd>` : ''}</button>`;
    });
    return html;
  }
  function goTo(to, hl) {
    closeOverlays(); highlight = hl || null;
    if (to === screen) { render(); return; }
    go(to);
  }
  function openArticle(id) { article = id; goTo('article'); }
  function flashHighlight() { // CA-04.2 : le réglage trouvé s'ouvre et s'allume
    if (!highlight) return;
    const el = $(`[data-set="${highlight}"]`, root); highlight = null;
    if (!el) return;
    el.scrollIntoView({ block: 'center', behavior: matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth' });
    el.classList.remove('hl'); void el.offsetWidth; el.classList.add('hl');
  }
  function articleHTML() {
    if (article.startsWith('g-')) {
      return `<article class="stack art"><button class="chipbtn" data-nav="help">${I('back')}Toute l’aide</button><p class="t-label-l mut">Glossaire</p><h2 class="t-headline-s">Les mots de l’élevage et de la gestion</h2>
        <dl class="gloss">${GLOSSARY.map(([w, , d, id]) => `<div class="${`g-${id}` === article ? 'hl' : ''}"><dt class="t-title-s">${w}</dt><dd class="t-body-m">${d}</dd></div>`).join('')}</dl></article>`;
    }
    const h = HELP.find(x => x.id === article) || HELP[0];
    const setRow = id => { const x = SETTINGS.find(y => y.id === id); return `<button class="setrow" data-goset="${id}"><span class="t-title-s">${x.label}</span><span class="t-body-m mut">${x.sub}</span></button>`; };
    const seeRow = id => { const x = HELP.find(y => y.id === id); const gl = GLOSSARY.find(y => y[3] === id);
      return x ? `<button class="setrow" data-art="${id}"><span class="t-title-s">${x.t}</span>${I('chev')}</button>` : gl ? `<button class="setrow" data-art="g-${id}"><span class="t-title-s">${gl[0]} : définition</span>${I('chev')}</button>` : ''; };
    return `<article class="stack art" aria-labelledby="artT"><button class="chipbtn" data-nav="help">${I('back')}Toute l’aide</button>
      <p class="t-label-l mut">${h.g}</p><h2 class="t-headline-s" id="artT">${h.t}</h2>
      <p class="t-body-l art-bref">${h.bref}</p>
      <figure class="art-fig" aria-hidden="true">${I(h.ic)}</figure>
      <section class="stack"><h3 class="t-title-s">Pas à pas</h3><ol class="art-steps t-body-m">${h.steps.map(x => `<li>${x}</li>`).join('')}</ol></section>
      ${h.tip ? `<aside class="card low"><p class="t-title-s">Bon à savoir</p><p class="t-body-m">${h.tip}</p></aside>` : ''}
      ${h.settings ? `<section class="stack"><h3 class="t-title-s">Réglages liés</h3>${h.settings.map(setRow).join('')}</section>` : ''}
      ${h.see ? `<section class="stack"><h3 class="t-title-s">Voir aussi</h3>${h.see.map(seeRow).join('')}</section>` : ''}
      <div class="art-fb"><span class="t-body-m">Cet article t’a aidée ?</span><button class="chipbtn" data-toast="Merci, c’est noté (maquette)">Oui</button><button class="chipbtn" data-toast="Merci : on l’améliorera (maquette)">Non</button></div></article>`;
  }

  // Écrans Paramètres, Recherche, Aide et Article, communs aux trois directions.
  const builtinScreens = {
    settings: () => { loadPairingFonts(); const si = Math.max(0, TY.textScale.steps.indexOf(textScale)); return `<div class="stack settings">
      <h2 class="t-headline-s appear-h">Apparence</h2>
      <section class="card stack preview" aria-label="Aperçu en direct" aria-live="polite"><span class="t-label-s mut">Aperçu en direct</span>
        <div class="pv-row"><span class="t-title-m">Nourrir le bac A</span><span class="clock">08:15</span></div>
        <p class="t-body-m mut">2,2 kg de granulé 6 mm · 12 boîtes. Le repas d’hier a été donné à l’heure.</p>
        <div class="pv-row"><span class="t-body-m">Encaissé aujourd’hui</span><span class="money-medium num">111 700 F</span></div></section>
      <section class="card stack" data-set="couleurs" aria-labelledby="hCol"><div class="spread"><h2 id="hCol" class="t-title-m">Couleurs</h2><span class="t-body-s mut">sur cet appareil</span></div>
        <div class="swatches" role="radiogroup" aria-labelledby="hCol">${PAL.list.map(swatch).join('')}</div>
        <p class="t-body-m" data-pal-note>${paletteNote()}</p>
        <p class="t-body-s mut">L’argent, les alertes, la réussite et l’eau gardent toujours leurs couleurs, pour que tu les reconnaisses partout.</p></section>
      <section class="card stack" data-set="police" aria-labelledby="hPol"><h2 id="hPol" class="t-title-m">Police</h2>
        <div class="pols" role="radiogroup" aria-labelledby="hPol">${TY.list.map(t => `<button class="pol" role="radio" data-pol="${t.id}" data-police="${t.id}" aria-checked="${t.id === police}">
          <span class="pol-aa">Aa</span><span class="pol-n money-small num">1 240 F</span><span class="t-title-s">${t.label}</span><span class="t-body-s mut">${t.display === t.text ? t.display : `${t.display} et ${t.text}`} · ${kb(t.bytes)}</span></button>`).join('')}</div>
        <p class="t-body-s mut">Les chiffres restent alignés en colonnes avec chaque police.</p></section>
      <section class="card stack" data-set="taille" aria-labelledby="hSize"><div class="spread"><h2 id="hSize" class="t-title-m">Taille du texte</h2><span class="t-title-m" data-size-out>${pct(textScale)}</span></div>
        <div class="size-row"><span class="t-body-s" aria-hidden="true">A</span><input type="range" min="0" max="${TY.textScale.steps.length - 1}" step="1" value="${si}" data-size aria-labelledby="hSize" aria-valuetext="${pct(textScale)}"><span class="t-title-l" aria-hidden="true">A</span></div>
        <p class="t-body-s mut" data-size-note>${sizeNote()}</p>
        <div class="row" style="gap:var(--sp-2);flex-wrap:wrap"><span class="t-body-s mut">Simuler la taille du téléphone :</span><div class="demo-seg sys-seg" role="group" aria-label="Taille système simulée">${[1, 1.5, 2].map(x => `<button data-sys="${x}" aria-pressed="${x === systemScale}">${pct(x)}</button>`).join('')}</div></div></section>
      <section class="card low stack"><h2 class="t-title-m">Autres réglages</h2>
        ${SETTINGS.filter(x => !['couleurs', 'police'].includes(x.id)).map(x => `<button class="setrow" data-set="${x.id}" data-toast="${x.label} (maquette)"><span class="t-title-s">${x.label}</span><span class="t-body-m mut">${x.sub}</span></button>`).join('')}</section></div>`; },
    search: () => `<div class="stack srch"><label class="sfield">${I('search')}<input id="sq" type="search" placeholder="Une fonction, un réglage, un bac, un client…" value="${esc(searchQ)}" autocomplete="off" aria-label="Recherche" aria-controls="sres"></label>
      <div id="sres" class="sres" role="region" aria-live="polite" aria-label="Résultats">${resultsHTML(searchQ)}</div></div>`,
    help: () => `<div class="stack help"><button class="sfield" data-nav="search">${I('search')}<span class="t-body-l mut">Chercher dans l’aide et dans l’app</span></button>
      ${HELP_GROUPS.map(g => `<section class="card stack"><h2 class="t-title-m">${g}</h2>${HELP.filter(h => h.g === g).map(h => `<button class="setrow" data-art="${h.id}"><span class="t-title-s">${h.t}</span><span class="t-body-s mut">${h.bref}</span></button>`).join('')}</section>`).join('')}
      <section class="card low stack"><h2 class="t-title-m">Glossaire</h2>${GLOSSARY.map(([w, , , id]) => `<button class="setrow" data-art="g-${id}"><span class="t-title-s">${w}</span>${I('chev')}</button>`).join('')}</section></div>`,
    article: () => articleHTML(),
  };

  function render() {
    const scr = cfg.screens[screen] || builtinScreens[screen];
    const html = cfg.shells[device](scr ? scr(device) : '', screen);
    root.dataset.police = police; root.style.setProperty('--text-scale', combined());
    root.className = `device ${device}`;
    root.dataset.theme = theme;
    root.dataset.palette = effectivePalette();
    root.innerHTML = html + overlays();
    fit();
    $$('[data-nav]', root).forEach(b => b.setAttribute('aria-current', b.dataset.nav === screen ? 'page' : 'false'));
    cfg.after && cfg.after(root, device, screen);
    applyPalette();
    applyType();
    if (highlight) requestAnimationFrame(flashHighlight);
    if (screen === 'search') { const sq = $('#sq', root); if (sq) { sq.focus(); sq.setSelectionRange(sq.value.length, sq.value.length); } }
  }

  const overlays = () => `<div class="scrim" data-close></div><div class="sheet" role="dialog" aria-modal="true" aria-labelledby="sheetTitle"></div>
    <div class="toast" role="status"><span data-msg></span><button data-undo>Annuler</button></div>
    ${device === 'desktop' ? `<div class="palette" role="dialog" aria-label="Palette de commandes"><input placeholder="Saisir ou chercher… (ex. : mort 2 bac B)" aria-label="Commande"><ul role="listbox"></ul></div>` : ''}`;

  function fit() {
    const stage = root.parentElement;
    if (device !== 'desktop') { root.style.transform = ''; stage.style.height = ''; return; }
    const s = Math.min(1, (stage.clientWidth - 8) / 1280);
    root.style.transform = `scale(${s})`;
    stage.style.height = (800 * s + 4) + 'px';
  }

  // Changement d'écran : transition de conteneur par l'API View Transitions quand elle existe
  // et que l'utilisateur n'a pas demandé la réduction des animations.
  const swap = fn => (document.startViewTransition && !matchMedia('(prefers-reduced-motion: reduce)').matches) ? document.startViewTransition(fn) : fn();
  function go(to) { if (to === screen) return; swap(() => { history.push(screen); screen = to; render(); }); }

  // ── Mises à jour ciblées (pour que les transitions jouent) ─────────
  function setMoney(key, value, delta) {
    $$(`[data-money="${key}"]`, root).forEach(el => {
      const old = $('.v', el);
      if (!old || old.textContent === F(value)) return;
      old.classList.add('leave');
      const nv = document.createElement('span');
      nv.className = 'v enter'; nv.textContent = F(value);
      setTimeout(() => { old.remove(); el.prepend(nv); requestAnimationFrame(() => requestAnimationFrame(() => nv.classList.remove('enter'))); }, 140);
      if (delta) {
        const d = document.createElement('span');
        d.className = `delta out t-label-l num ${delta > 0 ? 'gain' : 'loss'}`; d.textContent = SF(delta);
        el.append(d); setTimeout(() => d.remove(), 2300);
      }
    });
  }
  function setText(key, text) { $$(`[data-text="${key}"]`, root).forEach(e => e.textContent = text); }
  function refreshDerived(delta) {
    setMoney('lot', lotValue(), delta);
    Object.keys(S.bacs).forEach(id => { setText(`bacValue-${id}`, F(bacKg(S.bacs[id]) * PRICE)); setText(`cnt-${id}`, nf.format(S.bacs[id].count.est)); refreshRange(id, 'count'); refreshRange(id, 'w'); refreshTwin(id); });
    const kg = Object.values(S.bacs).reduce((s, b) => s + bacKg(b), 0);
    setText('lotSub', `${nf.format(Object.values(S.bacs).reduce((s, b) => s + b.count.est, 0))} poissons · ${KG(kg)} · à ${F(PRICE)}/kg`);
    setText('cntAll', nf.format(Object.values(S.bacs).reduce((s, b) => s + b.count.est, 0)));
    setText('stock', KG(S.stock)); setText('days', String(Math.floor(S.stock / 4)));
  }
  function refreshRange(id, what) {
    const el = $(`[data-range="${id}-${what}"]`, root); if (!el) return;
    const r = S.bacs[id][what], [a, b] = el.dataset.span.split(',').map(Number), pos = v => ((v - a) / (b - a) * 100).toFixed(1) + '%';
    $('.band', el).style.left = pos(r.lo); $('.band', el).style.width = `calc(${pos(r.hi)} - ${pos(r.lo)})`; $('.est', el).style.left = pos(r.est);
    $('[data-t="est"]', el).textContent = nf.format(r.est); $('[data-t="lo"]', el).textContent = nf.format(r.lo); $('[data-t="hi"]', el).textContent = nf.format(r.hi);
  }
  function refreshTwin(id) {
    $$(`[data-twin="${id}"]`, root).forEach(el => {
      const b = S.bacs[id], H = 120, top = 18, depth = H - top - 8, m = bio(b), lvl = v => top + depth * (1 - v / b.maxKg);
      const band = $('.band', el), water = $('.water', el);
      band.style.y = lvl(m.hi) + 'px'; band.style.height = (lvl(m.lo) - lvl(m.hi)) + 'px';
      water.style.y = lvl(m.est) + 'px'; water.style.height = (H - 8 - lvl(m.est)) + 'px';
      $('[data-l="hi"]', el).setAttribute('y1', lvl(m.hi)); $('[data-l="hi"]', el).setAttribute('y2', lvl(m.hi));
      $('[data-l="lo"]', el).setAttribute('y1', lvl(m.lo)); $('[data-l="lo"]', el).setAttribute('y2', lvl(m.lo));
    });
  }
  function refreshTask(id) {
    const t = S.tasks.find(x => x.id === id);
    $$(`[data-task="${id}"]`, root).forEach(el => { const n = document.createElement('div'); n.innerHTML = taskRow(t); const nn = n.firstElementChild; el.replaceWith(nn); const btn = $('.feed', nn); if (t.done && btn) { btn.classList.remove('done'); requestAnimationFrame(() => requestAnimationFrame(() => btn.classList.add('done'))); } });
    $$(`[data-ev="${id}"]`, root).forEach(ev => { ev.classList.toggle('done', t.done); ev.classList.toggle('due', !t.done && taskState(t) === 'now'); ev.innerHTML = I(t.done ? 'check' : t.kind === 'feed' ? 'feed' : t.kind === 'water' ? 'water' : 'coin'); if (t.done) ev.removeAttribute('data-feed'); else if (t.kind === 'feed') ev.dataset.feed = id; });
    cfg.onTask && cfg.onTask(root, t);
  }

  function toast(msg, undo) {
    const el = $('.toast', root); $('[data-msg]', el).textContent = msg;
    undoFn = undo || null; $('[data-undo]', el).hidden = !undo;
    el.classList.add('on'); clearTimeout(toastTimer); toastTimer = setTimeout(() => el.classList.remove('on'), undo ? 8000 : 3500);
    if (navigator.vibrate && undo) navigator.vibrate(18);
  }

  // ── Actions métier (maquette) ──────────────────────────────────────
  function feed(id) {
    const t = S.tasks.find(x => x.id === id); if (!t || t.done) return;
    const kg = S.bacs[t.bac].meal; t.done = true; S.stock = Math.round((S.stock - kg) * 10) / 10;
    refreshTask(id); refreshDerived();
    toast(`${KG(kg)} enregistrés · stock : ${KG(S.stock)}`, () => { t.done = false; S.stock = Math.round((S.stock + kg) * 10) / 10; refreshTask(id); refreshDerived(); });
  }
  function dead(bacId, n) {
    const b = S.bacs[bacId], before = lotValue();
    const prev = JSON.stringify(b.count);
    b.count.est -= n; b.count.lo -= n; b.count.hi -= n;
    refreshDerived(lotValue() - before);
    toast(`${n} mort${n > 1 ? 's' : ''} au ${b.name.toLowerCase()} · ${SF(lotValue() - before)}`, () => { const v0 = lotValue(); b.count = JSON.parse(prev); refreshDerived(lotValue() - v0); });
  }
  function weigh(bacId, g) {
    const b = S.bacs[bacId], before = lotValue(), prev = JSON.stringify({ c: b.count, w: b.w, s: b.sampled });
    b.w = { est: g, lo: Math.round(g * .98), hi: Math.round(g * 1.02) };
    b.count = { est: b.count.est, lo: b.count.est - 2, hi: b.count.est + 1 };
    b.sampled = 'pesée d’aujourd’hui';
    refreshDerived(lotValue() - before);
    $$(`[data-range^="${bacId}-"] .pill`, root).forEach(p => p.remove());
    toast(`Pesée enregistrée : la fourchette se resserre`, () => { const v0 = lotValue(); const o = JSON.parse(prev); b.count = o.c; b.w = o.w; b.sampled = o.s; refreshDerived(lotValue() - v0); });
  }
  function sale(amount, how) {
    const k = how === 'MoMo' ? 'momo' : how === 'OM' ? 'om' : 'especes';
    if (how === 'Crédit') { S.credit[1].amount += amount; setMoney('credit', creditTotal(), amount); toast(`Vente à crédit : ${F(amount)} · reçu prêt pour WhatsApp`); return; }
    S.cash[k] += amount; setMoney('cash', cashTotal(), amount); setMoney(`cash-${k}`, S.cash[k]);
    toast(`Vente ${F(amount)} · reçu prêt pour WhatsApp`, () => { S.cash[k] -= amount; setMoney('cash', cashTotal(), -amount); setMoney(`cash-${k}`, S.cash[k]); });
  }
  function expense(amount) {
    S.cash.especes -= amount; setMoney('cash', cashTotal(), -amount); setMoney('cash-especes', S.cash.especes);
    toast(`Dépense ${F(amount)} enregistrée`, () => { S.cash.especes += amount; setMoney('cash', cashTotal(), amount); setMoney('cash-especes', S.cash.especes); });
  }

  // ── Feuilles de saisie ─────────────────────────────────────────────
  const chips = (name, opts, sel) => `<div class="chips" role="group">${opts.map(o => `<button class="chip" data-chip="${name}" data-v="${o}" aria-pressed="${o === sel}">${o}</button>`).join('')}</div>`;
  function openEntry(kind, pre = {}) {
    closeOverlays();
    const sh = $('.sheet', root), e = ENTRIES.find(x => x.k === kind), bac = pre.bac || (kind === 'nourri' ? 'B' : 'A');
    const nextFeed = S.tasks.find(t => t.kind === 'feed' && !t.done);
    let body = '';
    if (kind === 'nourri') body = `<div class="field"><label>Bac</label>${chips('bac', ['A', 'B'], nextFeed ? nextFeed.bac : bac)}</div><div class="field"><label for="f1">Quantité (kg)</label><input id="f1" inputmode="decimal" value="${nf1.format(S.bacs[nextFeed ? nextFeed.bac : bac].meal)}"></div><div class="field"><label>Appétit</label>${chips('app', ['Bon', 'Moyen', 'Faible'], 'Bon')}</div>`;
    if (kind === 'mort') body = `<div class="field"><label>Bac</label>${chips('bac', ['A', 'B'], bac)}</div><div class="field"><label for="f1">Nombre</label>${chips('n', ['1', '2', '3', '5'], String(pre.n || 1))}</div>`;
    if (kind === 'vente') body = `<div class="field"><label>Client</label>${chips('who', ['Mme Ngo', 'Le Fleuve', 'Nouveau'], 'Mme Ngo')}</div><div class="field"><label for="f1">Poids (kg)</label><input id="f1" inputmode="decimal" value="${pre.kg ? nf1.format(pre.kg) : '3,0'}"></div><div class="field"><label>Paiement</label>${chips('how', ['Espèces', 'MoMo', 'OM', 'Crédit'], 'Espèces')}</div>`;
    if (kind === 'depense') body = `<div class="field"><label for="f1">Montant (F)</label><input id="f1" inputmode="numeric" value="${pre.amount || '5000'}"></div><div class="field"><label>Pour</label>${chips('cat', ['Aliment', 'Transport', 'Électricité', 'Autre'], 'Transport')}</div>`;
    if (kind === 'pesee') body = `<div class="field"><label>Bac</label>${chips('bac', ['A', 'B'], bac)}</div><div class="field"><label for="f1">Poids moyen (g)</label><input id="f1" inputmode="numeric" value="${S.bacs[bac].w.est + 25}"></div><p class="t-body-s mut">Pèse au moins 10 poissons pris au hasard.</p>`;
    if (kind === 'eau') body = `<div class="field"><label>Bac</label>${chips('bac', ['A', 'B'], 'A')}</div><div class="field"><label>Eau changée</label>${chips('pct', ['30 %', '50 %', '100 %'], '30 %')}</div>`;
    sh.innerHTML = `<div class="grab"></div><div class="spread" style="margin-bottom:12px"><h2 id="sheetTitle" class="t-title-l row">${I(e.ic)}${e.label}</h2><button class="icon-btn" data-close aria-label="Fermer">${I('close')}</button></div>${body}<button class="btn big" style="width:100%" data-save="${kind}"></button>`;
    sh.dataset.kind = kind; updateSave();
    $('.scrim', root).classList.add('on'); sh.classList.add('on');
    setTimeout(() => ($('input', sh) || $('[data-save]', sh)).focus(), 60);
  }
  const sel = n => { const c = $(`.sheet [data-chip="${n}"][aria-pressed="true"]`, root); return c && c.dataset.v; };
  const val = () => { const i = $('.sheet input', root); return i ? parseFloat(i.value.replace(/\s/g, '').replace(',', '.')) || 0 : 0; };
  function updateSave() {
    const sh = $('.sheet', root), k = sh.dataset.kind, b = $('[data-save]', sh); if (!b) return;
    if (k === 'nourri') b.textContent = `Enregistrer ${KG(val())}`;
    if (k === 'mort') { const n = +sel('n'), bb = S.bacs[sel('bac')]; b.textContent = `Enregistrer ${n} mort${n > 1 ? 's' : ''} (${SF(-n * bb.w.est / 1000 * PRICE)})`; }
    if (k === 'vente') b.textContent = `Enregistrer ${F(val() * PRICE)}`;
    if (k === 'depense') b.textContent = `Enregistrer ${F(val())}`;
    if (k === 'pesee') b.textContent = 'Enregistrer la pesée';
    if (k === 'eau') b.textContent = 'Enregistrer';
  }
  function save(kind) {
    const v = val();
    if (kind === 'nourri') { const t = S.tasks.find(x => x.kind === 'feed' && !x.done && x.bac === sel('bac')); closeOverlays(); if (t) feed(t.id); else toast(`${KG(v)} enregistrés`); return; }
    if (kind === 'mort') { const n = +sel('n'), b = sel('bac'); closeOverlays(); dead(b, n); return; }
    if (kind === 'vente') { const how = sel('how'); closeOverlays(); sale(v * PRICE, how); return; }
    if (kind === 'depense') { closeOverlays(); expense(v); return; }
    if (kind === 'pesee') { const b = sel('bac'); closeOverlays(); weigh(b, v); return; }
    if (kind === 'eau') { closeOverlays(); const t = S.tasks.find(x => x.kind === 'water' && !x.done); if (t) { t.done = true; refreshTask(t.id); } toast(`Changement d’eau enregistré (${sel('pct')})`); }
  }
  function closeOverlays() {
    if (!root) return;
    $$('.sheet, .scrim, .palette', root).forEach(e => e.classList.remove('on'));
    cfg.onClose && cfg.onClose(root);
  }

  // ── Palette de commandes (desktop) ─────────────────────────────────
  let palItems = [], palSel = 0;
  function parseCommand(q) {
    const s = q.toLowerCase().normalize('NFD').replace(/[̀-ͯ]/g, '');
    const bac = /bac\s*([ab])/.exec(s), n = /(\d+)/.exec(s);
    const pre = { bac: bac ? bac[1].toUpperCase() : undefined };
    if (/^m(o|or|ort)?/.test(s) && /mort/.test(s)) return { k: 'mort', pre: { ...pre, n: n ? +n[1] : 1 }, label: `Mort : ${n ? n[1] : 1} au bac ${pre.bac || 'A'}` };
    if (/vente|vend/.test(s)) return { k: 'vente', pre: { kg: n ? +n[1] : undefined }, label: `Vente${n ? ` : ${n[1]} kg` : ''}` };
    if (/depense|achat/.test(s)) return { k: 'depense', pre: { amount: n ? n[1] : undefined }, label: `Dépense${n ? ` : ${F(+n[1])}` : ''}` };
    return null;
  }
  function palRender(q = '') {
    const qq = q.trim();
    const cmd = qq ? parseCommand(qq.toLowerCase()) : null;
    const res = searchResults(qq);
    palItems = [...(cmd ? [{ g: 'Commande', label: cmd.label, ic: ENTRIES.find(e => e.k === cmd.k).ic, run: () => openEntry(cmd.k, cmd.pre), key: '↵' }] : []), ...res];
    palSel = 0;
    let html = '', g = null;
    palItems.forEach((it, i) => {
      if (it.g !== g) { g = it.g; html += `<li role="presentation" class="pg">${g}</li>`; }
      html += `<li role="option" data-pi="${i}" aria-selected="${i === 0}">${I(it.ic)}<span>${esc(it.label)}</span>${it.hint ? `<small>${esc(it.hint)}</small>` : ''}${it.key ? `<kbd>${it.key}</kbd>` : ''}</li>`;
    });
    $('.palette ul', root).innerHTML = html || `<li class="pg">Rien trouvé. Essaie un autre mot.</li>`;
  }
  function openPalette() {
    if (device !== 'desktop') return;
    closeOverlays(); const p = $('.palette', root); p.classList.add('on'); $('.scrim', root).classList.add('on');
    const inp = $('input', p); inp.value = ''; palRender(''); inp.focus();
  }

  // ── Événements ─────────────────────────────────────────────────────
  function bind() {
    document.addEventListener('click', e => {
      const t = e.target.closest('button, [data-pi], .scrim'); if (!t) return;
      if (t.dataset.device) { device = t.dataset.device; $$('[data-device]').forEach(b => b.setAttribute('aria-pressed', b === t)); render(); return; }
      if (t.dataset.theme) { theme = t.dataset.theme; $$('[data-theme-btn]').forEach(b => b.setAttribute('aria-pressed', b === t)); root.dataset.theme = theme; applyPalette(); return; }
      if (t.dataset.pal) { setPalette(t.dataset.pal); return; }
      if (t.dataset.pol) { setPolice(t.dataset.pol); return; }
      if (t.dataset.sys) { systemScale = +t.dataset.sys; applyType(); return; }
      if (!root.contains(t)) return;
      if (t.dataset.nav) { closeOverlays(); go(t.dataset.nav); return; }
      if (t.hasAttribute('data-back')) { swap(() => { screen = history.pop() || 'today'; render(); }); return; }
      if (t.dataset.feed) { feed(t.dataset.feed); return; }
      if (t.dataset.taskAct) { const tk = S.tasks.find(x => x.id === t.dataset.taskAct); if (!tk.done) { tk.done = true; refreshTask(tk.id); toast('Changement d’eau enregistré', () => { tk.done = false; refreshTask(tk.id); }); } return; }
      if (t.dataset.entry) { openEntry(t.dataset.entry, { bac: t.dataset.bac }); return; }
      if (t.dataset.save) { save(t.dataset.save); return; }
      if (t.hasAttribute('data-close')) { closeOverlays(); return; }
      if (t.hasAttribute('data-undo')) { if (undoFn) undoFn(); undoFn = null; $('.toast', root).classList.remove('on'); return; }
      if (t.dataset.si) { const it = lastResults[+t.dataset.si]; it && it.run(); return; }
      if (t.dataset.art) { openArticle(t.dataset.art); return; }
      if (t.dataset.goset) { goTo('settings', t.dataset.goset); return; }
      if (t.hasAttribute('data-help')) { openArticle(helpFor(screen)); return; }
      if (t.dataset.toast) { toast(t.dataset.toast); return; }
      if (t.dataset.chip) { $$(`.sheet [data-chip="${t.dataset.chip}"]`, root).forEach(c => c.setAttribute('aria-pressed', c === t)); updateSave(); return; }
      if (t.dataset.pi) { const it = palItems[+t.dataset.pi]; it && it.run(); return; }
      if (t.hasAttribute('data-palette')) { openPalette(); return; }
      cfg.onClick && cfg.onClick(t, root, { openEntry, closeOverlays, go, render });
    });
    document.addEventListener('input', e => {
      if (e.target.closest('.sheet')) updateSave();
      if (e.target.closest('.palette')) palRender(e.target.value);
      if (e.target.hasAttribute('data-size')) { setTextScale(+e.target.value); e.target.setAttribute('aria-valuetext', pct(textScale)); }
      if (e.target.id === 'sq') { searchQ = e.target.value; $('#sres', root).innerHTML = resultsHTML(searchQ); }
    });
    document.addEventListener('keydown', e => {
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') { e.preventDefault(); openPalette(); return; }
      if (e.key === 'Escape') { closeOverlays(); return; }
      const pal = root && $('.palette.on', root);
      if (pal) {
        if (e.key === 'ArrowDown' || e.key === 'ArrowUp') { e.preventDefault(); palSel = (palSel + (e.key === 'ArrowDown' ? 1 : -1) + palItems.length) % palItems.length; $$('li[data-pi]', pal).forEach((li, i) => li.setAttribute('aria-selected', i === palSel)); $(`li[data-pi="${palSel}"]`, pal).scrollIntoView({ block: 'nearest' }); }
        if (e.key === 'Enter') { e.preventDefault(); const it = palItems[palSel]; it && it.run(); }
        return;
      }
      const typing = /INPUT|TEXTAREA/.test(document.activeElement.tagName);
      if (device === 'desktop' && !typing && !e.ctrlKey && !e.metaKey && !e.altKey && root && !$('.sheet.on', root)) {
        const en = ENTRIES.find(x => x.key.toLowerCase() === e.key.toLowerCase()); if (en) { e.preventDefault(); openEntry(en.k); }
      }
      if (e.key === 'Enter' && document.activeElement.id === 'sq') { e.preventDefault(); const it = lastResults[0]; it && it.run(); return; }
      if (e.key === 'Enter' && root && $('.sheet.on', root) && document.activeElement.tagName === 'INPUT') { e.preventDefault(); save($('.sheet', root).dataset.kind); }
    });
    addEventListener('resize', fit);
  }

  function start(c) {
    cfg = c;
    document.body.className = 'demo';
    document.body.innerHTML = `<header class="demo-bar"><div><h1>${c.name}</h1><p>${c.tagline} · <a href="index.html">toutes les directions</a> · données d’exemple, il est ${HH(NOW)}</p></div>
      <div class="row" style="gap:8px;flex-wrap:wrap">
        <div class="demo-seg" role="group" aria-label="Appareil"><button data-device="phone" aria-pressed="true">Téléphone</button><button data-device="desktop" aria-pressed="false">Desktop</button></div>
        <div class="demo-seg" role="group" aria-label="Thème"><button data-theme="light" data-theme-btn aria-pressed="${theme === 'light'}">Clair</button><button data-theme="dark" data-theme-btn aria-pressed="${theme === 'dark'}">Sombre</button></div>
        <div class="demo-seg demo-pal" role="group" aria-label="Couleurs">${PAL.list.map(p => `<button data-pal="${p.id}" aria-pressed="${p.id === palette}" title="${p.label}"><span class="sw" data-palette="${p.id}" data-sw-theme data-theme="${theme}"><i class="a"></i><i class="b"></i><i class="c"></i></span><span class="vh">${p.label}</span></button>`).join('')}</div>
      </div></header>
      <div class="demo-stage"><div id="root"></div></div><p class="demo-hint">${c.hint}</p>`;
    root = document.getElementById('root');
    const q = new URLSearchParams(location.search);
    if (q.get('device')) { device = q.get('device'); $$('[data-device]').forEach(b => b.setAttribute('aria-pressed', b.dataset.device === device)); }
    if (q.get('theme')) { theme = q.get('theme'); $$('[data-theme-btn]').forEach(b => b.setAttribute('aria-pressed', b.dataset.theme === theme)); }
    if (q.get('screen')) screen = q.get('screen');
    if (q.get('couleurs')) palette = q.get('couleurs');
    bind(); render();
  }

  window.Pisca = { start, I, S, F, SF, KG, HH, NOW, ENTRIES, DEST, PRICE,
    ui: { moneyText, rangeFigure, feedButton, taskRow, taskList, ribbon, advisorCards, lotValueCard, stockCard, tankTwin, bacCard, weather, costGauge, cashCard, salesList, creditCard },
    act: { openEntry, closeOverlays, openPalette, go, goTo, openArticle, toast }, search: searchResults, state: () => ({ screen, device }) };
})();
