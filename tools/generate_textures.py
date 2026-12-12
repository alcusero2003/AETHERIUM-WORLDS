#!/usr/bin/env python3
"""Generate deterministic, lightweight 32x32 AETHERIUM pixel-art textures."""
from pathlib import Path
import math
import random
import struct
import zlib

ROOT = Path(__file__).resolve().parents[1] / "resource-pack"
OUT = ROOT / "assets" / "aetherium" / "textures" / "block"
SIZE = 32

PALETTES = {
    "celestial_soil": ((67, 91, 75), (104, 128, 91), (151, 157, 116), (177, 191, 151)),
    "celestial_stone": ((74, 91, 111), (105, 128, 147), (145, 164, 176), (190, 207, 211)),
    "celestial_crystal": ((74, 48, 112), (118, 78, 164), (177, 132, 218), (225, 207, 255)),
    "aether_copper_ore": ((27, 48, 58), (43, 101, 112), (62, 198, 190), (193, 255, 241)),
    "aether_diamond_ore": ((31, 28, 64), (72, 55, 123), (151, 103, 225), (232, 207, 255)),
    "celestial_depthstone": ((42, 54, 69), (73, 91, 112), (126, 151, 172), (194, 219, 230)),
    "draconic_soil": ((73, 39, 34), (111, 54, 39), (153, 78, 47), (194, 116, 67)),
    "draconic_stone": ((35, 35, 41), (62, 57, 58), (99, 67, 61), (137, 82, 65)),
    "draconic_crystal": ((48, 24, 26), (103, 35, 28), (191, 66, 24), (255, 155, 49)),
    "draconic_gold_ore": ((42, 28, 24), (91, 46, 31), (211, 104, 37), (255, 210, 101)),
    "draconic_core_ore": ((23, 17, 25), (70, 23, 42), (174, 34, 67), (255, 126, 90)),
    "draconic_depthstone": ((23, 21, 24), (48, 36, 38), (91, 47, 43), (145, 66, 51)),
    "draconic_lamp_metal": ((19, 20, 25), (45, 42, 44), (86, 65, 56), (133, 99, 67)),
    "draconic_lamp_gold": ((74, 43, 20), (145, 91, 30), (218, 164, 61), (255, 220, 116)),
    "draconic_lamp_glow": ((72, 12, 13), (161, 25, 19), (242, 72, 25), (255, 194, 67)),
    "draconic_lamp_chain": ((17, 20, 25), (55, 48, 43), (143, 103, 57), (236, 194, 112)),

    "celestial_marble_bricks": ((112, 119, 132), (163, 173, 184), (207, 215, 221), (246, 244, 232)),
    "celestial_runic_pillar": ((44, 70, 91), (83, 132, 153), (125, 204, 197), (223, 255, 245)),
    "celestial_jade_pedestal": ((26, 76, 65), (47, 130, 103), (104, 192, 150), (204, 255, 213)),
    "celestial_sky_lantern": ((46, 54, 92), (86, 108, 158), (164, 190, 235), (255, 238, 185)),
    "draconic_basalt_bricks": ((29, 28, 31), (58, 53, 54), (99, 66, 57), (160, 91, 62)),
    "draconic_obsidian_tiles": ((16, 18, 28), (35, 31, 48), (80, 43, 68), (166, 58, 68)),
    "draconic_scale_pillar": ((34, 20, 22), (82, 33, 32), (151, 56, 42), (235, 126, 63)),
    "draconic_ember_brazier": ((27, 21, 24), (76, 40, 35), (169, 66, 38), (255, 177, 71)),
    "celestial_sky_lantern_frame": ((24, 32, 55), (55, 76, 119), (132, 160, 204), (235, 220, 166)),
    "celestial_sky_lantern_glass": ((65, 93, 145), (111, 151, 207), (194, 222, 255), (255, 244, 204)),
    "draconic_ember_brazier_metal": ((22, 19, 24), (55, 38, 37), (119, 64, 47), (201, 126, 71)),
    "draconic_ember_brazier_ember": ((73, 17, 17), (156, 35, 21), (237, 82, 25), (255, 207, 82)),
    "celestial_nimbus_log": ((57, 75, 91), (111, 148, 160), (177, 208, 205), (246, 232, 190)),
    "celestial_nimbus_leaves": ((58, 115, 112), (101, 169, 157), (170, 220, 193), (255, 239, 199)),
    "draconic_emberwood_log": ((31, 23, 26), (72, 39, 35), (133, 59, 39), (218, 112, 54)),
    "draconic_emberwood_leaves": ((54, 24, 27), (111, 35, 31), (183, 58, 32), (255, 161, 62)),
}


