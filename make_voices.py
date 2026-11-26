#!/usr/bin/env python3
"""
Genera TODAS las voces del mod con IA y las guarda como .ogg mono en sounds/voice/<personaje>/.

  python3 tools/make_voices.py --engine piper        # gratis, offline (necesita: pip install piper-tts==1.2.0, ffmpeg)
  python3 tools/make_voices.py --engine elevenlabs   # mejor calidad (variable ELEVENLABS_API_KEY + voice_id en voices.json)
  python3 tools/make_voices.py --engine test         # solo prueba el procesamiento (tonos, no voz)

No pisa los .ogg que ya existan (por si grabaste alguna a mano). Usa --force para regenerarlos.
"""
import argparse, json, os, subprocess, sys, tempfile, urllib.request, urllib.error

HERE = os.path.dirname(os.path.abspath(__file__))
SOUNDS = os.path.join(HERE, '..', 'src/main/resources/assets/slendytubbies/sounds')
LINES = json.load(open(os.path.join(HERE, 'voice_lines.json'), encoding='utf-8'))
CFG = json.load(open(os.path.join(HERE, 'voices.json'), encoding='utf-8'))
HF = 'https://huggingface.co/rhasspy/piper-voices/resolve/main'

def run(cmd, **kw): return subprocess.run(cmd, check=True, **kw)

def piper_model(model_id, cache):
    lang, name, quality = model_id.split('-')            # es_AR-daniela-high
    base = f'{HF}/{lang.split("_")[0]}/{lang}/{name}/{quality}/{model_id}'
    os.makedirs(cache, exist_ok=True); path = os.path.join(cache, model_id + '.onnx')
    for ext in ('.onnx', '.onnx.json'):
        dst = os.path.join(cache, model_id + ext)
        if not os.path.exists(dst):
            print('  descargando', model_id + ext); urllib.request.urlretrieve(base + ext, dst)
    return path

def tts_piper(text, speaker, out_wav, cache):
    model = piper_model(CFG['piper'][speaker]['model'], cache)
    try:   # CLI clasico (piper-tts 1.2.0): texto por stdin
        run(['piper', '--model', model, '--output_file', out_wav], input=text.encode('utf-8'), stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    except (subprocess.CalledProcessError, FileNotFoundError):   # CLI nuevo
        run([sys.executable, '-m', 'piper', '-m', model, '-f', out_wav, '--', text], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)

def tts_eleven(text, speaker, out_mp3):
    key = os.environ.get('ELEVENLABS_API_KEY')
    if not key: sys.exit('Falta la variable de entorno ELEVENLABS_API_KEY')
    v = CFG['elevenlabs'][speaker]
    if v['voice_id'].startswith('PONE_AQUI'): sys.exit(f'Falta el voice_id de "{speaker}" en tools/voices.json')
    body = json.dumps({'text': text, 'model_id': CFG['elevenlabs']['model_id'],
                       'voice_settings': {'stability': v['stability'], 'similarity_boost': v['similarity'], 'style': v['style']}}).encode()
    req = urllib.request.Request(f'https://api.elevenlabs.io/v1/text-to-speech/{v["voice_id"]}?output_format=mp3_44100_128', data=body,
                                 headers={'xi-api-key': key, 'Content-Type': 'application/json', 'Accept': 'audio/mpeg'})
    try:
        with urllib.request.urlopen(req, timeout=120) as r, open(out_mp3, 'wb') as f: f.write(r.read())
    except urllib.error.HTTPError as e:
        sys.exit(f'ElevenLabs respondio {e.code}: {e.read().decode(errors="ignore")[:200]}')

def tts_test(text, out_wav):   # tono modulado tipo "silabas": solo para probar filtros y empaquetado
    import numpy as np
    from scipy.io import wavfile
    sr = 22050; n = int(sr * max(0.5, 0.065 * len(text))); t = np.arange(n) / sr
    x = (np.sin(2 * np.pi * 180 * t) + 0.5 * np.sin(2 * np.pi * 360 * t)) * (0.5 + 0.5 * np.sin(2 * np.pi * 4.5 * t)) * 0.5
    wavfile.write(out_wav, sr, (x * 32767).astype(np.int16))

def post(src, dst, effect):
    chain = 'aresample=44100,silenceremove=start_periods=1:start_threshold=-50dB'
    if effect: chain += ',' + effect
    chain += ',loudnorm=I=-18:TP=-2:LRA=11'
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    run(['ffmpeg', '-y', '-loglevel', 'error', '-i', src, '-af', chain, '-ac', '1', '-ar', '44100', '-c:a', 'libvorbis', '-q:a', '5', dst])

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--engine', choices=['piper', 'elevenlabs', 'test'], default='piper')
    ap.add_argument('--only', help='solo este personaje (ej: tinky, s_po, announcer)')
    ap.add_argument('--force', action='store_true', help='regenerar aunque el .ogg ya exista')
    ap.add_argument('--out', default=SOUNDS, help='carpeta de salida (por defecto: sounds/ del mod)')
    ap.add_argument('--cache', default=os.path.join(HERE, '.piper_models'))
    a = ap.parse_args()
    effects = CFG['effects'].get(a.engine if a.engine != 'test' else 'piper', {})
    todo = [l for l in LINES if (not a.only or l['speaker'] == a.only)]
    made = skipped = 0
    for i, l in enumerate(todo, 1):
        dst = os.path.join(a.out, l['file'])
        if os.path.exists(dst) and not a.force: skipped += 1; continue
        with tempfile.TemporaryDirectory() as d:
            if a.engine == 'piper': raw = os.path.join(d, 'x.wav'); tts_piper(l['text'], l['speaker'], raw, a.cache)
            elif a.engine == 'elevenlabs': raw = os.path.join(d, 'x.mp3'); tts_eleven(l['text'], l['speaker'], raw)
            else: raw = os.path.join(d, 'x.wav'); tts_test(l['text'], raw)
            post(raw, dst, effects.get(l['speaker'], ''))
        made += 1; print(f'[{i}/{len(todo)}] {l["file"]}  <- "{l["text"][:50]}"')
    print(f'Listo: {made} generados, {skipped} ya existian.')

if __name__ == '__main__': main()
