"""Génère les couleurs de Pisca et vérifie leurs contrastes.

    python docs/02-design/outils/tokens.py

Produit, à côté de ce script :
- ../tokens.json : la source des tokens (couleurs générées + tokens fixes de base.json) ;
- ../contrastes.md : le tableau de tous les contrastes vérifiés, avec le seuil et le verdict.

Le script échoue (code 1) si une paire n'atteint pas son seuil : c'est le contrôle ENF-5.1.

Méthode (skill foyang-android, 06-design-system) :
- rampes tonales en OKLCH : la teinte de la couleur clé est conservée, la clarté suit l'échelle
  des tons Material (= L* CIELAB, convertie par la luminance relative), la chroma vise une
  fraction de la limite du gamut sRGB, plafonnée en absolu ;
- neutres teintés vers l'eau (chroma faible mais réelle) ;
- contraste WCAG 2.x calculé sur la luminance relative des couleurs sRGB 8 bits arrondies,
  c'est-à-dire sur les valeurs hexadécimales réellement livrées.

GÉNÉRATEUR : modifier ici, jamais dans tokens.json.
"""
import json
import math
import pathlib
import sys

ICI = pathlib.Path(__file__).resolve().parent
DESIGN = ICI.parent

# ─────────────────────────────────────────────────────────────────────────────
#  Conversions (OKLab de Björn Ottosson ; sRGB IEC 61966-2-1)
# ─────────────────────────────────────────────────────────────────────────────

def srgb_to_linear(c):
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def linear_to_srgb(c):
    return 12.92 * c if c <= 0.0031308 else 1.055 * (c ** (1 / 2.4)) - 0.055


def hex_to_rgb(h):
    h = h.lstrip('#')
    return [int(h[i:i + 2], 16) / 255 for i in (0, 2, 4)]


def hex_to_oklch(h):
    r, g, b = [srgb_to_linear(v) for v in hex_to_rgb(h)]
    l = 0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b
    m = 0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b
    s = 0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b
    l_, m_, s_ = l ** (1 / 3), m ** (1 / 3), s ** (1 / 3)
    L = 0.2104542553 * l_ + 0.7936177850 * m_ - 0.0040720468 * s_
    a = 1.9779984951 * l_ - 2.4285922050 * m_ + 0.4505937099 * s_
    bb = 0.0259040371 * l_ + 0.7827717662 * m_ - 0.8086757660 * s_
    return L, math.hypot(a, bb), math.atan2(bb, a)


def oklch_to_rgb(L, C, H):
    a, bb = C * math.cos(H), C * math.sin(H)
    l_ = L + 0.3963377774 * a + 0.2158037573 * bb
    m_ = L - 0.1055613458 * a - 0.0638541728 * bb
    s_ = L - 0.0894841775 * a - 1.2914855480 * bb
    l, m, s = l_ ** 3, m_ ** 3, s_ ** 3
    r = 4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s
    g = -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s
    b = -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
    return [linear_to_srgb(max(0.0, v)) if v >= 0 else -linear_to_srgb(-v) for v in (r, g, b)]


def in_gamut(L, C, H, tol=0.0005):
    return all(-tol <= v <= 1 + tol for v in oklch_to_rgb(L, C, H))


def oklch_to_hex(L, C, H):
    return '#%02X%02X%02X' % tuple(round(max(0.0, min(1.0, v)) * 255) for v in oklch_to_rgb(L, C, H))


def max_chroma(L, H):
    lo, hi = 0.0, 0.5
    for _ in range(48):
        mid = (lo + hi) / 2
        if in_gamut(L, mid, H):
            lo = mid
        else:
            hi = mid
    return lo


def tone_to_oklab_l(t):
    """Ton Material (L* CIELAB) vers clarté OKLab, par la luminance relative."""
    y = ((t + 16) / 116) ** 3 if t > 8 else t / 903.3
    return y ** (1 / 3)


def luminance(h):
    r, g, b = [srgb_to_linear(v) for v in hex_to_rgb(h)]
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


