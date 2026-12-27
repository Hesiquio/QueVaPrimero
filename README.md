# QueVaPrimero — *Dios antes que todo*

App nativa de Android (**Kotlin + Jetpack Compose**) **100% offline**, diseñada para personas que deseamos poner a Dios primero, con la **Biblia completa en Versión Biblia Libre (VBL)**, el plan guiado **"Empezar por Jesús"**, **Modo Libro de ahorro de batería**, **Ambiente Musical Devocional** y **herramientas de enfoque sin culpa**.

## Plan de Lectura: *Empezar por Jesús* (124 capítulos · 4,903 versículos)
1. **Etapa 1 — Fundamentos de la Fe:** 1 Juan, 2 Juan y 3 Juan
2. **Etapa 2 — Identidad Profunda de Jesús:** Evangelio de Juan
3. **Etapa 3 — Vida y Obra Histórica de Jesús:** Marcos, Mateo y Lucas
4. **Etapa 4 — Impacto de Jesús en el Mundo:** Hechos de los Apóstoles

## Características principales (v1.4.0)
- **🎵 Ambiente Musical Devocional (32 pistas instrumentales + Tu Música local):** Descarga opcionalmente por pista o por categoría **32 pistas libres de derechos** (**Himnos y Música Sacra**, **Guitarra Acústica Serena**, **Piano de Oración**, **Colección Quietud/Calming** y **Lluvia Natural**) o importa **carpetas enteras o canciones sueltas de tu teléfono** (`.mp3`, `.m4a`, `.ogg`, `.wav`, `.flac`). Incluye mini-reproductor dentro del lector con volumen independiente, lista continua/repetir/aleatorio y **atenuación automática (*audio ducking*)** cuando activas el Audio Lectura TTS.
- **Biblia completa (66 libros · 1,189 capítulos · 31,086 versículos VBL) 100% offline:** La instalación inicial viene limpia y liviana (~4.3 MB) con VBL, pestaña **Biblia** (Antiguo y Nuevo Testamento) y buscador instantáneo SQLite FTS4 con filtros y salto directo por cita (ej. `Salmos 23`, `Romanos 8:28`).
- **Paquetes de Estudio y Traducciones Opcionales (en Ajustes):** Descarga 1 sola vez solo lo que necesites y úsalo offline: **Reina-Valera 1909**, **Biblia en Español Sencillo (BES)**, **Biblia Libre para el Mundo (BLM)**, **Griego Koiné Original (SBLGNT)**, **Hebreo Original (WLC)** e **Interlineal + Léxico Strong (STEPBible) + Referencias Cruzadas (OpenBible)**.
- **Taller de Estudio y Prédica (Exégesis · Hermenéutica · Homilética):** Analiza cualquier versículo en su idioma original (con léxico español offline integrado), prepara bosquejos en 3 pasos claros, predica con **Modo Púlpito** (pantalla siempre encendida, cronómetro discreto y checklist interactivo) y comparte en **4 formatos**: **PDF elegante**, **WhatsApp**, **Markdown (`.md`)** y **archivo importable `.qvp-estudio.json`**.
- **Versículo del Día (385+ versículos VBL):** Tarjeta diaria en *Inicio* con opción de versículo al azar, lectura en su capítulo, copiado rápido y tarjeta PNG.
- **20 Medallas con Promesa y Esperanza:** Cada medalla desbloquea una promesa bíblica en VBL como ancla de esperanza en el tiempo fiel de Dios.
- **Auto Backup a tu Google Drive + Exportación:** Android Auto Backup (incluyendo tus estudios y prédicas), exportación/envío directo `.md` y respaldo/restauración `.qvp.json`.
- **Modo Libro (Ahorro) + Modo Enfoque:** Fondo Negro Puro AMOLED (`#000000`), Papel E-Ink, paginación por toque, brillo independiente, micro-lecturas (2–4 min), regla de enfoque inteligente opcional, pausa serena (*"Dios antes que todo"*), captura **⚡ Pensamiento rápido**, tipografías offline (*Lexend*, *Atkinson Hyperlegible*, *Literata*), audio lectura TTS sincronizada, **Widget Glance** y **recordatorio con `TimePicker`** persistente tras reinicios.
- **Aviso automático de actualizaciones:** Comprueba silenciosamente en GitHub Releases (cuando hay conexión) si existe una nueva versión disponible, y permite buscar actualizaciones manualmente desde *Ajustes*.

## Instalación
Descarga el archivo `.apk` desde la sección **[Releases](https://github.com/Hesiquio/QueVaPrimero/releases/latest)** en tu teléfono Android y habilita *"Instalar aplicaciones desconocidas"* si Android lo solicita. Al actualizar instalando el nuevo APK encima, conservas todo tu progreso, notas, estudios y medallas.

## Compilar desde código fuente
```bash
./gradlew test assembleRelease
```

## Apoyar este proyecto y Opiniones ☕
**QueVaPrimero** es 100% gratuita, sin anuncios ni cuentas. Si ha sido de bendición para tu vida y te nace invitar un café para seguir mejorándola:
- **Mercado Pago:** https://link.mercadopago.com.mx/cafedehesiquio
- **PayPal:** https://www.paypal.com/paypalme/hesiquiozarate
- **Opiniones, sugerencias o contacto:** hesiquiozarate@gmail.com

## Créditos y Licencias
- **Versión Biblia Libre (VBL / Spanish Free Bible Version):** Copyright © 2018–2020 Free Bible Ministry, Inc. Traducción: Dr. Jonathan Gallagher y Shelly Barrios de Ávila. Fuente: [eBible.org](https://ebible.org/details.php?id=spavbl). Licencia: **Creative Commons Attribution-ShareAlike 4.0 International ([CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/))**.
- **Griego Koiné del Nuevo Testamento (SBLGNT):** Copyright © 2010 Society of Biblical Literature y Logos Bible Software. Licencia: **CC BY 4.0**.
- **Léxicos Breves Strong (TBESH / TBESG):** STEPBible.org / Tyndale House, Cambridge. Licencia: **CC BY 4.0**.
- **Referencias Cruzadas Bíblicas:** OpenBible.info / Free Use Bible API (`bible.helloao.org`). Licencia: **CC BY 4.0**.
- **Paquetes de Dominio Público (descarga opcional):** Reina-Valera 1909 (`spa_r09`), Biblia en Español Sencillo (`spa_bes`), Biblia Libre para el Mundo (`spa_blm`), Hebreo Original Westminster Leningrad Codex (`hbo_wlc`) y BSB Interlinear (`bsb-interlinear`).
- **Música instrumental y sonidos ambientales (descarga opcional vía Wikimedia Commons):** Kevin MacLeod (`incompetech.com`, CC BY 2.0 / CC BY 3.0), Jason Shaw (`Audionautix`, CC BY 3.0), Aitua (CC BY-SA 4.0), Liam Riley / The Fitzcarraldos (CC BY-SA 3.0), Effib (CC BY-SA 3.0), USAF Band Strolling Strings y Cori Samuel / PDSounds (Dominio Público).
- **Tipografías incluidas:** Lexend, Atkinson Hyperlegible y Literata (**SIL Open Font License 1.1**).
- *Aviso: App de lectura y estudio bíblico; no sustituye orientación pastoral, médica ni profesional.*
