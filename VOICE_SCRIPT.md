# Guion de doblaje - SlendyTubbies: MoonWatch

Cada fila es un archivo de audio a grabar o generar. Colocalo en `src/main/resources/assets/slendytubbies/sounds/` con la ruta indicada.
Si un archivo no existe, el mod usa un sonido de reemplazo de Minecraft. Variantes opcionales: `idle-2.ogg`, `idle-3.ogg`...

## Formato obligatorio
- `.ogg` (Vorbis), **mono**, 44100 Hz. (Estéreo no se atenúa con la distancia.)
- Conversión: `ffmpeg -i entrada.wav -ac 1 -ar 44100 -c:a libvorbis -q:a 5 salida.ogg`
- Usá voces con licencia que permita uso en un mod (revisá los términos de tu generador de voz o actor).

## Tinky Winky
**Dirección de voz:** Voz suave, aguda y timida, tono infantil calido, con pausas.

| Archivo | Línea | Tipo |
|---|---|---|
| `voice/tinky/hello.ogg` | Eh-oh... hola. ¿Vos sos nuevo en las colinas? Qué bueno verte. | diálogo |
| `voice/tinky/who.ogg` | Soy Tinky Winky. Me gusta caminar despacito y llevar mi bolso. Siempre cuido de los demás. | diálogo |
| `voice/tinky/afraid.ogg` | Algo raro pasa de noche. Los otros ya no se ríen... y me miran sin ojos. Tengo miedo. | diálogo |
| `voice/tinky/promise.ogg` | ¿De verdad? Entonces... me quedo cerca tuyo. Gracias. Eh-oh. | diálogo |
| `voice/tinky/tame.ogg` | Hola otra vez, amigo. Estoy a tu lado. ¿Qué necesitás? | diálogo |
| `voice/tinky/hint.ogg` | Mirá, yo no sé mucho, pero... seguí lo que te dice el Announcer. Él sabe más que nosotros. | diálogo |
| `voice/tinky/calm.ogg` | Ven, un abrazo grande. Respirá hondo. Ya pasó, ya pasó. ¿Mejor? | diálogo |
| `voice/tinky/calm_no.ogg` | Ya te di un abrazo hace un ratito. Tenés que descansar de verdad, ¿sí? | diálogo |
| `voice/tinky/act1.ogg` | Despertamos todos juntos esta mañana. El campamento es seguro de día. De noche... no te alejes. | diálogo |
| `voice/tinky/act2.ogg` | Hay un lugar de piedra con ojos de vidrio. Las cámaras. Dicen que ahí se esconden las respuestas. | diálogo |
| `voice/tinky/act3.ogg` | Ya no son mis amigos... ya no. Hay que usar esa sierra, aunque me duela decirlo. | diálogo |
| `voice/tinky/act4.ogg` | El Dome... es donde empezó todo. Po está ahí, pero no es Po. Prometeme que vas a volver. | diálogo |
| `voice/tinky/act5.ogg` | Se terminó. La luna está tranquila. Gracias por salvarnos. Eh-oh, qué lindo es el silencio. | diálogo |
| `voice/tinky/idle.ogg` | Eh-oh... | ambiente |
| `voice/tinky/hurt.ogg` | ¡Ay! | ambiente |
| `voice/tinky/death.ogg` | Adiós... eh-oh... | ambiente |
| `voice/tinky/happy.ogg` | ¡Gracias! ¡Un abrazo grande! | ambiente |
| `voice/tinky/scared.ogg` | ¡Eh-oh! ¡Algo malo se acerca! | ambiente |

## Dipsy
**Dirección de voz:** Voz firme, algo gruñona pero tierna, ritmo seguro.

