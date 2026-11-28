#!/usr/bin/env python3
"""
Generate all pixel-art PNG assets for ECHO 2.0.
Requires: Pillow (pip install Pillow)
Output: assets/sprites, assets/tilesets, assets/ui, assets/artwork
"""
from PIL import Image, ImageDraw
import os, math, random

random.seed(9)
OUT = "assets"
DIRS = ["sprites", "tilesets", "ui", "artwork", "effects", "audio"]
for d in DIRS:
    os.makedirs(os.path.join(OUT, d), exist_ok=True)

# Palette (ECHO 2.0)
PAL = {
    "dark": (5, 7, 13), "shadow": (16, 23, 34), "metal": (38, 51, 65),
    "echo": (99, 245, 230), "tech": (45, 140, 255), "danger": (255, 53, 77),
    "energy": (181, 108, 255), "industrial": (229, 174, 86), "veg": (64, 94, 76),
    "text": (220, 229, 240),
}

def px(draw, x, y, c): draw.point((x, y), fill=c)

def shaded_rect(draw, x0, y0, x1, y1, base, light, dark):
    draw.rectangle([x0, y0, x1, y1], fill=base)
    draw.line([(x0, y1), (x1, y1), (x1, y0)], fill=dark)
    draw.line([(x0, y0), (x1, y0), (x0, y1)], fill=light)

# ---------- Protagonist 32x32 (4 directions, frames) ----------
def gen_player():
    for dir_name, dx in [("down",0),("up",0),("left",-1),("right",1)]:
        for frame in range(4):
            img = Image.new("RGBA",(32,32),(0,0,0,0))
            d = ImageDraw.Draw(img)
            bob = [0,1,0,-1][frame]
            # body
            shaded_rect(d, 8, 10+bob, 24, 26+bob, PAL["metal"], (70,90,110), (20,28,38))
            # head/mask
            d.ellipse([11,4+bob,21,14+bob], fill=(30,38,48), outline=(90,110,130))
            d.rectangle([13,9+bob,19,13+bob], fill=PAL["tech"])  # visor glow
            # backpack
            d.rectangle([5,12+bob,9,22+bob], fill=(28,36,46), outline=(60,80,100))
            px(d,7,14+bob,PAL["echo"])
            # legs animate
            off = [0,2,0,-2][frame]
            d.rectangle([10,26+bob,14,30+bob+ (off if dx==0 else 0)], fill=(24,32,42))
            d.rectangle([18,26+bob,22,30+bob- (off if dx==0 else 0)], fill=(24,32,42))
            # arms
            d.rectangle([5,14+bob,9,20+bob], fill=(30,40,52))
            d.rectangle([23,14+bob,27,20+bob], fill=(30,40,52))
            img.save(f"{OUT}/sprites/player_{dir_name}_{frame}.png")

# ---------- Enemies ----------
def gen_enemy_listener():
    for f in range(2):
        img=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(img)
        d.ellipse([6,6,26,26], fill=(28,20,30), outline=(120,60,140))
        d.ellipse([10,10,22,22], fill=(50,30,60))
        for i in range(4): px(d, 12+i*3, 16+(f%2), PAL["danger"])
        img.save(f"{OUT}/sprites/enemy_listener_{f}.png")

def gen_enemy_stalker():
    img=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(img)
    d.polygon([(16,2),(28,28),(4,28)], fill=(20,26,34), outline=(60,80,100))
    px(d,16,14,PAL["danger"]); px(d,14,18,PAL["danger"])
    img.save(f"{OUT}/sprites/enemy_stalker.png")

def gen_enemy_resonant():
    img=Image.new("RGBA",(64,64),(0,0,0,0)); d=ImageDraw.Draw(img)
    for r in range(8,30,4): d.ellipse([32-r,32-r,32+r,32+r], outline=PAL["energy"])
    d.ellipse([24,24,40,40], fill=(40,20,60), outline=PAL["echo"])
    img.save(f"{OUT}/sprites/enemy_resonant.png")

# ---------- Tiles 16x16 ----------
def gen_tiles():
    # metal floor worn
    img=Image.new("RGBA",(16,16),PAL["metal"]); d=ImageDraw.Draw(img)
    for _ in range(20): px(d, random.randint(0,15), random.randint(0,15), (55,70,85))
    for _ in range(8): px(d, random.randint(0,15), random.randint(0,15), (25,32,40))
    d.line([(0,15),(15,15)], fill=(15,20,28)); img.save(f"{OUT}/tilesets/floor_metal.png")
    # cracked wall with pipes
    img=Image.new("RGBA",(16,16),(30,38,48)); d=ImageDraw.Draw(img)
    d.line([(2,0),(5,6),(3,10),(7,16)], fill=(12,16,22), width=1)
    d.line([(0,4),(16,4)], fill=(60,75,90)); d.line([(0,12),(16,12)], fill=(60,75,90))
    for x in (4,12): d.rectangle([x-1,3,x+1,5], fill=(80,95,110))
    img.save(f"{OUT}/tilesets/wall_cracked.png")
    # industrial door
    img=Image.new("RGBA",(16,16),(40,50,60)); d=ImageDraw.Draw(img)
    d.rectangle([2,1,13,15], outline=(90,110,130)); d.line([(8,1),(8,15)], fill=(20,26,34))
    px(d,7,8,PAL["danger"]); img.save(f"{OUT}/tilesets/door_industrial.png")
    # water puddle
    img=Image.new("RGBA",(16,16),(0,0,0,0)); d=ImageDraw.Draw(img)
    d.ellipse([1,6,15,14], fill=(20,40,60,180), outline=(40,80,110,200))
    d.line([(4,9),(12,9)], fill=(60,120,160,150)); img.save(f"{OUT}/tilesets/water_puddle.png")
    # vegetation/fungus
    img=Image.new("RGBA",(16,16),(0,0,0,0)); d=ImageDraw.Draw(img)
    for x in range(2,15,3):
        d.line([(x,15),(x-2,6)], fill=PAL["veg"])
        px(d,x-2,5,PAL["echo"])
    img.save(f"{OUT}/tilesets/vegetation.png")

