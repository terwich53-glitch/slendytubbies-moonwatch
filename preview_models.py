#!/usr/bin/env python3
"""Vista previa 3D aproximada de TubbyModel y SlendyModel (mismas medidas, jerarquia y texturas que el mod)."""
import math, os, sys
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__))
TEX = HERE + '/../src/main/resources/assets/slendytubbies/textures/entity/'

def rx(v, a): x, y, z = v; c, s = math.cos(a), math.sin(a); return (x, y * c - z * s, y * s + z * c)
def ry(v, a): x, y, z = v; c, s = math.cos(a), math.sin(a); return (x * c + z * s, y, -x * s + z * c)
def rz(v, a): x, y, z = v; c, s = math.cos(a), math.sin(a); return (x * c - y * s, x * s + y * c, z)
def rot(v, r): return rz(ry(rx(v, r[0]), r[1]), r[2])
def add(a, b): return (a[0] + b[0], a[1] + b[1], a[2] + b[2])

class Node:
    def __init__(self, name, pivot=(0, 0, 0), rotv=(0, 0, 0), cubes=(), children=(), visible=True, scale=(1, 1, 1)):
        self.name, self.pivot, self.rot, self.cubes, self.children, self.visible = name, pivot, list(rotv), list(cubes), list(children), visible
        self.scale = scale
    def find(self, n):
        if self.name == n: return self
        for c in self.children:
            r = c.find(n)
            if r: return r

def faces_of(cube):
    (u, v), (x0, y0, z0), (w, h, d) = cube
    return [((x0, y0, z0), (w, 0, 0), (0, h, 0), (0, 0, -1), (u + d, v + d, w, h)),
            ((x0 + w, y0, z0 + d), (-w, 0, 0), (0, h, 0), (0, 0, 1), (u + 2 * d + w, v + d, w, h)),
            ((x0, y0, z0 + d), (0, 0, -d), (0, h, 0), (-1, 0, 0), (u, v + d, d, h)),
            ((x0 + w, y0, z0), (0, 0, d), (0, h, 0), (1, 0, 0), (u + d + w, v + d, d, h)),
            ((x0, y0, z0), (w, 0, 0), (0, 0, d), (0, -1, 0), (u + d, v, w, d)),
            ((x0, y0 + h, z0 + d), (w, 0, 0), (0, 0, -d), (0, 1, 0), (u + d + w, v, w, d))]

def collect(node, chain, out):
    if not node.visible: return
    chain = chain + [(node.pivot, node.rot, node.scale)]
    sc = lambda v, k: (v[0] * k[0], v[1] * k[1], v[2] * k[2])
    def P(p):
        for pv, r, k in reversed(chain): p = add(rot(sc(p, k), r), pv)
        return p
    def Vv(v):
        for pv, r, k in reversed(chain): v = rot(sc(v, k), r)
        return v
    def Nn(v):
        for pv, r, k in reversed(chain): v = rot(v, r)
        return v
    for cube in node.cubes:
        for (o, U, V, n, uv) in faces_of(cube):
            out.append((P(o), Vv(U), Vv(V), Nn(n), uv))
    for c in node.children: collect(c, chain, out)

def affine_face(canvas, src, uv, O, U, V, light):
    x, y, w, h = uv
    x0, y0 = int(math.floor(x + 1e-6)), int(math.floor(y + 1e-6))
    x1, y1 = max(x0 + 1, int(round(x + w))), max(y0 + 1, int(round(y + h)))
    x1, y1 = min(x1, src.width), min(y1, src.height)
    crop = src.crop((x0, y0, x1, y1)); W, H = crop.size
    ux, uy, vx, vy = U[0] / W, U[1] / W, V[0] / H, V[1] / H
    det = ux * vy - vx * uy
    if abs(det) < 1e-9: return
    a, b = vy / det, -vx / det
    c = -(O[0] * vy - O[1] * vx) / det
    d, e = -uy / det, ux / det
    f = (O[0] * uy - O[1] * ux) / det
    layer = crop.transform(canvas.size, Image.AFFINE, (a, b, c, d, e, f), resample=Image.NEAREST)
    if light != 1.0:
        r, g, bl, al = layer.split()
        r, g, bl = [q.point(lambda t: min(255, int(t * light))) for q in (r, g, bl)]
        layer = Image.merge('RGBA', (r, g, bl, al))
    canvas.alpha_composite(layer)

