#!/usr/bin/env python3
"""Generate the final ten dedicated epic guardian assets deterministically."""
from __future__ import annotations
import json
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/random_events"
GUARDIANS = {
    "forbidden_librarian": ((42, 24, 58, 255), (125, 78, 155, 255), (238, 195, 255, 255)),
    "mech_pilot": ((35, 48, 62, 255), (105, 135, 155, 255), (255, 175, 65, 255)),
    "wish_wraith": ((25, 55, 65, 255), (75, 155, 145, 255), (195, 255, 215, 255)),
    "shapeshifter": ((45, 28, 62, 255), (145, 75, 155, 255), (255, 115, 190, 255)),
    "sky_pirate_captain": ((48, 35, 22, 255), (145, 95, 48, 255), (255, 210, 105, 255)),
    "crystal_guardian": ((25, 65, 85, 255), (75, 165, 190, 255), (190, 255, 255, 255)),
    "nightmare_stalker": ((18, 18, 35, 255), (65, 60, 105, 255), (190, 80, 255, 255)),
    "ancient_ent": ((30, 55, 32, 255), (95, 125, 55, 255), (190, 225, 105, 255)),
    "world_eater": ((48, 18, 22, 255), (135, 42, 48, 255), (255, 100, 70, 255)),
    "architect": ((35, 45, 55, 255), (105, 125, 145, 255), (225, 235, 255, 255)),
}
REWARDS = {
    "forbidden_tome": (70, 38, 100, 255), "mech_core": (255, 170, 55, 255),
    "wish_coin": (90, 210, 180, 255), "shapeshifter_essence": (205, 90, 220, 255),
    "sky_pirate_compass": (235, 180, 70, 255), "crystal_heart": (100, 220, 245, 255),
    "nightmare_essence": (130, 75, 210, 255), "ent_seed": (125, 175, 75, 255),
    "world_eater_core": (225, 65, 55, 255), "architect_seal": (160, 185, 210, 255),
}

def write_json(path: Path, value: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, separators=(",", ":")) + "\\n", encoding="utf-8")