def contrast(a, b):
    la, lb = sorted((luminance(a), luminance(b)), reverse=True)
    return (la + 0.05) / (lb + 0.05)


def oklab_distance(a, b):
    La, Ca, Ha = hex_to_oklch(a)
    Lb, Cb, Hb = hex_to_oklch(b)
    return math.dist((La, Ca * math.cos(Ha), Ca * math.sin(Ha)), (Lb, Cb * math.cos(Hb), Cb * math.sin(Hb)))


# ─────────────────────────────────────────────────────────────────────────────
#  Rampes
# ─────────────────────────────────────────────────────────────────────────────

TONES = (0, 4, 6, 10, 12, 17, 20, 22, 24, 30, 35, 40, 50, 60, 70, 80, 87, 90, 92, 94, 95, 96, 98, 100)


def saturation_at(t, peak, floor):
    d = abs(t - 55) / 55.0
    return peak * (floor + (1.0 - floor) * max(0.0, 1.0 - d ** 2))


def cap_taper(t, strength):
    return 1.0 if t <= 60 else 1.0 - 0.5 * strength * ((t - 60) / 40.0)


def ramp(key, peak, floor, shift, cap, taper):
    _, _, H0 = hex_to_oklch(key)
    out = {}
    for t in TONES:
        if t == 0:
            out[t] = '#000000'
        elif t == 100:
            out[t] = '#FFFFFF'
        else:
            L = tone_to_oklab_l(t)
            H = H0 + math.radians(shift) * ((t - 50) / 50.0)
            c = min(saturation_at(t, peak, floor) * max_chroma(L, H), cap * cap_taper(t, taper))
            out[t] = oklch_to_hex(L, c, H)
    return out


def neutral_ramp(key, chroma):
    _, _, H = hex_to_oklch(key)
    out = {}
    for t in TONES:
        if t == 100:
            out[t] = '#FFFFFF'
            continue
        L = tone_to_oklab_l(t)
        fade = 1.0 - max(0.0, (t - 92) / 8.0) ** 2
        out[t] = oklch_to_hex(L, min(chroma * fade, max_chroma(L, H)), H)
    return out


# ─────────────────────────────────────────────────────────────────────────────
#  La palette « Eau profonde » (05-conception-produit §10)
#
#  Ancrage : les bacs hors-sol d'Audrey — l'eau sombre et verte des bacs, la latérite rouge
#  des routes et des murs, l'huile de palme rouge-or des marchés.
#  - primaire : eau profonde. Une sarcelle, teinte « joyau » qui tient au ton 40 comme au 80.
#  - secondaire : vert d'eau éteint, pour les éléments de second rang.
#  - tertiaire : latérite. Accent rare : la saisie (bouton +), le moment présent du ruban.
#  - erreur : framboise. Un rouge pur se confondait avec la latérite (ΔE_ok 0,05 en clair) ;
#    tiré vers le rose, l'écart double (écart mesuré plus bas, dans contrastes.md).
#  - domaine « argent » : or de palme. Pas une primaire : au ton 40 un or est un olive.
#  - domaine « succès » : vert. « attention » N'A PAS de teinte propre : c'est la latérite. Une
#    quatrième teinte chaude (ambre) tombait à ΔE_ok 0,03 de la latérite en sombre, donc
#    indiscernable. La latérite dit « ce qui demande ton geste » : à faire, à surveiller.
#    Statuts toujours avec une icône et un mot (ENF-5.6).
# ─────────────────────────────────────────────────────────────────────────────

KEYS = {
    'primary':   dict(key='#0E5A57', peak=0.92, floor=0.70, shift=8,  cap=0.110, taper=1.20),
    'secondary': dict(key='#4F6B66', peak=0.60, floor=0.62, shift=4,  cap=0.050, taper=1.00),
    'tertiary':  dict(key='#B9482A', peak=0.92, floor=0.70, shift=6,  cap=0.150, taper=0.80),
    'error':     dict(key='#A8125E', peak=0.92, floor=0.68, shift=0,  cap=0.160, taper=0.60),
    'money':     dict(key='#C79A1E', peak=0.98, floor=0.76, shift=-6, cap=0.150, taper=0.15),
    'success':   dict(key='#1F7A4A', peak=0.90, floor=0.68, shift=0,  cap=0.130, taper=1.00),
}
NEUTRALS = {
    'neutral':        dict(key='#1E3431', chroma=0.012),
    'neutralVariant': dict(key='#1E3431', chroma=0.022),
}


