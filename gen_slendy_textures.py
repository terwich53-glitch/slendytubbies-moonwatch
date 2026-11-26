#!/usr/bin/env python3
"""Texturas 128x128 (+ capa que brilla en la oscuridad) de los Slendytubbies para SlendyModel."""
import os, random
from PIL import Image
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/slendytubbies/textures/entity')

def hx(h, a=255): return tuple(int(h[i:i+2], 16) for i in (1, 3, 5)) + (a,)
def sh(c, d): return tuple(max(0, min(255, v + d)) for v in c[:3]) + (c[3] if len(c) > 3 else 255,)
BLOOD = hx('#7A0C0C'); DBLOOD = hx('#3E0606'); BONE = hx('#D6CFB6'); DARK = hx('#0C0C0C'); VEIN = hx('#3A3F58')

class Tex:
    def __init__(self, seed):
        self.img = Image.new('RGBA', (128, 128), (0, 0, 0, 0)); self.glow = Image.new('RGBA', (128, 128), (0, 0, 0, 0))
        self.rnd = random.Random(seed)
    def put(self, x, y, c):
        if 0 <= x < 128 and 0 <= y < 128: self.img.putpixel((x, y), c)
    def g(self, x, y, c):
        if 0 <= x < 128 and 0 <= y < 128: self.glow.putpixel((x, y), c)
    def rect(self, x, y, w, h, c, noise=8):
        for i in range(w):
            for j in range(h):
                d = self.rnd.choice([-noise, 0, 0, noise]) if noise else 0
                self.put(x + i, y + j, sh(c, d))
    def box(self, u, v, w, h, d, c, noise=8, tops=None):
        self.rect(u + d, v, w, d, tops or c, noise); self.rect(u + d + w, v, w, d, sh(c, -20), noise)
        self.rect(u, v + d, d, h, c, noise); self.rect(u + d, v + d, w, h, c, noise)
        self.rect(u + d + w, v + d, d, h, c, noise); self.rect(u + 2 * d + w, v + d, w, h, c, noise)
    def veins(self, x, y, w, h, col, n):
        for _ in range(n):
            px_, py_ = x + self.rnd.randrange(w), y + self.rnd.randrange(h)
            for _ in range(self.rnd.randint(3, 7)):
                self.put(px_, py_, col)
                px_ = max(x, min(x + w - 1, px_ + self.rnd.choice([-1, 0, 1]))); py_ = max(y, min(y + h - 1, py_ + self.rnd.choice([0, 1, 1])))
    def blotch(self, x, y, w, h, col, n):
        for _ in range(n):
            self.put(x + self.rnd.randrange(w), y + self.rnd.randrange(h), col)