def render(root, tex, glow, size, yaw=35, pitch=15, scale=9.0, only=None, label=None, fixed=False):
    node = root.find(only) if only else root
    allf = []
    if only:
        n2 = Node(node.name, (0, 0, 0), node.rot, node.cubes, node.children, True, node.scale); collect(n2, [], allf)
    else:
        collect(node, [], allf)
    ya, pa = math.radians(yaw), math.radians(pitch)
    cam = lambda p: rx(ry(p, ya), pa)
    items, xs, ys = [], [], []
    for (o, U, V, n, uv) in allf:
        o2, U2, V2, n2 = cam(o), cam(U), cam(V), cam(n)
        for pt in (o2, add(o2, U2), add(o2, V2), add(add(o2, U2), V2)): xs.append(pt[0]); ys.append(pt[1])
        if n2[2] >= -0.02: continue
        cz = o2[2] + (U2[2] + V2[2]) / 2
        items.append((cz, o2, U2, V2, n2, uv))
    s = scale
    W, H = size
    mnx, mxx, mny, mxy = min(xs), max(xs), min(ys), max(ys)
    s = min(s, (W - 30) / (mxx - mnx), (H - 60) / (mxy - mny))
    OX, OY = W / 2 - (mnx + mxx) / 2 * s, 24 + (H - 24) / 2 - (mny + mxy) / 2 * s
    if fixed:                                   # misma escala y posicion en todos los cuadros (para animaciones)
        s = scale; c = cam((0, 24, 0)); OX, OY = W / 2 - c[0] * s, H - 40 - c[1] * s
    cv = Image.new('RGBA', size, (0, 0, 0, 0))
    tl = (-0.35, -0.65, -0.65); tn = math.sqrt(sum(q * q for q in tl)); tl = tuple(q / tn for q in tl)
    for cz, o2, U2, V2, n2, uv in sorted(items, key=lambda t: -t[0]):
        light = 0.5 + 0.55 * max(0.0, -(n2[0] * tl[0] + n2[1] * tl[1] + n2[2] * tl[2]) * -1)
        light = 0.5 + 0.6 * max(0.0, n2[0] * tl[0] + n2[1] * tl[1] + n2[2] * tl[2])
        O = (OX + o2[0] * s, OY + o2[1] * s); U = (U2[0] * s, U2[1] * s); V = (V2[0] * s, V2[1] * s)
        affine_face(cv, tex, uv, O, U, V, min(1.15, light))
        if glow is not None: affine_face(cv, glow, uv, O, U, V, 1.0)
    return cv

# ------------------------------------------------------------------ modelos
ANT = {
 'none': [], 'straight': [(-0.5, -15, -0.5, 1, 6, 1)],
 'triangle': [(-2.5, -10, -0.5, 5, 1, 1), (-2, -11, -0.5, 4, 1, 1), (-1.5, -12, -0.5, 3, 1, 1), (-1, -13, -0.5, 2, 1, 1), (-0.5, -14, -0.5, 1, 1, 1)],
 'curly': [(-0.5, -13, -0.5, 1, 4, 1), (-0.5, -14, -0.5, 3, 1, 1), (1.5, -16, -0.5, 1, 2, 1)],
 'hexagon': [(-0.4, -11.6, -0.4, 0.8, 2.2, 0.8)] + [(c * 0.75 - 0.375, -15.35 + r * 0.75, -0.375, 0.75, 0.75, 0.75) for r, cs in enumerate([[-1, 0, 1], [-2, 2], [-3, 3], [-2, 2], [-1, 0, 1]]) for c in cs],
 'ring': [(-0.5, -12, -0.5, 1, 3, 1), (-2, -15, -0.5, 4, 1, 1), (-2, -12, -0.5, 4, 1, 1), (-2, -14, -0.5, 1, 2, 1), (1, -14, -0.5, 1, 2, 1)]}