def build_ramps():
    r = {name: ramp(k['key'], k['peak'], k['floor'], k['shift'], k['cap'], k['taper']) for name, k in KEYS.items()}
    r.update({name: neutral_ramp(k['key'], k['chroma']) for name, k in NEUTRALS.items()})
    return r


# Mappage des rôles Material 3 (schéma de 2023, surfaces à conteneurs), ton par ton.
# onXContainer au ton 10 en clair (et non 30) : plus de contraste pour les libellés des cartes,
# lus dehors en plein soleil.
LIGHT = {
    'primary': ('primary', 40), 'onPrimary': ('primary', 100),
    'primaryContainer': ('primary', 90), 'onPrimaryContainer': ('primary', 10),
    'secondary': ('secondary', 40), 'onSecondary': ('secondary', 100),
    'secondaryContainer': ('secondary', 90), 'onSecondaryContainer': ('secondary', 10),
    'tertiary': ('tertiary', 40), 'onTertiary': ('tertiary', 100),
    'tertiaryContainer': ('tertiary', 90), 'onTertiaryContainer': ('tertiary', 10),
    'error': ('error', 40), 'onError': ('error', 100),
    'errorContainer': ('error', 90), 'onErrorContainer': ('error', 10),
    'surface': ('neutral', 98), 'surfaceDim': ('neutral', 87), 'surfaceBright': ('neutral', 98),
    'surfaceContainerLowest': ('neutral', 100), 'surfaceContainerLow': ('neutral', 96),
    'surfaceContainer': ('neutral', 94), 'surfaceContainerHigh': ('neutral', 92),
    'surfaceContainerHighest': ('neutral', 90),
    'onSurface': ('neutral', 10), 'onSurfaceVariant': ('neutralVariant', 30),
    'outline': ('neutralVariant', 50), 'outlineVariant': ('neutralVariant', 80),
    'inverseSurface': ('neutral', 20), 'inverseOnSurface': ('neutral', 95),
    'inversePrimary': ('primary', 80), 'scrim': ('neutral', 0), 'shadow': ('neutral', 0),
}
# Sombre « pensé pour la nuit » : fond laqué au ton 6 teinté d'eau, texte au ton 90 et non au
# blanc pur (le blanc pur éblouit dans le noir), conteneurs étagés de 4 à 22.
DARK = {
    'primary': ('primary', 80), 'onPrimary': ('primary', 20),
    'primaryContainer': ('primary', 30), 'onPrimaryContainer': ('primary', 90),
    'secondary': ('secondary', 80), 'onSecondary': ('secondary', 20),
    'secondaryContainer': ('secondary', 30), 'onSecondaryContainer': ('secondary', 90),
    'tertiary': ('tertiary', 80), 'onTertiary': ('tertiary', 20),
    'tertiaryContainer': ('tertiary', 30), 'onTertiaryContainer': ('tertiary', 90),
    'error': ('error', 80), 'onError': ('error', 20),
    'errorContainer': ('error', 30), 'onErrorContainer': ('error', 90),
    'surface': ('neutral', 6), 'surfaceDim': ('neutral', 6), 'surfaceBright': ('neutral', 24),
    'surfaceContainerLowest': ('neutral', 4), 'surfaceContainerLow': ('neutral', 10),
    'surfaceContainer': ('neutral', 12), 'surfaceContainerHigh': ('neutral', 17),
    'surfaceContainerHighest': ('neutral', 22),
    'onSurface': ('neutral', 90), 'onSurfaceVariant': ('neutralVariant', 80),
    'outline': ('neutralVariant', 60), 'outlineVariant': ('neutralVariant', 30),
    'inverseSurface': ('neutral', 90), 'inverseOnSurface': ('neutral', 20),
    'inversePrimary': ('primary', 40), 'scrim': ('neutral', 0), 'shadow': ('neutral', 0),
}

