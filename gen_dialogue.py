#!/usr/bin/env python3
"""Fuente unica de dialogos y voces. Genera dialogue.json, voice_events.json, textos de idioma y VOICE_SCRIPT.md"""
import json, os
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
A = ROOT + '/src/main/resources/assets/slendytubbies'

NAMES = {'tinky': 'Tinky Winky', 'dipsy': 'Dipsy', 'laalaa': 'Laa-Laa', 'po': 'Po', 'white': 'White Tubbie',
         'announcer': 'El Announcer', 'chainsaw': 'Motosierra (efectos)', 's_tinky': 'Slendy Tinky', 's_dipsy': 'Slendy Dipsy', 's_laalaa': 'Slendy Laa-Laa', 's_po': 'Slendy Po'}
DIRECTION = {
 'tinky': 'Voz suave, aguda y timida, tono infantil calido, con pausas.',
 'dipsy': 'Voz firme, algo gruñona pero tierna, ritmo seguro.',
 'laalaa': 'Voz alegre, cantarina, muy expresiva.',
 'po': 'Voz rapida, energetica, entusiasta, aguda.',
 'white': 'Voz grave, calma, casi monotona, con leve estatica/glitch.',
 'announcer': 'Voz robotica/institucional, neutra, con filtro de radio.',
 's_tinky': 'Version corrupta: pitch -25%, distorsion, susurro, reverb y respiracion.',
 's_dipsy': 'Version corrupta: grave, rasposa, distorsion, reverb.',
 's_laalaa': 'Version corrupta: cantarina pero desafinada, susurro inquietante.',
 's_po': 'Version corrupta: rapida y rota, voces superpuestas, distorsion fuerte.',
 'chainsaw': 'Efectos de sonido (SFX), sin voz: motor de motosierra real, cortos y sin silencios al inicio.'}

