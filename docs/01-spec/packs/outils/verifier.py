"""Vérifie les packs de Pisca (ADR-007 §5).

Deux niveaux :
1. les schémas JSON de ../schema (si la bibliothèque jsonschema est installée ; obligatoire en CI avec --strict) ;
2. la cohérence, en Python standard : objets valeur, sources citées, invariants,
   tables monotones, références entre packs.

Usage : python docs/01-spec/packs/outils/verifier.py [--strict]
Sort avec le code 1 à la première catégorie d'erreurs trouvée, après les avoir toutes listées.
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

PACKS = Path(__file__).resolve().parent.parent
SCHEMAS = PACKS / 'schema'
FILES = {
    'SpeciesPack': ('species', 'species.schema.json'),
    'CountryPack': ('country', 'country.schema.json'),
    'RulePack': ('rules', 'rules.schema.json'),
}
STATUSES = {'SOURCED', 'CALCULATED', 'HYPOTHESIS', 'TO_CONFIRM', 'INVARIANT'}
# Liste fermée des invariants (packs/README.md, « Invariants (schéma 2) »).
INVARIANTS = {
    ('CountryPack', 'receipt.numbering.sequentialNoGaps'),
    ('CountryPack', 'receipt.numbering.cancellation'),
    ('CountryPack', 'receipt.forbiddenClaims'),
    ('SpeciesPack', 'health.blacklist'),
    ('RulePack', 'ranking.maxCardsOnToday'),
}
REF = re.compile(r'\b(countryPack|speciesPack)\.([A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z][A-Za-z0-9_]*)*)')


def load() -> dict[str, list[tuple[Path, dict]]]:
    out: dict[str, list[tuple[Path, dict]]] = {k: [] for k in FILES}
    for kind, (folder, _) in FILES.items():
        for f in sorted((PACKS / folder).glob('*.json')):
            out[kind].append((f, json.loads(f.read_text(encoding='utf-8'))))
    return out


def schema_errors(packs, strict: bool) -> list[str]:
    try:
        from jsonschema import Draft202012Validator
        from referencing import Registry, Resource
    except ImportError:
        if strict:
            return ['jsonschema absent : installer « jsonschema » (obligatoire avec --strict)']
        print('· schémas non vérifiés (jsonschema absent) ; la cohérence l’est')
        return []
    resources = []
    for f in SCHEMAS.glob('*.schema.json'):
        s = json.loads(f.read_text(encoding='utf-8'))
        resources.append((s['$id'], Resource.from_contents(s)))
    registry = Registry().with_resources(resources)
    errs = []
    for kind, (_, schema_file) in FILES.items():
        schema = json.loads((SCHEMAS / schema_file).read_text(encoding='utf-8'))
        v = Draft202012Validator(schema, registry=registry)
        for f, data in packs[kind]:
            for e in sorted(v.iter_errors(data), key=lambda e: list(e.path)):
                errs.append(f'{f.name} {"/".join(map(str, e.path)) or "(racine)"} : {e.message}')
    return errs


def walk(node, path=''):
    if isinstance(node, dict):
        yield path, node
        for k, v in node.items():
            yield from walk(v, f'{path}.{k}' if path else k)
    elif isinstance(node, list):
        for i, v in enumerate(node):
            yield from walk(v, f'{path}[{i}]')


def is_value_object(d: dict) -> bool:
    # Objet valeur : un statut et une valeur (« value », ou « terms » pour une liste de termes).
    return d.get('status') in STATUSES and ('value' in d or 'terms' in d)


def exists(data: dict, dotted: str) -> bool:
    node = data
    for part in dotted.split('.'):
        if not isinstance(node, dict) or part not in node:
            return False
        node = node[part]
    return True


def coherence_errors(packs) -> list[str]:
    errs: list[str] = []
    found_invariants = set()
    for kind, items in packs.items():
        for f, data in items:
            sources = data.get('sources', {})
            for key, s in sources.items():
                if s.get('sourceGrade') not in {'official', 'primary', 'secondary'}:
                    errs.append(f'{f.name} sources.{key} : sourceGrade absent ou inconnu')
            for path, d in walk(data):
                if path.startswith('sources'):
                    continue
                src = d.get('source')
                if isinstance(src, str):
                    base = re.split(r'[:§]', src, maxsplit=1)[0]
                    if base not in sources and not base.startswith(('prd', 'conformite', 'research', 'golden')):
                        errs.append(f'{f.name} {path} : source « {src} » absente de sources')
                if d.get('status') == 'INVARIANT':
                    found_invariants.add((kind, path))
                if not is_value_object(d):
                    continue
                st = d['status']
                if st == 'HYPOTHESIS' and (d.get('editable') is not True or 'confidence' not in d):
                    errs.append(f'{f.name} {path} : HYPOTHÈSE sans editable:true ou sans confidence')
                if st == 'INVARIANT':
                    if d.get('editable') is not False:
                        errs.append(f'{f.name} {path} : INVARIANT modifiable')
            if kind == 'SpeciesPack':
                rows = data.get('feedingTable', {}).get('rows', [])
                for a, b in zip(rows, rows[1:]):
                    if a['toG'] != b['fromG']:
                        errs.append(f'{f.name} feedingTable : classes non contiguës ({a["toG"]} puis {b["fromG"]})')
                    if b['pctMax'] > a['pctMax'] or b['pctMin'] > a['pctMin']:
                        errs.append(f'{f.name} feedingTable : ration croissante avec le poids à {b["fromG"]} g')
                fao = data.get('ration', {}).get('faoTable', {})
                anchors = fao.get('weightAnchorsG', [])
                if anchors != sorted(anchors):
                    errs.append(f'{f.name} ration.faoTable.weightAnchorsG non triés')
    if found_invariants != INVARIANTS:
        for kind, p in sorted(found_invariants - INVARIANTS):
            errs.append(f'{kind} {p} : INVARIANT hors de la liste du README')
        for kind, p in sorted(INVARIANTS - found_invariants):
            errs.append(f'{kind} {p} : INVARIANT attendu, absent')
    # Références entre packs (constat C10) : tout « countryPack.x.y » ou « speciesPack.x.y » doit exister.
    targets = {'countryPack': [d for _, d in packs['CountryPack']], 'speciesPack': [d for _, d in packs['SpeciesPack']]}
    for kind, items in packs.items():
        for f, data in items:
            for path, d in walk(data):
                for v in d.values():
                    if not isinstance(v, str):
                        continue
                    for m in REF.finditer(v):
                        pack, dotted = m.group(1), m.group(2)
                        if not any(exists(t, dotted) for t in targets[pack]):
                            errs.append(f'{f.name} {path} : référence {pack}.{dotted} introuvable')
    return errs


def main() -> int:
    strict = '--strict' in sys.argv
    packs = load()
    n = sum(len(v) for v in packs.values())
    errs = schema_errors(packs, strict) + coherence_errors(packs)
    for e in errs:
        print('✗', e)
    print(f'{n} packs, {len(errs)} erreur(s)')
    return 1 if errs else 0


if __name__ == '__main__':
    sys.exit(main())
