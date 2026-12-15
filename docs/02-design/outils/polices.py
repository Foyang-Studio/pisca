"""Réduit les six polices des accords typographiques aux caractères utiles (identite.md §6.1).

Entrée : un dossier par famille, contenant le fichier variable et l'OFL.txt du dépôt google/fonts.
Sortie : core/designsystem/src/commonMain/composeResources/font/<nom>.ttf et OFL-<nom>.txt.

    python -I docs/02-design/outils/polices.py <dossier-sora> <dossier-figtree> ... --racine <dépôt>

Demande fontTools (pip install fonttools). Le script ne télécharge rien : les sources sont posées
à la main, hors du dépôt, et leur provenance est notée dans le journal du lot.

Ce qui est gardé :
- toutes les fonctions OpenType, dont « tnum », vérifiée ensuite par un test ;
- toutes les entrées de la table « name », dont le copyright et la licence (OFL §2).
Les axes : la graisse est gardée sur l'intervalle des graisses de tokens.json ; les autres axes
sont figés (AXES_FIGES).
Ce qui est retiré : les instructions de hinting (Android n'en a pas besoin aux densités visées)
et les glyphes hors de la liste ci-dessous.
"""

import argparse
import hashlib
import json
import pathlib
import sys

from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

# Fichier source (préfixe) → nom de la ressource Compose (identifiant Kotlin valide).
FAMILLES = {
    'Sora': 'sora',
    'Figtree': 'figtree',
    'AtkinsonHyperlegibleNext': 'atkinson_hyperlegible_next',
    'Manrope': 'manrope',
    'Inter': 'inter',
    'Fraunces': 'fraunces',
}

# Axes autres que la graisse, figés (axe → valeur). L'app ne règle que la graisse ; figer le reste
# divise le fichier. Taille optique : celle du texte pour Inter (sa valeur par défaut, 14), celle des
# titres pour Fraunces, qui ne sert qu'aux titres (22 à 57 sp). SOFT et WONK sont figés à leur valeur par
# défaut, lue dans la table fvar de Fraunces 1.000 : SOFT 0 (de 0 à 100) et WONK 1 (de 0 à 1).
AXES_FIGES = {
    'inter': {'opsz': 14},
    'fraunces': {'opsz': 36, 'SOFT': 0, 'WONK': 1},
}

# Latin de base, Latin-1, Latin étendu A, et ce que l'app écrit au-delà.
PLAGES = [
    (0x0020, 0x007E),  # ASCII imprimable
    (0x00A0, 0x00FF),  # Latin-1 : espace insécable, ±, ×, accents du français
    (0x0100, 0x017F),  # Latin étendu A : dont ŋ Ŋ
    (0x0300, 0x036F),  # diacritiques combinants : les tons des langues du Cameroun
    (0x2000, 0x200B),  # espaces fines, dont l'espace des milliers
    (0x2010, 0x2015),  # tirets, dont le demi-cadratin des fourchettes « 230 – 241 »
    (0x2018, 0x201F),  # apostrophe et guillemets typographiques
    (0x20A0, 0x20C0),  # symboles monétaires
]
UNITES = [
    0x0186, 0x0190, 0x018F,  # Ɔ Ɛ Ə
    0x0254, 0x025B, 0x0259,  # ɔ ɛ ə
    0x2022, 0x2026,  # puce, points de suspension
    0x202F,  # espace fine insécable (formateur fr)
    0x2032, 0x2033,  # prime, double prime
    0x2212,  # moins
    0x2248, 0x2264, 0x2265,  # ≈ ≤ ≥
]
CAMEROUN = 'ɛɔŋəƐƆŊƏ'

# Caractères demandés que l'on signale s'ils manquent : ils viendront alors de la police du système.
SIGNALES = {
    0x202F: 'U+202F (espace des milliers)',
    0x2248: '≈',
    0x0300: 'ton grave',
    0x0301: 'ton aigu',
    0x0302: 'ton circonflexe',
    0x030C: 'ton caron',
    0x0304: 'ton macron',
}


def unicodes():
    return sorted({c for a, b in PLAGES for c in range(a, b + 1)} | set(UNITES))