FRIENDLY = {
 'tinky': dict(
  hello="Eh-oh... hola. ¿Vos sos nuevo en las colinas? Qué bueno verte.",
  who="Soy Tinky Winky. Me gusta caminar despacito y llevar mi bolso. Siempre cuido de los demás.",
  afraid="Algo raro pasa de noche. Los otros ya no se ríen... y me miran sin ojos. Tengo miedo.",
  promise="¿De verdad? Entonces... me quedo cerca tuyo. Gracias. Eh-oh.",
  tame="Hola otra vez, amigo. Estoy a tu lado. ¿Qué necesitás?",
  hint="Mirá, yo no sé mucho, pero... seguí lo que te dice el Announcer. Él sabe más que nosotros.",
  calm="Ven, un abrazo grande. Respirá hondo. Ya pasó, ya pasó. ¿Mejor?",
  calm_no="Ya te di un abrazo hace un ratito. Tenés que descansar de verdad, ¿sí?",
  act1="Despertamos todos juntos esta mañana. El campamento es seguro de día. De noche... no te alejes.",
  act2="Hay un lugar de piedra con ojos de vidrio. Las cámaras. Dicen que ahí se esconden las respuestas.",
  act3="Ya no son mis amigos... ya no. Hay que usar esa sierra, aunque me duela decirlo.",
  act4="El Dome... es donde empezó todo. Po está ahí, pero no es Po. Prometeme que vas a volver.",
  act5="Se terminó. La luna está tranquila. Gracias por salvarnos. Eh-oh, qué lindo es el silencio."),
 'dipsy': dict(
  hello="¡Eh! ¿Quién anda ahí? Ah, un humano. Está bien, pasá, pero no toques mi sombrero.",
  who="Soy Dipsy, y yo hago lo que quiero. Nadie me dice qué hacer. Bueno... casi nadie.",
  afraid="¿Miedo yo? ¡Para nada! Solo que... esa cosa verde que se parece a mí me da escalofríos.",
  promise="Está bien, está bien. Te sigo. Pero que quede claro que yo te elijo a vos, no al revés.",
  tame="Acá estoy. Tu compañero de aventuras más terco. Decime qué hacemos.",
  hint="Yo digo que hay que pelear. Pero si querés pensar: escuchá al Announcer y revisá las notas.",
  calm="Dale, apoyate un rato en mi hombro. Ni una palabra a nadie, eh. Respirá.",
  calm_no="¡Ya te consolé hace nada! Dormí un poco, hombre. Yo hago guardia.",
  act1="Me desperté con el cielo rojo y mi sombrero torcido. Mala señal. Quedate cerca del fuego.",
  act2="Hay una instalación por ahí, al norte o al sur. En fin, hay una. Llevate las muestras raras y las notas.",
  act3="Mi otro yo anda suelto, sin sombrero y sin alma. Si lo ves, usá la motosierra. Con gusto.",
  act4="Vamos al Dome. Yo me quedo cuidando la entrada. Vos hacé lo que tengas que hacer.",
  act5="¡Lo lograste! Ahora sí, ¿me devolvés mi sombrero? Ah, es tuyo ahora. Bueno, está bien."),
 'laalaa': dict(
  hello="¡Hola, hola, hola! Soy yo, Laa-Laa. ¿Querés jugar con mi pelota? ¿O mejor cantamos?",
  who="Soy Laa-Laa y siempre tengo una canción lista. Cuando canto, hasta la noche se pone menos fea.",
  afraid="Hoy no puedo cantar. Cuando canto, esas cosas me escuchan y vienen. Shhh, hablemos bajito.",
  promise="¡Ay, qué lindo! Voy a cantar bajito solo para vos. Gracias, gracias, gracias.",
  tame="¡Mi amigo favorito! ¿Hacemos algo divertido? ¿O algo no tan divertido pero importante?",
  hint="Hmm, hmm... la-la-la. Ah, sí: hay que reunir notas, usar cámaras y juntar custard mala.",
  calm="Cerrá los ojos. La, la, la... pensá en pelotitas y sol. ¿Mejor? ¡Qué bien!",
  calm_no="Ya te canté la canción de calma. Una vez por rato, así funciona la magia.",
  act1="¡Qué hermosa mañana! Pero el cielo se puso raro. Quedate cerca, las colinas cambian de noche.",
  act2="Vi unas cajas con ojos que miran todo. Seguro ahí está la historia de lo que nos pasó.",
  act3="Ay, ya no me gusta jugar a las escondidas. Los otros ahora juegan de verdad, y duele.",
  act4="Voy a cantar para darte coraje. La-la-la. Vas a ganar, lo sé. ¡Lo sé!",
  act5="¡Terminó! ¡Podemos cantar fuerte otra vez! Gracias, gracias, mil gracias."),
 'po': dict(
  hello="¡Hola hola! ¡Soy Po! ¿Viste mi scooter? ¡Es rapidísimo! ¡Vamos a dar una vuelta!",
  who="Soy Po, la más rápida de las colinas. Llevo mensajes de un lado a otro, ¡zum!",
  afraid="Ayer vi a alguien igual a mí, pero... roto. Rojo oscuro. Corrí hasta que no pude más.",
  promise="¡Sí! ¡Con vos no tengo miedo! ¡Pero corrés más lento que yo, eh!",
  tame="¡Capitán! Decime a dónde vamos. Tengo la scooter lista. ¡Y buena energía!",
  hint="¡Rápido, rápido! Notas, cámaras, custards malas, motosierra y Dome. ¡Ese es el plan!",
  calm="¡Alto, alto! Respirá conmigo: uno... dos... tres. ¡Listo! ¿Mejor? ¡Zum!",
  calm_no="¡Ya te ayudé hace poquito! Tené paciencia, ¡yo también aprendí a esperar!",
  act1="¡Buenos días! Recorrí el campamento tres veces ya. Todo tranquilo... por ahora. ¡Zum!",
  act2="Vi una base abandonada con muchas cámaras. ¡Ni se te ocurra ir sin luz!",
  act3="¡Vienen más y más! ¡Ya no puedo con tantos! Aguantá, y usá esa sierra con ganas.",
  act4="Ahí está mi otro yo, en el Dome. No es mi culpa, ¿verdad? Decime que no es mi culpa.",
  act5="¡Lo hiciste! ¡Mi otro yo ya descansa! ¡Gracias, amigo, gracias!"),
 'white': dict(
  hello="Quedate... detrás de mí. Todavía no sé si sos amigo o enemigo.",
  who="Me llaman White Tubbie. Fui el científico de MoonWatch. Ahora vigilo. No duermo.",
  afraid="No siento miedo. Siento... ruido. Una estática que no se calla. Ellos la oyen también.",
  promise="Entonces te protejo. Es lo único que sé hacer bien. No te alejes.",
  tame="Presente. Dame una orden y la cumplo. Mientras respire, nada te toca.",
  hint="Objetivo claro: pistas, muestras, cámaras. Luego el arma. Luego el origen. En ese orden.",
  calm="Quedate quieto. Escuchá mi voz. La estática se va. Respirá. Ahora mejor.",
  calm_no="Ya te calmé hace poco. No abuses. Descansá de verdad. Yo vigilo.",
  act1="El campamento es el único punto seguro. Si ves rojo en el horizonte, volvé de inmediato.",
  act2="En la instalación quedaron mis registros y muestras. Hay zonas oscuras. Llevá luz y mantené la calma.",
  act3="Ahora vienen en grupos. Yo me ocupo de los que pueda. Vos concentrate en los fuertes.",
  act4="El Dome. Slendy Po cambia a mitad del combate. Cuando cambie, retrocedé y esperá el momento.",
  act5="Misión cumplida. La estática se fue. Por primera vez escucho... nada. Gracias."),
}
ANNOUNCER = {
 'act0': "Señal restablecida. Bienvenido, operador.",
 'act1': "Bienvenido a MoonWatch. Permanecé cerca del campamento. No salgas de noche. Repito: no salgas de noche.",
 'act2': "Infección detectada en la instalación. Recolectá muestras. Usá las cámaras de seguridad.",
 'act3': "Los sujetos están corrompidos. Se recomienda el uso de motosierra. Defendé el campamento.",
 'act4': "El origen está en el Tubby Dome. Terminá con él. Es la única forma.",
 'act5': "Gracias, operador. La luna vuelve a estar tranquila. Fin de la transmisión.",
 'who': "Soy El Announcer. La voz de MoonWatch. Observo y registro. Nunca duermo.",
 'hint': "Consultando registro. Seguí las instrucciones del acto actual. Revisá tu estado con el comando de estado.",
}
AMBIENT_FRIENDLY = {  # kind -> linea por personaje
 'tinky': dict(idle="Eh-oh...", hurt="¡Ay!", death="Adiós... eh-oh...", happy="¡Gracias! ¡Un abrazo grande!", scared="¡Eh-oh! ¡Algo malo se acerca!"),
 'dipsy': dict(idle="Hmpf.", hurt="¡Ouch!", death="Mi sombrero...", happy="Está bien, me caés bien.", scared="¡No estoy asustado! ...Bueno, un poquito."),
 'laalaa': dict(idle="La-la-la...", hurt="¡Ay, ay!", death="Ya no puedo cantar...", happy="¡Yupi! ¡Somos amigos!", scared="¡Shhh! ¡Vienen!"),
 'po': dict(idle="¡Zum, zum!", hurt="¡Auch!", death="Mi scooter...", happy="¡Sííí! ¡Vamos!", scared="¡Corré! ¡Corré!"),
 'white': dict(idle="Hmm...", hurt="Tsk.", death="...señal... perdida.", happy="Protegeré... todo.", scared="Peligro. Detrás de mí."),
}
AMBIENT_SLENDY = {
 's_tinky': dict(idle="Tubby... custard...", aggro="Dormí... conmigo...", hurt="¡Aaagh!", death="...luna..."),
 's_dipsy': dict(idle="Mi sombrero...", aggro="¡Dámelo!", hurt="¡Grrr!", death="...sombrero..."),
 's_laalaa': dict(idle="La... la... la...", aggro="¿Jugamos?", hurt="¡Ay, ay, ay!", death="...pelota..."),
 's_po': dict(idle="Zum... zum...", aggro="¡Corré más rápido!", hurt="¡Aaah!", death="No... duermas...",
              phase2="¡YA NO SOY PO!", taunt1="No podés escapar.", taunt2="Tu cordura se rompe, ¿la oís?",
              taunt3="Dormí... dormí...", taunt4="Todos terminan acá."),
}
HINTS = {
 0: "Entrá a un mundo para comenzar la historia.",
 1: "Domá un Tubby con Tubby Toast (pan + azúcar) y derrotá a la primera infección cuando caiga la noche.",
 2: "Usá cámaras en 3 lugares distintos, leé 5 notas y llevá 3 custards infectadas.",
 3: "Derrotá a 8 Slendytubbies. La motosierra la suelta Slendy Dipsy.",
 4: "Viajá al Tubby Dome y vencé a Slendy Po. Cuando cambie de forma, cuidado con su aura.",
 5: "Historia completada. Podés seguir explorando en modo libre.",
}
CHOICES = {'who': "¿Quién sos?", 'afraid': "¿Estás bien?", 'promise': "Voy a protegerte.",
           'story': "¿Qué pasó en las colinas?", 'hint': "Necesito un consejo.",
           'calm': "Me siento mal (recuperar cordura).", 'sit': "Sentate / seguime.",
           'thanks': "Gracias.", 'back': "Volver.", 'close': "Cerrar.", 'what_now': "¿Qué hago ahora?"}

