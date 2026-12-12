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
    "aether_copper_ore": ((65, 76, 82), (102, 116, 119), (177, 104, 54), (226, 159, 91)),
    "aether_diamond_ore": ((61, 78, 92), (102, 130, 145), (75, 207, 215), (181, 250, 247)),
    "celestial_depthstone": ((42, 54, 69), (73, 91, 112), (126, 151, 172), (194, 219, 230)),
    "draconic_soil": ((73, 39, 34), (111, 54, 39), (153, 78, 47), (194, 116, 67)),
    "draconic_stone": ((35, 35, 41), (62, 57, 58), (99, 67, 61), (137, 82, 65)),
    "draconic_crystal": ((48, 24, 26), (103, 35, 28), (191, 66, 24), (255, 155, 49)),
    "draconic_gold_ore": ((37, 38, 41), (72, 67, 58), (190, 139, 42), (255, 211, 91)),
    "draconic_core_ore": ((25, 24, 30), (71, 31, 34), (157, 42, 35), (255, 91, 43)),
    "draconic_depthstone": ((23, 21, 24), (48, 36, 38), (91, 47, 43), (145, 66, 51)),
    "draconic_lamp_metal": ((19, 20, 25), (45, 42, 44), (86, 65, 56), (133, 99, 67)),
    "draconic_lamp_gold": ((74, 43, 20), (145, 91, 30), (218, 164, 61), (255, 220, 116)),
    "draconic_lamp_glow": ((72, 12, 13), (161, 25, 19), (242, 72, 25), (255, 194, 67)),
}


def png_chunk(kind, data):
    body = kind + data
    return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xffffffff)


def write_png(path, pixels):
    raw = b"".join(b"\x00" + bytes(channel for pixel in row for channel in pixel) for row in pixels)
    header = struct.pack(">IIBBBBB", SIZE, SIZE, 8, 2, 0, 0, 0)
    png = b"\x89PNG\r\n\x1a\n" + png_chunk(b"IHDR", header)
    png += png_chunk(b"IDAT", zlib.compress(raw, 9)) + png_chunk(b"IEND", b"")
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
        # Faceted diagonal planes and bright fracture edges.
        facet = (x * 2 + y + (x // 8) * 3) % 11
        if facet in (0, 1):
            return bright
        if facet in (2, 3, 4):
            return accent
        return mid if grain > 0.2 else dark

    if "depthstone" in name:
        # Deep stone has branching, angular fissures.
        crack = ((x + y * 2) % 13 in (0, 1) or
                 (x - y * 3) % 17 in (0, 1))
        if crack:
            return bright if (x + y) % 3 == 0 else accent
        return mid if grain > 0.3 else dark

    if name.endswith("stone"):
        # Broad mineral plates with broken seams.
        seam = ((x + 2 * y) % 15 == 0 or (2 * x - y) % 19 == 0)
        if seam:
            return bright if (x + y) % 4 == 0 else accent
        return mid if grain > 0.28 else dark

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


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for name, palette in PALETTES.items():
        generate(name, palette)
    print(f"Generated {len(PALETTES)} distinct AETHERIUM textures at {OUT}")


if __name__ == "__main__":
    main()
