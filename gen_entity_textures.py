#!/usr/bin/env python3
"""Texturas de personajes (64x64) para el modelo TubbyModel: cabeza grande, orejas, pantalla en la panza."""
import os, random
from PIL import Image
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/slendytubbies/textures/entity')
os.makedirs(OUT, exist_ok=True)

def hx(h): return tuple(int(h[i:i+2], 16) for i in (1, 3, 5)) + (255,)
def shade(c, d): return tuple(max(0, min(255, v + d)) for v in c[:3]) + (255,)
def fill(img, x, y, w, h, c, noise=9, seed=0):
    rnd = random.Random(x * 131 + y * 7 + w + seed)
    for i in range(w):
        for j in range(h):
            d = rnd.choice([-noise, 0, 0, noise]) if noise else 0
            img.putpixel((x + i, y + j), shade(c, d))
def box(img, u, v, w, h, d, top, bottom, side, front, back):
    fill(img, u + d, v, w, d, top); fill(img, u + d + w, v, w, d, bottom)
    fill(img, u, v + d, d, h, side); fill(img, u + d, v + d, w, h, front)
    fill(img, u + d + w, v + d, d, h, side); fill(img, u + 2 * d + w, v + d, w, h, back)
def px(img, x, y, c): img.putpixel((x, y), c)

BLACK = hx('#101010'); WHITE = hx('#F4F4F4'); RED = hx('#C01818')

def entity_tex(name, body, skin, ear, screen, face='happy', glitch=False, eye=None, tall=False):
    img = Image.new('RGBA', (64, 96 if tall else 64), (0, 0, 0, 0))
    dark = shade(body, -18); light = shade(body, 10)
    box(img, 0, 0, 10, 9, 9, skin, shade(skin, -25), skin, skin, skin)       # cabeza 10x9x9, frente en (9,9)
    ex = eye or BLACK
    X, Y = 9, 9
    if face == 'happy':
        for x in (2, 7):
            px(img, X + x, Y + 2, ex); px(img, X + x, Y + 3, ex)
        for x in range(3, 7): px(img, X + x, Y + 6, BLACK)
        px(img, X + 2, Y + 5, BLACK); px(img, X + 7, Y + 5, BLACK)
    else:   # slendy: cuencas vacias, boca abierta gritando
        for x in (2, 3, 6, 7):
            for y in (2, 3, 4): px(img, X + x, Y + y, ex if face == 'redeyes' else BLACK)
        for x in range(3, 7):
            for y in (5, 6, 7, 8): px(img, X + x, Y + y, BLACK)
        px(img, X + 4, Y + 6, WHITE); px(img, X + 5, Y + 6, WHITE)
        px(img, X + 2, Y + 5, RED); px(img, X + 7, Y + 5, RED); px(img, X + 3, Y + 8, RED)
    box(img, 0, 18, 9, 11, 5, light, dark, body, body, shade(body, -8))     # cuerpo 9x11x5
    box(img, 32, 18, 6, 4, 1, screen, screen, screen, screen, screen)       # pantalla 6x4x1
    for u in (40, 52):
        box(img, u, 0, 3, 9, 3, body, body, body, body, body)               # brazos
        fill(img, u, 3 + 7, 12, 2, skin)                                    # manos
    for u in (0, 16):
        box(img, u, 34, 4, 6, 4, dark, dark, dark, dark, dark)              # piernas
        fill(img, u + 4, 34 + 4 + 4, 8, 2, dark)
    fill(img, 46, 18, 6, 5, ear)                                            # orejas
    fill(img, 32, 24, 16, 16, body)                                         # antena (color solido)
    fill(img, 52, 24, 12, 10, BLACK, 0)                                      # boca animada (52,24)
    fill(img, 0, 46, 64, 18, shade(body, -6), 7)                            # gorro de tela (0,46)
    for gx in range(0, 64, 4): px(img, gx, 46, shade(body, -30))             # costura del gorro
    if face != 'happy':
        rnd = random.Random(5)
        for _ in range(8): px(img, 33 + rnd.randint(0, 5), 19 + rnd.randint(0, 3), RED)
    if glitch:
        rnd = random.Random(9)
        for _ in range(60):
            x = rnd.randint(0, 36); y = rnd.randint(9, 17) if rnd.random() < .6 else rnd.randint(20, 28)
            if img.getpixel((x, y))[3]: fill(img, x, y, rnd.randint(2, 4), 1, BLACK, 0)
    if tall:   # bata de cientifico (0,64), bolsillos (0,88), montura de lentes (16,88)
        coat = hx('#F7F7F5')
        fill(img, 0, 64, 40, 24, coat, 5)
        for gx in range(0, 40, 5): px(img, gx, 64, shade(coat, -22))
        fill(img, 0, 88, 8, 8, hx('#C9CBD0'), 5)
        fill(img, 16, 88, 24, 8, hx('#C9A227'), 4)
    img.save(f'{OUT}/{name}.png')

SK = hx('#EEDDB0'); EAR = hx('#D9B98A'); SCR = hx('#BDBDBD')
GS = hx('#9A9AA6'); DS = hx('#262626')
entity_tex('tinky_winky', hx('#7B2FBE'), SK, EAR, SCR)
entity_tex('dipsy',       hx('#4EE63A'), SK, EAR, SCR)
entity_tex('laa_laa',     hx('#F2C500'), SK, EAR, SCR)
entity_tex('po',          hx('#E02020'), SK, EAR, SCR)
entity_tex('white_tubbie', hx('#DDE0E6'), SK, EAR, SCR, tall=True)
print('texturas amigables ok')
