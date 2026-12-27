"""Original models, textures and collision geometry; standard library only."""
from pathlib import Path
import json
import struct
import zlib

ROOT = Path(__file__).resolve().parents[1]
NS = 'dejvax_city_decoration'
RES = ROOT / 'src/main/resources'
ASSETS = RES / 'assets' / NS
DATA = RES / 'data' / NS


def box(x1, y1, z1, x2, y2, z2, material):
    return {'from': [x1, y1, z1], 'to': [x2, y2, z2], 'material': material}


def bench(concrete=False):
    parts = [box(1, 7, z, 15, 9, z+2, 'wood') for z in (4, 7, 10)]
    parts += [box(1, y, 12, 15, y+2, 14, 'wood') for y in (10, 13)]
    parts += [box(x, 0, 4, x+2, 7, 13, 'concrete' if concrete else 'metal') for x in (2, 12)]
    return parts


def bin_body(recycling=False):
    return [box(3, 0, 3, 13, 1, 13, 'metal'), box(4, 1, 4, 12, 12, 12, 'blue' if recycling else 'green'),
            box(3, 12, 3, 13, 14, 13, 'metal'), box(5, 10, 3.8, 11, 12, 4, 'dark')]


def lamp(modern=False):
    top = [box(7, 0, 7, 9, 12, 9, 'metal')]
    if modern:
        top += [box(7, 12, 2, 9, 14, 9, 'metal'), box(4, 11, 1, 12, 12, 6, 'light'), box(3, 12, 0, 13, 14, 7, 'metal')]
    else:
        top += [box(4, 7, 4, 12, 13, 12, 'light'), box(3, 13, 3, 13, 15, 13, 'metal'), box(3, 6, 3, 13, 7, 13, 'metal')]
        top += [box(x, 7, z, x+1, 13, z+1, 'metal') for x in (3, 12) for z in (3, 12)]
    return [[box(5, 0, 5, 11, 3, 11, 'metal'), box(7, 3, 7, 9, 16, 9, 'metal')],
            [box(7, 0, 7, 9, 16, 9, 'metal')], top]


def catalog():
    # North faces towards -Z. A model unit is 1/16 metre.
    entries = [
        ('wooden_bench', 'Dřevěná lavička', 'Wooden bench', [bench()], False),
        ('concrete_bench', 'Betonová lavička', 'Concrete bench', [bench(True)], False),
        ('litter_bin', 'Odpadkový koš', 'Litter bin', [bin_body()], False),
        ('recycling_bin', 'Koš na tříděný odpad', 'Recycling bin', [bin_body(True)], False),
        ('railing', 'Městské zábradlí', 'Urban railing', [[
            *[box(x, 0, 7, x+1, 16, 9, 'metal') for x in (0, 5, 10, 15)],
            box(0, 13, 6, 16, 15, 10, 'metal'), box(0, 3, 7, 16, 4, 9, 'metal')]], False),
        ('street_lamp', 'Klasická pouliční lampa', 'Classic street lamp', lamp(), True),
        ('modern_street_lamp', 'Moderní pouliční lampa', 'Modern street lamp', lamp(True), True),
        ('manhole', 'Kanalizační poklop', 'Manhole cover', [[box(1, 0, 1, 15, 1, 15, 'grate')]], False),
        ('roadside_post', 'Silniční patník', 'Roadside delineator', [[box(6, 0, 6, 10, 16, 10, 'white'),
            box(5.9, 11, 5.9, 10.1, 15, 10.1, 'dark'), box(7, 12, 5.8, 9, 14, 6, 'orange')]], False),
        ('bollard', 'Ochranný sloupek', 'Protective bollard', [[box(5, 0, 5, 11, 2, 11, 'metal'),
            box(6, 2, 6, 10, 15, 10, 'metal'), box(5.9, 11, 5.9, 10.1, 13, 10.1, 'white')]], False),
        ('planter', 'Městský květináč', 'Urban planter', [[box(2, 0, 2, 14, 9, 14, 'concrete'),
            box(1, 9, 1, 15, 11, 15, 'concrete'), box(3, 11, 3, 13, 11.5, 13, 'soil'),
            box(4, 11.5, 4, 12, 15, 12, 'leaves')]], False),
        ('bicycle_rack', 'Stojan na kola', 'Bicycle rack', [[box(2, 0, 7, 4, 13, 9, 'metal'),
            box(12, 0, 7, 14, 13, 9, 'metal'), box(2, 13, 7, 14, 15, 9, 'metal')]], False),
        ('electrical_cabinet', 'Elektrická rozvodná skříň', 'Electrical cabinet', [[
            box(2, 0, 3, 14, 3, 13, 'concrete'), box(3, 3, 4, 13, 16, 12, 'cabinet'),
            box(11, 11, 3, 12, 14, 4, 'dark')], [box(3, 0, 4, 13, 7, 12, 'cabinet'),
            box(2, 7, 3, 14, 9, 13, 'metal'), box(6, 2, 3.8, 10, 5, 4, 'warning')]], False),
        ('bus_shelter', 'Autobusový přístřešek – modul', 'Bus shelter module', [[
            box(0, 0, 13, 2, 16, 15, 'metal'), box(14, 0, 13, 16, 16, 15, 'metal'),
            box(0, 7, 8, 16, 9, 13, 'wood')], [box(0, 0, 13, 2, 16, 15, 'metal'),
            box(14, 0, 13, 16, 16, 15, 'metal'), box(2, 8, 13, 14, 9, 15, 'metal')],
            [box(0, 0, 13, 2, 5, 15, 'metal'), box(14, 0, 13, 16, 5, 15, 'metal'),
             box(0, 5, 0, 16, 7, 16, 'roof')]], False),
        ('mailbox', 'Poštovní schránka', 'Mailbox', [[box(7, 0, 7, 9, 6, 9, 'metal'),
            box(3, 6, 4, 13, 15, 12, 'orange'), box(4, 12, 3.8, 12, 13, 4, 'dark'),
            box(6, 8, 3.8, 10, 10, 4, 'white')]], False),
    ]
    result = {name: dict(cs=cs, en=en, parts=parts, lamp=is_lamp, suspended=False, board=False) for name, cs, en, parts, is_lamp in entries}
    from transport_assets import transport_catalog
    result.update(transport_catalog(box, bench))
    from urban_assets import urban_catalog
    result.update(urban_catalog(box, bench))
    return result


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