def tubby(ant, sci=False):
    head = [((0, 0), (-5, -9, -4.5), (10, 9, 9)), ((46, 18), (-6.5, -6, -1), (1, 3, 2)), ((46, 18), (5.5, -6, -1), (1, 3, 2)),
            ((0, 46), (-5.5, -9.6, -5), (11, 2.6, 10)), ((0, 46), (-5.5, -7, 4.5), (11, 6.5, 0.5)),
            ((0, 46), (-5.5, -7, -1), (0.5, 6.5, 5.5)), ((0, 46), (5, -7, -1), (0.5, 6.5, 5.5))]
    head += [((32, 24), (x, y, z), (w, h, d)) for (x, y, z, w, h, d) in ANT[ant]]
    body = [((0, 18), (-4.5, 0, -2.5), (9, 11, 5)), ((32, 18), (-3, 3.5, -3.5), (6, 4, 1))]
    ra = [((40, 0), (-1.5, -2, -1.5), (3, 9, 3))]; la = [((52, 0), (-1.5, -2, -1.5), (3, 9, 3))]
    if sci:
        for cx in (-2.8, 2.8):
            head += [((16, 88), c[:3], c[3:]) for c in [(cx - 1.6, -8.0, -5.2, 3.2, 0.7, 0.7), (cx - 1.6, -4.7, -5.2, 3.2, 0.7, 0.7),
                                                       (cx - 2.25, -7.3, -5.2, 0.7, 2.6, 0.7), (cx + 1.55, -7.3, -5.2, 0.7, 2.6, 0.7)]]
        head += [((16, 88), c[:3], c[3:]) for c in [(-0.6, -6.4, -5.2, 1.2, 0.5, 0.7), (5.05, -6.2, -5.2, 0.4, 0.5, 4.8), (-5.45, -6.2, -5.2, 0.4, 0.5, 4.8)]]
        body += [((0, 64), c[:3], c[3:]) for c in [(-5, 0, 2.5, 10, 14, 0.7), (-5.1, 0, -3, 0.6, 14, 6.1), (4.5, 0, -3, 0.6, 14, 6.1),
                                                   (-5.1, 0, -3.1, 1.9, 14, 0.6), (3.2, 0, -3.1, 1.9, 14, 0.6), (-4.8, -0.5, -3.4, 1.8, 3, 0.5),
                                                   (3, -0.5, -3.4, 1.8, 3, 0.5), (-4, -0.8, 2.2, 8, 1.2, 1.0)]]
        body += [((0, 88), c[:3], c[3:]) for c in [(-4.8, 8, -3.5, 1.6, 2.2, 0.4), (3.2, 8, -3.5, 1.6, 2.2, 0.4)]]
        ra += [((0, 64), (-2.1, -2.4, -2.1), (4.2, 6.5, 4.2))]; la += [((0, 64), (-2.1, -2.4, -2.1), (4.2, 6.5, 4.2))]
    return Node('root', children=[
        Node('head', (0, 7, 0), cubes=head), Node('body', (0, 7, 0), cubes=body),
        Node('ra', (-6, 9, 0), cubes=ra), Node('la', (6, 9, 0), cubes=la),
        Node('rl', (-2.5, 18, 0), cubes=[((0, 34), (-2, 0, -2), (4, 6, 4))]),
        Node('ll', (2.5, 18, 0), cubes=[((16, 34), (-2, 0, -2), (4, 6, 4))])])