| Archivo | Línea | Tipo |
|---|---|---|
| `voice/dipsy/hello.ogg` | ¡Eh! ¿Quién anda ahí? Ah, un humano. Está bien, pasá, pero no toques mi sombrero. | diálogo |
| `voice/dipsy/who.ogg` | Soy Dipsy, y yo hago lo que quiero. Nadie me dice qué hacer. Bueno... casi nadie. | diálogo |
| `voice/dipsy/afraid.ogg` | ¿Miedo yo? ¡Para nada! Solo que... esa cosa verde que se parece a mí me da escalofríos. | diálogo |
| `voice/dipsy/promise.ogg` | Está bien, está bien. Te sigo. Pero que quede claro que yo te elijo a vos, no al revés. | diálogo |
| `voice/dipsy/tame.ogg` | Acá estoy. Tu compañero de aventuras más terco. Decime qué hacemos. | diálogo |
| `voice/dipsy/hint.ogg` | Yo digo que hay que pelear. Pero si querés pensar: escuchá al Announcer y revisá las notas. | diálogo |
| `voice/dipsy/calm.ogg` | Dale, apoyate un rato en mi hombro. Ni una palabra a nadie, eh. Respirá. | diálogo |
| `voice/dipsy/calm_no.ogg` | ¡Ya te consolé hace nada! Dormí un poco, hombre. Yo hago guardia. | diálogo |
| `voice/dipsy/act1.ogg` | Me desperté con el cielo rojo y mi sombrero torcido. Mala señal. Quedate cerca del fuego. | diálogo |
| `voice/dipsy/act2.ogg` | Hay una instalación por ahí, al norte o al sur. En fin, hay una. Llevate las muestras raras y las notas. | diálogo |
| `voice/dipsy/act3.ogg` | Mi otro yo anda suelto, sin sombrero y sin alma. Si lo ves, usá la motosierra. Con gusto. | diálogo |
| `voice/dipsy/act4.ogg` | Vamos al Dome. Yo me quedo cuidando la entrada. Vos hacé lo que tengas que hacer. | diálogo |
| `voice/dipsy/act5.ogg` | ¡Lo lograste! Ahora sí, ¿me devolvés mi sombrero? Ah, es tuyo ahora. Bueno, está bien. | diálogo |
| `voice/dipsy/idle.ogg` | Hmpf. | ambiente |
| `voice/dipsy/hurt.ogg` | ¡Ouch! | ambiente |
| `voice/dipsy/death.ogg` | Mi sombrero... | ambiente |
| `voice/dipsy/happy.ogg` | Está bien, me caés bien. | ambiente |
| `voice/dipsy/scared.ogg` | ¡No estoy asustado! ...Bueno, un poquito. | ambiente |

## Laa-Laa
**Dirección de voz:** Voz alegre, cantarina, muy expresiva.

| Archivo | Línea | Tipo |
|---|---|---|
| `voice/laalaa/hello.ogg` | ¡Hola, hola, hola! Soy yo, Laa-Laa. ¿Querés jugar con mi pelota? ¿O mejor cantamos? | diálogo |
| `voice/laalaa/who.ogg` | Soy Laa-Laa y siempre tengo una canción lista. Cuando canto, hasta la noche se pone menos fea. | diálogo |
| `voice/laalaa/afraid.ogg` | Hoy no puedo cantar. Cuando canto, esas cosas me escuchan y vienen. Shhh, hablemos bajito. | diálogo |
| `voice/laalaa/promise.ogg` | ¡Ay, qué lindo! Voy a cantar bajito solo para vos. Gracias, gracias, gracias. | diálogo |
| `voice/laalaa/tame.ogg` | ¡Mi amigo favorito! ¿Hacemos algo divertido? ¿O algo no tan divertido pero importante? | diálogo |
| `voice/laalaa/hint.ogg` | Hmm, hmm... la-la-la. Ah, sí: hay que reunir notas, usar cámaras y juntar custard mala. | diálogo |
| `voice/laalaa/calm.ogg` | Cerrá los ojos. La, la, la... pensá en pelotitas y sol. ¿Mejor? ¡Qué bien! | diálogo |
| `voice/laalaa/calm_no.ogg` | Ya te canté la canción de calma. Una vez por rato, así funciona la magia. | diálogo |
| `voice/laalaa/act1.ogg` | ¡Qué hermosa mañana! Pero el cielo se puso raro. Quedate cerca, las colinas cambian de noche. | diálogo |
| `voice/laalaa/act2.ogg` | Vi unas cajas con ojos que miran todo. Seguro ahí está la historia de lo que nos pasó. | diálogo |
| `voice/laalaa/act3.ogg` | Ay, ya no me gusta jugar a las escondidas. Los otros ahora juegan de verdad, y duele. | diálogo |
| `voice/laalaa/act4.ogg` | Voy a cantar para darte coraje. La-la-la. Vas a ganar, lo sé. ¡Lo sé! | diálogo |
| `voice/laalaa/act5.ogg` | ¡Terminó! ¡Podemos cantar fuerte otra vez! Gracias, gracias, mil gracias. | diálogo |
| `voice/laalaa/idle.ogg` | La-la-la... | ambiente |
| `voice/laalaa/hurt.ogg` | ¡Ay, ay! | ambiente |
| `voice/laalaa/death.ogg` | Ya no puedo cantar... | ambiente |
| `voice/laalaa/happy.ogg` | ¡Yupi! ¡Somos amigos! | ambiente |
| `voice/laalaa/scared.ogg` | ¡Shhh! ¡Vienen! | ambiente |

## Po
**Dirección de voz:** Voz rapida, energetica, entusiasta, aguda.

