"""Réduit les six polices des accords typographiques aux caractères utiles (identite.md §6.1).

Entrée : un dossier par famille, contenant le fichier variable et l'OFL.txt du dépôt google/fonts.
Sortie : core/designsystem/src/commonMain/composeResources/font/<nom>_<graisse>.ttf et OFL-<nom>.txt.

    python -I docs/02-design/outils/polices.py <dossier-sora> <dossier-figtree> ... --racine <dépôt>

Demande fontTools (pip install fonttools). Le script ne télécharge rien : les sources sont posées
à la main, hors du dépôt, et leur provenance est notée dans le journal du lot.

Ce qui est gardé :
- toutes les fonctions OpenType, dont « tnum », vérifiée ensuite par un test ;
- toutes les entrées de la table « name », dont le copyright et la licence (OFL §2).
Les axes : tous sont figés. Chaque famille donne une instance statique par graisse que l'échelle lui
demande (graisses_par_face, dans tokens_kotlin.py, qui écrit aussi la table Kotlin qui les charge).
Statiques, et non variables : Android 7 (API 24 et 25) ignore les réglages de variation et rendrait
tout le texte à la graisse par défaut du fichier (décision du fondateur du 2026-12-15, journal M1a).
Les autres axes sont figés selon AXES_FIGES.
Ce qui est retiré : les instructions de hinting (Android n'en a pas besoin aux densités visées)
et les glyphes hors de la liste ci-dessous.
"""

import argparse
import hashlib
import json
import pathlib
import sys
import tempfile

from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

# Le générateur de tokens est à côté ; python -I ne met pas ce dossier dans le chemin.
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from tokens_kotlin import graisses_par_face, radical  # noqa: E402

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


def instancier(reduite: pathlib.Path, cible: pathlib.Path, nom: str, graisse: int):
    police = TTFont(str(reduite), recalcTimestamp=False)  # garde la date de la source : sortie reproductible
    instancer.instantiateVariableFont(police, {'wght': graisse, **AXES_FIGES.get(nom, {})}, inplace=True,
                                      updateFontNames=False)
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
    faces = {radical(f): g for f, g in graisses_par_face(json.loads((args.racine / 'docs/02-design/tokens.json')
                                                                    .read_text(encoding='utf-8'))).items()}
    total = 0
    empreintes = []
    print('| Famille | Version | Source (octets) | Graisses | Réduite (octets) | tnum | ɛ ɔ ŋ ə (et capitales) |')
    print('|---|---|---|---|---|---|---|')
    with tempfile.TemporaryDirectory() as travail:
        for dossier in args.sources:
            ttf = [t for t in dossier.glob('*.ttf') if 'Italic' not in t.name]
            if len(ttf) != 1:
                sys.exit(f'{dossier} : un seul fichier droit attendu, trouvé {[t.name for t in ttf]}')
            source = ttf[0]
            nom = radical(''.join(' ' + c if c.isupper() else c for c in source.name.split('[')[0]).strip())
            if nom not in faces:
                sys.exit(f'{source.name} : famille absente des accords de tokens.json')
            for ancien in [*sortie.glob(f'{nom}.ttf'), *sortie.glob(f'{nom}_*.ttf')]:
                ancien.unlink()
            reduite = pathlib.Path(travail) / f'{nom}.ttf'
            reduire(source, reduite)
            octets = 0
            for graisse in faces[nom]:
                cible = sortie / f'{nom}_{graisse}.ttf'
                instancier(reduite, cible, nom, graisse)
                d = decrire(cible)
                octets += d['octets']
                empreintes.append(f"| {cible.name} | {d['octets']} | `{d['sha256']}` | {', '.join(d['absents']) or 'aucun'} |")
            (sortie / f'OFL-{nom}.txt').write_bytes((dossier / 'OFL.txt').read_bytes())
            avant = decrire(source)
            total += octets
            print(f"| {nom} | {d['version']} | {avant['octets']} | {' '.join(map(str, faces[nom]))} | {octets} "
                  f"| {'oui' if d['tnum'] else 'non'} | {d['cameroun'] or 'aucune'} |")
    print(f'\nTotal embarqué : {total} octets\n')
    print('| Fichier embarqué | Octets | SHA-256 | Caractères demandés mais absents |')
    print('|---|---|---|---|')
    print('\n'.join(empreintes))


if __name__ == '__main__':
    main()
