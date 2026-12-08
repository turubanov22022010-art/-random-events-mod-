#!/usr/bin/env python3
"""
Generate deterministic 32x32 pixel-art event sigils for Random Events.

Requirements:
    python -m pip install Pillow

Usage:
    python tools/gen_textures.py

Output:
    src/main/resources/assets/random_events/textures/event_tokens/<event_id>.png

The generated images are deterministic for a given event ID.
"""

from __future__ import annotations

import hashlib
from pathlib import Path

from PIL import Image, ImageDraw


ROOT = Path(__file__).resolve().parents[1]
OUTPUT = (
    ROOT
    / "src"
    / "main"
    / "resources"
    / "assets"
    / "random_events"
    / "textures"
    / "event_tokens"
)

SIZE = 32

EVENT_IDS = (
    "clockwork_titan",
    "mirror_self",
    "gravity_wells",
    "living_dungeon",
    "time_loop",
    "sky_whale",
    "shadow_market",
    "glitch_plague",
    "dream_realm",
    "memory_thief",
    "storm_caller",
    "frozen_time_bubble",
    "spore_blight",
    "echo_arena",
    "starfall",
    "blood_moon_hunt",
    "paper_guardians",
    "sky_rift",
    "watching_gods",
    "toy_kingdom",
    "mimic_outbreak",
    "tidal_wave",
    "ghost_train",
    "bone_garden",
    "neon_city",
    "cursed_compass",
    "puppet_master",
    "item_devourer",
    "elemental_shrines",
    "sandworm",
    "mad_alchemist",
    "last_lighthouse",
    "ant_colony",
    "dice_god",
    "phantom_orchestra",
    "ice_titan_thaw",
    "soul_lanterns",
    "portal_chase",
    "honey_war",
    "silent_apocalypse",
    "forbidden_library",
    "mech_pilot",
    "wishing_well",
    "shapeshifter_hunt",
    "sky_pirates",
    "crystal_resonance",
    "nightmare_realm",
    "ent_march",
    "world_eater",
    "architect_trial",
)


