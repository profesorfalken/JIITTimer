# Textos planos para pegar en Play Console

Estos archivos `.txt` contienen **solo el texto final**, sin Markdown, sin encabezados y sin recuentos de caracteres. Están pensados para copiar y pegar directamente en Play Console.

No copies desde la vista renderizada de un `.md` ni desde el navegador: el renderizador puede juntar los saltos de línea y convertir las viñetas en un párrafo. Abre el `.txt` en un editor de texto, selecciona todo y cópialo.

## Estructura

Cada idioma tiene cuatro archivos:

| Archivo | Campo de Play Console |
|---|---|
| `app-name.txt` | Nombre de la aplicación |
| `short-description.txt` | Descripción breve |
| `full-description.txt` | Descripción completa |
| `whats-new.txt` | Novedades de la versión |

## Idiomas

| Código | Idioma |
|---|---|
| `en-US` | English (United States) |
| `es-ES` | Español (España) |
| `pt-BR` | Português (Brasil) |
| `fr-FR` | Français (France) |
| `de-DE` | Deutsch (Deutschland) |
| `it-IT` | Italiano (Italia) |
| `ja-JP` | 日本語 (日本) |
| `ko-KR` | 한국어 (대한민국) |
| `zh-CN` | 简体中文（中国） |
| `ru-RU` | Русский (Россия) |

## Cómo pegarlo

1. Abre el archivo `.txt` del idioma correcto en un editor de texto.
2. Selecciona todo y copia.
3. Pégalo en el campo correspondiente de Play Console.
4. No pegues los encabezados `##`, los bloques de código ni las líneas `Character count`.
5. La descripción breve debe quedar en una sola línea; es normal.
6. La descripción completa debe conservar los párrafos y las viñetas.

## Si estás en la traducción francesa

La interfaz de Play Console puede estar en francés sin que la ficha sea francesa. El idioma se elige en **Traducciones de la ficha**. Si estás editando la traducción `fr-FR`, usa `fr-FR/full-description.txt`; si estás editando la ficha principal inglesa, usa `en-US/full-description.txt`.

## Si aun así se pega todo junto

Comprueba antes de pegar que el texto del editor tiene líneas separadas. Si el portapapeles las ha perdido, vuelve a abrir el `.txt` con otro editor y copia de nuevo. No uses la opción “copiar como Markdown” ni copies desde una vista previa web.