def png_chunk(kind, data):
    body = kind + data
    return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xffffffff)


def write_png(path, pixels):
    channels = len(pixels[0][0])
    color_type = 6 if channels == 4 else 2
    raw = b"".join(b"\x00" + bytes(channel for pixel in row for channel in pixel) for row in pixels)
    header = struct.pack(">IIBBBBB", SIZE, SIZE, 8, color_type, 0, 0, 0)
    png = b"\x89PNG\r\n\x1a\n" + png_chunk(b"IHDR", header)
    png += png_chunk(b"IDAT", zlib.compress(raw, 9)) + png_chunk(b"IEND", b"")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(png)

def ore_cluster(name, x, y):
    """Stable clustered deposits rather than scattered recoloured pixels."""
    seeds = {
        "aether_copper_ore": ((5, 7), (22, 20), (13, 27)),
        "aether_diamond_ore": ((8, 8), (23, 22)),
        "draconic_gold_ore": ((6, 21), (23, 8), (17, 27)),
        "draconic_core_ore": ((16, 16), (7, 7), (26, 25)),
    }[name]
    radius = 3 if name != "draconic_core_ore" else 4
    return any((x - sx) ** 2 + (y - sy) ** 2 <= radius ** 2 and
               ((x * 7 + y * 11 + sx) % 5 != 0) for sx, sy in seeds)


