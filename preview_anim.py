#!/usr/bin/env python3
"""Vista previa de las animaciones (misma matematica que TubbyModel/SlendyModel.setupAnim)."""
import math, os, sys
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from preview_models import Node, render, tubby, slendy, load, ANT
S = math.sin; C = math.cos

def tubby_anim(ant, sci, ls=0.0, amp=0.0, age=10.0, swim=False, scared=False, talking=False, tp=0.0):
    t = tubby(ant, sci); nodes = {n.name: n for n in t.children}
    head, body, ra, la, rl, ll = (nodes[k] for k in ('head', 'body', 'ra', 'la', 'rl', 'll'))
    mouth = Node('mouth', (0, -2.5, 0), cubes=[((52, 24), (-2, -0.75, -4.8), (4, 1.5, 0.3))], visible=False); head.children.append(mouth)
    pitch = 0.0; sx = sy = sz = 1.0; shake = 0.0; tint = 0.0
    run = amp > 0.55; freq = 0.95 if run else 0.6662; cyc = C(ls * freq); swing = cyc * (1.5 if run else 1.0) * amp; idle = 1 - amp
    head.rot = [0, S(age * 0.05) * 0.05 * idle, -cyc * 0.10 * amp]; body.rot = [0, 0, cyc * 0.12 * amp]
    rl.rot = [swing, 0, 0]; ll.rot = [-swing, 0, 0]
    ra.rot = [-swing * 0.9, 0, 0.04 + S(age * 0.07) * 0.04 * idle]; la.rot = [swing * 0.9, 0, -(0.04 + S(age * 0.07) * 0.04 * idle)]
    bob = S(age * 0.08) * 0.25 * idle + abs(S(ls * freq)) * (1.2 if run else 0.7) * amp
    if run: pitch = 0.22 * amp
    if swim:
        pitch = 1.15; st = age * 0.35
        ra.rot = [-2.5 + S(st) * 0.9, 0, 0.15]; la.rot = [-2.5 + S(st + math.pi) * 0.9, 0, -0.15]
        rl.rot = [0.2 + S(age * 0.9) * 0.5, 0, 0]; ll.rot = [0.2 - S(age * 0.9) * 0.5, 0, 0]
        head.rot = [-0.9 + S(age * 0.2) * 0.05, 0, 0]; body.rot = [0, 0, 0]; bob = S(age * 0.15) * 0.8
    elif scared:
        ra.rot = [-2.7 + S(age * 2.4) * 0.3, 0, 0.4]; la.rot = [-2.7 + S(age * 2.4 + 1.3) * 0.3, 0, -0.4]
        head.rot = [head.rot[0] - 0.2, head.rot[1] + S(age * 2.1) * 0.3, head.rot[2]]; shake = S(age * 3.1) * 0.35
        rl.rot[0] += S(age * 2.8) * 0.3 * idle; ll.rot[0] -= S(age * 2.8) * 0.3 * idle
    elif talking:
        mouth.visible = True; mouth.scale = (1, 0.35 + 0.9 * abs(S(age * 0.95)), 1)
        head.rot = [head.rot[0] + S(age * 0.9) * 0.10, head.rot[1] + S(age * 0.37) * 0.12, head.rot[2]]
        ra.rot = [-0.7 + S(age * 0.55) * 0.45, 0, 0.2 + S(age * 0.4) * 0.1]; bob += abs(S(age * 0.45)) * 0.5
    if tp > 0:
        k = min(1.0, tp / 0.5); sy = 1 + 0.36 * k; sx = sz = 1 - 0.2 * k; shake = S(age * 2.9) * (0.25 + 1.4 * k)
        head.rot = [-0.4 * k + S(age * 2.3) * 0.3 * k, S(age * 1.3) * 0.5 * k, S(age * 1.9) * 0.45 * k]
        ra.rot = [S(age * 1.7) * 0.9 * k, 0, 0.4 * k * S(age * 2.1) + 0.2]; la.rot = [S(age * 1.7 + 2) * 0.9 * k, 0, -0.4 * k * S(age * 2.3) - 0.2]
        rl.rot = [S(age * 2.5) * 0.4 * k, 0, 0]; ll.rot = [-S(age * 2.5) * 0.4 * k, 0, 0]; body.rot = [0, 0, S(age * 2.2) * 0.2 * k]
        pitch = -0.3 * k; bob = 0; tint = k; mouth.visible = False
    inner = Node('p2', (0, -14, 0), children=list(t.children)); p = Node('p', (0, 14, 0), (pitch, 0, 0), children=[inner])
    s2 = Node('s2', (0, -24, 0), children=[p]); sc = Node('s', (0, 24, 0), scale=(sx, sy, sz), children=[s2])
    return Node('root', children=[Node('t', (shake, -bob, 0), children=[sc])]), tint

def tint_tex(tex, k):
    if k <= 0: return tex
    r, g, b, a = tex.split()
    return Image.merge('RGBA', (r.point(lambda v: int(v * (1 - 0.1 * k))), g.point(lambda v: int(v * (1 - 0.55 * k))), b.point(lambda v: int(v * (1 - 0.55 * k))), a))

