#!/usr/bin/env python3
"""Generate item/block models and programmatic placeholder textures.

Run from the project root:  python tools/gen_assets.py

Textures are deliberately plain (flat gem = shard, gem+ring = crystal, etc).
They are placeholders with correct dimensions and alpha so the mod loads and
renders without the purple/black missing-texture checker.
"""
import json
import os
import struct
import zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "forbiddenmagicreborn")
MODID = "forbiddenmagicreborn"


def write_png(path, width, height, rows):
    """rows: list[height] of list[width] of (r,g,b,a).

    Never overwrites an existing file: the real textures are copied from the
    original Forbidden Magic (WTFPL). These generated ones are only a fallback
    for a clean checkout.

    PNG scanlines must each begin with a filter-type byte. Omitting it makes
    ImageIO read the first pixel channel as the filter type and fail with
    "Unknown row filter type", which is exactly what Minecraft reported.
    Filter 0 = None, so raw RGBA follows.
    """
    if os.path.exists(path):
        return
    flat = bytearray()
    for row in rows:
        flat.append(0)  # filter type: None
        for px in row:
            flat.extend(px)

    def chunk(tag, payload):
        return (struct.pack(">I", len(payload)) + tag + payload
                + struct.pack(">I", zlib.crc32(tag + payload) & 0xFFFFFFFF))

    data = b"\x89PNG\r\n\x1a\n"
    data += chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
    data += chunk(b"IDAT", zlib.compress(bytes(flat), 9))
    data += chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as fh:
        fh.write(data)


def gem(base, size=16):
    """Diamond-cut gem, shaded by depth."""
    rows = []
    c = (size - 1) / 2.0
    for y in range(size):
        row = []
        for x in range(size):
            d = abs(x - c) + abs(y - c)
            if d <= c - 0.5:
                f = 1.25 - d / c
                row.append(tuple(max(0, min(255, int(v * f))) for v in base) + (255,))
            elif d <= c + 0.5:
                row.append((18, 14, 22, 255))
            else:
                row.append((0, 0, 0, 0))
        rows.append(row)
    return rows


def crystal(base, size=16):
    """Gem plus a dark ring: reads as a bound soul."""
    rows = gem(base, size)
    c = (size - 1) / 2.0
    for y in range(size):
        for x in range(size):
            d = abs(x - c) + abs(y - c)
            if c - 1.5 < d <= c + 0.5:
                rows[y][x] = (34, 24, 40, 255)
    return rows


def ring(base, size=16):
    """Hollow ring, used for the demon heart."""
    rows = []
    c = (size - 1) / 2.0
    for y in range(size):
        row = []
        for x in range(size):
            d = abs(x - c) + abs(y - c)
            if c - 4.0 < d <= c - 1.5:
                row.append(base + (255,))
            elif c - 1.5 < d:
                row.append((0, 0, 0, 0))
            else:
                row.append((60, 0, 0, 255))
        rows.append(row)
    return rows


def rod(base, size=16):
    """Wand core: vertical shaft with a grip band."""
    rows = []
    for y in range(size):
        row = []
        for x in range(size):
            if 6 <= x <= 9 and 1 <= y <= 14:
                shade = 1.15 if x in (6, 7) else 0.75
                row.append(tuple(min(255, int(v * shade)) for v in base) + (255,))
            elif 5 <= x <= 10 and 7 <= y <= 9:
                row.append((30, 30, 34, 255))
            else:
                row.append((0, 0, 0, 0))
        rows.append(row)
    return rows


def cage(size=16):
    """Metal grid for the wrath cage block."""
    rows = []
    for y in range(size):
        row = []
        for x in range(size):
            if x in (0, 1, 14, 15) or y in (0, 1, 14, 15) or x in (4, 11) or y in (4, 11):
                row.append((92, 96, 104, 255))
            else:
                row.append((26, 22, 30, 255))
        rows.append(row)
    return rows