def slendy(var, agg=False, p2=False, age=100.0):
    po = var == 'po'; jh = 4 if po else 3
    head = [((0, 0), (-3.5, -5, -3.5), (7, 5, 7)), ((28, 0), (-3, 0, -3), (6, jh, 6))]
    head += [((0, 82), (-2.5 + i * 1.25 - 0.4, 0, -3.5), (0.8, 1.6, 0.8)) for i in range(5)]
    head += [((0, 64), (-3.9, -5.7, -3.9), (7.8, 1.4, 7.8)), ((0, 64), (3.5, -5.3, -2.5), (0.6, 5, 3)),
             ((0, 64), (-4.1, -5.3, -1.5), (0.6, 6.5, 2.2)), ((0, 64), (-3, -5.3, 3.5), (6, 7, 0.6))]
    A = {'tinky': [(-2.5, -6.7, -0.5, 5, 1, 1), (-2, -7.7, -0.5, 2, 1, 1), (-1.5, -8.7, -0.5, 1.5, 1, 1), (-0.5, -9.7, -0.5, 1, 1, 1)],
         'dipsy': [(-0.5, -9.7, -0.5, 1, 4, 1), (0.2, -10.5, -0.3, 0.6, 0.9, 0.6)],
         'laalaa': [(-0.5, -9.7, -0.5, 1, 4, 1), (-0.5, -10.7, -0.5, 3, 1, 1), (2, -9.7, -0.5, 1, 3, 1)], 'po': []}[var]
    head += [((36, 64), c[:3], c[3:]) for c in A]
    ringc = [((36, 64), c[:3], c[3:]) for c in [(-0.5, -8.7, -0.5, 1, 3, 1), (-2, -11.7, -0.5, 4, 1, 1), (-2, -10.7, -0.5, 1, 2, 1), (1, -10.7, -0.5, 1, 1, 1)]] if po else []
    crownc = [((36, 64), c[:3], c[3:]) for c in [(-3, -9.2, -0.5, 1, 3.5, 1), (-1.6, -11.2, -0.5, 1, 5.5, 1), (-0.5, -12.2, -0.5, 1, 6.5, 1), (0.8, -11.2, -0.5, 1, 5.5, 1), (2.2, -9.2, -0.5, 1, 3.5, 1)]] if po else []
    jawc = [((0, 12), (-3, 0, -5.7), (6, jh, 6))] + [((0, 82), (-2.5 + i * 1.25 - 0.4, -1.4, -5.55), (0.8, 1.6, 0.8)) for i in range(5)]
    fing = [((54, 24), (-1, 0, -0.6), (0.7, 3.5, 0.7)), ((54, 24), (-0.35, 0, -0.6), (0.7, 4, 0.7)), ((54, 24), (0.3, 0, -0.6), (0.7, 3.5, 0.7))]
    lean = 0.30 + (0.18 if agg else 0)
    reach = -1.35 if agg else -0.12
    jaw = Node('jaw', (0, 0, 2.5), (0.38 + 0.2 * math.sin(age * 0.12) + ((0.4 + 0.12 * math.sin(age * 1.4)) if agg else 0), 0, 0), jawc)
    headn = Node('head', (0, -13, 0), (-lean * 0.6, 0, math.sin(age * 0.07) * 0.12), head,
                 [jaw, Node('ring', cubes=ringc, visible=not p2), Node('crown', cubes=crownc, visible=p2)])
    mk = lambda nm, px, uv, z: Node(nm, (px, -11, 0), (reach - lean * 0.5, 0, z + math.sin(age * 0.09) * 0.05),
                                      [(uv, (-1, 0, -1), (2, 16, 2))], [Node('hand', (0, 16, 0), (-0.7, 0, 0), fing)])
    a2 = (-1.0 if agg else 0.2) + math.sin(age * 0.2) * 0.1
    torso = Node('torso', (0, 10, 0), (lean, 0, math.sin(age * 0.05) * 0.04),
                 [((0, 24), (-3, -13, -2), (6, 13, 4)), ((22, 24), (-2, -7, -3), (4, 4, 1)),
                  ((36, 82), (-2.6, -3, -2.7), (0.5, 8, 0.5)), ((36, 82), (2.1, -4, -2.7), (0.5, 9, 0.5)), ((36, 82), (-0.5, -3, -2.8), (0.5, 6, 0.5))],
                 [headn, mk('ra', -4.2, (34, 24), 0.10), mk('la', 4.2, (44, 24), -0.10),
                  Node('ra2', (-4.2, -8, 0), (a2, 0, 0.3), [((34, 24), (-1, 0, -1), (2, 12, 2))] if po else [], visible=p2),
                  Node('la2', (4.2, -8, 0), (a2, 0, -0.3), [((44, 24), (-1, 0, -1), (2, 12, 2))] if po else [], visible=p2),
                  Node('spikes', cubes=[((10, 82), (-1, -12 + i * 2.6, 2), (2, 3, 2.5)) for i in range(5)] if po else [], visible=p2)])
    return Node('root', children=[Node('rl', (-2.2, 10, 0), cubes=[((0, 44), (-1.5, 0, -1.5), (3, 14, 3))]),
                                  Node('ll', (2.2, 10, 0), cubes=[((14, 44), (-1.5, 0, -1.5), (3, 14, 3))]), torso])