def palette_for(event_id: str) -> tuple[tuple[int, int, int], ...]:
    digest = hashlib.sha256(event_id.encode("utf-8")).digest()

    base = (
        48 + digest[0] % 112,
        48 + digest[1] % 112,
        48 + digest[2] % 112,
    )

    highlight = tuple(min(255, channel + 80) for channel in base)
    shadow = tuple(max(0, channel // 3) for channel in base)
    accent = (
        128 + digest[3] % 128,
        128 + digest[4] % 128,
        128 + digest[5] % 128,
    )

    return shadow, base, highlight, accent


def draw_sigil(event_id: str, destination: Path) -> None:
    digest = hashlib.sha256(event_id.encode("utf-8")).digest()
    shadow, base, highlight, accent = palette_for(event_id)

    image = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)

    draw.rectangle((1, 1, 30, 30), fill=(12, 12, 20, 255))
    draw.rectangle((2, 2, 29, 29), outline=base + (255,))
    draw.rectangle((4, 4, 27, 27), fill=shadow + (255,))

    for x, y in ((5, 5), (26, 5), (5, 26), (26, 26)):
        draw.rectangle((x, y, x + 1, y + 1), fill=accent + (255,))

    center_x = 15 + (digest[6] % 3) - 1
    center_y = 15 + (digest[7] % 3) - 1
    radius = 5 + digest[8] % 4

    draw.ellipse(
        (
            center_x - radius,
            center_y - radius,
            center_x + radius,
            center_y + radius,
        ),
        fill=base + (255,),
        outline=highlight + (255,),
        width=2,
    )

    variant = digest[9] % 4

    if variant == 0:
        draw.polygon(
            (
                (center_x, center_y - radius + 1),
                (center_x + radius - 1, center_y),
                (center_x, center_y + radius - 1),
                (center_x - radius + 1, center_y),
            ),
            fill=accent + (255,),
        )
    elif variant == 1:
        draw.rectangle(
            (
                center_x - 2,
                center_y - radius + 1,
                center_x + 2,
                center_y + radius - 1,
            ),
            fill=accent + (255,),
        )
        draw.rectangle(
            (
                center_x - radius + 1,
                center_y - 2,
                center_x + radius - 1,
                center_y + 2,
            ),
            fill=highlight + (255,),
        )
    elif variant == 2:
        draw.line(
            (
                (center_x - radius + 1, center_y - radius + 1),
                (center_x + radius - 1, center_y + radius - 1),
            ),
            fill=accent + (255,),
            width=3,
        )
        draw.line(
            (
                (center_x + radius - 1, center_y - radius + 1),
                (center_x - radius + 1, center_y + radius - 1),
            ),
            fill=highlight + (255,),
            width=2,
        )
    else:
        draw.ellipse(
            (
                center_x - 3,
                center_y - 3,
                center_x + 3,
                center_y + 3,
            ),
            fill=accent + (255,),
        )

    for index in range(4):
        px = 7 + digest[10 + index] % 18
        py = 7 + digest[14 + index] % 18

        if abs(px - center_x) + abs(py - center_y) > radius + 3:
            draw.point((px, py), fill=highlight + (255,))

    destination.parent.mkdir(parents=True, exist_ok=True)
    image.save(destination, format="PNG", optimize=False)


def draw_clockwork_assets() -> None:
    assets = ROOT / "src/main/resources/assets/random_events/textures"
    titan = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(titan)
    d.rectangle((12,8,51,59), fill=(42,48,57,255), outline=(12,15,20,255), width=2)
    d.rectangle((18,3,45,17), fill=(105,112,119,255), outline=(20,24,29,255), width=2)
    d.rectangle((21,6,42,13), fill=(155,164,166,255)); d.rectangle((23,9,28,12), fill=(255,174,45,255)); d.rectangle((35,9,40,12), fill=(255,174,45,255))
    d.rectangle((17,19,46,43), fill=(83,91,99,255), outline=(19,24,30,255), width=2)
    d.rectangle((21,22,42,39), fill=(120,91,49,255), outline=(28,26,23,255), width=2)
    d.rectangle((25,25,38,36), fill=(52,59,64,255), outline=(181,126,42,255), width=2); d.rectangle((29,28,34,33), fill=(255,190,54,255))
    d.rectangle((7,21,16,42), fill=(89,98,105,255), outline=(17,20,25,255), width=2); d.rectangle((47,21,56,42), fill=(89,98,105,255), outline=(17,20,25,255), width=2)
    d.rectangle((9,44,23,59), fill=(76,83,91,255), outline=(17,20,25,255), width=2); d.rectangle((40,44,54,59), fill=(76,83,91,255), outline=(17,20,25,255), width=2)
    for x,y in ((15,20),(46,20),(18,42),(45,42),(23,17),(40,17),(24,48),(39,48)): d.rectangle((x,y,x+2,y+2),fill=(215,155,53,255))
    for x,y in ((22,18),(38,18),(22,38),(38,38)): d.rectangle((x,y,x+3,y+3),fill=(255,120,35,255))
    (assets/"entity").mkdir(parents=True,exist_ok=True); titan.save(assets/"entity/clockwork_titan.png",format="PNG",optimize=False)
    gear=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(gear)
    d.ellipse((4,4,27,27),fill=(101,73,34,255),outline=(230,171,67,255),width=3); d.ellipse((10,10,21,21),fill=(25,32,39,255),outline=(255,203,89,255),width=2)
    d.polygon([(16,6),(19,12),(26,13),(21,17),(22,24),(16,20),(10,24),(11,17),(6,13),(13,12)],fill=(255,137,42,255)); d.ellipse((13,13,18,18),fill=(255,219,100,255))
    (assets/"item").mkdir(parents=True,exist_ok=True); gear.save(assets/"item/gear_heart.png",format="PNG",optimize=False)
    spring=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(spring)
    d.rectangle((3,3,28,28),fill=(46,51,60,255),outline=(15,18,23,255),width=2); d.rectangle((6,6,25,25),fill=(100,76,45,255),outline=(213,157,63,255),width=2)
    d.rectangle((10,10,21,21),fill=(255,136,35,255),outline=(255,207,96,255),width=2); d.rectangle((13,13,18,18),fill=(255,224,112,255))
    for x,y in ((8,8),(22,8),(8,22),(22,22)): d.point((x,y),fill=(224,230,224,255))
    (assets/"block").mkdir(parents=True,exist_ok=True); spring.save(assets/"block/spring_heart.png",format="PNG",optimize=False)


def draw_mirror_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    digest = hashlib.sha256("mirror_self".encode("utf-8")).digest()
    base = (60 + digest[0] % 90, 60 + digest[1] % 90, 80 + digest[2] % 90, 255)
    hi = (min(255, base[0] + 95), min(255, base[1] + 95), min(255, base[2] + 95), 255)
    accent = (120 + digest[3] % 130, 80 + digest[4] % 120, 160 + digest[5] % 90, 255)
    mob = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(mob)
    d.rectangle((15,5,48,20), fill=base, outline=(10,12,20,255), width=2)
    d.rectangle((18,8,45,17), fill=hi); d.rectangle((21,11,26,14), fill=accent); d.rectangle((37,11,42,14), fill=accent)
    d.rectangle((13,21,50,45), fill=base, outline=(12,14,22,255), width=2)
    d.rectangle((18,25,45,41), fill=hi, outline=(20,20,35,255), width=2); d.rectangle((26,29,37,37), fill=accent)
    d.rectangle((5,22,14,42), fill=base, outline=(12,14,22,255), width=2); d.rectangle((49,22,58,42), fill=base, outline=(12,14,22,255), width=2)
    d.rectangle((17,45,29,60), fill=base, outline=(12,14,22,255), width=2); d.rectangle((35,45,47,60), fill=base, outline=(12,14,22,255), width=2)
    for x,y in ((18,22),(43,22),(18,42),(43,42)): d.point((x,y), fill=accent)
    (textures/"entity").mkdir(parents=True,exist_ok=True); mob.save(textures/"entity/mirror_self.png",format="PNG",optimize=False)

    digest = hashlib.sha256("mirror_token".encode("utf-8")).digest()
    base = (70 + digest[0] % 100, 50 + digest[1] % 100, 90 + digest[2] % 100, 255)
    hi = (min(255,base[0]+100),min(255,base[1]+100),min(255,base[2]+100),255)
    item = Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(item)
    d.polygon([(16,2),(27,9),(25,23),(16,30),(7,23),(5,9)],fill=base,outline=hi)
    d.ellipse((9,9,22,22),fill=hi,outline=(20,15,30,255),width=2); d.ellipse((13,13,18,18),fill=(255,220,130,255))
    (textures/"item").mkdir(parents=True,exist_ok=True); item.save(textures/"item/mirror_token.png",format="PNG",optimize=False)


def draw_gravity_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    mob = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(mob)
    d.rectangle((15,5,48,20), fill=(34,55,92,255), outline=(8,15,32,255), width=2)
    d.rectangle((19,9,44,17), fill=(75,125,190,255))
    d.rectangle((22,11,27,15), fill=(120,235,255,255)); d.rectangle((37,11,42,15), fill=(120,235,255,255))
    d.rectangle((12,21,51,46), fill=(28,44,78,255), outline=(8,15,32,255), width=2)
    d.rectangle((18,26,45,41), fill=(48,88,145,255), outline=(105,190,255,255), width=2)
    d.rectangle((24,30,39,37), fill=(115,225,255,255))
    d.rectangle((5,23,13,43), fill=(33,58,98,255), outline=(8,15,32,255))
    d.rectangle((50,23,58,43), fill=(33,58,98,255), outline=(8,15,32,255))
    d.rectangle((17,46,29,60), fill=(24,37,66,255), outline=(8,15,32,255))
    d.rectangle((35,46,47,60), fill=(24,37,66,255), outline=(8,15,32,255))
    for x,y in ((9,20),(51,20),(15,44),(46,44),(20,19),(42,19)): d.rectangle((x,y,x+2,y+2), fill=(115,225,255,255))
    (textures/"entity").mkdir(parents=True,exist_ok=True); mob.save(textures/"entity/gravity_warden.png",format="PNG",optimize=False)
    item = Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(item)
    d.polygon([(16,2),(27,9),(25,23),(16,30),(7,23),(5,9)],fill=(25,60,110,255),outline=(120,225,255,255))
    d.ellipse((9,9,22,22),fill=(80,170,230,255),outline=(200,245,255,255),width=2)
    d.ellipse((13,13,18,18),fill=(225,255,255,255))
    (textures/"item").mkdir(parents=True,exist_ok=True); item.save(textures/"item/gravity_core.png",format="PNG",optimize=False)
    block = Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(block)
    d.rectangle((3,3,28,28),fill=(20,35,60,255),outline=(100,190,245,255),width=2)
    d.rectangle((7,7,24,24),fill=(42,83,130,255),outline=(150,225,255,255),width=2)
    d.ellipse((11,11,20,20),fill=(120,230,255,255),outline=(220,250,255,255),width=2)
    (textures/"block").mkdir(parents=True,exist_ok=True); block.save(textures/"block/gravity_anchor.png",format="PNG",optimize=False)


def draw_dungeon_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    mob = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(mob)
    d.rectangle((15,5,48,20), fill=(83,65,48,255), outline=(24,18,14,255), width=2)
    d.rectangle((19,9,44,17), fill=(133,101,70,255))
    d.rectangle((22,11,27,15), fill=(255,190,75,255)); d.rectangle((37,11,42,15), fill=(255,190,75,255))
    d.rectangle((12,21,51,46), fill=(65,50,42,255), outline=(20,15,12,255), width=2)
    d.rectangle((18,26,45,41), fill=(117,79,53,255), outline=(204,151,87,255), width=2)
    d.rectangle((24,30,39,37), fill=(39,29,25,255))
    d.rectangle((5,23,13,43), fill=(80,60,45,255), outline=(20,15,12,255))
    d.rectangle((50,23,58,43), fill=(80,60,45,255), outline=(20,15,12,255))
    d.rectangle((17,46,29,60), fill=(54,41,34,255), outline=(20,15,12,255))
    d.rectangle((35,46,47,60), fill=(54,41,34,255), outline=(20,15,12,255))
    for x,y in ((15,22),(46,22),(19,44),(44,44),(12,8),(49,8)): d.rectangle((x,y,x+2,y+2), fill=(200,145,76,255))
    (textures/"entity").mkdir(parents=True,exist_ok=True); mob.save(textures/"entity/dungeon_sentinel.png",format="PNG",optimize=False)
    item = Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(item)
    d.polygon([(7,5),(25,5),(27,25),(16,30),(5,25)],fill=(91,59,38,255),outline=(224,173,99,255))
    d.rectangle((10,9,21,22),fill=(182,129,66,255),outline=(45,30,21,255),width=2)
    d.rectangle((13,12,18,19),fill=(255,220,125,255))
    (textures/"item").mkdir(parents=True,exist_ok=True); item.save(textures/"item/dungeon_key.png",format="PNG",optimize=False)
    block = Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(block)
    d.rectangle((3,3,28,28),fill=(45,35,29,255),outline=(190,132,76,255),width=2)
    d.rectangle((7,7,24,24),fill=(100,69,46,255),outline=(230,180,112,255),width=2)
    d.rectangle((11,11,20,20),fill=(210,154,83,255))
    d.line((8,8,23,23),fill=(255,220,150,255),width=2)
    (textures/"block").mkdir(parents=True,exist_ok=True); block.save(textures/"block/dungeon_seal.png",format="PNG",optimize=False)


def draw_chrono_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    mob = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(mob)
    d.rectangle((15,5,48,20), fill=(66,45,91,255), outline=(18,12,29,255), width=2)
    d.rectangle((19,9,44,17), fill=(116,80,156,255))
    d.rectangle((22,11,27,15), fill=(245,190,255,255)); d.rectangle((37,11,42,15), fill=(245,190,255,255))
    d.rectangle((12,21,51,46), fill=(47,34,72,255), outline=(18,12,29,255), width=2)
    d.rectangle((18,26,45,41), fill=(91,63,130,255), outline=(190,130,235,255), width=2)
    d.rectangle((24,30,39,37), fill=(225,170,255,255))
    d.rectangle((5,23,13,43), fill=(61,43,91,255), outline=(18,12,29,255))
    d.rectangle((50,23,58,43), fill=(61,43,91,255), outline=(18,12,29,255))
    d.rectangle((17,46,29,60), fill=(38,28,58,255), outline=(18,12,29,255))
    d.rectangle((35,46,47,60), fill=(38,28,58,255), outline=(18,12,29,255))
    for x,y in ((15,22),(46,22),(19,44),(44,44),(12,8),(49,8)): d.rectangle((x,y,x+2,y+2), fill=(245,190,255,255))
    (textures/"entity").mkdir(parents=True,exist_ok=True); mob.save(textures/"entity/chronophage.png",format="PNG",optimize=False)
    item = Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(item)
    d.polygon([(16,2),(27,9),(25,23),(16,30),(7,23),(5,9)],fill=(90,55,125,255),outline=(225,175,255,255))
    d.ellipse((9,9,22,22),fill=(170,110,220,255),outline=(245,205,255,255),width=2)
    d.ellipse((13,13,18,18),fill=(255,240,255,255))
    (textures/"item").mkdir(parents=True,exist_ok=True); item.save(textures/"item/chrono_shard.png",format="PNG",optimize=False)
    block = Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(block)
    d.rectangle((3,3,28,28),fill=(36,25,56,255),outline=(175,115,220,255),width=2)
    d.rectangle((7,7,24,24),fill=(85,54,120,255),outline=(225,175,255,255),width=2)
    d.ellipse((11,11,20,20),fill=(210,150,255,255),outline=(255,230,255,255),width=2)
    (textures/"block").mkdir(parents=True,exist_ok=True); block.save(textures/"block/time_anchor.png",format="PNG",optimize=False)


def draw_sky_whale_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    mob = Image.new("RGBA",(64,64),(0,0,0,0)); d=ImageDraw.Draw(mob)
    d.ellipse((4,16,58,47),fill=(45,105,145,255),outline=(12,35,55,255),width=2)
    d.ellipse((14,19,50,43),fill=(80,160,190,255),outline=(155,220,225,255),width=1)
    d.polygon([(7,28),(0,18),(3,33),(0,46),(12,39)],fill=(45,105,145,255),outline=(12,35,55,255))
    d.polygon([(24,43),(16,58),(34,48)],fill=(65,135,170,255),outline=(12,35,55,255))
    d.polygon([(45,40),(54,53),(39,47)],fill=(65,135,170,255),outline=(12,35,55,255))
    d.ellipse((45,22,50,27),fill=(245,235,185,255),outline=(15,35,45,255)); d.ellipse((47,23,49,26),fill=(15,25,35,255))
    d.arc((18,20,42,44),180,340,fill=(180,230,230,255),width=2)
    for x,y in ((20,16),(29,13),(38,15),(49,18)): d.ellipse((x,y,x+3,y+3),fill=(150,225,245,200))
    (textures/"entity").mkdir(parents=True,exist_ok=True); mob.save(textures/"entity/sky_whale.png",format="PNG",optimize=False)
    item=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(item)
    d.ellipse((3,9,28,23),fill=(50,125,170,255),outline=(180,230,240,255),width=2)
    d.polygon([(5,16),(1,9),(2,20),(7,19)],fill=(50,125,170,255)); d.ellipse((21,12,24,15),fill=(255,235,170,255))
    d.arc((8,10,20,22),190,340,fill=(220,250,255,255),width=2)
    (textures/"item").mkdir(parents=True,exist_ok=True); item.save(textures/"item/whale_song.png",format="PNG",optimize=False)
    block=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(block)
    d.rectangle((3,4,28,27),fill=(55,110,145,255),outline=(15,40,60,255),width=2)
    d.rectangle((7,8,24,23),fill=(95,175,195,255),outline=(190,235,240,255),width=2)
    d.polygon([(16,9),(22,15),(16,21),(10,15)],fill=(220,245,245,255))
    (textures/"block").mkdir(parents=True,exist_ok=True); block.save(textures/"block/wind_pylon.png",format="PNG",optimize=False)


def draw_shadow_market_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    mob=Image.new("RGBA",(64,64),(0,0,0,0)); d=ImageDraw.Draw(mob)
    d.rectangle((15,5,48,20),fill=(34,27,48,255),outline=(8,6,14,255),width=2)
    d.rectangle((19,9,44,17),fill=(70,55,92,255))
    d.rectangle((22,11,27,15),fill=(190,95,255,255)); d.rectangle((37,11,42,15),fill=(190,95,255,255))
    d.rectangle((12,21,51,46),fill=(24,20,35,255),outline=(8,6,14,255),width=2)
    d.rectangle((18,26,45,41),fill=(60,45,80,255),outline=(145,95,180,255),width=2)
    d.rectangle((24,30,39,37),fill=(115,75,150,255))
    d.rectangle((5,23,13,43),fill=(35,28,50,255),outline=(8,6,14,255))
    d.rectangle((50,23,58,43),fill=(35,28,50,255),outline=(8,6,14,255))
    d.rectangle((17,46,29,60),fill=(20,16,29,255),outline=(8,6,14,255))
    d.rectangle((35,46,47,60),fill=(20,16,29,255),outline=(8,6,14,255))
    d.polygon([(14,4),(32,0),(50,4),(48,10),(16,10)],fill=(45,35,62,255),outline=(160,100,200,255))
    (textures/"entity").mkdir(parents=True,exist_ok=True); mob.save(textures/"entity/shadow_broker.png",format="PNG",optimize=False)
    item=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(item)
    d.polygon([(16,2),(27,9),(25,23),(16,30),(7,23),(5,9)],fill=(35,24,52,255),outline=(190,125,235,255))
    d.ellipse((9,9,22,22),fill=(100,55,145,255),outline=(220,170,255,255),width=2)
    d.ellipse((13,13,18,18),fill=(230,190,255,255))
    (textures/"item").mkdir(parents=True,exist_ok=True); item.save(textures/"item/shadow_seal.png",format="PNG",optimize=False)
    block=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(block)
    d.rectangle((3,3,28,28),fill=(24,18,35,255),outline=(130,80,170,255),width=2)
    d.rectangle((7,7,24,24),fill=(65,42,90,255),outline=(190,135,220,255),width=2)
    d.polygon([(16,9),(22,16),(16,23),(10,16)],fill=(190,115,255,255))
    (textures/"block").mkdir(parents=True,exist_ok=True); block.save(textures/"block/market_sigil.png",format="PNG",optimize=False)


def draw_glitch_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    mob=Image.new("RGBA",(64,64),(0,0,0,0)); d=ImageDraw.Draw(mob)
    d.rectangle((15,5,48,20),fill=(34,25,48,255),outline=(8,5,15,255),width=2)
    d.rectangle((19,9,44,17),fill=(75,40,100,255))
    d.rectangle((22,11,27,15),fill=(70,255,190,255)); d.rectangle((37,11,42,15),fill=(255,60,220,255))
    d.rectangle((12,21,51,46),fill=(24,18,38,255),outline=(8,5,15,255),width=2)
    d.rectangle((18,26,45,41),fill=(70,35,100,255),outline=(70,255,190,255),width=2)
    d.rectangle((24,30,39,37),fill=(255,60,220,255))
    d.rectangle((5,23,13,43),fill=(45,24,65,255),outline=(8,5,15,255))
    d.rectangle((50,23,58,43),fill=(45,24,65,255),outline=(8,5,15,255))
    d.rectangle((17,46,29,60),fill=(20,15,31,255),outline=(8,5,15,255))
    d.rectangle((35,46,47,60),fill=(20,15,31,255),outline=(8,5,15,255))
    for x,y in ((15,22),(46,22),(19,44),(44,44),(12,8),(49,8)): d.rectangle((x,y,x+2,y+2),fill=(80,255,190,255))
    (textures/"entity").mkdir(parents=True,exist_ok=True); mob.save(textures/"entity/glitch_host.png",format="PNG",optimize=False)
    item=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(item)
    d.polygon([(16,2),(27,9),(25,23),(16,30),(7,23),(5,9)],fill=(45,25,70,255),outline=(75,255,190,255))
    d.ellipse((9,9,22,22),fill=(95,45,130,255),outline=(255,80,220,255),width=2)
    d.ellipse((13,13,18,18),fill=(130,255,220,255))
    (textures/"item").mkdir(parents=True,exist_ok=True); item.save(textures/"item/glitch_cure.png",format="PNG",optimize=False)
    block=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(block)
    d.rectangle((3,3,28,28),fill=(20,15,31,255),outline=(75,255,190,255),width=2)
    d.rectangle((7,7,24,24),fill=(60,30,90,255),outline=(255,80,220,255),width=2)
    d.line((8,8,23,23),fill=(90,255,200,255),width=2); d.line((23,8,8,23),fill=(255,80,220,255),width=2)
    (textures/"block").mkdir(parents=True,exist_ok=True); block.save(textures/"block/glitch_node.png",format="PNG",optimize=False)


def draw_dream_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    mob=Image.new("RGBA",(64,64),(0,0,0,0)); d=ImageDraw.Draw(mob)
    d.rectangle((15,5,48,20),fill=(65,45,95,255),outline=(18,12,28,255),width=2)
    d.rectangle((19,9,44,17),fill=(120,85,155,255))
    d.rectangle((22,11,27,15),fill=(250,195,255,255)); d.rectangle((37,11,42,15),fill=(250,195,255,255))
    d.rectangle((12,21,51,46),fill=(45,30,70,255),outline=(18,12,28,255),width=2)
    d.rectangle((18,26,45,41),fill=(100,70,140,255),outline=(200,145,235,255),width=2)
    d.rectangle((24,30,39,37),fill=(230,175,255,255))
    d.rectangle((5,23,13,43),fill=(70,48,105,255),outline=(18,12,28,255))
    d.rectangle((50,23,58,43),fill=(70,48,105,255),outline=(18,12,28,255))
    d.rectangle((17,46,29,60),fill=(38,25,58,255),outline=(18,12,28,255))
    d.rectangle((35,46,47,60),fill=(38,25,58,255),outline=(18,12,28,255))
    d.polygon([(14,4),(32,0),(50,4),(46,9),(18,9)],fill=(95,60,130,255),outline=(210,160,245,255))
    (textures/"entity").mkdir(parents=True,exist_ok=True); mob.save(textures/"entity/dream_warden.png",format="PNG",optimize=False)
    item=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(item)
    d.polygon([(16,2),(27,9),(25,23),(16,30),(7,23),(5,9)],fill=(100,65,140,255),outline=(230,185,255,255))
    d.ellipse((9,9,22,22),fill=(190,135,230,255),outline=(245,220,255,255),width=2)
    d.ellipse((13,13,18,18),fill=(255,245,255,255))
    (textures/"item").mkdir(parents=True,exist_ok=True); item.save(textures/"item/dream_feather.png",format="PNG",optimize=False)
    block=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(block)
    d.rectangle((3,3,28,28),fill=(42,28,65,255),outline=(180,120,220,255),width=2)
    d.rectangle((7,7,24,24),fill=(95,60,130,255),outline=(230,180,255,255),width=2)
    d.ellipse((11,11,20,20),fill=(230,180,255,255),outline=(255,240,255,255),width=2)
    (textures/"block").mkdir(parents=True,exist_ok=True); block.save(textures/"block/dream_anchor.png",format="PNG",optimize=False)


def draw_memory_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    mob=Image.new("RGBA",(64,64),(0,0,0,0)); d=ImageDraw.Draw(mob)
    d.rectangle((15,5,48,20),fill=(28,55,70,255),outline=(8,15,20,255),width=2)
    d.rectangle((19,9,44,17),fill=(60,105,125,255))
    d.rectangle((22,11,27,15),fill=(120,245,230,255)); d.rectangle((37,11,42,15),fill=(120,245,230,255))
    d.rectangle((12,21,51,46),fill=(20,38,48,255),outline=(8,15,20,255),width=2)
    d.rectangle((18,26,45,41),fill=(42,85,100,255),outline=(110,220,210,255),width=2)
    d.rectangle((24,30,39,37),fill=(150,255,235,255))
    d.rectangle((5,23,13,43),fill=(28,60,70,255),outline=(8,15,20,255))
    d.rectangle((50,23,58,43),fill=(28,60,70,255),outline=(8,15,20,255))
    d.rectangle((17,46,29,60),fill=(16,30,38,255),outline=(8,15,20,255))
    d.rectangle((35,46,47,60),fill=(16,30,38,255),outline=(8,15,20,255))
    for x,y in ((15,22),(46,22),(19,44),(44,44),(12,8),(49,8)): d.rectangle((x,y,x+2,y+2),fill=(120,245,230,255))
    (textures/"entity").mkdir(parents=True,exist_ok=True); mob.save(textures/"entity/memory_thief.png",format="PNG",optimize=False)
    item=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(item)
    d.polygon([(16,2),(27,9),(25,23),(16,30),(7,23),(5,9)],fill=(25,65,75,255),outline=(140,245,230,255))
    d.ellipse((9,9,22,22),fill=(70,155,160,255),outline=(205,255,245,255),width=2)
    d.ellipse((13,13,18,18),fill=(240,255,250,255))
    (textures/"item").mkdir(parents=True,exist_ok=True); item.save(textures/"item/memory_shard.png",format="PNG",optimize=False)
    block=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(block)
    d.rectangle((3,3,28,28),fill=(18,38,48,255),outline=(105,220,210,255),width=2)
    d.rectangle((7,7,24,24),fill=(40,90,100,255),outline=(185,250,235,255),width=2)
    d.ellipse((11,11,20,20),fill=(125,240,225,255),outline=(225,255,250,255),width=2)
    (textures/"block").mkdir(parents=True,exist_ok=True); block.save(textures/"block/memory_fragment.png",format="PNG",optimize=False)


def draw_batch_three_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    palette = {"storm_caller":((38,65,115,255),(90,175,245,255),(210,240,255,255)),"frozen_wraith":((55,95,125,255),(130,205,235,255),(225,250,255,255)),"spore_heart":((35,80,45,255),(95,165,65,255),(210,245,120,255)),"echo_champion":((95,35,45,255),(185,75,85,255),(255,185,145,255)),"star_sentinel":((85,65,25,255),(190,150,55,255),(255,235,135,255))}
    block_ids={"storm_caller":"storm_totem","frozen_wraith":"frozen_clock","spore_heart":"spore_pod","echo_champion":"arena_rune","star_sentinel":"star_fragment"}
    item_ids={"storm_caller":"storm_heart","frozen_wraith":"ice_hourglass","spore_heart":"spore_antidote","echo_champion":"echo_blade","star_sentinel":"star_core"}
    for mob_id,(base,accent,glow) in palette.items():
        mob=Image.new("RGBA",(64,64),(0,0,0,0)); d=ImageDraw.Draw(mob)
        d.rectangle((15,5,48,20),fill=base,outline=(10,10,18,255),width=2); d.rectangle((19,9,44,17),fill=accent)
        d.rectangle((22,11,27,15),fill=glow); d.rectangle((37,11,42,15),fill=glow)
        d.rectangle((12,21,51,46),fill=base,outline=(10,10,18,255),width=2); d.rectangle((18,26,45,41),fill=accent,outline=glow,width=2)
        d.rectangle((24,30,39,37),fill=glow); d.rectangle((5,23,13,43),fill=base,outline=(10,10,18,255)); d.rectangle((50,23,58,43),fill=base,outline=(10,10,18,255))
        d.rectangle((17,46,29,60),fill=base,outline=(10,10,18,255)); d.rectangle((35,46,47,60),fill=base,outline=(10,10,18,255))
        for x,y in ((15,22),(46,22),(19,44),(44,44),(12,8),(49,8)): d.rectangle((x,y,x+2,y+2),fill=glow)
        (textures/"entity").mkdir(parents=True,exist_ok=True); mob.save(textures/f"entity/{mob_id}.png",format="PNG",optimize=False)
        item=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(item)
        d.polygon([(16,2),(27,9),(25,23),(16,30),(7,23),(5,9)],fill=base,outline=glow); d.ellipse((9,9,22,22),fill=accent,outline=glow,width=2); d.ellipse((13,13,18,18),fill=glow)
        (textures/"item").mkdir(parents=True,exist_ok=True); item.save(textures/f"item/{item_ids[mob_id]}.png",format="PNG",optimize=False)
        block=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(block)
        d.rectangle((3,3,28,28),fill=base,outline=glow,width=2); d.rectangle((7,7,24,24),fill=accent,outline=glow,width=2); d.ellipse((11,11,20,20),fill=glow)
        (textures/"block").mkdir(parents=True,exist_ok=True); block.save(textures/f"block/{block_ids[mob_id]}.png",format="PNG",optimize=False)


def draw_batch_four_assets() -> None:
    textures=ROOT/"src/main/resources/assets/random_events/textures"
    palette={"blood_marshal":((85,20,28,255),(170,40,52,255),(255,145,115,255)),"paper_guardian":((180,170,145,255),(235,225,200,255),(255,255,235,255)),"rift_sentinel":((45,25,90,255),(110,70,190,255),(210,170,255,255)),"watcher":((20,65,75,255),(55,145,155,255),(155,255,240,255)),"toy_king":((100,55,20,255),(195,120,45,255),(255,220,110,255))}
    blocks={"blood_marshal":"blood_altar","paper_guardian":"paper_seal","rift_sentinel":"rift_anchor","watcher":"watching_eye","toy_king":"toy_chest"}
    items={"blood_marshal":"blood_sigil","paper_guardian":"paper_crown","rift_sentinel":"rift_crystal","watcher":"watching_charm","toy_king":"toy_crown"}
    for mob_id,(base,accent,glow) in palette.items():
        mob=Image.new("RGBA",(64,64),(0,0,0,0));d=ImageDraw.Draw(mob)
        d.rectangle((15,5,48,20),fill=base,outline=(10,10,18,255),width=2);d.rectangle((19,9,44,17),fill=accent)
        d.rectangle((22,11,27,15),fill=glow);d.rectangle((37,11,42,15),fill=glow)
        d.rectangle((12,21,51,46),fill=base,outline=(10,10,18,255),width=2);d.rectangle((18,26,45,41),fill=accent,outline=glow,width=2);d.rectangle((24,30,39,37),fill=glow)
        d.rectangle((5,23,13,43),fill=base,outline=(10,10,18,255));d.rectangle((50,23,58,43),fill=base,outline=(10,10,18,255));d.rectangle((17,46,29,60),fill=base,outline=(10,10,18,255));d.rectangle((35,46,47,60),fill=base,outline=(10,10,18,255))
        for x,y in ((15,22),(46,22),(19,44),(44,44),(12,8),(49,8)):d.rectangle((x,y,x+2,y+2),fill=glow)
        (textures/"entity").mkdir(parents=True,exist_ok=True);mob.save(textures/f"entity/{mob_id}.png",format="PNG",optimize=False)
        item=Image.new("RGBA",(32,32),(0,0,0,0));d=ImageDraw.Draw(item);d.polygon([(16,2),(27,9),(25,23),(16,30),(7,23),(5,9)],fill=base,outline=glow);d.ellipse((9,9,22,22),fill=accent,outline=glow,width=2);d.ellipse((13,13,18,18),fill=glow)
        (textures/"item").mkdir(parents=True,exist_ok=True);item.save(textures/f"item/{items[mob_id]}.png",format="PNG",optimize=False)
        block=Image.new("RGBA",(32,32),(0,0,0,0));d=ImageDraw.Draw(block);d.rectangle((3,3,28,28),fill=base,outline=glow,width=2);d.rectangle((7,7,24,24),fill=accent,outline=glow,width=2);d.ellipse((11,11,20,20),fill=glow)
        (textures/"block").mkdir(parents=True,exist_ok=True);block.save(textures/f"block/{blocks[mob_id]}.png",format="PNG",optimize=False)


def draw_batch_five_assets() -> None:
    textures=ROOT/"src/main/resources/assets/random_events/textures"
    palette={"mimic_overlord":((65,35,25,255),(150,95,55,255),(245,190,115,255)),"tide_leviathan":((15,65,90,255),(35,145,170,255),(130,245,245,255)),"ghost_conductor":((35,35,45,255),(100,100,120,255),(195,210,255,255)),"bone_warden":((115,105,90,255),(195,185,160,255),(255,245,210,255)),"neon_sentinel":((65,25,85,255),(170,45,190,255),(255,125,245,255))}
    blocks={"mimic_overlord":"mimic_chest","tide_leviathan":"tidal_beacon","ghost_conductor":"ghost_signal","bone_warden":"bone_root","neon_sentinel":"neon_pylon"}
    items={"mimic_overlord":"mimic_fang","tide_leviathan":"tidal_core","ghost_conductor":"ghost_ticket","bone_warden":"bone_thorn","neon_sentinel":"neon_shard"}
    for mob_id,(base,accent,glow) in palette.items():
        mob=Image.new("RGBA",(64,64),(0,0,0,0));d=ImageDraw.Draw(mob)
        d.rectangle((15,5,48,20),fill=base,outline=(10,10,18,255),width=2);d.rectangle((19,9,44,17),fill=accent);d.rectangle((22,11,27,15),fill=glow);d.rectangle((37,11,42,15),fill=glow)
        d.rectangle((12,21,51,46),fill=base,outline=(10,10,18,255),width=2);d.rectangle((18,26,45,41),fill=accent,outline=glow,width=2);d.rectangle((24,30,39,37),fill=glow)
        d.rectangle((5,23,13,43),fill=base,outline=(10,10,18,255));d.rectangle((50,23,58,43),fill=base,outline=(10,10,18,255));d.rectangle((17,46,29,60),fill=base,outline=(10,10,18,255));d.rectangle((35,46,47,60),fill=base,outline=(10,10,18,255))
        for x,y in ((15,22),(46,22),(19,44),(44,44),(12,8),(49,8)):d.rectangle((x,y,x+2,y+2),fill=glow)
        (textures/"entity").mkdir(parents=True,exist_ok=True);mob.save(textures/f"entity/{mob_id}.png",format="PNG",optimize=False)
        item=Image.new("RGBA",(32,32),(0,0,0,0));d=ImageDraw.Draw(item);d.polygon([(16,2),(27,9),(25,23),(16,30),(7,23),(5,9)],fill=base,outline=glow);d.ellipse((9,9,22,22),fill=accent,outline=glow,width=2);d.ellipse((13,13,18,18),fill=glow)
        (textures/"item").mkdir(parents=True,exist_ok=True);item.save(textures/f"item/{items[mob_id]}.png",format="PNG",optimize=False)
        block=Image.new("RGBA",(32,32),(0,0,0,0));d=ImageDraw.Draw(block);d.rectangle((3,3,28,28),fill=base,outline=glow,width=2);d.rectangle((7,7,24,24),fill=accent,outline=glow,width=2);d.ellipse((11,11,20,20),fill=glow)
        (textures/"block").mkdir(parents=True,exist_ok=True);block.save(textures/f"block/{blocks[mob_id]}.png",format="PNG",optimize=False)



def draw_batch_six_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    palette = {
        "cursed_compass_wraith": ((35, 30, 65, 255), (95, 75, 155, 255), (220, 190, 255, 255)),
        "puppet_master": ((80, 35, 30, 255), (165, 65, 55, 255), (255, 185, 125, 255)),
        "item_devourer": ((55, 45, 20, 255), (145, 105, 35, 255), (255, 225, 100, 255)),
        "elemental_avatar": ((25, 65, 75, 255), (65, 155, 160, 255), (175, 255, 225, 255)),
        "sandworm": ((105, 65, 30, 255), (190, 125, 55, 255), (255, 220, 130, 255)),
    }
    for mob_id, (base, accent, glow) in palette.items():
        mob = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(mob)
        d.rectangle((15, 5, 48, 20), fill=base, outline=(10, 8, 12, 255), width=2)
        d.rectangle((19, 9, 44, 17), fill=accent)
        d.rectangle((22, 11, 27, 15), fill=glow); d.rectangle((37, 11, 42, 15), fill=glow)
        d.rectangle((12, 21, 51, 46), fill=base, outline=(10, 8, 12, 255), width=2)
        d.rectangle((18, 26, 45, 41), fill=accent, outline=glow, width=2)
        d.rectangle((24, 30, 39, 37), fill=glow)
        d.rectangle((5, 23, 13, 43), fill=base, outline=(10, 8, 12, 255))
        d.rectangle((50, 23, 58, 43), fill=base, outline=(10, 8, 12, 255))
        d.rectangle((17, 46, 29, 60), fill=base, outline=(10, 8, 12, 255))
        d.rectangle((35, 46, 47, 60), fill=base, outline=(10, 8, 12, 255))
        for x, y in ((15, 22), (46, 22), (19, 44), (44, 44), (12, 8), (49, 8)):
            d.rectangle((x, y, x + 2, y + 2), fill=glow)
        if mob_id == "sandworm":
            mob = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(mob)
            for x, y, rx, ry, color in ((7, 27, 11, 12, base), (20, 27, 10, 11, accent), (33, 27, 10, 10, base), (45, 26, 10, 9, accent), (56, 24, 8, 8, base)):
                d.ellipse((x-rx//2, y-ry//2, x+rx//2, y+ry//2), fill=color, outline=glow, width=2)
            d.ellipse((49, 18, 54, 23), fill=glow); d.ellipse((58, 18, 62, 23), fill=glow)
            d.line((48, 34, 60, 36), fill=(20, 12, 8, 255), width=2)
        (textures / "entity").mkdir(parents=True, exist_ok=True)
        mob.save(textures / f"entity/{mob_id}.png", format="PNG", optimize=False)


def draw_batch_seven_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    palette = {
        "mad_alchemist": ((50, 35, 75, 255), (135, 85, 180, 255), (255, 190, 80, 255)),
        "lighthouse_keeper": ((35, 55, 80, 255), (85, 155, 190, 255), (230, 245, 255, 255)),
        "ant_queen": ((75, 55, 25, 255), (165, 110, 45, 255), (255, 220, 110, 255)),
        "dice_god": ((25, 25, 55, 255), (80, 90, 175, 255), (245, 235, 140, 255)),
        "phantom_orchestra": ((35, 45, 55, 255), (105, 145, 165, 255), (220, 255, 255, 255)),
    }
    item_palette = {
        "alchemist_vial": ((70, 30, 90, 255), (160, 80, 190, 255), (255, 210, 90, 255)),
        "lighthouse_lens": ((35, 65, 90, 255), (100, 170, 210, 255), (240, 255, 255, 255)),
        "ant_queen_crown": ((85, 55, 20, 255), (180, 120, 40, 255), (255, 225, 120, 255)),
        "dice_god_token": ((30, 30, 65, 255), (90, 100, 190, 255), (255, 245, 150, 255)),
        "orchestra_baton": ((30, 55, 65, 255), (100, 160, 170, 255), (235, 255, 255, 255)),
    }
    for mob_id, (base, accent, glow) in palette.items():
        mob = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(mob)
        d.rectangle((15, 5, 48, 20), fill=base, outline=(10, 8, 12, 255), width=2)
        d.rectangle((19, 9, 44, 17), fill=accent); d.rectangle((22, 11, 27, 15), fill=glow); d.rectangle((37, 11, 42, 15), fill=glow)
        d.rectangle((12, 21, 51, 46), fill=base, outline=(10, 8, 12, 255), width=2)
        d.rectangle((18, 26, 45, 41), fill=accent, outline=glow, width=2); d.rectangle((24, 30, 39, 37), fill=glow)
        d.rectangle((5, 23, 13, 43), fill=base, outline=(10, 8, 12, 255)); d.rectangle((50, 23, 58, 43), fill=base, outline=(10, 8, 12, 255))
        d.rectangle((17, 46, 29, 60), fill=base, outline=(10, 8, 12, 255)); d.rectangle((35, 46, 47, 60), fill=base, outline=(10, 8, 12, 255))
        if mob_id == "mad_alchemist":
            d.polygon([(15, 8), (32, 0), (49, 8), (44, 12), (20, 12)], fill=glow, outline=accent)
        elif mob_id == "lighthouse_keeper":
            d.rectangle((26, 1, 38, 7), fill=glow, outline=accent); d.line((32, 0, 32, 5), fill=base, width=2)
        elif mob_id == "ant_queen":
            for x in (20, 28, 36, 44): d.line((x, 21, x - 5, 13), fill=glow, width=2)
        elif mob_id == "dice_god":
            d.rectangle((21, 24, 43, 42), fill=glow, outline=accent, width=2)
            for x, y in ((26, 29), (38, 29), (32, 33), (26, 38), (38, 38)): d.ellipse((x - 1, y - 1, x + 1, y + 1), fill=base)
        elif mob_id == "phantom_orchestra":
            d.line((12, 17, 5, 7), fill=glow, width=3); d.ellipse((3, 4, 9, 10), fill=glow)
        (textures / "entity").mkdir(parents=True, exist_ok=True)
        mob.save(textures / f"entity/{mob_id}.png", format="PNG", optimize=False)
    for item_id, (base, accent, glow) in item_palette.items():
        item = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(item)
        if item_id == "alchemist_vial":
            d.rectangle((12, 2, 20, 7), fill=glow, outline=base); d.rounded_rectangle((8, 7, 24, 29), radius=4, fill=accent, outline=glow, width=2); d.rectangle((10, 18, 22, 25), fill=base)
        elif item_id == "lighthouse_lens":
            d.polygon([(16, 1), (29, 16), (16, 30), (3, 16)], fill=accent, outline=glow); d.ellipse((10, 10, 22, 22), fill=glow)
        elif item_id == "ant_queen_crown":
            d.polygon([(3, 25), (5, 8), (12, 17), (16, 3), (20, 17), (27, 8), (29, 25)], fill=accent, outline=glow); d.rectangle((4, 25, 28, 29), fill=base, outline=glow)
        elif item_id == "dice_god_token":
            d.rounded_rectangle((3, 3, 29, 29), radius=5, fill=base, outline=glow, width=2)
            for x, y in ((9, 9), (23, 9), (16, 16), (9, 23), (23, 23)): d.ellipse((x - 2, y - 2, x + 2, y + 2), fill=glow)
        else:
            d.line((6, 26, 25, 5), fill=accent, width=5); d.ellipse((19, 1, 29, 11), fill=glow, outline=base, width=2); d.rectangle((3, 24, 11, 30), fill=base, outline=glow)
        (textures / "item").mkdir(parents=True, exist_ok=True)
        item.save(textures / f"item/{item_id}.png", format="PNG", optimize=False)


def draw_batch_eight_assets() -> None:
    textures = ROOT / "src/main/resources/assets/random_events/textures"
    palette = {
        "ice_titan": ((35, 65, 95, 255), (90, 160, 205, 255), (220, 250, 255, 255)),
        "soul_lantern_keeper": ((35, 30, 55, 255), (100, 75, 145, 255), (255, 190, 85, 255)),
        "portal_stalker": ((25, 45, 75, 255), (70, 120, 190, 255), (170, 235, 255, 255)),
        "honey_warlord": ((85, 55, 20, 255), (180, 125, 35, 255), (255, 220, 95, 255)),
        "silence_herald": ((25, 25, 35, 255), (75, 80, 100, 255), (190, 210, 225, 255)),
    }
    item_palette = {
        "frost_relic": ((30, 70, 100, 255), (100, 185, 225, 255), (230, 255, 255, 255)),
        "soul_lantern": ((40, 30, 60, 255), (130, 85, 165, 255), (255, 195, 90, 255)),
        "portal_compass": ((25, 45, 75, 255), (85, 140, 200, 255), (180, 245, 255, 255)),
        "honey_warlord_badge": ((90, 55, 15, 255), (190, 130, 35, 255), (255, 225, 110, 255)),
        "silence_core": ((20, 20, 30, 255), (75, 85, 105, 255), (205, 225, 240, 255)),
    }
    for mob_id, (base, accent, glow) in palette.items():
        mob = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(mob)
        d.rectangle((15, 5, 48, 20), fill=base, outline=(8, 8, 12, 255), width=2); d.rectangle((19, 9, 44, 17), fill=accent)
        d.rectangle((12, 21, 51, 46), fill=base, outline=(8, 8, 12, 255), width=2); d.rectangle((18, 26, 45, 41), fill=accent, outline=glow, width=2)
        d.rectangle((5, 23, 13, 43), fill=base, outline=(8, 8, 12, 255)); d.rectangle((50, 23, 58, 43), fill=base, outline=(8, 8, 12, 255))
        d.rectangle((17, 46, 29, 60), fill=base, outline=(8, 8, 12, 255)); d.rectangle((35, 46, 47, 60), fill=base, outline=(8, 8, 12, 255))
        d.rectangle((22, 11, 27, 15), fill=glow); d.rectangle((37, 11, 42, 15), fill=glow)
        if mob_id == "ice_titan":
            for x in (17, 25, 33, 41, 49): d.polygon([(x, 7), (x + 3, 0), (x + 6, 7)], fill=glow, outline=accent)
        elif mob_id == "soul_lantern_keeper":
            for x in (4, 52):
                d.rectangle((x, 15, x + 7, 23), fill=accent, outline=glow, width=2); d.rectangle((x + 2, 17, x + 5, 21), fill=glow)
        elif mob_id == "portal_stalker":
            d.ellipse((18, 1, 46, 29), outline=glow, width=3); d.ellipse((23, 5, 41, 24), outline=accent, width=2)
        elif mob_id == "honey_warlord":
            d.polygon([(12, 24), (0, 13), (2, 35), (13, 38)], fill=glow, outline=accent); d.polygon([(51, 24), (63, 13), (61, 35), (50, 38)], fill=glow, outline=accent)
        elif mob_id == "silence_herald":
            d.polygon([(13, 20), (32, 30), (51, 20), (48, 50), (32, 60), (16, 50)], fill=accent, outline=glow)
        (textures / "entity").mkdir(parents=True, exist_ok=True)
        mob.save(textures / f"entity/{mob_id}.png", format="PNG", optimize=False)
    for item_id, (base, accent, glow) in item_palette.items():
        item = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(item)
        if item_id == "frost_relic":
            d.polygon([(16, 1), (28, 13), (21, 30), (11, 30), (4, 13)], fill=accent, outline=glow); d.line((16, 3, 16, 28), fill=glow, width=2)
        elif item_id == "soul_lantern":
            d.rectangle((10, 5, 22, 27), fill=accent, outline=glow, width=2); d.rectangle((13, 1, 19, 5), fill=base, outline=glow); d.rectangle((13, 11, 19, 21), fill=glow)
        elif item_id == "portal_compass":
            d.ellipse((2, 2, 30, 30), fill=base, outline=glow, width=2); d.polygon([(16, 4), (20, 17), (16, 27), (12, 17)], fill=accent, outline=glow); d.ellipse((13, 13, 19, 19), fill=glow)
        elif item_id == "honey_warlord_badge":
            for x, y in ((8, 7), (16, 4), (24, 7), (8, 17), (16, 14), (24, 17)):
                d.polygon([(x, y), (x + 4, y - 2), (x + 8, y), (x + 8, y + 7), (x + 4, y + 9), (x, y + 7)], fill=accent, outline=glow)
        else:
            d.ellipse((3, 3, 29, 29), fill=base, outline=glow, width=2); d.ellipse((9, 9, 23, 23), fill=accent); d.line((16, 1, 16, 31), fill=glow, width=1)
        (textures / "item").mkdir(parents=True, exist_ok=True)
        item.save(textures / f"item/{item_id}.png", format="PNG", optimize=False)


def main() -> None:
    OUTPUT.mkdir(parents=True, exist_ok=True)

    for event_id in EVENT_IDS:
        output_file = OUTPUT / f"{event_id}.png"
        draw_sigil(event_id, output_file)
        print(f"Generated {output_file.relative_to(ROOT)}")

    draw_clockwork_assets()
    draw_mirror_assets()
    draw_gravity_assets()
    draw_dungeon_assets()
    draw_chrono_assets()
    draw_sky_whale_assets()
    draw_shadow_market_assets()
    draw_glitch_assets()
    draw_dream_assets()
    draw_memory_assets()
    draw_batch_three_assets()
    draw_batch_four_assets()
    draw_batch_five_assets()
    draw_batch_six_assets()
    draw_batch_seven_assets()
    draw_batch_eight_assets()
    print(f"Generated {len(EVENT_IDS)} event textures plus Clockwork Titan, Mirror Self, Gravity Warden, Dungeon Sentinel, Chronophage, Sky Whale, Shadow Broker, Glitch Host, Dream Warden and Memory Thief assets.")


if __name__ == "__main__":
    main()