# ---------- Props ----------
def gen_props():
    # hospital bed
    img=Image.new("RGBA",(32,16),(0,0,0,0)); d=ImageDraw.Draw(img)
    d.rectangle([2,4,30,10], fill=(60,70,80), outline=(100,120,140))
    d.line([(4,10),(4,15)], fill=(80,90,100)); d.line([(28,10),(28,15)], fill=(80,90,100))
    d.rectangle([6,2,12,5], fill=(200,210,220)); img.save(f"{OUT}/sprites/prop_bed.png")
    # generator
    img=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(img)
    shaded_rect(d,4,6,28,28,(50,60,70),(90,110,130),(25,30,38))
    d.ellipse([10,10,22,22], outline=PAL["industrial"])
    px(d,16,16,PAL["energy"]); img.save(f"{OUT}/sprites/prop_generator.png")
    # monitor
    img=Image.new("RGBA",(16,16),(0,0,0,0)); d=ImageDraw.Draw(img)
    d.rectangle([2,2,14,11], fill=(20,28,36), outline=(70,90,110))
    d.rectangle([4,4,12,9], fill=(10,30,40)); px(d,6,6,PAL["echo"]); px(d,10,7,PAL["tech"])
    d.line([(8,11),(8,15)], fill=(60,70,80)); img.save(f"{OUT}/sprites/prop_monitor.png")
    # crate
    img=Image.new("RGBA",(16,16),(0,0,0,0)); d=ImageDraw.Draw(img)
    shaded_rect(d,1,3,15,15,(70,55,35),(110,90,60),(40,30,18))
    d.line([(1,3),(15,15)], fill=(40,30,18)); d.line([(15,3),(1,15)], fill=(40,30,18))
    img.save(f"{OUT}/tilesets/crate.png")

# ---------- UI / icons / logo ----------
def gen_ui():
    # heart icon
    img=Image.new("RGBA",(16,16),(0,0,0,0)); d=ImageDraw.Draw(img)
    d.polygon([(8,14),(2,8),(2,4),(5,2),(8,5),(11,2),(14,4),(14,8)], fill=PAL["danger"])
    img.save(f"{OUT}/ui/icon_health.png")
    # battery
    img=Image.new("RGBA",(16,16),(0,0,0,0)); d=ImageDraw.Draw(img)
    d.rectangle([3,4,13,12], outline=PAL["echo"]); d.rectangle([5,6,11,10], fill=PAL["tech"])
    img.save(f"{OUT}/ui/icon_battery.png")
    # logo 128x32
    img=Image.new("RGBA",(128,32),(0,0,0,0)); d=ImageDraw.Draw(img)
    # stylized ECHO letters using pixels
    font = {
      'E': ["111","100","110","100","111"],
      'C': ["111","100","100","100","111"],
      'H': ["101","101","111","101","101"],
      'O': ["111","101","101","101","111"],
    }
    x=8
    for ch in "ECHO":
        rows=font[ch]
        for ry,row in enumerate(rows):
            for rx,c in enumerate(row):
                if c=='1': d.rectangle([x+rx*3,6+ry*3,x+rx*3+2,6+ry*3+2], fill=PAL["echo"])
        x+=14
    img.save(f"{OUT}/ui/logo_echo.png")

# ---------- Banner / cover concept ----------
def gen_banner():
    img=Image.new("RGBA",(320,180),PAL["dark"]); d=ImageDraw.Draw(img)
    # corridor perspective
    for i in range(8):
        c = (10+i*3, 14+i*4, 20+i*5)
        d.rectangle([i*8, i*4, 320-i*8, 180-i*4], outline=c)
    # pulse
    d.ellipse([120,60,200,140], outline=PAL["echo"])
    d.ellipse([140,80,180,120], fill=(99,245,230,40))
    # silhouette
    d.polygon([(250,40),(270,140),(230,140)], fill=(10,12,18))
    img.save(f"{OUT}/artwork/banner.png")
    # cover
    img2=Image.new("RGBA",(320,180),PAL["dark"]); d2=ImageDraw.Draw(img2)
    shaded_rect(d2, 140,60,180,140, PAL["metal"], (70,90,110),(20,28,38))
    d2.ellipse([150,50,170,70], fill=(30,38,48), outline=(90,110,130))
    d2.ellipse([60,40,260,160], outline=PAL["echo"])
    d2.polygon([(20,30),(40,150),(0,150)], fill=(8,10,16))
    img2.save(f"{OUT}/artwork/cover.png")

# ---------- Effects ----------
def gen_fx():
    for i,r in enumerate([4,8,12,16]):
        img=Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(img)
        d.ellipse([16-r,16-r,16+r,16+r], outline=(99,245,230, 200-i*40))
        img.save(f"{OUT}/effects/pulse_{i}.png")

if __name__ == "__main__":
    gen_player(); gen_enemy_listener(); gen_enemy_stalker(); gen_enemy_resonant()
    gen_tiles(); gen_props(); gen_ui(); gen_banner(); gen_fx()
    print("Assets generated under", OUT)