def aspect(base, size=32):
    """Round aspect icon with a darker rim and a bright core."""
    rows = []
    c = (size - 1) / 2.0
    for y in range(size):
        row = []
        for x in range(size):
            d = ((x - c) ** 2 + (y - c) ** 2) ** 0.5
            if d <= c - 1:
                f = 1.3 - d / c
                row.append(tuple(max(0, min(255, int(v * f))) for v in base) + (255,))
            elif d <= c:
                row.append((12, 10, 16, 255))
            else:
                row.append((0, 0, 0, 0))
        rows.append(row)
    return rows


def tab_icon(size=32):
    rows = []
    for y in range(size):
        row = []
        for x in range(size):
            if 6 <= x < size - 6 and 4 <= y < size - 4:
                inner = 9 <= x < size - 9 and 7 <= y < size - 7
                row.append((48, 20, 62, 255) if inner else (96, 40, 120, 255))
            else:
                row.append((0, 0, 0, 0))
        rows.append(row)
    return rows


def background(size=64):
    rows = []
    for y in range(size):
        row = []
        for x in range(size):
            n = ((x * 7 + y * 13) % 11)
            v = 26 + n
            row.append((v + 8, v - 6, v + 14, 255))
        rows.append(row)
    return rows


SHARDS = [
    ("wrath", (196, 32, 32)),
    ("envy", (32, 168, 48)),
    ("taint", (150, 40, 170)),
    ("pride", (150, 70, 240)),
    ("lust", (240, 150, 178)),
    ("sloth", (120, 120, 124)),
    ("greed", (206, 170, 60)),
]

ITEMS = []
for name, color in SHARDS:
    ITEMS.append(("deadly_shard_" + name, gem(color)))
ITEMS.append(("gluttony_shard", gem((212, 156, 70))))
ITEMS.append(("resource_emerald_fragment", gem((40, 190, 100))))
ITEMS.append(("resource_shadow_ink", gem((26, 26, 30))))
ITEMS.append(("resource_tainted_blood", ring((170, 28, 40))))
ITEMS.append(("wand_core_tainted", rod((110, 60, 130))))
ITEMS.append(("wand_core_infernal", rod((180, 60, 40))))
ITEMS.append(("mob_crystal_zombie", crystal((70, 120, 80))))
ITEMS.append(("mob_crystal_skeleton", crystal((190, 190, 186))))
ITEMS.append(("mob_crystal_blaze", crystal((220, 160, 40))))
ITEMS.append(("mob_crystal_pigman", crystal((190, 100, 110))))
ITEMS.append(("taint_fruit", gem((150, 40, 170))))
ITEMS.append(("taint_coal", gem((30, 30, 34))))
ITEMS.append(("mob_crystal_blank", crystal((150, 150, 150))))
for tool in ("taint_shovel", "taint_pickaxe", "morph_pickaxe", "morph_shovel",
             "morph_axe", "morph_sword", "skull_axe", "diabolist_fork",
             "riding_crop", "crystalwell", "primewell"):
    ITEMS.append((tool, ring((120, 110, 130))))
ITEMS.append(("wand_core_profane", rod((90, 40, 120))))
ITEMS.append(("focus_blink", ring((154, 91, 196))))
ITEMS.append(("ring_nutrition", ring((150, 120, 60))))
ITEMS.append(("sub_collar", ring((90, 30, 40))))

ASPECTS = [
    ("infernus", (200, 24, 24)),
    ("ira", (135, 4, 4)),
    ("invidia", (0, 186, 0)),
    ("superbia", (150, 57, 255)),
    ("gula", (213, 156, 70)),
    ("desidia", (110, 110, 110)),
    ("luxuria", (255, 193, 206)),
]