def graisses(racine: pathlib.Path):
    """Les graisses de l'échelle (tokens.json) : l'axe « wght » est réduit à leur intervalle."""
    s = json.loads((racine / 'docs/02-design/tokens.json').read_text(encoding='utf-8'))['sys']
    poids = {v['weight'] for g in ('typescale', 'numeric') for k, v in s[g].items() if not k.startswith('$')}
    return min(poids), max(poids)


def figer(cible: pathlib.Path, nom: str, wght):
    police = TTFont(str(cible), recalcTimestamp=False)  # garde la date de la source : sortie reproductible
    axe = next(a for a in police['fvar'].axes if a.axisTag == 'wght')
    defaut = min(max(axe.defaultValue, wght[0]), wght[1])  # Fraunces a 900 par défaut : ramené dans l'intervalle
    limites = {'wght': instancer.AxisTriple(wght[0], defaut, wght[1]), **AXES_FIGES.get(nom, {})}
    instancer.instantiateVariableFont(police, limites, inplace=True, updateFontNames=False)
    police.save(str(cible))


def reduire(source: pathlib.Path, cible: pathlib.Path):
    options = subset.Options()
    options.layout_features = ['*']
    options.name_IDs = ['*']
    options.name_languages = ['*']
    options.hinting = False
    options.notdef_outline = True
    options.glyph_names = False
    police = subset.load_font(str(source), options)
    sub = subset.Subsetter(options)
    sub.populate(unicodes=unicodes())
    sub.subset(police)
    subset.save_font(police, str(cible), options)


def decrire(chemin: pathlib.Path):
    f = TTFont(str(chemin))
    cmap = f.getBestCmap()
    gsub = f['GSUB'].table.FeatureList.FeatureRecord if 'GSUB' in f else []
    axes = [a.axisTag for a in f['fvar'].axes] if 'fvar' in f else []
    return {
        'version': f['name'].getDebugName(5),
        'octets': chemin.stat().st_size,
        'tnum': any(r.FeatureTag == 'tnum' for r in gsub),
        'axes': axes,
        'cameroun': ''.join(c for c in CAMEROUN if ord(c) in cmap),
        'absents': [nom for code, nom in SIGNALES.items() if code not in cmap],
        'sha256': hashlib.sha256(chemin.read_bytes()).hexdigest(),
    }


def main():
    sys.stdout.reconfigure(encoding="utf-8")
    p = argparse.ArgumentParser()
    p.add_argument('sources', nargs='+', type=pathlib.Path)
    p.add_argument('--racine', type=pathlib.Path, required=True)
    args = p.parse_args()
    sortie = args.racine / 'core/designsystem/src/commonMain/composeResources/font'
    total = 0
    empreintes = []
    wght = graisses(args.racine)
    print('| Famille | Version | Source (octets) | Réduite (octets) | Axes | tnum | ɛ ɔ ŋ ə (et capitales) |')
    print('|---|---|---|---|---|---|---|')
    for dossier in args.sources:
        ttf = [t for t in dossier.glob('*.ttf') if 'Italic' not in t.name]
        if len(ttf) != 1:
            sys.exit(f'{dossier} : un seul fichier droit attendu, trouvé {[t.name for t in ttf]}')
        source = ttf[0]
        nom = FAMILLES[source.name.split('[')[0]]
        cible = sortie / f'{nom}.ttf'
        reduire(source, cible)
        figer(cible, nom, wght)
        (sortie / f'OFL-{nom}.txt').write_bytes((dossier / 'OFL.txt').read_bytes())
        avant, apres = decrire(source), decrire(cible)
        total += apres['octets']
        empreintes.append(f"| {nom}.ttf | `{apres['sha256']}` | {', '.join(apres['absents']) or 'aucun'} |")
        print(f"| {nom} | {apres['version']} | {avant['octets']} | {apres['octets']} | {' '.join(apres['axes'])} "
              f"| {'oui' if apres['tnum'] else 'non'} | {apres['cameroun'] or 'aucune'} |")
    print(f'\nTotal réduit : {total} octets ; graisses gardées : {wght[0]} à {wght[1]}\n')
    print('| Fichier embarqué | SHA-256 | Caractères demandés mais absents |')
    print('|---|---|---|')
    print('\n'.join(empreintes))


if __name__ == '__main__':
    main()