# Tokens de domaine : même structure pour les deux modes.
# « money » (or de palme) : en clair, le texte d'argent coloré prend le ton 35 (or bruni) pour
# dépasser 4,5:1 ; les grands montants restent en onSurface (7:1, chiffres critiques).
DOMAIN = {
    'light': {
        'money':   {'color': ('money', 35), 'onColor': ('money', 100), 'container': ('money', 90), 'onContainer': ('money', 10)},
        'success': {'color': ('success', 40), 'onColor': ('success', 100), 'container': ('success', 90), 'onContainer': ('success', 10)},
        'attention': {'color': ('tertiary', 40), 'onColor': ('tertiary', 100), 'container': ('tertiary', 90), 'onContainer': ('tertiary', 10)},
        'water':   {'color': ('primary', 50), 'band': ('primary', 80), 'deep': ('primary', 30)},
    },
    'dark': {
        'money':   {'color': ('money', 80), 'onColor': ('money', 20), 'container': ('money', 30), 'onContainer': ('money', 90)},
        'success': {'color': ('success', 80), 'onColor': ('success', 20), 'container': ('success', 30), 'onContainer': ('success', 90)},
        'attention': {'color': ('tertiary', 80), 'onColor': ('tertiary', 20), 'container': ('tertiary', 30), 'onContainer': ('tertiary', 90)},
        'water':   {'color': ('primary', 50), 'band': ('primary', 70), 'deep': ('primary', 20)},
    },
}

SURFACES = ['surface', 'surfaceContainerLowest', 'surfaceContainerLow', 'surfaceContainer',
            'surfaceContainerHigh', 'surfaceContainerHighest']

AA_TEXT, AAA, NON_TEXT = 4.5, 7.0, 3.0


def resolve(ramps, mapping):
    return {role: ramps[r][t] for role, (r, t) in mapping.items()}


def checks(scheme, domain):
    """(premier plan, fond, seuil, usage) — toutes les paires que l'interface emploie."""
    c = []
    for base in ('primary', 'secondary', 'tertiary', 'error'):
        cap = base[0].upper() + base[1:]
        c.append((f'on{cap}', base, AA_TEXT, 'libellé sur bouton plein'))
        c.append((f'on{cap}Container', f'{base}Container', AAA if base != 'error' else AA_TEXT, 'texte de carte'))
    for s in SURFACES:
        c.append(('onSurface', s, AAA, 'texte et chiffres critiques'))
        c.append(('onSurfaceVariant', s, AA_TEXT, 'texte secondaire'))
    for fg in ('primary', 'tertiary', 'error'):
        for s in ('surface', 'surfaceContainerHighest'):
            c.append((fg, s, AA_TEXT, 'texte ou icône coloré'))
    c.append(('outline', 'surface', NON_TEXT, 'bordure interactive (WCAG 1.4.11)'))
    c.append(('outline', 'surfaceContainerHighest', NON_TEXT, 'bordure interactive (WCAG 1.4.11)'))
    c.append(('inverseOnSurface', 'inverseSurface', AA_TEXT, 'message éphémère (snackbar)'))
    c.append(('inversePrimary', 'inverseSurface', AA_TEXT, 'action du message éphémère'))
    for d in ('money', 'success', 'attention'):
        c.append((f'{d}.color', 'surface', AA_TEXT, f'texte {d}'))
        c.append((f'{d}.color', 'surfaceContainerHighest', AA_TEXT, f'texte {d} sur carte'))
        c.append((f'{d}.onColor', f'{d}.color', AA_TEXT, f'libellé sur pastille {d}'))
        c.append((f'{d}.onContainer', f'{d}.container', AAA, f'texte sur conteneur {d}'))
    c.append(('onSurface', 'tertiaryContainer', AAA, 'ligne « maintenant » du ruban et des tâches'))
    c.append(('onSurfaceVariant', 'tertiaryContainer', AA_TEXT, 'détail de la ligne « maintenant »'))
    c.append(('water.color', 'surface', NON_TEXT, 'niveau d\'eau du jumeau (objet graphique)'))
    c.append(('water.deep', 'water.band', NON_TEXT, 'limite de la fourchette sur le jumeau'))
    return c


