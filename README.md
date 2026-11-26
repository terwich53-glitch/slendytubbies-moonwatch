# SlendyTubbies: MoonWatch Java Edition (NeoForge 1.21.1)

## Estado
- [x] Modulo 1: base del proyecto
- [x] Modulo 2: Cordura / Insomnio (attachment, sync, HUD, umbrales, screamers, config, comandos)
- [x] Modulo 3: entidades (modelos voxel por codigo, sin GeckoLib)
- [x] Modulo 4: objetos y bloques
- [x] Modulo 5: Modo Historia (4 actos + final)

## Compilar y probar
1. Java 21. Si queres, abri la carpeta con IntelliJ IDEA (importa Gradle solo).
2. `./gradlew runClient`  (primero copia el `gradlew` + carpeta `gradle/` de un MDK oficial de NeoForge 1.21.1)
3. En el mundo (con cheats): `/moonwatch sanity set 20` y `/moonwatch screamer test`
4. Jar final: `./gradlew build` -> build/libs/

## Config
- `slendytubbies-client.toml`: screamerMode (OFF/REDUCED/FULL), showSanityHud, sanityVignette
- `slendytubbies-common.toml`: cooldown de screamers y valores de drenaje/regeneracion

## Jugar
- Al entrar a un mundo nuevo arranca el Acto 1 solo (se construye un campamento a 6 bloques).
- Doma Tubbies con Tubby Toast (pan + azucar). Custard Machine: azucar, huevo, balde de leche, clic con mano vacia.
- Comandos: `/moonwatch story set <0-5>`, `reset`, `complete`, `status`; `/moonwatch sanity set <n>`; `/moonwatch screamer test`.
- Pestana creativa "SlendyTubbies: MoonWatch" con todo (incluye huevos de spawn).

## Voces y dialogos
- **Hablar:** clic derecho (mano vacia) a un Tubby abre una conversacion con opciones; agachado + clic sienta/levanta a tu Tubby domado. El Announcer tambien conversa (clic en el bloque).
- Los dialogos cambian segun el acto de la historia. "Me siento mal" recupera cordura (con enfriamiento de 5 min).
- Las lineas estan en `VOICE_SCRIPT.md` (119 audios, con direccion de voz por personaje).
- Para poner voces: guarda cada `.ogg` (mono, 44100 Hz) en `src/main/resources/assets/slendytubbies/sounds/voice/<personaje>/<nombre>.ogg`
  y corre `python3 tools/gen_sounds.py` (GitHub lo hace solo al compilar). Sin audios, usa sonidos de Minecraft.
- Para editar dialogos: cambia `tools/gen_dialogue.py` y corre `python3 tools/gen_dialogue.py && python3 tools/gen_sounds.py`.

## Motosierra
- Modelo 3D con textura propia (`tools/gen_chainsaw.py` la regenera). Clic izquierdo: golpe normal. **Mantener clic derecho: modo motor** (corta todo adelante, mas dano a Slendytubbies, gasta durabilidad). No daña a los Teletubbies.
- Sonidos: `voice/chainsaw/rev.ogg` y `hit.ogg` (ver VOICE_SCRIPT.md); sin ellos usa sonidos de Minecraft.

## Voces con IA (un clic en GitHub)
1. En GitHub: pestaña **Actions** -> **Generar voces con IA y compilar** -> **Run workflow** -> motor `piper` (gratis).
2. Genera las 119 voces (cada personaje con su voz y efectos), las guarda en el repo y compila el jar (Artifacts: `...-jar-con-voces`).
3. Mejor calidad: crea una cuenta en ElevenLabs, pone los `voice_id` en `tools/voices.json`, agrega el secreto `ELEVENLABS_API_KEY`
   (Settings -> Secrets and variables -> Actions) y corre el flujo con motor `elevenlabs`.
4. Los `.ogg` que ya existan no se pisan (marcá "force" para regenerarlos). Voces propias: guardalas en `sounds/voice/<personaje>/`.
- Efectos de la motosierra: `python3 tools/gen_chainsaw_sfx.py` (ya incluidos).

## Animaciones
- **Teletubbies:** caminan (se balancean), corren (inclinados, brazos agitados), nadan (cuerpo horizontal con brazada), se asustan (brazos arriba, temblor) y hablan (boca que se abre y se cierra, asienten y gesticulan mientras dura la voz del dialogo).
- **Transformacion:** una Custard Infectada dada a un Tubby (o `/moonwatch infect`, o el inicio del Acto 3 con los Tubbies salvajes) lo estira, lo hace temblar y lo deforma durante 4 s hasta que se convierte en su Slendytubby. White Tubbie es inmune.
- **Motosierra:** al mantener clic derecho la cadena se mueve (textura animada), la mano vibra y sale humo.
- Vistas previas: `python3 tools/preview_anim.py` y `python3 tools/gen_chainsaw.py`.
