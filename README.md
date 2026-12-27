# QueVaPrimero — *Dios antes que todo*

App nativa de Android (**Kotlin + Jetpack Compose**) **100% offline** para leer el Nuevo Testamento con el plan guiado **"Empezar por Jesús"**, utilizando la **Versión Biblia Libre (VBL)**, diseñada especialmente con **Modo Kindle de ahorro de batería** y **enfoque amigable para TDAH**.

## Plan de Lectura: *Empezar por Jesús* (124 capítulos · 4,903 versículos)
1. **Etapa 1 — Fundamentos de la Fe:** 1 Juan, 2 Juan y 3 Juan
2. **Etapa 2 — Identidad Profunda de Jesús:** Evangelio de Juan
3. **Etapa 3 — Vida y Obra Histórica de Jesús:** Marcos, Mateo y Lucas
4. **Etapa 4 — Impacto de Jesús en el Mundo:** Hechos de los Apóstoles

## Características principales (v1.1.0)
- **Biblia completa (66 libros · 1,189 capítulos · 31,086 versículos VBL) 100% offline:** Además del plan guiado *Empezar por Jesús*, incluye la pestaña **Biblia** (Antiguo y Nuevo Testamento) y buscador instantáneo SQLite FTS4 con filtros y salto directo por cita (ej. `Salmos 23`, `Romanos 8:28`).
- **Versículo del Día (385+ versículos VBL):** Tarjeta diaria en *Inicio* con opción de versículo al azar, lectura en su capítulo, copiado rápido y tarjeta PNG.
- **18 Medallas con Promesa y Esperanza:** Cada medalla desbloquea una promesa bíblica en VBL como ancla de esperanza en el tiempo fiel de Dios (con opción de copiar, compartir tarjeta o abrir su capítulo).
- **Auto Backup a tu Google Drive + Exportación:**
  - Configurado con **Android Auto Backup** (`backup_rules.xml` y `data_extraction_rules.xml` + Room en modo `TRUNCATE`) para respaldar tu progreso, subrayados, notas y medallas automáticamente en tu cuenta personal de Google Drive.
  - **Exportación y envío directo en Markdown (`.md`)** (guardar en Archivos o compartir directo a WhatsApp/Correo/Drive).
  - **Respaldo y restauración completa (`.qvp.json`)** mediante el selector nativo de Android.
- **Modo Kindle (ahorro real de batería):**
  - Fondo **Negro Puro AMOLED (`#000000`)** y modo **Papel E-Ink** en escala de grises mate.
  - **Paginación por toque** en bordes izquierdo/derecho sin scroll infinito, **brillo independiente**, **modo inmersivo** y opción de **cero animaciones**.
- **Diseño amigable para TDAH:**
  - **Micro-lecturas (2–4 min)**, **regla de enfoque**, botón **"Continuar donde me quedé"**, rescate **"¿Dónde íbamos?"**, pausa serena inicial (*"Dios antes que todo"*), captura **⚡ Pensamiento rápido**, **tipografías offline** (*Lexend*, *Atkinson Hyperlegible*, *Literata*), **audio lectura sincronizada offline** (TTS) y **constancia sin culpa**.
- **Aprendizaje activo y utilidades:**
  - 4 colores de subrayado, notas por versículo, botón **Copiar versículo**, **desmarcar lectura** si se tocó por error, preguntas de comprensión, reflexiones, conexiones entre libros, glosario (24 términos), tarjetas PNG, **Widget Glance** y **recordatorio diario con reloj libre (TimePicker)** persistente tras reinicios (`BOOT_COMPLETED`).

## Instalación
Descarga el archivo `.apk` desde la sección **[Releases](https://github.com/Hesiquio/QueVaPrimero/releases)** en tu teléfono Android y habilita *"Instalar aplicaciones desconocidas"* si Android lo solicita.

## Compilar desde código fuente
```bash
./gradlew test assembleRelease
```

## Créditos y Licencia del Texto Bíblico
- **Texto bíblico:** *Versión Biblia Libre (VBL / Spanish Free Bible Version)*, Copyright © 2018–2020 Free Bible Ministry, Inc. Traducción: Dr. Jonathan Gallagher y Shelly Barrios de Ávila. Fuente: [eBible.org](https://ebible.org/details.php?id=spavbl). Licenciada bajo **Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0)**.
- **Tipografías incluidas:** Lexend, Atkinson Hyperlegible y Literata (SIL Open Font License).
