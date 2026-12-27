"""Check every resource reference, geometry bounds and packaged resources."""
from pathlib import Path
import json
import hashlib
import zipfile
from generate_assets import catalog, ROOT, RES, ASSETS, DATA, NS

objects = catalog()
assert len(objects) == 42
# Baseline taken from v0.1.0-alpha: preserve registry ids, model geometry and lamp flags.
legacy_ids = 'wooden_bench concrete_bench litter_bin recycling_bin railing street_lamp modern_street_lamp manhole roadside_post bollard planter bicycle_rack electrical_cabinet bus_shelter mailbox'.split()
legacy = {name: {key: objects[name][key] for key in ('parts','lamp')} for name in legacy_ids}
assert hashlib.sha256(json.dumps(legacy, sort_keys=True, separators=(',',':')).encode()).hexdigest() == 'a1eff8112959ef4f62e5e0c523155bea6dfc4a228e9f485c55fd942c1042fe8b'
previous_ids=legacy_ids+'czech_bus_stop modern_bus_stop modern_bus_shelter legacy_bus_shelter stop_bench timetable_board departure_display terminal_canopy terminal_bay_sign tram_road_track catenary_pole overhead_wire platform_paving platform_edge tram_information_board'.split()
previous={name:{key:objects[name][key] for key in ('parts','lamp','board','suspended')} for name in previous_ids}
assert hashlib.sha256(json.dumps(previous,sort_keys=True,separators=(',',':')).encode()).hexdigest()=='c4e61dd5e027b92471401dc8a232e1df4286c738133004d146e30285a70d0fe9'
for path in RES.rglob('*.json'):
    json.loads(path.read_text(encoding='utf-8'))
for name, obj in objects.items():
    variants = json.loads((ASSETS/'blockstates'/f'{name}.json').read_text())['variants']
    assert len(variants) == 48
    for variant in variants.values():
        assert (ASSETS/'models'/f'{variant["model"].split(":")[1]}.json').is_file()
    for part in obj['parts']:
        for element in part:
            assert all(0 <= a < b <= 16 for a,b in zip(element['from'],element['to'])), (name,element)
    for locale in ('cs_cz','en_us'):
        assert f'block.{NS}.{name}' in json.loads((ASSETS/'lang'/f'{locale}.json').read_text(encoding='utf-8'))
    item = json.loads((ASSETS/'items'/f'{name}.json').read_text())
    assert (ASSETS/'models'/f'{item["model"]["model"].split(":")[1]}.json').is_file()
    for part in range(len(obj['parts'])):
        model = json.loads((ASSETS/'models/block'/f'{name}_{part}.json').read_text())
        assert [(e['from'], e['to']) for e in model['elements']] == [(e['from'], e['to']) for e in obj['parts'][part]], name
        for texture in model['textures'].values():
            assert (ASSETS/'textures'/f'{texture.split(":")[1]}.png').is_file()
    loot = json.loads((DATA/'loot_table/blocks'/f'{name}.json').read_text())
    assert loot['pools'][0]['condition'] == dict(type='minecraft:match_block', blocks=f'{NS}:{name}', state={'segment':'0'})
    assert (DATA/'recipe'/f'{name}.json').is_file()

version = next(line.split('=',1)[1] for line in (ROOT/'gradle.properties').read_text().splitlines() if line.startswith('version='))
jars = list((ROOT/'build/libs').glob(f'*-{version}.jar'))
distribution = [p for p in jars if not p.name.endswith('-sources.jar')]
assert len(distribution) == 1, 'Build the distribution JAR first'
with zipfile.ZipFile(distribution[0]) as jar:
    names = set(jar.namelist())
    for path in RES.rglob('*'):
        if path.is_file(): assert path.relative_to(RES).as_posix() in names, path
    metadata = json.loads(jar.read('fabric.mod.json'))
    assert metadata['version'] == version
    assert metadata['depends']['minecraft'] == '26.3'
    assert not any('GameTests' in path or 'ModelFormatTest' in path for path in names)
    assert f'cz/dejvax/citydecoration/client/CityDecorationClient.class' in names
    assert 'client' in metadata['entrypoints']
print(f'PASS: 42 objects + editor; JSON, models, textures, bounds, translations, drops, recipes and distribution JAR: {distribution[0].name}')
