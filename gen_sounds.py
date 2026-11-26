#!/usr/bin/env python3
"""Genera sounds.json: usa tus .ogg de sounds/voice/<personaje>/ y, si faltan, sonidos de reemplazo de Minecraft."""
import json, os, glob
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
A = ROOT + '/src/main/resources/assets/slendytubbies'
events = json.load(open(A + '/voice_events.json', encoding='utf-8'))
lang = json.load(open(A + '/lang/es_ar.json', encoding='utf-8'))

FRIENDLY = {'idle': 'entity.allay.ambient_without_item', 'hurt': 'entity.allay.hurt', 'death': 'entity.allay.death',
            'happy': 'entity.allay.item_given', 'scared': 'entity.villager.no'}
SLENDY = {'idle': 'entity.enderman.ambient', 'aggro': 'entity.enderman.scream', 'hurt': 'entity.enderman.hurt',
          'death': 'entity.enderman.death', 'phase2': 'entity.ender_dragon.growl'}
def fallback(speaker, key):
    if speaker == 'announcer': return 'block.note_block.bit'
    if speaker == 'chainsaw': return 'block.grindstone.use' if key == 'rev' else 'entity.player.attack.strong'
    if speaker.startswith('s_'):
        return 'entity.enderman.stare' if key.startswith('taunt') else SLENDY.get(key, 'entity.enderman.ambient')
    return FRIENDLY.get(key, 'entity.villager.trade')

out, custom = {}, 0
for ev in events:
    _, speaker, key = ev.split('.', 2)
    d = f'{A}/sounds/voice/{speaker}'
    files = sorted(glob.glob(f'{d}/{key}.ogg') + glob.glob(f'{d}/{key}-*.ogg'))
    if files:
        sounds = [{"name": f"slendytubbies:voice/{speaker}/{os.path.splitext(os.path.basename(f))[0]}"} for f in files]
        custom += 1
    else:
        sounds = [{"name": 'minecraft:' + fallback(speaker, key), "type": "event"}]
    entry = {"sounds": sounds}
    sub = 'subtitles.slendytubbies.' + ev
    if sub in lang: entry["subtitle"] = sub
    out[ev] = entry
with open(A + '/sounds.json', 'w', encoding='utf-8') as f: json.dump(out, f, indent=1, ensure_ascii=False)
print(f'sounds.json: {len(out)} eventos, {custom} con audio propio, {len(out) - custom} con sonido de reemplazo')
