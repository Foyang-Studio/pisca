/* Pisca · écran d'ouverture : trois concepts jouables (identite.md §5, ADR-004).
 *
 * Toutes les couleurs sont lues dans tokens.css (--brand-*, --c-*) ; toutes les durées, tous
 * les ressorts et toutes les dimensions du splash viennent de window.PISCA_MOTION (motion.js),
 * l'un et l'autre générés depuis tokens.json par outils/tokens.py.
 *
 * L'horloge du splash est celle du PROCESSUS : t = 0 au lancement. Le splash système (icône
 * seule) couvre [0, relais[ ; l'écran d'ouverture reprend la même image au même endroit et joue
 * le concept dans ce qui reste du budget. Il ne rallonge jamais rien : un appareil lent qui rend
 * la main tard voit une animation comprimée, et des données lentes donnent une attente « vivante »,
 * pas une animation plus longue.
 */
(() => {
  'use strict';
  const MO = window.PISCA_MOTION, S = MO.splash, PAL = window.PISCA_PALETTES;
  const $ = (s) => document.querySelector(s);
  const clamp = (x, a = 0, b = 1) => Math.min(b, Math.max(a, x));
  const seg = (u, a, b) => (b <= a ? (u >= b ? 1 : 0) : clamp((u - a) / (b - a)));
  const lerp = (a, b, p) => a + (b - a) * p;
  const TAU = Math.PI * 2;

  /* ── Ressorts : réponse indicielle d'un oscillateur amorti, comme Compose (masse 1). ── */
  function springOf({ damping: z, stiffness: k }) {
    const w = Math.sqrt(k);
    const x = z < 1
      ? (t) => { const wd = w * Math.sqrt(1 - z * z); return 1 - Math.exp(-z * w * t) * (Math.cos(wd * t) + (z * w / wd) * Math.sin(wd * t)); }
      : (t) => 1 - Math.exp(-w * t) * (1 + w * t);
    let settle = 0.001;
    for (let t = 0; t < 3; t += 0.001) if (Math.abs(1 - x(t)) > 0.002) settle = t;
    const f = (p) => (p <= 0 ? 0 : p >= 1 ? 1 : x(p * settle));
    f.ms = settle * 1000;
    return f;
  }
  const E = {};
  for (const [k, v] of Object.entries(MO.spring)) E[k] = springOf(v);
  for (const [k, v] of Object.entries(MO.standardSpring)) E['std' + k[0].toUpperCase() + k.slice(1)] = springOf(v);
  const gravity = (p) => p * p; // chute libre de la goutte : une loi physique, pas une courbe d'interface

  /* ── Situations d'ouverture (CA-00.3) ── */
  const OPEN = {
    premiere: { label: 'Première ouverture', variant: 'long', first: true, skip: false },
    maj: { label: 'Après mise à jour', variant: 'long', first: false, skip: false },
    courante: { label: 'Ouverture courante', variant: 'short', first: false, skip: false },
    notif: { label: 'Notification « Nourri »', variant: 'short', first: false, skip: true },
  };
  const CONCEPTS = { goutte: 'A · Goutte', banc: 'B · Banc', profondeur: 'C · Profondeur' };

  const q = new URLSearchParams(location.search);
  const num = (k, d) => (q.has(k) && !Number.isNaN(+q.get(k)) ? +q.get(k) : d);
  const st = {
    concept: CONCEPTS[q.get('concept')] ? q.get('concept') : 'goutte',
    device: q.get('device') === 'desktop' ? 'desktop' : 'phone',
    theme: q.get('theme') === 'dark' ? 'dark' : 'light',
    palette: q.get('couleurs') || PAL.default,
    open: OPEN[q.get('ouverture')] ? q.get('ouverture') : 'premiere',
    relay: num('relais', 350),
    ready: num('donnees', 700),
    reduce: q.get('reduit') === '1' || matchMedia('(prefers-reduced-motion: reduce)').matches,
    slow: q.get('ralenti') === '1',
  };

  const dev = $('#dev'), sp = $('#sp'), cv = $('#cv'), c = cv.getContext('2d');
  const today = $('#today'), wm = $('#wm'), wi = $('#wi'), farm = $('#farm'), ver = $('#ver'), foot = $('#foot');
  const letters = [...wm.children];

  /* ── Couleurs depuis les tokens ── */
  let K = {};
  function rgb(hex) { const h = hex.replace('#', ''); return [0, 2, 4].map((i) => parseInt(h.slice(i, i + 2), 16)); }
  function readColors() {
    const cs = getComputedStyle(dev), v = (n) => cs.getPropertyValue(n).trim();
    const f = rgb(v('--brand-foam')), w = rgb(v('--brand-water')), g = rgb(v('--brand-gold')), s = rgb(v('--c-scrim'));
    const a = (r, al) => `rgba(${r[0]},${r[1]},${r[2]},${clamp(al)})`;
    K = { deep: v('--brand-deep-water'), mark: v('--brand-mark'), onMark: v('--brand-on-mark'), gold: v('--brand-gold'),
      foamRGB: f, foam: (al) => a(f, al), water: (al) => a(w, al), goldA: (al) => a(g, al), scrim: (al) => a(s, al) };
  }

  /* ── Le monogramme (identite/icones/b-monogramme.svg, boîte 108, cercle visible de 72) ── */
  const P_MONO = new Path2D('M32 40a6 6 0 0 1 6-6h14c13 0 22 8 22 19s-9 19-22 19h-8v8a6 6 0 0 1-12 0zM52 46a7 7 0 1 0 0 14 7 7 0 1 0 0-14z');
  const P_TAIL = new Path2D('M74 53l9-7v14z');
  const MONO_SCALE = 0.84; // le pas de l'icône adaptative (b-monogramme.svg), pas une valeur d'interface
  function drawMark(x, y, d, alpha = 1, blur = 0) {
    if (alpha <= 0 || d <= 0) return;
    c.save();
    c.globalAlpha *= clamp(alpha);
    if (blur > 0.2) c.filter = `blur(${blur}px)`;
    c.translate(x, y); c.scale(d / 72, d / 72);
    c.beginPath(); c.arc(0, 0, 36, 0, TAU); c.fillStyle = K.mark; c.fill();
    c.scale(MONO_SCALE, MONO_SCALE); c.translate(-54, -54);
    c.fillStyle = K.onMark; c.fill(P_MONO, 'evenodd');
    c.fillStyle = K.gold; c.fill(P_TAIL);
    c.restore();
  }
  // Point du i : le carré arrondi pivoté du logotype (identite.md §3), pointe en bas.
  function drawDrop(x, y, s, alpha = 1, sx = 1, sy = 1) {
    if (alpha <= 0 || s <= 0) return;
    c.save(); c.globalAlpha *= clamp(alpha); c.translate(x, y); c.scale(sx, sy); c.rotate(-Math.PI / 4);
    c.beginPath(); c.roundRect(-s / 2, -s / 2, s, s, [s / 2, s / 2, s / 2, 0]); c.fillStyle = K.gold; c.fill(); c.restore();
  }
  function ring(x, y, r, alpha, ry = 1) {
    if (alpha <= 0 || r <= 0) return;
    c.save();
    c.lineWidth = L.unit * 0.5; c.strokeStyle = K.foam(alpha);
    c.beginPath(); c.ellipse(x, y, r, r * ry, 0, 0, TAU); c.stroke();
    c.lineWidth = L.unit * 0.2; c.strokeStyle = K.foam(alpha * 0.45);
    c.beginPath(); c.ellipse(x, y, r * 0.9, r * 0.9 * ry, 0, 0, TAU); c.stroke();
    c.restore();
  }

  /* ── Mise en page mesurée (en px de l'écran simulé, sans l'échelle de la page) ── */
  let L = {};
  function layout() {
    const W = sp.clientWidth, H = sp.clientHeight, dpr = Math.min(2, window.devicePixelRatio || 1);
    cv.width = Math.round(W * dpr); cv.height = Math.round(H * dpr);
    c.setTransform(dpr, 0, 0, dpr, 0, 0);
    letters.forEach((el) => { el.style.transform = 'none'; el.style.filter = 'none'; });
    const base = sp.getBoundingClientRect(), k = base.width / W;
    const at = (el) => { const r = el.getBoundingClientRect(); return { x: (r.left - base.left) / k, y: (r.top - base.top) / k, w: r.width / k, h: r.height / k }; };
    const so = at($('#slot')), io = at(wi);
    const fs = parseFloat(getComputedStyle(wm).fontSize);
    const icon = S.iconDp, unit = icon / 80;
    // Caustiques : grille basse résolution, agrandie (le repli « dessiné » de l'AGSL, cf. ADR-004).
    const cw = Math.ceil(W / (unit * 2.5)), ch = Math.ceil(H / (unit * 2.5));
    const coff = document.createElement('canvas'); coff.width = cw; coff.height = ch;
    const cctx = coff.getContext('2d');
    L = { W, H, cx: W / 2, cy: H / 2, diag: Math.hypot(W, H), icon, unit,
      slot: { x: so.x + so.w / 2, y: so.y + so.h / 2, d: so.w },
      dot: { x: io.x + io.w / 2, y: io.y + fs * 0.12, s: fs * 0.2 },
      coff, cctx, cw, ch, cimg: cctx.createImageData(cw, ch) };
    seedParticles();
  }

  /* ── Décor commun ── */
  function base(glow) {
    c.fillStyle = K.deep; c.fillRect(0, 0, L.W, L.H);
    if (glow > 0) {
      const g = c.createRadialGradient(L.cx, L.cy * 0.85, 0, L.cx, L.cy * 0.85, L.diag * 0.55);
      g.addColorStop(0, K.water(0.45 * glow)); g.addColorStop(1, K.water(0));
      c.fillStyle = g; c.fillRect(0, 0, L.W, L.H);
    }
  }
  function caustics(t, k) {
    if (k <= 0.01) return;
    const { cw, ch, cimg } = L, d = cimg.data, tt = t / 1000, f = K.foamRGB;
    for (let j = 0; j < ch; j++) {
      for (let i = 0; i < cw; i++) {
        const x = i * 0.2, y = j * 0.2;
        const v = Math.sin(x * 0.9 + tt * 1.1) + Math.sin(y * 0.7 - tt * 0.8) + Math.sin((x + y) * 0.5 + tt * 1.3) + Math.sin(Math.hypot(x - 4, y - 7) * 0.8 - tt * 1.7);
        const b = Math.pow(1 - Math.abs(Math.sin(v * 1.1)), 3.5);
        const o = (j * cw + i) * 4;
        d[o] = f[0]; d[o + 1] = f[1]; d[o + 2] = f[2]; d[o + 3] = b * k * 255;
      }
    }
    L.cctx.putImageData(cimg, 0, 0);
    c.save(); c.imageSmoothingEnabled = true; c.imageSmoothingQuality = 'high'; c.drawImage(L.coff, 0, 0, L.W, L.H); c.restore();
  }
  let BUB = [], FISH = [], SNOW = [];
  function rnd(i) { const x = Math.sin(i * 127.1 + 311.7) * 43758.5453; return x - Math.floor(x); } // pseudo-aléa stable : rejouer = même image
  function seedParticles() {
    const n = Math.round((L.W * L.H) / (L.icon * L.icon * 0.32));
    BUB = Array.from({ length: n }, (_, i) => ({ x: rnd(i) * L.W, y: rnd(i + 99) * L.H, r: L.unit * (1 + rnd(i + 7) * 3), v: 0.02 + rnd(i + 3) * 0.05, ph: rnd(i + 5) * TAU, z: 0.4 + rnd(i + 11) * 0.6 }));
    SNOW = Array.from({ length: n * 2 }, (_, i) => ({ x: rnd(i + 500) * L.W, y: rnd(i + 900) * L.H, r: L.unit * (0.4 + rnd(i + 70) * 1.2), z: 0.3 + rnd(i + 31) * 0.7 }));
    // Banc : on échantillonne l'icône elle-même, chaque poisson porte la couleur de son pixel.
    const D = Math.ceil(L.icon), off = document.createElement('canvas'); off.width = off.height = D;
    const oc = off.getContext('2d');
    const step = Math.max(3, Math.round(L.icon / 30));
    oc.save(); oc.translate(D / 2, D / 2); oc.scale(L.icon / 72, L.icon / 72);
    oc.beginPath(); oc.arc(0, 0, 36, 0, TAU); oc.fillStyle = K.mark; oc.fill();
    oc.scale(MONO_SCALE, MONO_SCALE); oc.translate(-54, -54);
    oc.fillStyle = K.onMark; oc.fill(P_MONO, 'evenodd'); oc.fillStyle = K.gold; oc.fill(P_TAIL); oc.restore();
    const px = oc.getImageData(0, 0, D, D).data;
    FISH = [];
    let i = 0;
    for (let y = step / 2; y < D; y += step) {
      for (let x = step / 2; x < D; x += step) {
        const o = (Math.floor(y) * D + Math.floor(x)) * 4;
        if (px[o + 3] < 200) continue;
        i++;
        FISH.push({ ox: (x - D / 2) / L.icon, oy: (y - D / 2) / L.icon, col: `rgb(${px[o]},${px[o + 1]},${px[o + 2]})`,
          th: Math.atan2(y - D / 2, x - D / 2) + rnd(i) * 0.6, r: (0.16 + rnd(i + 13) * 0.24) * Math.min(L.W, L.H * 0.7),
          w: 1.5 + rnd(i + 17) * 1.1, ph: rnd(i + 19) * TAU, dl: rnd(i + 23) * 0.08 });
      }
    }
    FISH.step = step;
  }
  function bubbles(t, k) {
    if (k <= 0.01) return;
    c.save();
    for (const b of BUB) {
      const y = ((b.y - t * b.v * b.z) % L.H + L.H) % L.H, x = b.x + Math.sin(t / 600 + b.ph) * L.unit * 3 * b.z;
      c.globalAlpha = k * 0.55 * b.z; c.strokeStyle = K.foam(1); c.lineWidth = L.unit * 0.35;
      c.beginPath(); c.arc(x, y, b.r * b.z, 0, TAU); c.stroke();
      c.fillStyle = K.foam(0.6); c.beginPath(); c.arc(x - b.r * 0.3 * b.z, y - b.r * 0.3 * b.z, b.r * 0.25 * b.z, 0, TAU); c.fill();
    }
    c.restore();
  }

  /* ── Les trois concepts ── */
  // Chaque concept dessine le canevas pour u ∈ [0,1] (part du budget jouée) et dit quand les lettres entrent.
  const C = {
    // A · Goutte : la surface s'anime autour de l'icône, l'icône s'élève, une goutte d'or tombe et devient le point du i.
    goutte: {
      letters: 0.36, land: 0.74,
      draw(u, t) {
        base(E.slowEffects(seg(u, 0, 0.5)));
        caustics(t, 0.26 * E.slowEffects(seg(u, 0, 0.45)));
        bubbles(t, seg(u, 0.1, 0.5));
        for (const a0 of [0, 0.1, 0.2]) {
          const p = seg(u, a0, a0 + 0.6);
          if (p > 0 && p < 1) ring(L.cx, L.cy, lerp(L.icon / 2, L.diag * 0.6, E.slowEffects(p)), 0.55 * (1 - p) * (1 - p));
        }
        const m = E.defaultSpatial(seg(u, 0.2, 0.62));
        drawMark(lerp(L.cx, L.slot.x, m), lerp(L.cy, L.slot.y, m), lerp(L.icon, L.slot.d, m));
        const dy = letterOffset(1);
        const fall = seg(u, 0.46, this.land);
        if (fall > 0 && fall < 1) drawDrop(L.dot.x, lerp(-L.dot.s * 2, L.dot.y + dy, gravity(fall)), L.dot.s, 1, 1 - 0.15 * fall, 1 + 0.45 * fall);
        if (fall >= 1) {
          const q = seg(u, this.land, 1);
          const squash = Math.sin(q * Math.PI) * (1 - q) * 0.35;
          drawDrop(L.dot.x, L.dot.y + dy, L.dot.s, 1, 1 + squash, 1 - squash);
          ring(L.dot.x, L.dot.y + dy + L.dot.s * 0.4, lerp(L.dot.s * 0.6, L.dot.s * 5, E.slowEffects(q)), 0.8 * (1 - q), 0.32);
          glint(L.dot.x, L.dot.y + dy, L.dot.s * 4, 0.6 * (1 - q));
        }
      },
      // Les lettres voisines du i accusent l'impact de la goutte.
      dip(u, j) { const q = seg(u, this.land, Math.min(1, this.land + 0.16)); return q <= 0 || q >= 1 ? 0 : S.riseDp * 0.3 * Math.sin(q * TAU) * (1 - q) / (1 + Math.abs(j - 1)); },
      reveal(p) { return { kind: 'circle', x: L.dot.x, y: L.dot.y, p }; },
    },
    // B · Banc : l'icône se défait en un banc de poissons qui tourne, puis le banc se reforme en icône.
    banc: {
      letters: 0.52,
      draw(u, t) {
        base(0.6 + 0.4 * E.slowEffects(seg(u, 0, 0.4)));
        caustics(t, 0.22 * seg(u, 0.05, 0.4));
        const burst = E.defaultSpatial(seg(u, 0, 0.24));
        const solid0 = 1 - seg(u, 0, 0.05);
        const solid1 = E.defaultEffects(seg(u, 0.84, 0.97));
        drawMark(L.cx, L.cy, L.icon, solid0);
        if (solid1 < 1 && solid0 < 1) {
          const tt = t / 1000, st0 = FISH.step;
          c.save(); c.lineCap = 'round';
          for (const f of FISH) {
            const back = E.slowSpatial(seg(u, 0.48 + f.dl, 0.86));
            const th = f.th + tt * f.w, rr = f.r * (1 + 0.08 * Math.sin(tt * 3 + f.ph));
            const ox = L.cx + Math.cos(th) * rr, oy = L.cy + Math.sin(th) * rr * 0.62;
            const hx = L.cx + f.ox * L.icon, hy = L.cy + f.oy * L.icon;
            const tx = L.slot.x + f.ox * L.slot.d, ty = L.slot.y + f.oy * L.slot.d;
            const x = lerp(lerp(hx, ox, burst), tx, back), y = lerp(lerp(hy, oy, burst), ty, back);
            const swim = burst * (1 - back), depth = 0.75 + 0.25 * Math.sin(th);
            const size = st0 * lerp(1, L.slot.d / L.icon, back) * lerp(1, depth, swim);
            const dx = -Math.sin(th), dy = Math.cos(th) * 0.62, len = size * 1.6 * swim;
            c.globalAlpha = 1 - solid1;
            c.strokeStyle = f.col; c.lineWidth = size * 0.9;
            c.beginPath(); c.moveTo(x - dx * len, y - dy * len); c.lineTo(x + dx * len * 0.4, y + dy * len * 0.4); c.stroke();
          }
          c.restore();
        }
        drawMark(L.slot.x, L.slot.y, L.slot.d, solid1);
        const pop = E.fastSpatial(seg(u, 0.8, 0.94));
        drawDrop(L.dot.x, L.dot.y + letterOffset(1), L.dot.s * pop, seg(u, 0.8, 0.84));
        if (pop > 0 && u < 1) glint(L.dot.x, L.dot.y, L.dot.s * 3, 0.5 * (1 - seg(u, 0.84, 1)));
      },
      reveal(p) { return { kind: 'circle', x: L.slot.x, y: L.slot.y, p }; },
    },
    // C · Profondeur : on plonge, la lumière s'éteint ; puis on remonte vers la surface, l'icône fait le point.
    profondeur: {
      letters: 0.46, focus: true,
      draw(u, t) {
        base(E.slowEffects(seg(u, 0.3, 0.8)));
        const dive = E.defaultEffects(seg(u, 0, 0.22)), rise = E.slowSpatial(seg(u, 0.26, 0.82));
        const dark = clamp(0.6 * dive * (1 - rise));
        if (dark > 0) { c.fillStyle = K.scrim(dark); c.fillRect(0, 0, L.W, L.H); }
        rays(t, 0.5 * seg(u, 0.3, 0.75));
        // Neige marine : elle défile vers le bas pendant la remontée (parallaxe par profondeur).
        const asc = rise * L.H * 1.4;
        c.save();
        for (const s of SNOW) {
          const y = ((s.y + asc * s.z - t * 0.01 * s.z) % L.H + L.H) % L.H;
          const streak = (1 - seg(u, 0.6, 0.85)) * rise * L.unit * 6 * s.z;
          c.globalAlpha = 0.25 + 0.5 * s.z; c.fillStyle = K.foam(0.8);
          c.beginPath(); c.roundRect(s.x - s.r / 2, y - streak, s.r, s.r + streak, s.r / 2); c.fill();
        }
        c.restore();
        bubbles(t, seg(u, 0.4, 0.8));
        const pull = E.slowSpatial(seg(u, 0.3, 0.74));
        const d0 = lerp(L.icon, L.icon * 0.78, dive);
        drawMark(lerp(L.cx, L.slot.x, pull), lerp(L.cy, L.slot.y, pull), lerp(d0, L.slot.d, pull),
          1 - 0.55 * dive * (1 - pull), L.unit * 5 * dive * (1 - pull));
        const g = seg(u, 0.8, 1);
        drawDrop(L.dot.x, L.dot.y + letterOffset(1), L.dot.s, seg(g, 0.2, 0.5));
        if (g > 0 && g < 1) glint(L.dot.x, L.dot.y, L.dot.s * 6 * Math.sin(g * Math.PI), 0.9 * Math.sin(g * Math.PI));
      },
      reveal(p) { return { kind: 'surface', p }; },
    },
  };
  function glint(x, y, r, a) {
    if (a <= 0 || r <= 0) return;
    const g = c.createRadialGradient(x, y, 0, x, y, r);
    g.addColorStop(0, K.goldA(a)); g.addColorStop(1, K.goldA(0));
    c.save(); c.globalCompositeOperation = 'lighter'; c.fillStyle = g; c.beginPath(); c.arc(x, y, r, 0, TAU); c.fill(); c.restore();
  }
  function rays(t, k) {
    if (k <= 0.01) return;
    c.save(); c.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 5; i++) {
      const sway = Math.sin(t / 900 + i * 1.7) * L.W * 0.06, x0 = L.W * (0.1 + i * 0.2) + sway, w = L.W * (0.05 + 0.03 * rnd(i + 40));
      const g = c.createLinearGradient(0, 0, 0, L.H * 0.85);
      g.addColorStop(0, K.foam(0.35 * k)); g.addColorStop(1, K.foam(0));
      c.fillStyle = g; c.beginPath();
      c.moveTo(x0 - w / 2, 0); c.lineTo(x0 + w / 2, 0); c.lineTo(x0 + w * 2 + sway, L.H * 0.85); c.lineTo(x0 - w * 1.2 + sway, L.H * 0.85); c.fill();
    }
    c.restore();
  }

  /* ── Textes : lettres, nom de la ferme, version ── */
  let U = 0, SHORT = false, SPAN = 1;
  const msU = (ms) => ms / Math.max(1, SPAN);
  function letterTiming(j) {
    const k = C[st.concept];
    const a0 = SHORT ? 0.1 : k.letters;
    const stag = SHORT ? 0 : msU(S.letterStaggerMs), dur = msU(E.fastSpatial.ms);
    const total = stag * (letters.length - 1) + dur, fit = Math.min(1, (1 - a0) / Math.max(total, 1e-6));
    return { a: a0 + stag * j * fit, b: a0 + (stag * j + dur) * fit };
  }
  function letterOffset(j) {
    const { a, b } = letterTiming(j), p = seg(U, a, b);
    const k = C[st.concept];
    if (k.focus && !SHORT) return 0;
    return (1 - E.fastSpatial(p)) * S.riseDp + (k.dip && !SHORT ? k.dip(U, j) : 0);
  }
  function setTexts(u, reduce) {
    U = u;
    const k = C[st.concept];
    letters.forEach((el, j) => {
      if (reduce) { el.style.transform = 'none'; el.style.opacity = 1; el.style.filter = 'none'; return; }
      const { a, b } = letterTiming(j), p = seg(u, a, b);
      el.style.opacity = E.defaultEffects(p);
      if (k.focus && !SHORT) {
        el.style.transform = `scale(${lerp(1.35, 1, E.defaultSpatial(p))})`;
        el.style.filter = p >= 1 ? 'none' : `blur(${(1 - E.defaultEffects(p)) * L.unit * 6}px)`;
      } else {
        el.style.transform = `translateY(${letterOffset(j)}px)`;
        el.style.filter = 'none';
      }
    });
    const a = SHORT ? 0.3 : Math.min(0.85, k.letters + msU(S.signatureDelayMs)), b = a + msU(E.defaultEffects.ms) * (SHORT ? 0.5 : 1);
    const p = reduce ? 1 : seg(u, a, Math.min(1, b));
    for (const el of [farm, ver]) {
      el.style.opacity = E.defaultEffects(p);
      el.style.transform = `translateY(${(1 - E.stdDefaultSpatial(p)) * S.riseDp * 0.5}px)`;
    }
  }

  /* ── Le déroulé ── */
  let run = null;
  function plan() {
    const o = OPEN[st.open];
    const T = o.variant === 'long' ? S.longMaxMs : S.shortMaxMs;
    const showEnd = T - S.handoffMs;
    return { o, T, relay: st.relay, showEnd, span: Math.max(0, showEnd - st.relay) };
  }
  function revealAt(pl, r) {
    if (pl.o.skip || st.reduce) return Math.max(pl.relay, st.ready);
    if (r.tap != null) return Math.max(r.tap, st.ready, pl.relay);
    return Math.max(pl.showEnd, st.ready, pl.relay);
  }
  function systemFrame() {
    base(0);
    drawMark(L.cx, L.cy, L.icon);
  }
  function staticFrame() { // CA-00.4 : la composition finale, d'un coup, fond uni
    base(0);
    drawMark(L.slot.x, L.slot.y, L.slot.d);
    drawDrop(L.dot.x, L.dot.y, L.dot.s);
  }
  function hideTextsForSystem() {
    // Seule la signature est visible pendant le splash système (image de marque, cf. §5).
    letters.forEach((el) => { el.style.opacity = 0; });
    farm.style.opacity = 0; ver.style.opacity = 0;
  }
  function applyReveal(spec, t) {
    const p = spec.p;
    today.classList.add('on');
    if (spec.kind === 'fade') { today.style.clipPath = 'none'; today.style.opacity = E.defaultEffects(p); return; }
    today.style.opacity = 1;
    if (spec.kind === 'circle') {
      const far = Math.max(Math.hypot(spec.x, spec.y), Math.hypot(L.W - spec.x, spec.y), Math.hypot(spec.x, L.H - spec.y), Math.hypot(L.W - spec.x, L.H - spec.y));
      today.style.clipPath = `circle(${far * E.stdDefaultSpatial(p)}px at ${spec.x}px ${spec.y}px)`;
    } else {
      const amp = S.riseDp * 0.6, lvl = lerp(-amp, L.H + amp, E.stdDefaultSpatial(p)), pts = ['0 0', `${L.W}px 0`];
      for (let i = 24; i >= 0; i--) { const x = (L.W * i) / 24; pts.push(`${x}px ${lvl + amp * Math.sin((x / L.W) * TAU * 1.5 + t / 90)}px`); }
      today.style.clipPath = `polygon(${pts.join(',')})`;
    }
  }
  function start() {
    if (run) cancelAnimationFrame(run.raf);
    readColors();
    layout();
    const pl = plan();
    SPAN = pl.span; SHORT = pl.o.variant === 'short';
    today.classList.remove('on', 'in');
    today.classList.toggle('first', pl.o.first);
    today.style.clipPath = ''; today.style.opacity = '';
    sp.style.visibility = 'visible';
    farm.textContent = pl.o.first ? '' : 'Audrey Aqua Fish'; // CA-00.1 : vide avant le premier accueil, sans texte de remplissage
    run = { t: 0, last: performance.now(), tap: null, pl, raf: 0, end: null };
    run.raf = requestAnimationFrame(frame);
  }
  function frame(now) {
    const r = run, pl = r.pl;
    if (r.seek != null) r.t = r.seek; else r.t += (now - r.last) * (st.slow ? 0.25 : 1);
    r.last = now;
    const t = r.t, R = revealAt(pl, r), sys = t < pl.relay || (pl.o.skip && t < R);
    if (t < R) {
      if (sys) { systemFrame(); hideTextsForSystem(); }
      else if (st.reduce) { staticFrame(); setTexts(1, true); }
      else {
        const u = pl.span > 0 ? clamp((t - pl.relay) / pl.span) : 1;
        if (SHORT) shortDraw(u, t); else C[st.concept].draw(u, t);
        setTexts(u, false);
        if (t >= pl.showEnd) hold(t - pl.showEnd);
      }
    } else {
      const p = clamp((t - R) / S.handoffMs);
      if (!today.classList.contains('in')) { today.classList.add('in'); }
      if (p < 1) {
        // Le splash continue de vivre sous le dévoilement.
        if (pl.o.skip) systemFrame();
        else if (st.reduce) staticFrame();
        else if (SHORT) shortDraw(1, t); else C[st.concept].draw(1, t);
        const spec = pl.o.skip || st.reduce ? { kind: 'fade', p } : C[st.concept].reveal(p);
        applyReveal(spec, t);
      } else if (r.end == null) {
        r.end = t; today.classList.add('on'); today.style.clipPath = 'none'; today.style.opacity = 1; sp.style.visibility = 'hidden';
      }
    }
    timeline(t, R);
    if (r.seek != null || r.end == null || t < r.end + S.longMaxMs) r.raf = requestAnimationFrame(frame);
  }
  // Version courte, commune aux trois concepts : l'icône monte, le logotype et le nom arrivent ensemble.
  function shortDraw(u, t) {
    base(E.slowEffects(u));
    if (st.concept === 'goutte') caustics(t, 0.35 * u);
    if (st.concept === 'profondeur') rays(t, 0.4 * u);
    const m = E.stdFastSpatial(seg(u, 0, 0.8));
    drawMark(lerp(L.cx, L.slot.x, m), lerp(L.cy, L.slot.y, m), lerp(L.icon, L.slot.d, m));
    drawDrop(L.dot.x, L.dot.y + letterOffset(1), L.dot.s, seg(u, 0.4, 0.8));
  }
  // Attente vivante (données pas prêtes) : un sonar lent part de l'icône ; il dit « je travaille ».
  function hold(dt) {
    const p = (dt % S.holdPulseMs) / S.holdPulseMs;
    ring(L.slot.x, L.slot.y, lerp(L.slot.d / 2, L.slot.d * 2.2, E.slowEffects(p)), 0.5 * (1 - p));
  }

  /* ── Frise temporelle (lecture du budget ENF-3.1) ── */
  const tl = $('#tl');
  const BUDGET = 1500; // ENF-3.1 : 1,5 s jusqu'à Aujourd'hui (exigence, pas un token de design)
  function timeline(t, R) {
    const pl = run.pl, end = R + S.handoffMs, max = Math.max(BUDGET, end, st.ready) * 1.08;
    const pc = (x) => `${(100 * clamp(x / max)).toFixed(2)}%`;
    const zone = (cls, a, b) => (b > a ? `<div class="z ${cls}" style="left:${pc(a)};width:calc(${pc(b)} - ${pc(a)})"></div>` : '');
    const showEnd = pl.o.skip || st.reduce ? pl.relay : Math.min(R, pl.showEnd);
    const usable = Math.round(R), full = Math.round(end);
    const over = usable > BUDGET;
    const cause = st.ready >= R - 1 && st.ready > pl.showEnd ? ` L'attente vient des données (prêtes à ${st.ready} ms) : sans écran d'ouverture, Aujourd'hui n'aurait pas paru plus tôt.` : '';
    const sig = `${zone('sys', 0, pl.relay)}${zone('show', pl.relay, showEnd)}${zone('hold', showEnd, R)}${zone('rev', R, end)}`;
    tl.innerHTML = `<div class="bar">${sig}<div class="mk budget" style="left:${pc(BUDGET)}" title="Budget ENF-3.1"></div><div class="mk" style="left:${pc(st.ready)}" title="Données prêtes"></div><div class="ph" style="left:${pc(t)}"></div></div>
      <div class="lg"><span><i style="background:#3a4b48"></i>splash ${st.device === 'phone' ? 'système (icône)' : 'de la fenêtre'} 0–${pl.relay} ms</span><span><i style="background:#2b6f6a"></i>animation</span><span><i style="background:#6b5a2a"></i>attente des données</span><span><i style="background:#89d7d6"></i>dévoilement ${S.handoffMs} ms</span><span><i style="background:#f4bd48"></i>budget 1 500 ms</span><span><i style="background:#eef3f2"></i>données prêtes</span></div>
      <div class="sum">${OPEN[st.open].label}, version ${pl.o.skip ? 'sautée' : st.reduce ? 'statique' : pl.o.variant === 'long' ? 'longue' : 'courte'} : Aujourd'hui est utilisable à <b>${usable} ms</b> et entièrement dévoilé à ${full} ms ${over ? '(au-delà du budget)' : '· budget tenu'}.${cause}${run.tap != null ? ` Abrégé par un toucher à ${Math.round(run.tap)} ms.` : ''}</div>`;
  }

  /* ── Commandes de la page ── */
  const ctl = $('#ctl');
  function seg3(key, opts, label) {
    return `<div class="demo-seg" role="group" aria-label="${label}">${Object.entries(opts).map(([v, l]) => `<button type="button" data-k="${key}" data-v="${v}" aria-pressed="${String(st[key]) === v}">${l}</button>`).join('')}</div>`;
  }
  function range(key, label, min, max, stepv) {
    return `<label class="demo-range">${label}<input type="range" data-r="${key}" min="${min}" max="${max}" step="${stepv}" value="${st[key]}"><output>${st[key]} ms</output></label>`;
  }
  function controls() {
    const pals = {}; PAL.list.filter((p) => p.id !== 'dynamic').forEach((p) => { pals[p.id] = p.label; });
    ctl.innerHTML = seg3('concept', CONCEPTS, 'Concept') + seg3('open', Object.fromEntries(Object.entries(OPEN).map(([k, v]) => [k, v.label])), 'Situation')
      + seg3('device', { phone: 'Téléphone', desktop: 'Bureau' }, 'Appareil') + seg3('theme', { light: 'Clair', dark: 'Sombre' }, 'Thème')
      + seg3('palette', pals, 'Couleurs')
      + range('relay', st.device === 'phone' ? 'Fin du splash système' : 'Première image', 0, 900, 50) + range('ready', 'Données prêtes', 100, 2500, 50)
      + seg3('reduce', { false: 'Animations', true: 'Réduites' }, 'Animations') + seg3('slow', { false: '×1', true: 'Ralenti ×4' }, 'Vitesse');
  }
  function apply() {
    dev.className = `device ${st.device}${st.reduce ? ' reduce' : ''}`;
    dev.dataset.theme = st.theme; dev.dataset.palette = st.palette;
    const cs = dev.style;
    cs.setProperty('--wm-size', `${st.device === 'desktop' ? S.wordmarkSpLarge : S.wordmarkSp}px`);
    cs.setProperty('--mark', `${S.markDp}px`);
    cs.setProperty('--sig-track', `${S.signatureTrackingSp}px`);
    cs.setProperty('--rise', `${S.riseDp}px`);
    cs.setProperty('--stagger', `${S.letterStaggerMs}ms`);
    fit();
    const p = new URLSearchParams({ concept: st.concept, ouverture: st.open, device: st.device, theme: st.theme, couleurs: st.palette, relais: st.relay, donnees: st.ready });
    if (st.reduce) p.set('reduit', '1');
    if (st.slow) p.set('ralenti', '1');
    history.replaceState(null, '', `?${p}`);
    $('#hint').textContent = st.device === 'phone'
      ? 'Android : le splash système (icône seule, API SplashScreen) couvre le début ; l’écran d’ouverture Compose reprend la même image au même endroit.'
      : 'Bureau : pas de splash système ; la fenêtre s’ouvre directement sur l’écran d’ouverture, même déroulé.';
  }
  function fit() {
    const sc = $('#scaler'), w = st.device === 'desktop' ? 1280 : 390, h = st.device === 'desktop' ? 800 : 820;
    const k = Math.min(1, (document.documentElement.clientWidth - 32) / w, (innerHeight - 24) / h);
    sc.style.transform = `scale(${k})`; sc.style.width = `${w}px`; sc.style.height = `${h}px`;
    $('#stagewrap').style.height = `${h * k}px`;
    sc.parentElement.style.width = '';
  }
  ctl.addEventListener('click', (e) => {
    const b = e.target.closest('button[data-k]'); if (!b) return;
    const k = b.dataset.k, v = b.dataset.v;
    st[k] = v === 'true' ? true : v === 'false' ? false : v;
    controls(); apply(); start();
  });
  ctl.addEventListener('input', (e) => {
    const r = e.target.closest('input[data-r]'); if (!r) return;
    st[r.dataset.r] = +r.value; r.nextElementSibling.textContent = `${r.value} ms`;
  });
  ctl.addEventListener('change', (e) => { if (e.target.closest('input[data-r]')) { apply(); start(); } });
  sp.addEventListener('pointerdown', () => { if (run && run.tap == null && run.end == null) run.tap = run.t; }); // CA-00.3
  $('#replay').addEventListener('click', start);
  addEventListener('keydown', (e) => { if (e.code === 'Space' && !e.target.closest('input,button')) { e.preventDefault(); start(); } });
  addEventListener('resize', () => { fit(); });
  // Arrêt sur image pour la revue : piscaSplash.seek(900) fige l'instant 900 ms, seek(null) relance.
  window.piscaSplash = { seek(ms) { if (ms == null) { start(); return; } if (!run || run.t > ms) start(); run.seek = ms; }, state: st };
  controls(); apply();
  (document.fonts ? document.fonts.ready : Promise.resolve()).then(start);
})();
