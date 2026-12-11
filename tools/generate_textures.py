#!/usr/bin/env python3
"""Generate lightweight, tileable 32x32 pixel textures for AETHERIUM blocks."""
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

def generate(name, palette):
    rng = random.Random("AETHERIUM:" + name)
    dark, mid, accent, bright = palette
    pixels = []
    for y in range(SIZE):
        row = []
        for x in range(SIZE):
            # Repeatable low-frequency pattern keeps neighboring edges visually calm.
            wave = (math.sin((x + y * 0.37) * 0.72) + math.cos((y - x * 0.21) * 0.61)) * 0.5
            grain = rng.random()
            color = dark if grain < 0.18 else mid if grain < 0.79 else accent
            if wave > 0.72 and grain > 0.48:
                color = accent
            # Thin branching mineral seams, with brighter pixels as highlights.
            seam = abs(math.sin((x * 0.63 + y * 0.41) + math.sin(y * 0.31))) < 0.075
            if name.endswith("crystal") and ((x + y * 2) % 13 in (0, 1)):
                seam = True
            if "ore" in name and grain > 0.73 and ((x * 3 + y * 5) % 11 < 3):
                seam = True
            if seam:
                color = bright if rng.random() > 0.55 else accent
            elif grain > 0.965:
                color = bright
            row.append(color)
        pixels.append(row)
    write_png(OUT / (name + ".png"), pixels)

def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for name, palette in PALETTES.items():
        generate(name, palette)
    print(f"Generated {len(PALETTES)} textures at {OUT}")

if __name__ == "__main__":
    main()