def main():
    for sub in ("models/item", "models/block", "blockstates", "textures/items",
                "textures/aspects", "textures/blocks", "textures/misc"):
        os.makedirs(os.path.join(ASSETS, sub), exist_ok=True)

    # textures
    for name, rows in ITEMS:
        write_png(os.path.join(ASSETS, "textures", "items", name + ".png"), 16, 16, rows)
        model = {
            "parent": "item/generated",
            "textures": {"layer0": MODID + ":items/" + name},
        }
        with open(os.path.join(ASSETS, "models", "item", name + ".json"), "w", encoding="utf-8") as fh:
            json.dump(model, fh, indent=2)

    for name, color in ASPECTS:
        write_png(os.path.join(ASSETS, "textures", "aspects", name + ".png"), 32, 32, aspect(color))

    write_png(os.path.join(ASSETS, "textures", "blocks", "wrath_cage.png"), 16, 16, cage())
    write_png(os.path.join(ASSETS, "textures", "misc", "tab_forbidden.png"), 32, 32, tab_icon())
    write_png(os.path.join(ASSETS, "textures", "misc", "background.png"), 64, 64, background())

    # block model + blockstate
    with open(os.path.join(ASSETS, "models", "block", "wrath_cage.json"), "w", encoding="utf-8") as fh:
        json.dump({
            "parent": "block/cube_all",
            "textures": {"all": MODID + ":blocks/wrath_cage"},
        }, fh, indent=2)

    with open(os.path.join(ASSETS, "models", "item", "wrath_cage.json"), "w", encoding="utf-8") as fh:
        json.dump({"parent": MODID + ":block/wrath_cage"}, fh, indent=2)

    with open(os.path.join(ASSETS, "blockstates", "wrath_cage.json"), "w", encoding="utf-8") as fh:
        json.dump({"variants": {"normal": {"model": MODID + ":wrath_cage"}}}, fh, indent=2)

    # arcane cake: 12 bites, one blockstate variant each
    with open(os.path.join(ASSETS, "models", "block", "arcane_cake.json"), "w", encoding="utf-8") as fh:
        # 1.12.2 has no "block/cake" model - vanilla ships cake_uneaten and
        # cake_slice1..6. Earlier builds pointed at block/cake, which fails to
        # load ("Could not load vanilla model parent") and leaves the cake
        # untextured. cake_uneaten takes particle/bottom/top/side.
        json.dump({
            "parent": "block/cake_uneaten",
            "textures": {
                "particle": MODID + ":blocks/cake_side",
                "bottom": MODID + ":blocks/cake_bottom",
                "top": MODID + ":blocks/cake_top",
                "side": MODID + ":blocks/cake_side",
            },
        }, fh, indent=2)

    with open(os.path.join(ASSETS, "models", "item", "arcane_cake.json"), "w", encoding="utf-8") as fh:
        json.dump({"parent": MODID + ":block/arcane_cake"}, fh, indent=2)

    cake_variants = {"bites=%d" % i: {"model": MODID + ":arcane_cake"} for i in range(12)}
    cake_variants["inventory"] = {"model": MODID + ":arcane_cake"}
    with open(os.path.join(ASSETS, "blockstates", "arcane_cake.json"), "w", encoding="utf-8") as fh:
        json.dump({"variants": cake_variants}, fh, indent=2)

    print("items:", len(ITEMS), "aspects:", len(ASPECTS))
    gen_decor_blocks()


CUBE_BLOCKS = {
    "star_block": "blocks/starblock",
    "taint_planks": "blocks/taint_planks",
    "taint_stone": "blocks/taint_stone_smooth",
    "taint_stone_brick": "blocks/taint_stone_brick",
}


def write_json(path, payload):
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(payload, fh, indent=2)