nodes, texts, events, script = {}, {}, [], []
def C(key, nxt, action='NONE'): return {"key": key, "next": nxt, "action": action}
def node(id_, speaker, text, choices):
    nodes[id_] = {"speaker": speaker, "chars": len(text), "choices": choices}
    texts['dlg.' + id_] = text
    events.append('voice.' + id_)
    sp, key = id_.split('.', 1)
    script.append((sp, f'voice/{sp}/{key}.ogg', text, 'diálogo'))

for c, L in FRIENDLY.items():
    node(f'{c}.hello', c, L['hello'], [C('who', f'{c}.who'), C('afraid', f'{c}.afraid'), C('close', '')])
    node(f'{c}.who', c, L['who'], [C('story', '@act'), C('back', '@menu')])
    node(f'{c}.afraid', c, L['afraid'], [C('promise', f'{c}.promise'), C('back', '@menu')])
    node(f'{c}.promise', c, L['promise'], [C('close', '')])
    node(f'{c}.tame', c, L['tame'], [C('story', '@act'), C('hint', f'{c}.hint', 'HINT'),
         C('calm', f'{c}.calm', 'CALM'), C('sit', '', 'SIT'), C('close', '')])
    node(f'{c}.hint', c, L['hint'], [C('back', '@menu'), C('close', '')])
    node(f'{c}.calm', c, L['calm'], [C('back', '@menu'), C('close', '')])
    node(f'{c}.calm_no', c, L['calm_no'], [C('back', '@menu'), C('close', '')])
    for a in range(1, 6):
        node(f'{c}.act{a}', c, L[f'act{a}'], [C('thanks', '@menu'), C('close', '')])
