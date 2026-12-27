"""Original, hand-authored metre-scale urban infrastructure for 0.3.0."""
def urban_catalog(box, bench):
    def shelter(trolley=False):
        return [[box(0,0,13,2,16,15,'metal'),box(14,0,13,16,16,15,'metal'),
                 *([] if trolley else [box(1,7,9,15,9,13,'wood')])],
                [box(0,0,13,2,16,15,'metal'),box(14,0,13,16,16,15,'metal'),
                 box(2,0,14,14,16,15,'glass')],
                [box(0,0,13,2,6,15,'metal'),box(14,0,13,16,6,15,'metal'),box(0,6,0,16,8,16,'roof')]]
    entries = [
      ('glass_bus_shelter','Prosklený autobusový přístřešek','Glazed bus shelter',shelter(),False),
      ('park_bench','Parková lavička','Park bench',[bench()+[box(0,9,4,1,12,13,'metal'),box(15,9,4,16,12,13,'metal')]],False),
      ('steel_litter_bin','Ocelový odpadkový koš','Steel litter bin',[[box(3,0,3,13,2,13,'metal'),box(4,2,4,12,13,12,'cabinet'),box(3,13,3,13,15,13,'metal'),box(5,12,3.8,11,14,4,'dark')]],False),
      ('double_bicycle_rack','Dvojitý stojan na kola','Double bicycle rack',[[box(x,0,z,x+1,13,z+1,'metal') for z in (4,11) for x in (2,13)]+[box(2,13,z,14,14,z+1,'metal') for z in (4,11)]],False),
      ('protective_railing','Ochranné zábradlí','Protective railing',[[box(0,0,7,2,16,9,'metal'),box(14,0,7,16,16,9,'metal'),box(0,13,7,16,15,9,'metal'),box(0,6,7,16,8,9,'metal')]],False),
      ('reflective_bollard','Reflexní silniční sloupek','Reflective roadside bollard',[[box(5,0,5,11,2,11,'metal'),box(6,2,6,10,16,10,'red'),box(5.9,11,5.9,10.1,14,10.1,'white')]],False),
      ('parking_meter','Parkovací automat','Parking meter',[[box(4,0,4,12,3,12,'concrete'),box(6,3,6,10,16,10,'metal')],
          [box(3,0,4,13,13,12,'cabinet'),box(4,6,3.8,12,11,4,'screen'),box(9,3,3.8,11,5,4,'dark'),box(2,13,3,14,15,13,'blue')]],False),
      ('barrier_base','Závorový stojan','Barrier pedestal',[[box(3,0,4,13,14,12,'cabinet'),box(4,14,5,12,16,11,'red')]],False),
      ('barrier_arm','Rameno závory – modul','Barrier arm module',[[box(0,12,7,16,15,9,'barrier')]],False),
      ('trolley_shelter','Přístřešek pro nákupní vozíky','Shopping trolley shelter',shelter(True),False),
      ('led_street_lamp','LED pouliční osvětlení','LED street light',[[box(5,0,5,11,2,11,'concrete'),box(7,2,7,9,16,9,'metal')],
          [box(7,0,7,9,16,9,'metal')],[box(7,0,7,9,13,9,'metal'),box(3,12,1,13,14,9,'metal'),box(4,11,2,12,12,8,'light')]],True),
      ('twin_street_lamp','Dvojité pouliční osvětlení','Twin street light',[[box(5,0,5,11,2,11,'concrete'),box(7,2,7,9,16,9,'metal')],
          [box(7,0,7,9,16,9,'metal')],[box(7,0,7,9,14,9,'metal'),box(1,12,6,15,14,10,'metal'),box(1,10,5,5,12,11,'light'),box(11,10,5,15,12,11,'light')]],True),
    ]
    return {name:dict(cs=cs,en=en,parts=parts,lamp=lamp,suspended=name=='barrier_arm',board=False) for name,cs,en,parts,lamp in entries}