def main() -> None:
    for index, (mob_id, (base, accent, glow)) in enumerate(GUARDIANS.items()):
        image = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        d = ImageDraw.Draw(image)
        d.rectangle((15, 5, 48, 20), fill=base, outline=(8, 8, 12, 255), width=2)
        d.rectangle((20, 10, 44, 16), fill=accent)
        d.rectangle((12, 21, 51, 46), fill=base, outline=glow, width=2)
        d.rectangle((19, 26, 45, 41), fill=accent, outline=glow, width=2)
        d.rectangle((5, 23, 13, 43), fill=base, outline=glow)
        d.rectangle((50, 23, 58, 43), fill=base, outline=glow)
        d.rectangle((17, 46, 29, 61), fill=base, outline=glow)
        d.rectangle((35, 46, 47, 61), fill=base, outline=glow)
        d.rectangle((22, 11, 27, 15), fill=glow)
        d.rectangle((37, 11, 42, 15), fill=glow)
        if index % 4 == 0:
            d.polygon([(10, 17), (18, 0), (26, 17), (38, 0), (54, 17)], fill=glow, outline=accent)
        elif index % 4 == 1:
            d.rectangle((23, 28, 41, 38), fill=glow, outline=base, width=2)
            d.line((32, 22, 32, 7), fill=glow, width=3)
        elif index % 4 == 2:
            d.polygon([(12, 43), (18, 56), (25, 46), (32, 62), (40, 46), (48, 56), (52, 43)], fill=accent, outline=glow)
        else:
            d.ellipse((17, 2, 47, 31), outline=glow, width=3)
            d.line((21, 8, 43, 25), fill=accent, width=3)
        (ROOT / "textures/entity").mkdir(parents=True, exist_ok=True)
        image.save(ROOT / f"textures/entity/{mob_id}.png", format="PNG", optimize=False)

        bones = [
            {"name":"root","pivot":[0,0,0]},
            {"name":"body","parent":"root","pivot":[0,12,0],"cubes":[
                {"origin":[-6,5,-4],"size":[12,15,8],"uv":[0,18]},
                {"origin":[-8,9,-5],"size":[16,8,10],"uv":[0,42]}]},
            {"name":"head","parent":"body","pivot":[0,23,0],"cubes":[
                {"origin":[-5,20,-4],"size":[10,8,8],"uv":[0,0]},
                {"origin":[-3,27,-3],"size":[6,3,6],"uv":[36,0]}]},
            {"name":"left_arm","parent":"body","pivot":[-6,17,0],"cubes":[{"origin":[-10,9,-3],"size":[5,14,6],"uv":[36,18]}]},
            {"name":"right_arm","parent":"body","pivot":[6,17,0],"cubes":[{"origin":[5,9,-3],"size":[5,14,6],"uv":[36,18]}]},
            {"name":"left_leg","parent":"root","pivot":[-3,9,0],"cubes":[{"origin":[-5,0,-3],"size":[5,10,6],"uv":[0,42]}]},
            {"name":"right_leg","parent":"root","pivot":[3,9,0],"cubes":[{"origin":[1,0,-3],"size":[5,10,6],"uv":[22,42]}]},
            {"name":"crest","parent":"head","pivot":[0,26,0],"cubes":[{"origin":[-7,25,-5],"size":[14,3,10],"uv":[40,0]}]}
        ]
        geo={"format_version":"1.12.0","minecraft:geometry":[{"description":{
            "identifier":f"geometry.{mob_id}","texture_width":64,"texture_height":64,
            "visible_bounds_width":4,"visible_bounds_height":4,"visible_bounds_offset":[0,1.5,0]},
            "bones":bones}]}
        write_json(ROOT / f"geo/entity/{mob_id}.geo.json", geo)
        anim={"format_version":"1.8.0","animations":{
            f"animation.{mob_id}.idle":{"loop":True,"animation_length":2,"bones":{"body":{"rotation":{"0.0":[0,0,0],"1.0":[2,0,0],"2.0":[0,0,0]}}}},
            f"animation.{mob_id}.walk":{"loop":True,"animation_length":1,"bones":{
                "left_leg":{"rotation":{"0.0":[28,0,0],"0.5":[-28,0,0],"1.0":[28,0,0]}},
                "right_leg":{"rotation":{"0.0":[-28,0,0],"0.5":[28,0,0],"1.0":[-28,0,0]}}}},
            f"animation.{mob_id}.attack":{"animation_length":0.65,"bones":{
                "body":{"rotation":{"0.0":[0,0,0],"0.25":[-18,0,0],"0.65":[0,0,0]}},
                "right_arm":{"rotation":{"0.0":[0,0,0],"0.25":[-100,0,0],"0.65":[0,0,0]}}}},
            f"animation.{mob_id}.phase_change":{"animation_length":1.4,"bones":{
                "crest":{"rotation":{"0.0":[0,0,0],"0.35":[0,0,22],"0.7":[0,0,-22],"1.4":[0,0,0]}}}}
        }}
        write_json(ROOT / f"animations/entity/{mob_id}.animation.json", anim)

    for item_id, color in REWARDS.items():
        icon=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(icon)
        d.rounded_rectangle((4,4,28,28),radius=5,fill=color,outline=(245,245,255,255),width=2)
        d.ellipse((10,10,22,22),fill=(20,20,28,255),outline=(255,255,255,255))
        d.line((16,6,16,26),fill=(255,255,255,210),width=1)
        (ROOT/"textures/item").mkdir(parents=True,exist_ok=True)
        icon.save(ROOT/f"textures/item/{item_id}.png",format="PNG",optimize=False)
        write_json(ROOT/f"models/item/{item_id}.json",{"parent":"minecraft:item/generated","textures":{"layer0":f"random_events:item/{item_id}"}})

if __name__ == "__main__":
    main()
