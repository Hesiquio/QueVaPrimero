# QueVaPrimero — *Dios antes que todo*

App nativa de Android (**Kotlin + Jetpack Compose**) **100% offline** para leer el Nuevo Testamento con el plan guiado **"Empezar por Jesús"**, utilizando la **Versión Biblia Libre (VBL)**, diseñada especialmente con **Modo Kindle de ahorro de batería** y **enfoque amigable para TDAH**.

## Plan de Lectura: *Empezar por Jesús* (124 capítulos · 4,903 versículos)
1. **Etapa 1 — Fundamentos de la Fe:** 1 Juan, 2 Juan y 3 Juan
2. **Etapa 2 — Identidad Profunda de Jesús:** Evangelio de Juan
3. **Etapa 3 — Vida y Obra Histórica de Jesús:** Marcos, Mateo y Lucas
4. **Etapa 4 — Impacto de Jesús en el Mundo:** Hechos de los Apóstoles

## Características principales
- **100% Offline sin cuentas ni servidores:** Texto bíblico completo VBL, buscador instantáneo SQLite FTS4, tipografías y audio integrados en el dispositivo.
- **Auto Backup a tu Google Drive + Exportación:**
  - Configurado con **Android Auto Backup** (`backup_rules.xml` y `data_extraction_rules.xml` + Room en modo `TRUNCATE`) para respaldar tu progreso, subrayados, notas y medallas automáticamente en tu cuenta personal de Google Drive.
  - **Exportación a Markdown (`.md`)** de todo tu cuaderno de estudio (compatible con Obsidian, Notion o impresión).
  - **Respaldo y restauración completa (`.qvp.json`)** mediante el selector nativo de Android.
- **Modo Kindle (ahorro real de batería):**
  - Fondo **Negro Puro AMOLED (`#000000`)** y modo **Papel E-Ink** en escala de grises mate.
  - **Paginación por toque** en bordes izquierdo/derecho sin scroll infinito.
  - Control de **brillo independiente** dentro del lector, **modo inmersivo** y opción de **cero animaciones**.
- **Diseño amigable para TDAH:**
  - **Micro-lecturas (2–4 min)** que dividen capítulos largos en bloques manejables.
  - **Regla de enfoque** que atenúa los versículos vecinos para no perder el renglón.
  - Botón único **"Continuar donde me quedé"** + rescate **"¿Dónde íbamos?"** y pausa serena inicial (*"Dios antes que todo"*).
  - Botón **⚡ Pensamiento rápido** para capturar ideas sin perder el hilo.
  - **Tipografías anti-fatiga offline:** Lexend, Atkinson Hyperlegible y Literata.
  - **Audio lectura sincronizada offline** (Android `TextToSpeech` en español) que resalta el versículo activo.
  - **Constancia sin culpa:** días acumulados y meta semanal flexible (sin rachas punitivas).
- **Aprendizaje activo y Cuaderno:**
  - 4 colores de subrayado con significado, notas ancladas a versículos, preguntas de comprensión, reflexiones personales, tarjetas de conexión entre libros y glosario interactivo de 24 términos.
  - **Compartir versículo como tarjeta PNG** minimalista.
  - **16 Medallas con propósito** (incluyendo *Dios antes que todo* y *Volver al Camino*).
  - **Widget nativo en pantalla de inicio** (Jetpack Glance) y **recordatorio diario local** (WorkManager).

## Instalación
Descarga el archivo `.apk` desde la sección **[Releases](https://github.com/Hesiquio/QueVaPrimero/releases)** en tu teléfono Android y habilita *"Instalar aplicaciones desconocidas"* si Android lo solicita.

## Compilar desde código fuente
```bash
./gradlew test assembleRelease
```

## Créditos y Licencia del Texto Bíblico
- **Texto bíblico:** *Versión Biblia Libre (VBL / Spanish Free Bible Version)*, Copyright © 2018–2020 Free Bible Ministry, Inc. Traducción: Dr. Jonathan Gallagher y Shelly Barrios de Ávila. Fuente: [eBible.org](https://ebible.org/details.php?id=spavbl). Licenciada bajo **Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0)**.
- **Tipografías incluidas:** Lexend, Atkinson Hyperlegible y Literata (SIL Open Font License).