PALETTE = dict(metal=(56,65,68), wood=(137,91,49), concrete=(155,155,145), green=(43,93,65),
               blue=(38,92,155), dark=(26,30,31), light=(255,238,172), grate=(77,80,78),
               white=(224,226,217), orange=(229,112,28), soil=(79,53,35), leaves=(65,113,49),
               cabinet=(174,182,174), warning=(235,189,29), roof=(55,85,91),
               red=(188,37,35), asphalt=(55,57,58), rail=(151,163,168), led=(239,174,42),
               bus_icon=(239,242,234), tactile=(231,197,72), timetable=(234,235,215),
               glass=(139,190,199), screen=(45,97,111), barrier=(230,231,222))


def texture(path, name, rgb):
    rows = bytearray()
    for y in range(16):
        rows.append(0)
        for x in range(16):
            if name == 'editor_icon':
                # Clipboard silhouette with a diagonal cyan pencil, authored pixel by pixel.
                color=(20,38,47)
                if 3<=x<=12 and 2<=y<=14: color=(223,226,209)
                if 5<=x<=10 and 1<=y<=3: color=(64,79,85)
                if 5<=x<=10 and y in (6,9,12): color=(73,95,101)
                if 7<=x<=14 and 4<=y<=12 and abs(x+y-18)<=1: color=(29,172,209)
                rows.extend(color);continue
            delta = ((x*13+y*7+x*y*3) % 9) - 4
            if name == 'wood' and y % 4 == 0: delta -= 22
            if name == 'grate' and (x % 4 == 0 or y % 4 == 0): delta -= 35
            if name == 'cabinet' and x in (1, 14): delta -= 25
            if name == 'warning' and 3 <= y <= 12 and abs(x-7) <= (y-3)//2: delta -= 140
            if name == 'tactile' and x % 4 in (1,2) and y % 4 in (1,2): delta -= 40
            if name == 'timetable' and y % 3 == 1 and 2 <= x <= 13: delta -= 95
            if name == 'barrier' and (x+y)//4 % 2 == 0:
                rows.extend((186,39,39)); continue
            if name == 'glass' and (x+y)%11 in (0,1): delta += 40
            if name == 'bus_icon':
                # Original front-view bus pictogram, no external artwork.
                ink = (3 <= x <= 12 and 3 <= y <= 12) or (x in (4,11) and y == 13)
                window = 4 <= x <= 11 and 4 <= y <= 7
                light = x in (4,11) and y == 10
                rows.extend((31,48,59) if ink and not window and not light else (239,242,234))
                continue
            rows.extend(max(0, min(255, v+delta)) for v in rgb)
    def chunk(kind, value):
        return struct.pack('>I', len(value)) + kind + value + struct.pack('>I', zlib.crc32(kind+value))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB',16,16,8,2,0,0,0))
                    + chunk(b'IDAT',zlib.compress(bytes(rows))) + chunk(b'IEND',b''))


def model(elements, variant=0):
    recolor = ('metal','blue','red','green')[variant]
    return dict(textures={**{k:f'{NS}:block/{k}' for k in PALETTE}, 'particle':f'{NS}:block/metal'},
                elements=[dict(**{'from':e['from'], 'to':e['to']},
                    **({'light_emission':15} if e['material']=='light' else {}),
                    faces={face:dict(texture='#'+(recolor if variant and e['material'] in ('metal','blue','red','green','cabinet') else e['material']), **({'uv':[0,0,16,16]} if e['material']=='bus_icon' else {}))
                           for face in ('up','down','north','south','east','west')}) for e in elements])


