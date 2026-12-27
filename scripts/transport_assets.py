"""0.2.0 transport additions. Existing 0.1.0 ids and geometry stay intact."""


def transport_catalog(box, bench):
    def board(frame='metal', face='white', icon=False):
        parts = [box(1,0,6,15,16,9,frame), box(2,1,5.8,14,13,6,face)]
        if icon: parts += [box(5,13,5.7,11,16,6,'bus_icon')]
        else: parts += [box(2,13,5.7,14,15,6,'red')]
        return parts

    pole = [box(6,0,6,10,2,10,'concrete'), box(7,2,7,9,16,9,'metal')]

    def shelter(old=False, terminal=False):
        frame = 'red' if old else 'metal'
        roof = 'concrete' if old else 'roof'
        return [[box(0,0,13,2,16,15,frame), box(14,0,13,16,16,15,frame),
                 *([] if terminal else [box(0,7,8,16,9,13,'wood')])],
                [box(0,0,13,2,16,15,frame), box(14,0,13,16,16,15,frame),
                 *([] if terminal else [box(2,1,14,14,8,15,roof)])],
                [box(0,0,13,2,6,15,frame), box(14,0,13,16,6,15,frame),
                 box(0,6,0,16,8 if not old else 10,16,roof),
                 *([] if old else [box(0,8,0,16,9,2,'rail')])]]

    entries = [
        ('czech_bus_stop', 'Český autobusový označník', 'Czech bus stop marker', [pole, board('red', icon=True)], True, False),
        ('modern_bus_stop', 'Moderní autobusový označník', 'Modern bus stop marker', [pole, board('blue', icon=True)], True, False),
        ('modern_bus_shelter', 'Moderní zastávkový přístřešek', 'Modern bus shelter', shelter(), False, False),
        ('legacy_bus_shelter', 'Starší zastávkový přístřešek', 'Legacy bus shelter', shelter(True), False, False),
        ('stop_bench', 'Zastávková lavice', 'Bus stop bench', [[
            box(2,0,5,4,7,12,'metal'), box(12,0,5,14,7,12,'metal'),
            box(0,7,4,16,9,13,'blue'), box(0,11,12,16,14,14,'blue')]], False, False),
        ('timetable_board', 'Tabule jízdních řádů', 'Timetable board', [pole, board('metal','timetable')], True, False),
        ('departure_display', 'Elektronický odjezdový panel', 'Electronic departure display', [pole, board('metal','dark')], True, False),
        ('terminal_canopy', 'Terminálové zastřešení – modul', 'Terminal canopy module', shelter(terminal=True), False, False),
        ('terminal_bay_sign', 'Označení terminálového stanoviště', 'Terminal bay sign', [pole, board('blue')], True, False),
        # Two adjacent strips, with the right strip facing the opposite direction,
        # give a 1.435 m centre-to-centre gauge at the shared metre scale.
        ('tram_road_track', 'Tramvajový kolejnicový pás v silnici', 'Tram rail strip in road', [[
            box(0,0,0,16,15.5,16,'asphalt'), box(3.88,15.5,0,5.16,16,16,'rail'),
            box(5.16,15.5,0,5.8,15.7,16,'dark')]], False, False),
        ('catenary_pole', 'Sloup trolejového vedení', 'Overhead line pole', [pole,
            [box(7,0,7,9,16,9,'metal')], [box(7,0,7,9,16,9,'metal'),
            box(0,12,7,16,13,9,'metal'), box(2,13,7,4,15,9,'white'),
            box(12,13,7,14,15,9,'white')]], False, False),
        ('overhead_wire', 'Trolejové vedení – rovný díl', 'Overhead wire straight segment', [[
            box(7.5,14,0,8.5,14.5,16,'metal')]], False, True),
        ('platform_paving', 'Nástupištní dlažba', 'Platform paving', [[box(0,0,0,16,8,16,'concrete')]], False, False),
        ('platform_edge', 'Nástupištní hrana s varovným pásem', 'Platform edge with tactile strip', [[
            box(0,0,0,16,7.8,16,'concrete'), box(0,7.8,0,16,8,4,'tactile')]], False, False),
        ('tram_information_board', 'Tramvajová informační tabule', 'Tram information board', [pole, board('red')], True, False),
    ]
    return {name: dict(cs=cs, en=en, parts=parts, lamp=False, board=editable, suspended=suspended)
            for name,cs,en,parts,editable,suspended in entries}