def load(n, glow=False):
    p = TEX + n + ('_glow' if glow else '') + '.png'
    return Image.open(p).convert('RGBA')

FRIENDLY = [('tinky_winky', 'triangle', 'Tinky Winky'), ('dipsy', 'straight', 'Dipsy'), ('laa_laa', 'curly', 'Laa-Laa'),
            ('po', 'ring', 'Po'), ('white_tubbie', 'hexagon', 'White Tubbie')]
SLENDY = [('slendy_tinky', 'tinky', False, 'Slendy Tinky'), ('slendy_dipsy', 'dipsy', False, 'Slendy Dipsy'),
          ('slendy_laa_laa', 'laalaa', False, 'Slendy Laa-Laa'), ('slendy_po', 'po', False, 'Slendy Po'),
          ('slendy_po_phase2', 'po', True, 'Slendy Po (fase 2)')]

def sheet(cells, cols, cw, ch, out):
    rows = (len(cells) + cols - 1) // cols
    sh = Image.new('RGBA', (cw * cols, ch * rows), (20, 18, 28, 255)); dr = ImageDraw.Draw(sh)
    for i, (img, label) in enumerate(cells):
        x, y = (i % cols) * cw, (i // cols) * ch
        sh.alpha_composite(img, (x, y)); dr.text((x + 12, y + 10), label, fill=(240, 240, 255, 255))
    sh.convert('RGB').save(out); print('guardado', out)

if __name__ == '__main__':
    out = os.environ.get('OUT', HERE + '/..')
    CW, CH = 330, 440
    cells = [(render(tubby(a, t == 'white_tubbie'), load(t), None, (CW, CH), 35, 12, 9), l) for t, a, l in FRIENDLY]
    cells += [(render(slendy(v, False, p2), load(t), load(t, True), (CW, CH), 35, 12, 9), l) for t, v, p2, l in SLENDY]
    sheet(cells, 5, CW, CH, out + '/preview_modelos.png')
    cells = [(render(slendy(v, False, p2), load(t), load(t, True), (CW, CH), 12, 8, 40, only='head'), l + ' - cara') for t, v, p2, l in SLENDY]
    cells += [(render(slendy(v, True, p2), load(t), load(t, True), (CW, CH), -30, 10, 9), l + ' (atacando)') for t, v, p2, l in SLENDY]
    sheet(cells, 5, CW, CH, out + '/preview_slendy_detalle.png')

    # primer plano de White Tubbie: frente y 3/4 trasero
    wt = load('white_tubbie')
    cells = [(render(tubby('hexagon', True), wt, None, (CW, CH), 0, 6, 11), 'White Tubbie - frente'),
             (render(tubby('hexagon', True), wt, None, (CW, CH), 35, 12, 11), 'White Tubbie - 3/4'),
             (render(tubby('hexagon', True), wt, None, (CW, CH), 150, 12, 11), 'White Tubbie - espalda'),
             (render(tubby('hexagon', True), wt, None, (CW, CH), 15, 8, 40, only='head'), 'White Tubbie - cara')]
    sheet(cells, 4, CW, CH, out + '/preview_white_tubbie.png')
