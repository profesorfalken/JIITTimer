# JIIT Timer — paquete listo para Play Console

Versión: **2.3.0** (`versionCode` 5)
Paquete: `com.profesorfalken.jiittimer`
Fecha de comprobación: 9 de diciembre de 2026.

Este documento reúne lo que hay que pegar o subir en cada pantalla de Play Console. Los textos localizados completos están en `store/listing-<idioma>.md`, pero **para copiar y pegar usa los archivos de texto plano de `store/play-text/<idioma>/`**. Así se conservan los saltos de línea y las viñetas; copiar el Markdown renderizado los aplana.

## 0. Copiar y pegar sin perder formato

Para cada idioma:

- `store/play-text/<idioma>/app-name.txt`
- `store/play-text/<idioma>/short-description.txt`
- `store/play-text/<idioma>/full-description.txt`
- `store/play-text/<idioma>/whats-new.txt`

Abre el `.txt` en un editor, selecciona todo y pégalo en el campo correspondiente. No copies encabezados `##`, bloques de código ni líneas `Character count`. Instrucciones completas: `store/play-text/README.md`.

## 1. Identidad de la app

| Campo | Valor |
|---|---|
| Nombre | `JIIT Timer` |
| Idioma predeterminado | English (United States) |
| Tipo | App |
| Precio | Gratis |
| Categoría | Health & Fitness |
| Paquete | `com.profesorfalken.jiittimer` |
| Versión | `2.3.0` (`versionCode` 5) |
| Correo de contacto | El email de desarrollador de tu cuenta |
| Sitio web (opcional) | `https://github.com/profesorfalken/JIITTimer` |
| Política de privacidad | `https://profesorfalken.github.io/JIITTimer/privacy-policy.html` |

La política está verificada y responde HTTP 200.

## 2. Assets

| Asset | Archivo | Especificación |
|---|---|---|
| Icono | `store/icon-512.png` | 512×512 PNG, RGB, sin transparencia |
| Gráfico destacado | `store/feature-graphic-1024x500.png` | 1024×500 PNG, RGB |
| Captura 1 — configuración | `store/screenshots/phone-01-setup.png` | 1080×1920 PNG, RGB |
| Captura 2 — entrenamiento | `store/screenshots/phone-02-timer.png` | 1080×1920 PNG, RGB |
| Captura 3 — pausa | `store/screenshots/phone-03-paused.png` | 1080×1920 PNG, RGB |
| Captura 4 — ajustes | `store/screenshots/phone-04-settings.png` | 1080×1920 PNG, RGB |
| AAB | `app/build/outputs/bundle/release/app-release.aab` | Firmado con la upload key |

Los cuatro PNG de capturas ya están exportados sin canal alfa.

## 3. Ficha principal (English — default)

### App name

```text
JIIT Timer
```

### Short description

```text
Offline HIIT interval timer with programs, sound cues and background controls.
```

### Full description

```text
JIIT Timer is a clean, offline interval timer for HIIT workouts. Set your prepare, work, rest, rounds and cool down times, save the program, and start training.

No account. No ads. No tracking. Everything stays on your device.

FEATURES

• Custom workout programs
Create, rename and reuse programs with your own work, rest, rounds, prepare and cool down times.

• Accurate interval timer
A drift-free timer based on elapsed real time keeps your workout on schedule, even if the app is busy or the screen is off.

• Compact configuration
Collapse the timing sections you do not need, and expand them with one tap.

• Pause, resume and skip
Pause at any time, resume exactly where you stopped, or skip to the next interval.

• Works in the background
A persistent notification keeps the timer running while you use other apps or turn off the screen, with Pause, Resume, Skip and Stop controls.

• Sound and vibration cues
Soft chime cues for work, rest and the 3-2-1 countdown, with optional vibration. Test both from Settings and turn either one off whenever you want.

• Built for the gym
A large countdown, current round, next interval and total remaining time are visible at a glance, in light or dark mode.

• English and Spanish
The interface is available in both languages.

• Private by design
JIIT Timer does not use the internet, does not require an account and does not collect personal data.

JIIT Timer is an interval timer, not a medical device. Listen to your body and train within your limits.
```

### What's new

```text
2.3.0: collapsible timing cards, a clearer paused screen, large-font support, more reliable vibration (including Xiaomi/HyperOS), softer countdown cues and stability fixes.
```

### Category

`Health & Fitness`

### Contact details

Usa el correo de tu cuenta de desarrollador.

### Privacy policy

`https://profesorfalken.github.io/JIITTimer/privacy-policy.html`

## 4. Ficha en español

Archivo completo: `store/listing-es-ES.md`.

### Short description

```text
Temporizador HIIT sin conexión con programas y control en segundo plano.
```

### What's new

```text
2.3.0: tarjetas de tiempo plegables, pausa más clara, compatibilidad con fuentes grandes, vibración más fiable (incluido Xiaomi/HyperOS), avisos de cuenta atrás más suaves y correcciones de estabilidad.
```

La descripción completa y el resto de campos están en el archivo.

## 5. Otros idiomas