def motif_color(name, x, y, grain, dark, mid, accent, bright):
    if "soil" in name:
        # Layered soil with embedded stone flecks and a clear stratified grain.
        band = (y + (x // 7) % 3) % 9
        if band in (0, 1):
            return accent
        if (x * 13 + y * 7) % 29 == 0:
            return bright
        return mid if grain > 0.24 else dark

    if "ore" in name:
        if ore_cluster(name, x, y):
            return bright if (x + 2 * y) % 4 == 0 else accent
        if (x * 5 + y * 3) % 17 < 2:
            return mid
        return dark if grain < 0.58 else mid

    if name.endswith("crystal"):
        # Layered crystal facets: a bright spine, angular planes and luminous fractures.
        diagonal = (x * 3 - y * 2 + (x // 6) * 5) % 17
        spine = abs((x - 15.5) * 0.72 + (y - 15.5) * 0.28)
        fracture = ((x + y * 3) % 19 in (0, 1)
                    or (x * 2 - y) % 23 in (0, 1))
        if fracture or (spine < 1.4 and diagonal in (0, 1, 2)):
            return bright
        if diagonal in (0, 1, 2, 3):
            return accent
        if diagonal in (4, 5, 6, 7):
            return mid
        return dark if grain < 0.42 else mid

    if "depthstone" in name:
        # Deep stone has branching, angular fissures.
        crack = ((x + y * 2) % 13 in (0, 1) or
                 (x - y * 3) % 17 in (0, 1))
        if crack:
            return bright if (x + y) % 3 == 0 else accent
        return mid if grain > 0.3 else dark

    if name.endswith("stone"):
        # Larger fractured plates with alternating mineral bands and chipped edges.
        seam = ((x + 2 * y) % 15 in (0, 1)
                or (2 * x - y) % 19 in (0, 1)
                or (x // 8 + y // 8) % 5 == 0 and (x + y) % 7 == 0)
        if seam:
            return bright if (x + y) % 5 == 0 else accent
        plate = (x // 4 + y // 5 + (x * y) // 31) % 4
        return (mid, dark, mid, accent)[plate] if grain > 0.22 else dark

    if "nimbus_log" in name:
        # Pale, twisting bark with long vertical ridges and annual-ring knots.
        ridge = x % 7 in (0, 1)
        knot = ((x - 15) ** 2 + (y - 11) ** 2 < 13) or ((x - 8) ** 2 + (y - 25) ** 2 < 7)
        return bright if knot and (x + y) % 3 == 0 else accent if ridge else mid if grain > 0.3 else dark

    if "nimbus_leaves" in name:
        # Layered cloud-leaves with tiny star-shaped blossom highlights.
        blossom = (x + y) % 13 in (0, 1) and (x - y) % 7 in (0, 1)
        vein = (x + 2 * y) % 9 in (0, 1)
        return bright if blossom else accent if vein else mid if grain > 0.3 else dark

    if "emberwood_log" in name:
        # Charred bark, deep vertical fissures and molten sap seams.
        fissure = x % 9 in (0, 1) or (x + 2 * y) % 23 == 0
        ember_seam = (x * 3 + y) % 29 in (0, 1)
        return bright if ember_seam else accent if fissure else mid if grain > 0.32 else dark

    if "emberwood_leaves" in name:
        # Thorny, serrated foliage with glowing ember tips.
        thorn = (x * 3 + y * 5) % 17 in (0, 1, 2)
        vein = (x + y * 2) % 11 in (0, 1)
        return bright if thorn and grain > 0.35 else accent if vein else mid if grain > 0.25 else dark

    if "bricks" in name or "tiles" in name:
        # Masonry grid with recessed joints and slightly varied stone faces.
        joint = (x % 8 in (0, 1) or y % 8 in (0, 1))
        if joint:
            return dark
        chip = (x * 7 + y * 11) % 31 == 0
        return bright if chip else accent if grain > 0.72 else mid

    if "pillar" in name:
        # Vertical carved flutes and small rune-like highlights.
        groove = x % 8 in (1, 2, 6)
        rune = (x + 2 * y) % 17 in (0, 1) and y % 7 in (1, 2, 3)
        if rune:
            return bright
        return dark if groove else accent if grain > 0.72 else mid

    if "pedestal" in name:
        # Layered jade plinth with a bright cap and inset center.
        band = y in (2, 3, 10, 11, 14, 15, 16, 17, 24, 25, 28, 29)
        if band:
            return bright if (x + y) % 5 == 0 else accent
        return mid if grain > 0.28 else dark

    if "lantern_frame" in name:
        # Midnight-blue metal with gold corner rivets and engraved bands.
        edge = x in (3, 4, 27, 28) or y in (3, 4, 27, 28)
        rivet = x % 8 in (0, 1) and y % 8 in (0, 1)
        if rivet:
            return bright
        return dark if edge else accent if grain > 0.5 else mid

    if "lantern_glass" in name:
        # Frosted celestial glass with a luminous central star.
        star = abs(x - 15.5) + abs(y - 15.5) <= 5
        rays = (x + y) % 11 in (0, 1) or (x - y) % 13 in (0, 1)
        return bright if star or rays and grain > 0.45 else accent if grain > 0.25 else mid

    if "lantern" in name:
        # Architectural lantern: dark frame around a luminous central pane.
        frame = x in (4, 5, 26, 27) or y in (3, 4, 27, 28)
        center = 10 <= x <= 21 and 9 <= y <= 22
        if frame:
            return dark if (x + y) % 3 else accent
        if center:
            return bright if (x + y) % 5 == 0 else accent
        return mid

    if "brazier_metal" in name:
        # Forged iron with riveted bands and dark hammered recesses.
        rivet = x % 8 in (0, 1) and y % 8 in (0, 1)
        band = y % 8 in (0, 1)
        return bright if rivet else accent if band else mid if grain > 0.35 else dark

    if "brazier_ember" in name:
        # Layered hot coals with a bright molten core.
        core = abs(x - 15.5) + abs(y - 15.5) < 8
        sparks = (x * 3 + y * 5) % 17 in (0, 1)
        return bright if core or sparks and grain > 0.55 else accent if grain > 0.25 else mid

    if "brazier" in name:
        # Four-legged iron bowl with ember-colored center.
        rim = y in (8, 9, 10, 11) and 4 <= x <= 27
        ember = 10 <= x <= 21 and 3 <= y <= 8
        legs = (x in (5, 6, 25, 26) and y >= 12)
        if ember:
            return bright if (x + y) % 4 == 0 else accent
        if rim or legs:
            return dark if grain < 0.55 else mid
        return mid if grain > 0.35 else dark

    if "lamp_chain" in name:
        # Alternating metal links with bright rivets, readable at 32x32.
        link_a = (x % 8 in (2, 3, 4) and y % 8 in (0, 1, 2, 3, 4))
        link_b = (x % 8 in (5, 6) and y % 8 in (3, 4, 5, 6))
        if link_a or link_b:
            return bright if (x + y) % 7 == 0 else accent if grain > 0.3 else mid
        return dark if grain < 0.7 else mid

    if "lamp_glow" in name:
        ring = abs(math.hypot(x - 15.5, y - 15.5) - 10)
        if ring < 1.7 or (x + y) % 9 in (0, 1):
            return bright
        return accent if grain > 0.35 else mid

    if "lamp_gold" in name:
        return bright if (x + y) % 8 in (0, 1) else accent if grain > 0.4 else mid

    if "lamp_metal" in name:
        return bright if x % 8 == 0 or y % 8 == 0 else mid if grain > 0.3 else dark

    return mid if grain > 0.25 else dark


def generate(name, palette):
    rng = random.Random("AETHERIUM:" + name)
    dark, mid, accent, bright = palette
    pixels = []
    for y in range(SIZE):
        row = []
        for x in range(SIZE):
            grain = rng.random()
            color = motif_color(name, x, y, grain, dark, mid, accent, bright)
            # Sparse highlights add texture without destroying each material's motif.
            if grain > 0.992 and "ore" not in name:
                color = bright
            row.append(color)
        pixels.append(row)
    write_png(OUT / (name + ".png"), pixels)


ITEM_PALETTES = {
    "raw_auralita": ((25, 63, 70), (49, 151, 150), (111, 235, 218), (221, 255, 242)),
    "ingot_auralita": ((21, 69, 76), (50, 150, 146), (123, 231, 211), (230, 255, 244)),
    "raw_nebularis": ((43, 31, 82), (94, 65, 151), (165, 119, 235), (241, 222, 255)),
    "ingot_nebularis": ((42, 31, 79), (105, 73, 171), (186, 143, 245), (250, 233, 255)),
    "raw_vulkarita": ((75, 34, 20), (150, 66, 28), (230, 126, 42), (255, 222, 126)),
    "ingot_vulkarita": ((76, 37, 20), (164, 82, 29), (237, 151, 55), (255, 235, 160)),
    "raw_draconita": ((45, 18, 35), (115, 25, 55), (207, 48, 76), (255, 151, 123)),
    "ingot_draconita": ((48, 18, 34), (132, 29, 60), (224, 66, 91), (255, 190, 158)),
}


def generate_item(name, palette):
    """Draw a transparent, distinct raw shard or forged ingot sprite."""
    rng = random.Random("AETHERIUM:ITEM:" + name)
    dark, mid, accent, bright = palette
    pixels = []
    is_raw = name.startswith("raw_")
    for y in range(SIZE):
        row = []
        for x in range(SIZE):
            if is_raw:
                # Irregular faceted crystal/ore nugget silhouette.
                inside = ((x in range(8, 24) and y in range(5, 27))
                          and not ((x < 11 or x > 20) and (y < 9 or y > 22))
                          and ((x + y) % 13 not in (0, 1)))
            else:
                # Distinct forged ingot silhouette with chamfered ends.
                inside = (y in range(11, 22) and x in range(5, 27)
                          and not ((x < 8 or x > 23) and (y < 14 or y > 18)))
            if not inside:
                row.append((0, 0, 0, 0))
                continue
            grain = rng.random()
            if (x + y) % 9 == 0:
                color = bright
            elif (x * 3 + y * 5) % 7 < 2:
                color = accent
            else:
                color = mid if grain > 0.3 else dark
            row.append((*color, 255))
        pixels.append(row)
    write_png(OUT.parent / "item" / (name + ".png"), pixels)



TOOL_PALETTES = {
    "auralita": ((18, 61, 69), (44, 135, 137), (91, 215, 199), (219, 255, 242)),
    "nebularis": ((38, 29, 73), (88, 61, 143), (153, 113, 220), (239, 222, 255)),
    "vulkarita": ((65, 29, 18), (139, 59, 25), (220, 112, 35), (255, 221, 132)),
    "draconita": ((37, 15, 30), (102, 23, 51), (195, 44, 73), (255, 171, 139)),
}


def generate_tool(name, material, palette):
    """Create a readable 32x32 handheld-tool silhouette for the inventory."""
    dark, mid, accent, bright = palette
    kind = name.rsplit("_", 1)[1]
    pixels = []
    for y in range(SIZE):
        row = []
        for x in range(SIZE):
            # A dark diagonal haft is shared by all tool silhouettes.
            haft = abs((x + y) - 31) <= 1 and 8 <= x <= 25 and 7 <= y <= 24
            head = False
            if kind == "pickaxe":
                head = (4 <= y <= 10 and 5 <= x <= 27 and
                        (y <= 7 or x in range(7, 12) or x in range(21, 26)))
            elif kind == "axe":
                head = (4 <= y <= 14 and 5 <= x <= 15 and
                        (x <= 9 or y <= 7 or y >= 12))
            elif kind == "shovel":
                head = (3 <= y <= 11 and 4 <= x <= 14 and
                        (x <= 7 or y <= 6 or y >= 9))
            elif kind == "hoe":
                head = (4 <= y <= 10 and 5 <= x <= 23 and
                        (y <= 6 or x >= 18))
            elif kind == "sword":
                # Blade is the upper-left diagonal, with a separate crossguard.
                haft = abs((x + y) - 31) <= 1 and 16 <= x <= 26 and 15 <= y <= 25
                blade = abs((x + y) - 16) <= 2 and 4 <= x <= 17 and 3 <= y <= 16
                guard = 10 <= x <= 21 and 15 <= y <= 17
                head = blade or guard
            if not (haft or head):
                row.append((0, 0, 0, 0))
                continue
            if head and ((x + y) % 5 == 0):
                color = bright
            elif head:
                color = accent if (x + 2 * y) % 4 else mid
            else:
                color = mid if (x + y) % 3 else dark
            row.append((*color, 255))
        pixels.append(row)
    OUT.parent.joinpath("item").mkdir(parents=True, exist_ok=True)
    write_png(OUT.parent / "item" / (name + ".png"), pixels)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    (OUT.parent / "item").mkdir(parents=True, exist_ok=True)
    for name, palette in PALETTES.items():
        generate(name, palette)
    for name, palette in ITEM_PALETTES.items():
        generate_item(name, palette)
    for material, palette in TOOL_PALETTES.items():
        for kind in ("pickaxe", "axe", "shovel", "hoe", "sword"):
            generate_tool("tool_" + material + "_" + kind, material, palette)
    print(f"Generated {len(PALETTES)} block and {len(ITEM_PALETTES) + 20} item textures at {OUT.parent}")


if __name__ == "__main__":
    main()