| Archivo | Línea | Tipo |
|---|---|---|
| `voice/po/hello.ogg` | ¡Hola hola! ¡Soy Po! ¿Viste mi scooter? ¡Es rapidísimo! ¡Vamos a dar una vuelta! | diálogo |
| `voice/po/who.ogg` | Soy Po, la más rápida de las colinas. Llevo mensajes de un lado a otro, ¡zum! | diálogo |
| `voice/po/afraid.ogg` | Ayer vi a alguien igual a mí, pero... roto. Rojo oscuro. Corrí hasta que no pude más. | diálogo |
| `voice/po/promise.ogg` | ¡Sí! ¡Con vos no tengo miedo! ¡Pero corrés más lento que yo, eh! | diálogo |
| `voice/po/tame.ogg` | ¡Capitán! Decime a dónde vamos. Tengo la scooter lista. ¡Y buena energía! | diálogo |
| `voice/po/hint.ogg` | ¡Rápido, rápido! Notas, cámaras, custards malas, motosierra y Dome. ¡Ese es el plan! | diálogo |
| `voice/po/calm.ogg` | ¡Alto, alto! Respirá conmigo: uno... dos... tres. ¡Listo! ¿Mejor? ¡Zum! | diálogo |
| `voice/po/calm_no.ogg` | ¡Ya te ayudé hace poquito! Tené paciencia, ¡yo también aprendí a esperar! | diálogo |
| `voice/po/act1.ogg` | ¡Buenos días! Recorrí el campamento tres veces ya. Todo tranquilo... por ahora. ¡Zum! | diálogo |
| `voice/po/act2.ogg` | Vi una base abandonada con muchas cámaras. ¡Ni se te ocurra ir sin luz! | diálogo |
| `voice/po/act3.ogg` | ¡Vienen más y más! ¡Ya no puedo con tantos! Aguantá, y usá esa sierra con ganas. | diálogo |
| `voice/po/act4.ogg` | Ahí está mi otro yo, en el Dome. No es mi culpa, ¿verdad? Decime que no es mi culpa. | diálogo |
| `voice/po/act5.ogg` | ¡Lo hiciste! ¡Mi otro yo ya descansa! ¡Gracias, amigo, gracias! | diálogo |
| `voice/po/idle.ogg` | ¡Zum, zum! | ambiente |
| `voice/po/hurt.ogg` | ¡Auch! | ambiente |
| `voice/po/death.ogg` | Mi scooter... | ambiente |
| `voice/po/happy.ogg` | ¡Sííí! ¡Vamos! | ambiente |
| `voice/po/scared.ogg` | ¡Corré! ¡Corré! | ambiente |

## White Tubbie
**Dirección de voz:** Voz grave, calma, casi monotona, con leve estatica/glitch.

| Archivo | Línea | Tipo |
|---|---|---|
| `voice/white/hello.ogg` | Quedate... detrás de mí. Todavía no sé si sos amigo o enemigo. | diálogo |
| `voice/white/who.ogg` | Me llaman White Tubbie. Fui el científico de MoonWatch. Ahora vigilo. No duermo. | diálogo |
| `voice/white/afraid.ogg` | No siento miedo. Siento... ruido. Una estática que no se calla. Ellos la oyen también. | diálogo |
| `voice/white/promise.ogg` | Entonces te protejo. Es lo único que sé hacer bien. No te alejes. | diálogo |
| `voice/white/tame.ogg` | Presente. Dame una orden y la cumplo. Mientras respire, nada te toca. | diálogo |
| `voice/white/hint.ogg` | Objetivo claro: pistas, muestras, cámaras. Luego el arma. Luego el origen. En ese orden. | diálogo |
| `voice/white/calm.ogg` | Quedate quieto. Escuchá mi voz. La estática se va. Respirá. Ahora mejor. | diálogo |
| `voice/white/calm_no.ogg` | Ya te calmé hace poco. No abuses. Descansá de verdad. Yo vigilo. | diálogo |
| `voice/white/act1.ogg` | El campamento es el único punto seguro. Si ves rojo en el horizonte, volvé de inmediato. | diálogo |
| `voice/white/act2.ogg` | En la instalación quedaron mis registros y muestras. Hay zonas oscuras. Llevá luz y mantené la calma. | diálogo |
| `voice/white/act3.ogg` | Ahora vienen en grupos. Yo me ocupo de los que pueda. Vos concentrate en los fuertes. | diálogo |
| `voice/white/act4.ogg` | El Dome. Slendy Po cambia a mitad del combate. Cuando cambie, retrocedé y esperá el momento. | diálogo |
| `voice/white/act5.ogg` | Misión cumplida. La estática se fue. Por primera vez escucho... nada. Gracias. | diálogo |
| `voice/white/idle.ogg` | Hmm... | ambiente |
| `voice/white/hurt.ogg` | Tsk. | ambiente |
| `voice/white/death.ogg` | ...señal... perdida. | ambiente |
| `voice/white/happy.ogg` | Protegeré... todo. | ambiente |
| `voice/white/scared.ogg` | Peligro. Detrás de mí. | ambiente |