| Idioma | Archivo |
|---|---|
| Portugués (Brasil) | `store/listing-pt-BR.md` |
| Francés | `store/listing-fr-FR.md` |
| Alemán | `store/listing-de-DE.md` |
| Italiano | `store/listing-it-IT.md` |
| Japonés | `store/listing-ja-JP.md` |
| Coreano | `store/listing-ko-KR.md` |
| Chino simplificado | `store/listing-zh-CN.md` |
| Ruso | `store/listing-ru-RU.md` |

En Play Console: **Ficha de Play Store → Traducciones de la ficha → Administrar traducciones**. Copia cada archivo en su idioma.

La interfaz de la app solo está en inglés y español. Las fichas en otros idiomas se pueden publicar, pero la app seguirá mostrando la interfaz en inglés o español. Para el primer lanzamiento, inglés + español es lo más coherente.

## 6. Contenido de la app

| Sección | Respuesta |
|---|---|
| Política de privacidad | La URL del apartado 1 |
| Acceso a la app | Todas las funciones están disponibles sin acceso especial |
| Anuncios | No contiene anuncios |
| Clasificación de contenido | Cuestionario IARC; temporizador de fitness sin contenido sensible. Resultado esperado: público general |
| Público objetivo | 13+; no dirigida a niños |
| Seguridad de los datos | No se recopilan ni comparten datos |
| Apps de salud | No es dispositivo médico ni accede a datos de salud |
| Servicio en primer plano | `specialUse`; ver apartado 7 |
| Gobierno / noticias / finanzas / COVID | No aplica |

### Seguridad de los datos

- ¿La app recopila o comparte datos de usuario? **No.**
- ¿Los datos se cifran en tránsito? **No aplica**: la app no tiene permiso de internet.
- ¿Hay eliminación de datos? **No aplica**: no se recopilan datos.
- Programas y ajustes se guardan localmente con DataStore.
- Android puede incluir los datos locales en la copia de seguridad del dispositivo si el usuario tiene backup activado; eso lo controla el sistema, no la app.

## 7. Servicio en primer plano

Tipo: `specialUse`
Subtipo declarado en el manifest: `workout_timer`

Descripción para Play Console:

```text
JIIT Timer runs a user-started HIIT workout timer. The foreground service keeps the interval countdown and audio/vibration cues working when the app is in the background or the screen is off. It shows a persistent notification with Pause, Resume, Skip and Stop actions.
```

### Guion del vídeo de demostración

Graba 60–90 segundos en el Xiaomi:

1. Abre JIIT Timer y muestra la pantalla de configuración.
2. Inicia un entrenamiento.
3. Pulsa Home para dejar la app en segundo plano.
4. Baja la notificación y muestra Pausa, Reanudar, Saltar y Detener.
5. Apaga la pantalla o bloquea el teléfono unos segundos.
6. Vuelve a abrir la app y comprueba que el tiempo ha avanzado.
7. Detén el entrenamiento.

Sube el vídeo a YouTube como **no listado**, comprueba que se ve en una ventana privada y pega el enlace en la declaración. No uses diapositivas: Play quiere ver el servicio en uso.

## 8. Prueba cerrada: 12 testers / 14 días

Como la cuenta es personal y nueva, este paso es obligatorio antes de producción.

1. **Probar y publicar → Prueba cerrada**.
2. Crea la release y sube el AAB.
3. Añade al menos 12 testers por email o grupo de Google.
4. Comparte el enlace de opt-in.
5. Los 12 deben aceptar, instalar y **permanecer apuntados 14 días seguidos**.
6. Recoge feedback y corrige lo importante.

La prueba interna no cuenta para este requisito.

### Mensaje para los testers

```text
Hola:

Estoy preparando el lanzamiento de JIIT Timer, un temporizador HIIT offline sin anuncios ni cuentas. Necesito que me ayudes con la prueba cerrada de Google Play.

Solo tienes que abrir este enlace, aceptar la invitación e instalar la app:
[PEGA AQUÍ EL ENLACE DE OPT-IN]

Es importante que la mantengas instalada y sigas apuntado durante 14 días. Puedes usarla con cualquier entrenamiento corto y contarme si algo no funciona o si echas algo en falta.

Gracias.
```

## 9. Release de producción

- AAB: `app/build/outputs/bundle/release/app-release.aab`.
- Nombre de release: `2.3.0`.
- Notas de versión: `store/play-text/<idioma>/whats-new.txt`.
- Países: todos o los que quieras.
- Primer despliegue: 20 %; súbelo si no hay fallos.
- Play App Signing: actívalo en la primera subida.
- No subas un APK.

Si cambias código después de subir el AAB, incrementa `versionCode` y `versionName` antes de volver a compilar.

## 10. Checklist final

- [ ] La URL de privacidad abre sin login: `https://profesorfalken.github.io/JIITTimer/privacy-policy.html`
- [ ] App creada con el paquete correcto.
- [ ] Icono 512×512 subido.
- [ ] Gráfico destacado 1024×500 subido.
- [ ] 4 capturas subidas.
- [ ] Ficha en inglés y español completada.
- [ ] “Contenido de la app” completo.
- [ ] Declaración FGS y vídeo enviados.
- [ ] AAB 2.3.0 subido a prueba cerrada.
- [ ] 12 testers apuntados.
- [ ] 14 días completados.
- [ ] Acceso a producción solicitado y aprobado.
- [ ] Release de producción creada y revisada.
- [ ] Rollout iniciado.