for a in range(6):
    node(f'announcer.act{a}', 'announcer', ANNOUNCER[f'act{a}'],
         [C('who', 'announcer.who'), C('what_now', 'announcer.hint', 'HINT'), C('close', '')])
node('announcer.who', 'announcer', ANNOUNCER['who'], [C('back', '@menu'), C('close', '')])
node('announcer.hint', 'announcer', ANNOUNCER['hint'], [C('back', '@menu'), C('close', '')])

subtitles = {}
for c, kinds in AMBIENT_FRIENDLY.items():
    for k, line in kinds.items():
        ev = f'voice.{c}.{k}'; events.append(ev); subtitles[f'subtitles.slendytubbies.{ev}'] = f'{NAMES[c]}: {line}'
        script.append((c, f'voice/{c}/{k}.ogg', line, 'ambiente'))
for c, kinds in AMBIENT_SLENDY.items():
    for k, line in kinds.items():
        ev = f'voice.{c}.{k}'; events.append(ev); subtitles[f'subtitles.slendytubbies.{ev}'] = f'{NAMES[c]}: {line}'
        script.append((c, f'voice/{c}/{k}.ogg', line, 'ambiente'))

for k, line in (('rev', 'Rugido de motor (0.4 s, se repite mientras mantenes clic derecho)'), ('hit', 'Cadena cortando carne y hueso (0.5 s)')):
    ev = f'voice.chainsaw.{k}'; events.append(ev); subtitles[f'subtitles.slendytubbies.{ev}'] = 'Motosierra: ' + ('ruge' if k == 'rev' else 'corta')
    script.append(('chainsaw', f'voice/chainsaw/{k}.ogg', line, 'efecto'))