def make(name, skin, suit, glowc, eyes, po2=False, seed=1):
    t = Tex(seed); r = t.rnd
    vein = hx('#8A1010') if po2 else VEIN
    # ---------------- craneo (0,0) 7x5x7 ----------------
    t.box(0, 0, 7, 5, 7, skin, 7)
    for (x, y, w, h) in [(7, 0, 7, 7), (0, 7, 7, 5), (7, 7, 7, 5), (14, 7, 7, 5), (21, 7, 7, 5)]:
        t.veins(x, y, w, h, vein, 3); t.blotch(x, y, w, h, sh(skin, -35), 5)
    t.blotch(14, 0, 7, 7, DBLOOD, 3)
    for k in range(5): t.put(21 + (k % 2) * 3 + 1, 7 + k, DARK)           # sutura/costura en la nuca
    for k in range(4): t.put(0 + k + 1, 10 - (k % 2), DARK)               # costura lateral
    X, Y = 7, 7                                                            # frente del craneo 7x5
    for (ex, ey, ew, eh) in eyes:                                          # cuencas negras
        for i in range(ew):
            for j in range(eh): t.put(X + ex + i, Y + ey + j, DARK)
        cx, cy = X + ex + ew // 2, Y + ey + eh // 2
        t.g(cx, cy, glowc); t.put(cx, cy, glowc)
        if ew * eh >= 6: t.g(cx - 1, cy, sh(glowc, -90)); t.g(cx + 1, cy, sh(glowc, -90))
        for j in range(ey + eh, 5):                                        # lagrimas de sangre
            if r.random() < .85: t.put(X + ex + r.randrange(ew), Y + j, BLOOD)
    # ---------------- mandibula (0,12) 6x?x6 ----------------
    jh = 4 if name.startswith('slendy_po') else 3
    t.box(0, 12, 6, jh, 6, sh(skin, -12), 7)
    JX, JY = 6, 12 + 6
    for x in range(6):                                                     # dientes inferiores en la frente de la mandibula
        t.put(JX + x, JY, BONE if x % 2 == 0 else DBLOOD)
        if x % 2 == 0: t.put(JX + x, JY + 1, sh(BONE, -30))
        else: t.put(JX + x, JY + 1, BLOOD)
    for j in range(2, jh): t.blotch(JX, JY + j, 6, 1, BLOOD, 4)
    t.rect(28, 0, 24, 6 + jh, hx('#220505'), 6)                            # interior de la boca (28,0)
    t.blotch(28, 0, 24, 6 + jh, hx('#6A1A2A'), 25)
    for _ in range(10): t.g(28 + r.randrange(24), r.randrange(6 + jh), hx('#C01818', 150))   # brasas dentro de la boca
    # ---------------- torso (0,24) 6x13x4 ----------------
    t.box(0, 24, 6, 13, 4, skin, 7, tops=skin)
    t.rect(4, 28 + 10, 6, 3, suit, 6); t.rect(0, 28 + 10, 4, 3, suit, 6); t.rect(10, 28 + 10, 4, 3, suit, 6); t.rect(14, 28 + 10, 6, 3, suit, 6)
    t.rect(10, 24, 6, 4, suit, 6)
    for rr in (1, 3, 5):                                                   # costillas
        for x in (0, 1, 3, 4, 5): t.put(4 + x, 28 + rr, BONE); t.put(4 + x, 28 + rr + 1, sh(skin, -60))
        for x in range(4): t.put(0 + x, 28 + rr, BONE); t.put(10 + x, 28 + rr, BONE)
    for k in range(0, 10, 2): t.put(16, 28 + k, BONE); t.put(17, 28 + k + 1, DARK)   # columna en la espalda
    t.veins(4, 28, 6, 10, vein, 4); t.blotch(4, 28, 6, 13, BLOOD, 8); t.blotch(14, 28, 6, 13, BLOOD, 8)
    # ---------------- pantalla rota (22,24) 4x4x1: frente en (23,25) ----------------
    t.rect(22, 24, 10, 5, DARK, 0)
    for i in range(4):
        for j in range(4):
            v = r.randrange(30, 235); c = (v, v, v, 255); t.put(23 + i, 25 + j, c)
            if v > 190: t.g(23 + i, 25 + j, (255, 255, 255, 255))
    for k in range(4):
        t.put(23 + k, 25 + k, hx('#B01010')); t.g(23 + k, 25 + k, hx('#FF2020'))
    # ---------------- brazos (34,24) y (44,24) 2x16x2 ----------------
    for au in (34, 44):
        t.box(au, 24, 2, 16, 2, skin, 6)
        t.rect(au, 26, 8, 6, suit, 6); t.rect(au, 24, 8, 2, suit, 6)       # manga rasgada
        for k in range(8): 
            if r.random() < .5: t.put(au + r.randrange(8), 26 + r.randrange(6), skin)
        t.veins(au, 32, 8, 10, vein, 4)
        t.rect(au, 26 + 12, 8, 4, sh(BLOOD, 6), 8)                         # muñecas ensangrentadas
    t.rect(54, 24, 8, 8, DARK, 4); t.blotch(54, 24, 8, 8, BONE, 6)         # dedos/garras
    # ---------------- piernas (0,44) y (14,44) 3x14x3 ----------------
    for lu in (0, 14):
        t.box(lu, 44, 3, 14, 3, skin, 6)
        t.rect(lu, 47, 12, 7, suit, 6)
        t.veins(lu, 54, 12, 7, vein, 3); t.rect(lu, 47 + 12, 12, 2, DARK, 3)
        t.blotch(lu, 47, 12, 14, BLOOD, 6)
    # ---------------- gorro roto (0,64) 34x16, antena (36,64) 28x16, dientes, picos, cables ----------------
    t.rect(0, 64, 34, 16, suit, 8)
    for _ in range(90): t.put(r.randrange(34), 64 + r.randrange(16), (0, 0, 0, 0))      # agujeros
    t.blotch(0, 64, 34, 16, DBLOOD, 40)
    t.rect(36, 64, 28, 16, sh(suit, 16), 6)
    t.rect(0, 82, 8, 8, BONE, 8); t.rect(10, 82, 24, 16, hx('#1A1414'), 6); t.blotch(10, 82, 24, 16, BONE, 20)
    t.rect(36, 82, 16, 16, DBLOOD, 5)
    if po2:
        for _ in range(60): t.g(r.randrange(0, 28), r.randrange(0, 12), hx('#FF2010', 220))   # grietas que brillan
        for k in range(14): t.g(4 + (k % 6), 28 + k, hx('#FF2010', 200))
    t.img.save(f'{OUT}/{name}.png'); t.glow.save(f'{OUT}/{name}_glow.png')

SK = {'tinky': hx('#A6A89A'), 'dipsy': hx('#98A88C'), 'laalaa': hx('#B2AA82'), 'po': hx('#A98E8E')}
make('slendy_tinky', SK['tinky'], hx('#4A2870'), hx('#EAEAFF'), [(1, 1, 2, 3), (4, 1, 2, 3)], seed=1)
make('slendy_dipsy', SK['dipsy'], hx('#2E5A2A'), hx('#80FF60'), [(1, 2, 2, 2), (4, 2, 2, 2), (3, 0, 1, 1)], seed=2)
make('slendy_laa_laa', SK['laalaa'], hx('#6E6218'), hx('#FFE45A'), [(1, 1, 5, 3)], seed=3)
make('slendy_po', SK['po'], hx('#721818'), hx('#FF3030'), [(0, 1, 1, 1), (2, 0, 2, 1), (5, 1, 2, 2), (1, 3, 2, 1), (4, 3, 1, 1), (3, 2, 1, 1)], seed=4)
make('slendy_po_phase2', hx('#3A3434'), hx('#1C0808'), hx('#FF2020'), [(0, 0, 2, 2), (5, 0, 2, 2), (2, 2, 3, 2), (0, 3, 1, 1), (6, 3, 1, 1)], po2=True, seed=5)
print('texturas slendy ok')