def lookup(name, scheme, domain):
    if '.' in name:
        d, k = name.split('.')
        return domain[d][k]
    return scheme[name]


def main():
    ramps = build_ramps()
    base = json.loads((ICI / 'base.json').read_text(encoding='utf-8'))
    schemes, domains, rows, failures = {}, {}, [], 0
    for mode, mapping in (('light', LIGHT), ('dark', DARK)):
        sch = resolve(ramps, mapping)
        dom = {d: {k: ramps[r][t] for k, (r, t) in spec.items()} for d, spec in DOMAIN[mode].items()}
        schemes[mode], domains[mode] = sch, dom
        for fg, bg, need, usage in checks(sch, dom):
            a, b = lookup(fg, sch, dom), lookup(bg, sch, dom)
            ratio = contrast(a, b)
            ok = ratio >= need
            failures += 0 if ok else 1
            rows.append((mode, fg, a, bg, b, ratio, need, ok, usage))

    # Séparation des teintes proches (rouge-orangé) : la couleur ne porte jamais seule
    # l'information, mais deux accents trop voisins brouilleraient la lecture.
    separations = []
    for mode in ('light', 'dark'):
        s, d = schemes[mode], domains[mode]
        for (na, a), (nb, b) in [(('tertiary', s['tertiary']), ('error', s['error'])),
                                 (('tertiary', s['tertiary']), ('money.color', d['money']['color'])),
                                 (('error', s['error']), ('money.color', d['money']['color'])),
                                 (('success.color', d['success']['color']), ('primary', s['primary'])),
                                 (('tertiaryContainer', s['tertiaryContainer']), ('errorContainer', s['errorContainer']))]:
            separations.append((mode, na, a, nb, b, oklab_distance(a, b)))

    tokens = {
        '$schema': 'Pisca tokens v1',
        '$generated': 'GÉNÉRÉ par docs/02-design/outils/tokens.py — ne pas modifier à la main',
        'ref': {'palette': {name: {str(t): v for t, v in r.items()} for name, r in ramps.items()},
                'keys': {k: v['key'] for k, v in {**KEYS, **NEUTRALS}.items()}},
        'sys': {'color': {'light': schemes['light'], 'dark': schemes['dark']},
                'domain': {'light': domains['light'], 'dark': domains['dark']},
                'roleMapping': {'light': {k: f'{r}{t}' for k, (r, t) in LIGHT.items()},
                                'dark': {k: f'{r}{t}' for k, (r, t) in DARK.items()}},
                **base['sys']},
        'comp': base['comp'],
    }
    (DESIGN / 'tokens.json').write_text(json.dumps(tokens, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')

    lines = ['# Contrastes vérifiés', '',
             '> GÉNÉRÉ par `docs/02-design/outils/tokens.py`. Ratio WCAG 2.x calculé sur les valeurs hexadécimales livrées.',
             '> Seuils : 4,5 texte (AA), 7 chiffres critiques et texte de carte (AAA), 3 objets graphiques et bordures (WCAG 1.4.11).', '',
             f'**{len(rows)} paires, {failures} échec(s).**', '',
             '| Mode | Premier plan | Fond | Ratio | Seuil | Verdict | Usage |', '|---|---|---|---:|---:|---|---|']
    for mode, fg, a, bg, b, ratio, need, ok, usage in rows:
        lines.append(f'| {mode} | `{fg}` {a} | `{bg}` {b} | {ratio:.2f} | {need:g} | {"OK" if ok else "**ÉCHEC**"} | {usage} |')
    lines += ['', '## Séparation des accents rouge-orangé', '',
              'Distance euclidienne en OKLab (ΔE_ok). Repère : en dessous de 0,10 deux aplats voisins se confondent facilement ; '
              'la couleur ne porte de toute façon jamais seule l\'information (ENF-5.6).', '',
              '| Mode | A | B | ΔE_ok |', '|---|---|---|---:|']
    for mode, na, a, nb, b, dist in separations:
        lines.append(f'| {mode} | `{na}` {a} | `{nb}` {b} | {dist:.3f} |')
    export_css(tokens)
    (DESIGN / 'contrastes.md').write_text('\n'.join(lines) + '\n', encoding='utf-8')

    print(f'{len(rows)} paires vérifiées, {failures} échec(s)')
    for r in rows:
        if not r[7]:
            print('ÉCHEC', r[0], r[1], r[2], 'sur', r[3], r[4], f'{r[5]:.2f} < {r[6]}')
    for s in separations:
        print('séparation', s[0], s[1], s[3], f'{s[5]:.3f}')
    return 1 if failures else 0


def spring_curve(damping, stiffness, samples=48):
    """Courbe CSS `linear()` d'un ressort de masse 1, et sa durée d'établissement (ms).

    Les maquettes HTML jouent ainsi les vrais tokens de mouvement, pas une courbe de Bézier
    approchée : x(t) = 1 - e^(-ζω t)(cos ω_d t + ζω/ω_d sin ω_d t), et x(t) = 1 - e^(-ω t)(1 + ω t)
    au cas critique (ζ = 1).
    """
    w0, z = math.sqrt(stiffness), damping

    def x(t):
        if z < 1:
            wd = w0 * math.sqrt(1 - z * z)
            return 1 - math.exp(-z * w0 * t) * (math.cos(wd * t) + z * w0 / wd * math.sin(wd * t))
        return 1 - math.exp(-w0 * t) * (1 + w0 * t)

    t, dt, settle = 0.0, 0.0005, 0.0
    while t < 5:
        if abs(1 - x(t)) > 0.002:
            settle = t
        t += dt
    settle = max(settle, 0.05)
    pts = ', '.join(f'{x(settle * i / samples):.4f}' for i in range(samples + 1))
    return f'linear({pts})', round(settle * 1000)


def export_css(tokens):
    """directions/commun/tokens.css : les mêmes tokens, en variables CSS, pour les maquettes."""
    def kebab(n):
        return ''.join('-' + ch.lower() if ch.isupper() else ch for ch in n)
    out = ['/* GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main. */']
    for mode in ('light', 'dark'):
        out.append(f'[data-theme="{mode}"] {{')
        out.append(f'  color-scheme: {mode};')
        for role, v in tokens['sys']['color'][mode].items():
            out.append(f'  --c-{kebab(role)}: {v};')
        for d, spec in tokens['sys']['domain'][mode].items():
            for k, v in spec.items():
                out.append(f'  --d-{d}-{kebab(k)}: {v};')
        out.append(f'  --shadow: {"0 1px 2px rgba(0,0,0,.08), 0 4px 12px rgba(16,40,38,.10)" if mode == "light" else "none"};')
        out.append('}')
    out.append(':root {')
    for k, v in tokens['sys']['shape'].items():
        if not k.startswith('$'):
            out.append(f'  --shape-{kebab(k)}: {"999px" if k == "full" else str(v) + "px"};')
    for k, v in tokens['sys']['spacing'].items():
        out.append(f'  --sp-{k}: {v}px;')
    for k, v in tokens['sys']['motion']['spring'].items():
        curve, ms = spring_curve(v['damping'], v['stiffness'])
        out.append(f'  --ease-{kebab(k)}: {curve};')
        out.append(f'  --dur-{kebab(k)}: {ms}ms;')
    out.append('}')
    target = DESIGN / 'directions' / 'commun' / 'tokens.css'
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text('\n'.join(out) + '\n', encoding='utf-8')


if __name__ == '__main__':
    sys.exit(main())