## El Announcer
**Dirección de voz:** Voz robotica/institucional, neutra, con filtro de radio.

| Archivo | Línea | Tipo |
|---|---|---|
| `voice/announcer/act0.ogg` | Señal restablecida. Bienvenido, operador. | diálogo |
| `voice/announcer/act1.ogg` | Bienvenido a MoonWatch. Permanecé cerca del campamento. No salgas de noche. Repito: no salgas de noche. | diálogo |
| `voice/announcer/act2.ogg` | Infección detectada en la instalación. Recolectá muestras. Usá las cámaras de seguridad. | diálogo |
| `voice/announcer/act3.ogg` | Los sujetos están corrompidos. Se recomienda el uso de motosierra. Defendé el campamento. | diálogo |
| `voice/announcer/act4.ogg` | El origen está en el Tubby Dome. Terminá con él. Es la única forma. | diálogo |
| `voice/announcer/act5.ogg` | Gracias, operador. La luna vuelve a estar tranquila. Fin de la transmisión. | diálogo |
| `voice/announcer/who.ogg` | Soy El Announcer. La voz de MoonWatch. Observo y registro. Nunca duermo. | diálogo |
| `voice/announcer/hint.ogg` | Consultando registro. Seguí las instrucciones del acto actual. Revisá tu estado con el comando de estado. | diálogo |

## Slendy Tinky
**Dirección de voz:** Version corrupta: pitch -25%, distorsion, susurro, reverb y respiracion.

| Archivo | Línea | Tipo |
|---|---|---|
| `voice/s_tinky/idle.ogg` | Tubby... custard... | ambiente |
| `voice/s_tinky/aggro.ogg` | Dormí... conmigo... | ambiente |
| `voice/s_tinky/hurt.ogg` | ¡Aaagh! | ambiente |
| `voice/s_tinky/death.ogg` | ...luna... | ambiente |

## Slendy Dipsy
**Dirección de voz:** Version corrupta: grave, rasposa, distorsion, reverb.

| Archivo | Línea | Tipo |
|---|---|---|
| `voice/s_dipsy/idle.ogg` | Mi sombrero... | ambiente |
| `voice/s_dipsy/aggro.ogg` | ¡Dámelo! | ambiente |
| `voice/s_dipsy/hurt.ogg` | ¡Grrr! | ambiente |
| `voice/s_dipsy/death.ogg` | ...sombrero... | ambiente |

## Slendy Laa-Laa
**Dirección de voz:** Version corrupta: cantarina pero desafinada, susurro inquietante.

| Archivo | Línea | Tipo |
|---|---|---|
| `voice/s_laalaa/idle.ogg` | La... la... la... | ambiente |
| `voice/s_laalaa/aggro.ogg` | ¿Jugamos? | ambiente |
| `voice/s_laalaa/hurt.ogg` | ¡Ay, ay, ay! | ambiente |
| `voice/s_laalaa/death.ogg` | ...pelota... | ambiente |

## Slendy Po
**Dirección de voz:** Version corrupta: rapida y rota, voces superpuestas, distorsion fuerte.

| Archivo | Línea | Tipo |
|---|---|---|
| `voice/s_po/idle.ogg` | Zum... zum... | ambiente |
| `voice/s_po/aggro.ogg` | ¡Corré más rápido! | ambiente |
| `voice/s_po/hurt.ogg` | ¡Aaah! | ambiente |
| `voice/s_po/death.ogg` | No... duermas... | ambiente |
| `voice/s_po/phase2.ogg` | ¡YA NO SOY PO! | ambiente |
| `voice/s_po/taunt1.ogg` | No podés escapar. | ambiente |
| `voice/s_po/taunt2.ogg` | Tu cordura se rompe, ¿la oís? | ambiente |
| `voice/s_po/taunt3.ogg` | Dormí... dormí... | ambiente |
| `voice/s_po/taunt4.ogg` | Todos terminan acá. | ambiente |

## Motosierra (efectos)
**Dirección de voz:** Efectos de sonido (SFX), sin voz: motor de motosierra real, cortos y sin silencios al inicio.

| Archivo | Línea | Tipo |
|---|---|---|
| `voice/chainsaw/rev.ogg` | Rugido de motor (0.4 s, se repite mientras mantenes clic derecho) | efecto |
| `voice/chainsaw/hit.ogg` | Cadena cortando carne y hueso (0.5 s) | efecto |