def gen_decor_blocks():
    """Blockstates, block models and item models for the taint decor set."""
    for name, tex in CUBE_BLOCKS.items():
        write_json(os.path.join(ASSETS, "models", "block", name + ".json"),
                   {"parent": "block/cube_all", "textures": {"all": MODID + ":" + tex}})
        write_json(os.path.join(ASSETS, "models", "item", name + ".json"),
                   {"parent": MODID + ":block/" + name})
        write_json(os.path.join(ASSETS, "blockstates", name + ".json"),
                   {"variants": {"normal": {"model": MODID + ":" + name}}})

    # tainted log: single orientation, ends use the ring texture
    write_json(os.path.join(ASSETS, "models", "block", "taint_log.json"), {
        "parent": "block/cube",
        "textures": {
            "particle": MODID + ":blocks/taint_log_side",
            "down": MODID + ":blocks/taint_log_bottom",
            "up": MODID + ":blocks/taint_log_bottom",
            "north": MODID + ":blocks/taint_log_side",
            "south": MODID + ":blocks/taint_log_side",
            "east": MODID + ":blocks/taint_log_side",
            "west": MODID + ":blocks/taint_log_side",
        },
    })
    write_json(os.path.join(ASSETS, "blockstates", "taint_log.json"),
               {"variants": {"normal": {"model": MODID + ":taint_log"}}})
    write_json(os.path.join(ASSETS, "models", "item", "taint_log.json"),
               {"parent": MODID + ":block/taint_log"})

    # leaves
    write_json(os.path.join(ASSETS, "models", "block", "taint_leaves.json"),
               {"parent": "block/leaves", "textures": {"all": MODID + ":blocks/taint_leaves"}})
    write_json(os.path.join(ASSETS, "blockstates", "taint_leaves.json"), {
        "variants": {
            "check_decay=true,decayable=true": {"model": MODID + ":taint_leaves"},
            "check_decay=true,decayable=false": {"model": MODID + ":taint_leaves"},
            "check_decay=false,decayable=true": {"model": MODID + ":taint_leaves"},
            "check_decay=false,decayable=false": {"model": MODID + ":taint_leaves"},
        }
    })
    write_json(os.path.join(ASSETS, "models", "item", "taint_leaves.json"),
               {"parent": MODID + ":block/taint_leaves"})

    # sapling and rose bush use cross models
    write_json(os.path.join(ASSETS, "models", "block", "taint_sapling.json"),
               {"parent": "block/cross", "textures": {"cross": MODID + ":blocks/sapling_taint"}})
    write_json(os.path.join(ASSETS, "blockstates", "taint_sapling.json"),
               {"variants": {"normal": {"model": MODID + ":taint_sapling"}}})
    # Item icon must not inherit block/cross: that model carries no display
    # transforms, so in the GUI the crossed quads are viewed edge-on and the
    # item looks blank. Vanilla saplings use item/generated for the same reason.
    write_json(os.path.join(ASSETS, "models", "item", "taint_sapling.json"),
               {"parent": "item/generated",
                "textures": {"layer0": MODID + ":blocks/sapling_taint"}})

    for half, tex in (("lower", "umbral_rose_bottom"), ("upper", "umbral_rose_top")):
        write_json(os.path.join(ASSETS, "models", "block", "rose_bush_" + half + ".json"),
                   {"parent": "block/cross", "textures": {"cross": MODID + ":blocks/" + tex}})
    write_json(os.path.join(ASSETS, "blockstates", "rose_bush.json"), {
        "variants": {
            "half=lower": {"model": MODID + ":rose_bush_lower"},
            "half=upper": {"model": MODID + ":rose_bush_upper"},
        }
    })
    write_json(os.path.join(ASSETS, "models", "item", "rose_bush.json"),
               {"parent": "item/generated",
                "textures": {"layer0": MODID + ":blocks/umbral_rose_bottom"}})

    # umbral rose: single-block flower, cross model, flat item icon
    write_json(os.path.join(ASSETS, "models", "block", "ink_flower.json"),
               {"parent": "block/cross", "textures": {"cross": MODID + ":blocks/flower_black"}})
    write_json(os.path.join(ASSETS, "blockstates", "ink_flower.json"),
               {"variants": {"normal": {"model": MODID + ":ink_flower"}}})
    write_json(os.path.join(ASSETS, "models", "item", "ink_flower.json"),
               {"parent": "item/generated",
                "textures": {"layer0": MODID + ":blocks/flower_black"}})


if __name__ == "__main__":
    main()