lang = {}
for k, n in NAMES.items(): lang[f'slendytubbies.speaker.{k}'] = n
for k, t in CHOICES.items(): lang[f'dlg.choice.{k}'] = t
for a, t in HINTS.items(): lang[f'slendytubbies.hint.act{a}'] = t
for i in range(1, 5): lang[f'slendytubbies.taunt.po.{i}'] = '<Slendy Po> ' + AMBIENT_SLENDY['s_po'][f'taunt{i}']
lang['slendytubbies.taunt.po.phase2'] = '<Slendy Po> ' + AMBIENT_SLENDY['s_po']['phase2']
lang.update(texts); lang.update(subtitles)

def wj(p, o):
    with open(p, 'w', encoding='utf-8') as f: json.dump(o, f, indent=1, ensure_ascii=False)
wj(A + '/dialogue.json', nodes)
wj(A + '/voice_events.json', events)
for f in ('es_ar', 'es_es', 'en_us'):
    p = f'{A}/lang/{f}.json'; d = json.load(open(p, encoding='utf-8')) if os.path.exists(p) else {}
    d.update(lang); wj(p, d)

with open(ROOT + '/VOICE_SCRIPT.md', 'w', encoding='utf-8') as f:
    f.write('# Guion de doblaje - SlendyTubbies: MoonWatch\n\n')
    f.write('Cada fila es un archivo de audio a grabar o generar. Colocalo en `src/main/resources/assets/slendytubbies/sounds/` con la ruta indicada.\n')
    f.write('Si un archivo no existe, el mod usa un sonido de reemplazo de Minecraft. Variantes opcionales: `idle-2.ogg`, `idle-3.ogg`...\n\n')
    f.write('## Formato obligatorio\n- `.ogg` (Vorbis), **mono**, 44100 Hz. (Estéreo no se atenúa con la distancia.)\n')
    f.write('- Conversión: `ffmpeg -i entrada.wav -ac 1 -ar 44100 -c:a libvorbis -q:a 5 salida.ogg`\n')
    f.write('- Usá voces con licencia que permita uso en un mod (revisá los términos de tu generador de voz o actor).\n\n')
    by = {}
    for sp, path, line, kind in script: by.setdefault(sp, []).append((path, line, kind))
    for sp, rows in by.items():
        f.write(f'## {NAMES[sp]}\n**Dirección de voz:** {DIRECTION[sp]}\n\n| Archivo | Línea | Tipo |\n|---|---|---|\n')
        for path, line, kind in rows: f.write(f'| `{path}` | {line} | {kind} |\n')
        f.write('\n')
wj(ROOT + '/tools/voice_lines.json', [{"speaker": sp, "file": path, "text": line, "kind": kind} for sp, path, line, kind in script if sp != 'chainsaw'])
print('nodes', len(nodes), 'events', len(events), 'script rows', len(script))
