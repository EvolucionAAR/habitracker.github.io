# DESIGN.md — Habit Tracker

Reglas de diseño de la app. Todo lo nuevo se hace siguiendo esto, para que la app se vea pareja en cualquier pantalla y con cualquier skin.

## 1. Principios
- **Ordenado y alineado:** mismas columnas y bordes entre filas; tamaños de texto parejos en una misma fila.
- **Entra en PC sin barra:** las pantallas y menús se ven completos en una PC común (1366×650). En el celular se puede bajar.
- **Legible siempre:** el texto contrasta con el fondo en todas las skins y en el modo claro y oscuro. Nada por debajo de `--fs-xs`.
- **Menús simples:** pocos botones; lo nuevo va en la sección donde uno lo buscaría.
- **Sin carteles del navegador:** nada de `alert`, `confirm` ni `prompt`. Usar `openGenericModal` y los avisos propios.
- **Nada de barras deslizantes nativas:** usar botones, grillas o controles propios.
- **Iconos con grilla de emojis**, nunca con un campo de texto.
- **Plata:** el `$` siempre a la izquierda; nunca sumar monedas distintas.
- **Nunca perder datos:** al sincronizar gana el último cambio del usuario; las migraciones conservan todo.
- **Dibujos detallados:** personajes, animales y escenas con volumen (luz, sombra, contorno del mismo color más oscuro), nunca planos y simples.

## 2. Colores
Siempre con variables, nunca un color fijo para texto o fondos de la interfaz:

| Variable | Uso |
|---|---|
| `--bg-body` | fondo general y de los campos |
| `--bg-surface` | tarjetas y ventanas |
| `--bg-surface-hover` | botones secundarios, chips, cajas |
| `--text-main` | texto principal |
| `--text-muted` | texto secundario y etiquetas |
| `--border-color` | bordes finos |
| `--primary` / `--on-primary` | acción principal y su texto |
| `--success` | cumplido (verde) |
| `--danger` | fallé / borrar (rojo) |
| `--hc` | color propio de cada hábito (tarjetas) |

Fondos de color: `color-mix(in srgb, <color> 15–22%, var(--bg-surface))`. Texto sobre colores fuertes: `#fff`.

## 3. Letras
Escala única (`:root`):

| Variable | Tamaño | Para |
|---|---|---|
| `--fs-xs` | 0.68rem | etiquetas chicas, categorías, chips |
| `--fs-sm` | 0.76rem | textos secundarios, ayudas |
| `--fs-md` | 0.86rem | texto normal, botones |
| `--fs-lg` | 1rem | títulos de tarjeta |
| `--fs-xl` | 1.25rem | títulos de ventana |
| `--fs-num` | 1.4rem | números grandes (estadísticas) |

- Pesos: 600 texto, 700 títulos y botones, 800 números.
- Etiquetas en mayúsculas solo para categorías chicas, con `letter-spacing: .04em`.

## 4. Espacios y bordes
- Espacios: `--sp-1` 4px · `--sp-2` 8px · `--sp-3` 12px · `--sp-4` 16px · `--sp-5` 24px.
- Bordes redondeados: `--r-sm` 8px (iconos, botones chicos) · `--r-md` 12px (botones, campos) · `--r-lg` 16px (tarjetas) · `--r-xl` 20px (ventanas) · `--r-pill` (chips).
- Chips y badges: alto `--chip-h` (22px; 20px en PC), texto `--fs-xs`, todos iguales en una misma fila.
- Botones táctiles: mínimo 34px de alto en PC y 40px en el celular.

## 5. Componentes
- **Ventanas:** `openGenericModal(título, contenido)`; en PC las anchas usan `modal-wide` y dos o tres columnas en vez de alargarse hacia abajo.
- **Interruptores:** `.hd-toggle` + `.switch-toggle`.
- **Elegir entre opciones:** botones en fila (`.hd-seg`) o grilla de tarjetas con emoji (`.wx-opt`), nunca listas desplegables.
- **Tarjeta de hábito:** icono 28px (PC) · nombre `--fs-lg` · chips a la derecha · grilla · barra de progreso con mes y %.

## 6. Movimiento
- Animaciones con `transform` y `opacity` (no frenan el celular).
- Todo lo que se mueve respeta `prefers-reduced-motion`.
- Efectos pesados (lluvia, niebla, luces) se pueden apagar desde la app.

## 7. Antes de entregar
1. Probar en PC (1366×650) y celular (390×800).
2. Revisar con capturas: alineado, legible, sin barra en PC.
3. Correr las pruebas de sincronización (7 OK).
4. Subir con título `[Habit Tracker] …` y resumen de cambios.