def generate():
    objects = catalog()
    for name, rgb in PALETTE.items(): texture(ASSETS/'textures/block'/f'{name}.png', name, rgb)
    from ui_translations import translations
    langs = translations()
    java = ['package cz.dejvax.citydecoration;', 'import java.util.*;',
            '/** Generated by scripts/generate_assets.py. Edit the catalog there. */',
            'public final class FurnitureGeometry {',
            ' public record ObjectShape(boolean lamp, boolean suspended, boolean board, double[][][] parts) { public int height() { return parts.length; } }',
            ' public static final Map<String, ObjectShape> OBJECTS = new LinkedHashMap<>();', ' static {']
    for name, obj in objects.items():
        parts = obj['parts']
        variants = {}
        for color in range(4):
            for i in range(3):
                for facing, angle in [('north',0),('east',90),('south',180),('west',270)]:
                    suffix = '' if color == 0 else f'_v{color}'
                    variants[f'facing={facing},segment={i},variant={color}'] = dict(model=f'{NS}:block/{name}_{min(i,len(parts)-1)}{suffix}', y=angle)
        write_json(ASSETS/'blockstates'/f'{name}.json', dict(variants=variants))
        for i, elements in enumerate(parts): write_json(ASSETS/'models/block'/f'{name}_{i}.json', model(elements))
        for color in range(1,4):
            for i,elements in enumerate(parts): write_json(ASSETS/'models/block'/f'{name}_{i}_v{color}.json', model(elements,color))
        # A complete, scaled object in inventory, including every vertical part.
        combined = []
        scale = 1 / len(parts)
        for i, elements in enumerate(parts):
            for e in elements:
                combined.append(dict(material=e['material'], **{
                    key:[(v-8)*scale+8 if axis != 1 else (v+i*16)*scale for axis,v in enumerate(e[key])]
                    for key in ('from','to')}))
        inventory = model(combined)
        inventory['parent'] = 'minecraft:block/block'
        write_json(ASSETS/'models/item'/f'{name}.json', inventory)
        write_json(ASSETS/'items'/f'{name}.json', {'model':{'type':'minecraft:model','model':f'{NS}:item/{name}'}})
        write_json(DATA/'loot_table/blocks'/f'{name}.json', dict(type='minecraft:block', pools=[dict(rolls=1,
            condition=dict(type='minecraft:match_block', blocks=f'{NS}:{name}', state={'segment':'0'}),
            entries=[dict(type='minecraft:item',name=f'{NS}:{name}')])]))
        # All furniture available in survival via stonecutter, 1 iron block per object.
        write_json(DATA/'recipe'/f'{name}.json', dict(type='minecraft:stonecutting', ingredient='minecraft:iron_block',
            result=dict(id=f'{NS}:{name}',count=1)))
        for locale,key in [('cs_cz','cs'),('en_us','en')]: langs[locale][f'block.{NS}.{name}'] = obj[key]
        arrays = ','.join('new double[][] {'+','.join('{'+','.join(str(v) for v in e['from']+e['to'])+'}' for e in part)+'}' for part in parts)
        flags = ', '.join(str(obj[k]).lower() for k in ('lamp','suspended','board'))
        java.append(f' OBJECTS.put("{name}", new ObjectShape({flags}, new double[][][] {{{arrays}}}));')
    java += [' }', ' private FurnitureGeometry() {}', '}']
    (ROOT/'src/main/java/cz/dejvax/citydecoration/FurnitureGeometry.java').write_text('\n'.join(java)+'\n', encoding='utf-8')
    for locale, entries in langs.items(): write_json(ASSETS/'lang'/f'{locale}.json', entries)
    # Hand-authored editor pictogram: clipboard with cyan pencil.
    texture(ASSETS/'textures/item/decoration_editor.png', 'editor_icon', (57,120,143))
    write_json(ASSETS/'models/item/decoration_editor.json', {'parent':'minecraft:item/generated','textures':{'layer0':f'{NS}:item/decoration_editor'}})
    write_json(ASSETS/'items/decoration_editor.json', {'model':{'type':'minecraft:model','model':f'{NS}:item/decoration_editor'}})
    write_json(DATA/'recipe/decoration_editor.json', {'type':'minecraft:crafting_shapeless','ingredients':['minecraft:paper','minecraft:iron_ingot','minecraft:blue_dye'],'result':{'id':f'{NS}:decoration_editor','count':1}})
    write_json(RES/'data/minecraft/tags/block/mineable/pickaxe.json', {'replace':False,'values':[f'{NS}:{n}' for n in objects]})
    write_json(ROOT/'docs/catalog.json', objects)
    print(f'Generated {len(objects)} objects, models, textures, recipes, loot and collision geometry.')


if __name__ == '__main__': generate()