def slendy_trans(var, q, age):
    root = slendy(var, False, False, age)
    torso, ra, la, head, jaw = (root.find(n) for n in ('torso', 'ra', 'la', 'head', 'jaw'))
    inv = 1 - q; ease = 1 - inv * inv
    ra.scale = la.scale = (1, 0.45 + 0.55 * ease, 1); torso.scale = (1, 0.85 + 0.15 * ease, 1)
    hs = 1.18 - 0.18 * ease; head.scale = (hs, hs, hs)
    jaw.rot[0] += inv * 0.9; torso.rot[0] = 0.30 * ease
    head.rot[2] += S(age * 2.4) * 0.5 * inv; torso.rot[2] += S(age * 2.0) * 0.12 * inv
    ra.rot[2] += S(age * 2.6) * 0.4 * inv; la.rot[2] -= S(age * 2.6 + 1) * 0.4 * inv
    root.pivot = (S(age * 3.3) * 0.6 * inv, 0, 0)
    return root

CELL = (270, 340); YAW, PITCH, SC = 28, 10, 7.4

def transform_frame(name, ant, sname, var, p, bg=True):
    age = 6 + p * 80
    if p < 0.5:
        node, tint = tubby_anim(ant, False, age=age, tp=p)
        im = render(node, tint_tex(load(name), tint), None, CELL, YAW, PITCH, SC, fixed=True)
    else:
        node = slendy_trans(var, (p - 0.5) * 2, age)
        im = render(node, load(sname), load(sname, True), CELL, YAW, PITCH, SC, fixed=True)
    if bg:
        b = Image.new('RGBA', CELL, (20, 18, 28, 255)); b.alpha_composite(im); im = b
    return im

def sheet(cells, cols, out):
    cw, ch = CELL; rows = (len(cells) + cols - 1) // cols
    sh = Image.new('RGBA', (cw * cols, ch * rows), (20, 18, 28, 255)); dr = ImageDraw.Draw(sh)
    for i, (im, lb) in enumerate(cells):
        sh.alpha_composite(im, ((i % cols) * cw, (i // cols) * ch)); dr.text(((i % cols) * cw + 10, (i // cols) * ch + 8), lb, fill=(240, 240, 255, 255))
    sh.convert('RGB').save(out); print('guardado', out)

def gif(frames, out, ms=70):
    fr = [f.convert('RGB').quantize(128) for f in frames]
    fr[0].save(out, save_all=True, append_images=fr[1:], duration=ms, loop=0); print('guardado', out)

if __name__ == '__main__':
    out = os.environ.get('OUT', '.')
    # ---- poses del Tubby (Dipsy) ----
    D = ('dipsy', 'straight')
    tex = load('dipsy')
    def pose(**kw):
        n, tn = tubby_anim(D[1], False, **kw); return render(n, tex, None, CELL, YAW, PITCH, SC, fixed=True)
    half = math.pi / 0.6662; halfr = math.pi / 0.95
    cells = [(pose(age=10), 'Quieto (respira)'), (pose(ls=0, amp=0.55, age=10), 'Camina 1'), (pose(ls=half, amp=0.55, age=10), 'Camina 2'),
             (pose(ls=0, amp=1.0, age=10), 'Corre 1'), (pose(ls=halfr, amp=1.0, age=10), 'Corre 2'),
             (pose(swim=True, age=8), 'Nada 1'), (pose(swim=True, age=15), 'Nada 2'),
             (pose(scared=True, age=7), 'Asustado 1'), (pose(scared=True, age=9), 'Asustado 2'),
             (pose(talking=True, age=2.5), 'Habla (boca cerrada)'), (pose(talking=True, age=4.2), 'Habla (boca abierta)')]
    sheet(cells, 4, out + '/anim_poses.png')
    # ---- transformaciones ----
    for name, ant, sname, var, label in (('dipsy', 'straight', 'slendy_dipsy', 'dipsy', 'Dipsy'), ('tinky_winky', 'triangle', 'slendy_tinky', 'tinky', 'Tinky Winky'),
                                         ('po', 'ring', 'slendy_po', 'po', 'Po'), ('laa_laa', 'curly', 'slendy_laa_laa', 'laalaa', 'Laa-Laa')):
        ps = [i / 11 for i in range(12)]
        sheet([(transform_frame(name, ant, sname, var, p), f'{label} {int(p * 100)}%') for p in ps], 6, out + f'/anim_transf_{label.split()[0].lower()}.png')
        gif([transform_frame(name, ant, sname, var, min(1, i / 29)) for i in range(30)] + [transform_frame(name, ant, sname, var, 1.0)] * 6,
            out + f'/anim_transf_{label.split()[0].lower()}.gif', 80)
    # ---- GIF con todas las poses en bucle ----
    def loop(kind, n=16):
        fr = []
        for i in range(n):
            ph = i / n
            if kind == 'camina': kw = dict(ls=ph * 2 * math.pi / 0.6662, amp=0.55, age=10 + i)
            elif kind == 'corre': kw = dict(ls=ph * 2 * math.pi / 0.95, amp=1.0, age=10 + i)
            elif kind == 'nada': kw = dict(swim=True, age=i * 1.1)
            elif kind == 'asusta': kw = dict(scared=True, age=i * 0.6)
            else: kw = dict(talking=True, age=i * 1.3)
            n_, _ = tubby_anim(D[1], False, **kw); im = render(n_, tex, None, (240, 320), YAW, PITCH, SC, fixed=True)
            b = Image.new('RGBA', (240, 320), (20, 18, 28, 255)); b.alpha_composite(im)
            ImageDraw.Draw(b).text((8, 6), kind, fill=(240, 240, 255, 255)); fr.append(b)
        return fr
    L = [loop(k) for k in ('camina', 'corre', 'nada', 'asusta', 'habla')]
    frames = []
    for i in range(16):
        f = Image.new('RGBA', (240 * 5, 320), (20, 18, 28, 255))
        for k in range(5): f.alpha_composite(L[k][i], (240 * k, 0))
        frames.append(f)
    gif(frames, out + '/anim_poses.gif', 70)
