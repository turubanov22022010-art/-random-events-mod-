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


def main() -> None:
    OUTPUT.mkdir(parents=True, exist_ok=True)

    for event_id in EVENT_IDS:
        output_file = OUTPUT / f"{event_id}.png"
        draw_sigil(event_id, output_file)
        print(f"Generated {output_file.relative_to(ROOT)}")

    print(f"Generated {len(EVENT_IDS)} event textures in {OUTPUT}")


if __name__ == "__main__":
    main()
