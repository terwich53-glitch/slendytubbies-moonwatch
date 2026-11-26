#!/usr/bin/env python3
"""Motosierra 3D: genera textura 64x64, modelo JSON (elementos) y una vista previa."""
import json, math, os, random, sys
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
A = HERE + '/../src/main/resources/assets/slendytubbies'
sys.path.insert(0, HERE)

def hx(h): return tuple(int(h[i:i+2], 16) for i in (1, 3, 5)) + (255,)
def sh(c, d): return tuple(max(0, min(255, v + d)) for v in c[:3]) + (255,)
rnd = random.Random(7)
img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
def fill(x, y, w, h, c, n=7):
    for i in range(w):
        for j in range(h): img.putpixel((x + i, y + j), sh(c, rnd.choice([-n, 0, 0, n])))
def px(x, y, c): img.putpixel((x, y), c)
BLOOD, DBLOOD, DARK = hx('#7A0C0C'), hx('#3E0606'), hx('#101012')
def splat(x, y, w, h, n, c=BLOOD):
    for _ in range(n): px(x + rnd.randrange(w), y + rnd.randrange(h), c)
def streak(x, y, h, c=BLOOD):
    for j in range(h): px(x, y + j, c if j < h - 1 else DBLOOD)

def paint(shift):
    global img
    rnd.seed(7)
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    # A naranja liso
    fill(0, 0, 16, 16, hx('#E8731A')); splat(0, 0, 16, 16, 10, hx('#C85A10')); splat(0, 0, 16, 16, 4, hx('#F59A4A'))
    for _ in range(5): x = rnd.randrange(12); px(x, rnd.randrange(16), sh(hx('#E8731A'), -50)); px(x + 1, rnd.randrange(16), sh(hx('#E8731A'), -50))
    splat(0, 0, 16, 16, 6, BLOOD)
    # B goma negra con estrias
    fill(16, 0, 16, 16, hx('#1C1C1E'), 4)
    for y in range(0, 16, 3):
        for x in range(16): px(16 + x, y, hx('#2C2C30'))
    # C acero con oxido y sangre
    fill(32, 0, 16, 16, hx('#9A9CA3'), 8); splat(32, 0, 16, 16, 12, hx('#8A4A22')); splat(32, 0, 16, 16, 14, BLOOD)
    # D cadena
    fill(48, 0, 16, 16, hx('#2A2A2E'), 4)
    for y in range(16):
        for x in range(16):
            if ((x + shift) // 2 + y // 2) % 2 == 0: px(48 + x, y, hx('#46464C'))
    splat(48, 0, 16, 16, 12, DBLOOD)
    # E tanque de combustible
    fill(0, 16, 16, 16, hx('#E8B923'), 6); fill(0, 24, 16, 8, hx('#C79A12'), 5)
    for x in range(16): px(x, 24, hx('#8A6A0A'))
    # F carcasa (lado): ventilas, tornillos, franja de advertencia, sangre
    fill(16, 16, 16, 16, hx('#E8731A'))
    for k in range(4):
        for x in range(8, 15): px(16 + x, 18 + k * 2, DARK)
    for (bx, by) in ((17, 17), (29, 17), (17, 29), (29, 29)): fill(bx, by, 2, 2, hx('#8A8A90'), 3)
    for x in range(1, 7): px(16 + x, 25, DARK); px(16 + x, 27, DARK)           # "logo" (lineas)
    fill(18, 20, 5, 3, hx('#101012'), 0); px(20, 21, hx('#E8E8E8')); px(19, 21, hx('#E8E8E8')); px(21, 21, hx('#E8E8E8'))
    for x in range(16): px(16 + x, 31, hx('#101012')); px(16 + x, 30, hx('#E0C020'))
    splat(16, 16, 16, 16, 12, BLOOD); streak(27, 22, 8); streak(24, 26, 5)
    # G barra (lado): ranura de aceite, remaches, sangre
    fill(32, 16, 16, 16, hx('#9A9CA3'), 7)
    for x in range(16): px(32 + x, 23, hx('#4A4A52')); px(32 + x, 24, hx('#4A4A52'))
    for x in range(1, 16, 4): fill(32 + x, 19, 2, 2, hx('#70727A'), 3); fill(32 + x, 27, 2, 2, hx('#70727A'), 3)
    splat(32, 16, 16, 16, 30, BLOOD); splat(32, 16, 16, 16, 12, DBLOOD); streak(36, 24, 7); streak(42, 25, 6); streak(46, 17, 5)
    # H metal oscuro
    fill(48, 16, 16, 16, hx('#3A3A40'), 5)
    for (bx, by) in ((49, 17), (61, 17), (49, 29), (61, 29)): fill(bx, by, 2, 2, hx('#6A6A72'), 3)
    return img

paint(0).save(A + '/textures/item/chainsaw_model.png')
frames = [paint(k).copy() for k in range(4)]          # cadena en movimiento: 4 cuadros
strip = Image.new('RGBA', (64, 256), (0, 0, 0, 0))
for k, fr in enumerate(frames): strip.paste(fr, (0, 64 * k))
strip.save(A + '/textures/item/chainsaw_model_rev.png')
with open(A + '/textures/item/chainsaw_model_rev.png.mcmeta', 'w') as f: json.dump({"animation": {"frametime": 1}}, f)
img = frames[0]


REG = {'A': (0, 0), 'B': (16, 0), 'C': (32, 0), 'D': (48, 0), 'E': (0, 16), 'F': (16, 16), 'G': (32, 16), 'H': (48, 16)}
def uv(k): x, y = REG[k]; return [x, y, x + 16, y + 16]
els = []
def box(f, t, side, other):
    faces = {}
    for d in ('north', 'south'): faces[d] = {"uv": uv(side), "texture": "#0"}
    for d in ('east', 'west', 'up', 'down'): faces[d] = {"uv": uv(other), "texture": "#0"}
    els.append({"from": f, "to": t, "rotation": {"angle": 45, "axis": "z", "origin": [8, 8, 8]}, "faces": faces})
box([2, 5.5, 6.6], [9, 10, 9.4], 'F', 'A')            # carcasa
box([3, 10, 7], [8, 10.8, 9], 'A', 'A')               # cubierta del motor
box([0, 9.6, 7.1], [3, 10.4, 8.9], 'B', 'B')          # mango trasero (D)
box([0, 5, 7.1], [0.9, 10.4, 8.9], 'B', 'B')
box([0, 5, 7.1], [3, 5.9, 8.9], 'B', 'B')
box([8, 10, 7.3], [9, 12.4, 8.7], 'B', 'B')           # mango delantero
box([5.6, 11.8, 7.3], [9, 12.8, 8.7], 'B', 'B')
box([3, 3.8, 6.8], [7, 5.5, 9.2], 'E', 'E')           # tanque
box([5, 3.4, 7.6], [6, 3.8, 8.4], 'B', 'B')           # tapa del tanque
box([2.5, 6, 6.1], [4.5, 9, 6.6], 'H', 'H')           # arranque de cuerda
box([2, 6, 9.4], [4, 8.5, 10.2], 'H', 'H')            # escape
box([9, 6.4, 7.55], [16, 9.2, 8.45], 'G', 'C')        # barra
box([16, 6.9, 7.55], [16.8, 8.7, 8.45], 'C', 'C')
box([9, 9.2, 7.2], [16.8, 9.9, 8.8], 'D', 'D')        # cadena
box([9, 5.7, 7.2], [16.8, 6.4, 8.8], 'D', 'D')
box([16.8, 6.4, 7.2], [17.4, 9.2, 8.8], 'D', 'D')
for i in range(7):                                      # dientes
    x = 9.4 + i * 1.1
    box([x, 9.9, 7.4], [x + 0.55, 10.4, 8.6], 'D', 'D')
    box([x, 5.2, 7.4], [x + 0.55, 5.7, 8.6], 'D', 'D')
for (bx, by, bz) in ((3.3, 9.0, 9.4), (7.8, 6.2, 9.4)):  # tornillos a la vista
    box([bx, by, bz], [bx + 0.7, by + 0.7, bz + 0.2], 'H', 'H')

model = {"gui_light": "front", "texture_size": [64, 64],
         "textures": {"0": "slendytubbies:item/chainsaw_model", "particle": "slendytubbies:item/chainsaw"},
         "elements": els,
         "display": {   # mismos valores que item/handheld (herramientas)
             "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 4, 0.5], "scale": [0.85, 0.85, 0.85]},
             "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 4, 0.5], "scale": [0.85, 0.85, 0.85]},
             "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
             "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
             "ground": {"translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
             "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7]},
             "fixed": {"rotation": [0, 180, 0]}}}
rev = json.loads(json.dumps(model)); rev["textures"]["0"] = "slendytubbies:item/chainsaw_model_rev"
with open(A + '/models/item/chainsaw_rev.json', 'w') as f: json.dump(rev, f, indent=1)
model["overrides"] = [{"predicate": {"slendytubbies:revving": 1}, "model": "slendytubbies:item/chainsaw_rev"}]
with open(A + '/models/item/chainsaw.json', 'w') as f: json.dump(model, f, indent=1)
print('elementos', len(els))

# ---------------------------------------------------------------- vista previa
from preview_models import affine_face, add
from PIL import ImageDraw
FACE = {  # (esquina sup-izq, U, V, normal) en funcion de (x0,y0,z0,x1,y1,z1)
 'south': lambda a: ((a[0], a[4], a[5]), (a[3] - a[0], 0, 0), (0, -(a[4] - a[1]), 0), (0, 0, 1)),
 'north': lambda a: ((a[3], a[4], a[2]), (-(a[3] - a[0]), 0, 0), (0, -(a[4] - a[1]), 0), (0, 0, -1)),
 'east': lambda a: ((a[3], a[4], a[5]), (0, 0, -(a[5] - a[2])), (0, -(a[4] - a[1]), 0), (1, 0, 0)),
 'west': lambda a: ((a[0], a[4], a[2]), (0, 0, a[5] - a[2]), (0, -(a[4] - a[1]), 0), (-1, 0, 0)),
 'up': lambda a: ((a[0], a[4], a[2]), (a[3] - a[0], 0, 0), (0, 0, a[5] - a[2]), (0, 1, 0)),
 'down': lambda a: ((a[0], a[1], a[5]), (a[3] - a[0], 0, 0), (0, 0, -(a[5] - a[2])), (0, -1, 0))}

def faces(tilt):
    out = []
    for el in els:
        a = el['from'] + el['to']
        ang = math.radians(45 if tilt else 0)
        def rotp(p):
            x, y, z = p; dx, dy = x - 8, y - 8
            return (8 + dx * math.cos(ang) - dy * math.sin(ang), 8 + dx * math.sin(ang) + dy * math.cos(ang), z)
        def rotv(v):
            return (v[0] * math.cos(ang) - v[1] * math.sin(ang), v[0] * math.sin(ang) + v[1] * math.cos(ang), v[2])
        for name, fn in FACE.items():
            o, U, V, n = fn(a)
            O = rotp(o); U, V, n = rotv(U), rotv(V), rotv(n)
            m = lambda p: (p[0], -p[1], -p[2])           # MC -> motor de vista previa (y abajo, camara en -z)
            u = el['faces'][name]['uv']
            out.append(((O[0] - 8, -(O[1] - 8), -(O[2] - 8)), m(U), m(V), m(n), (u[0], u[1], u[2] - u[0], u[3] - u[1])))
    return out

def rx(v, a): x, y, z = v; c, s = math.cos(a), math.sin(a); return (x, y * c - z * s, y * s + z * c)
def ry(v, a): x, y, z = v; c, s = math.cos(a), math.sin(a); return (x * c + z * s, y, -x * s + z * c)
def draw(tilt, yaw, pitch, size, scale, tex=None):
    allf = faces(tilt); ya, pa = math.radians(yaw), math.radians(pitch)
    cam = lambda p: rx(ry(p, ya), pa)
    items, xs, ys = [], [], []
    for (o, U, V, n, uvr) in allf:
        o2, U2, V2, n2 = cam(o), cam(U), cam(V), cam(n)
        for pt in (o2, add(o2, U2), add(o2, V2)): xs.append(pt[0]); ys.append(pt[1])
        if n2[2] >= -0.02: continue
        items.append((o2[2] + (U2[2] + V2[2]) / 2, o2, U2, V2, n2, uvr))
    W, H = size
    s = min(scale, (W - 30) / (max(xs) - min(xs)), (H - 50) / (max(ys) - min(ys)))
    OX, OY = W / 2 - (min(xs) + max(xs)) / 2 * s, 24 + (H - 24) / 2 - (min(ys) + max(ys)) / 2 * s
    cv = Image.new('RGBA', size, (0, 0, 0, 0))
    tl = (-0.35, -0.65, -0.65); tn = math.sqrt(sum(q * q for q in tl)); tl = tuple(q / tn for q in tl)
    for cz, o2, U2, V2, n2, uvr in sorted(items, key=lambda t: -t[0]):
        light = min(1.15, 0.5 + 0.6 * max(0.0, n2[0] * tl[0] + n2[1] * tl[1] + n2[2] * tl[2]))
        affine_face(cv, tex or img, uvr, (OX + o2[0] * s, OY + o2[1] * s), (U2[0] * s, U2[1] * s), (V2[0] * s, V2[1] * s), light)
    return cv

if __name__ == '__main__':
    out = os.environ.get('OUT', HERE + '/..')
    W, H = 480, 380
    cells = [(draw(False, 0, 0, (W, H), 24), 'Lado (sin inclinar)'), (draw(False, 40, 18, (W, H), 24), '3/4 frente'),
             (draw(False, 150, 18, (W, H), 24), '3/4 atras'), (draw(True, 0, 0, (W, H), 24), 'En inventario (inclinada 45 grados)')]
    sh_ = Image.new('RGBA', (W * 2, H * 2), (22, 20, 30, 255)); d = ImageDraw.Draw(sh_)
    for i, (im, lb) in enumerate(cells):
        x, y = (i % 2) * W, (i // 2) * H; sh_.alpha_composite(im, (x, y)); d.text((x + 12, y + 10), lb, fill=(240, 240, 255, 255))
    sh_.convert('RGB').save(out + '/preview_motosierra.png'); print('preview ok')
    # animacion: 4 cuadros de la cadena girando + temblor, y GIF
    seq = []
    for k in range(8):
        fr = draw(True, 0, 0, (360, 360), 24, tex=frames[k % 4])
        dx, dy = (k % 3 - 1) * 3, ((k + 1) % 3 - 1) * 3                     # vibracion
        bg = Image.new('RGBA', (360, 360), (22, 20, 30, 255)); bg.alpha_composite(fr, (dx, dy)); seq.append(bg)
    strip_ = Image.new('RGBA', (360 * 4, 360 * 2), (22, 20, 30, 255))
    for i, fr in enumerate(seq): strip_.alpha_composite(fr, ((i % 4) * 360, (i // 4) * 360))
    strip_.convert('RGB').save(out + '/preview_motosierra_anim.png')
    seq[0].convert('P').save(out + '/motosierra_animada.gif', save_all=True, append_images=[f.convert('P') for f in seq[1:]], duration=50, loop=0)
    print('anim ok')
