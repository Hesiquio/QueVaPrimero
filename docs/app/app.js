(() => {
  'use strict';

  const STORAGE_KEY = 'qvp_pwa_state_v1';
  const AUDIO = window.QvpAudio;

  // ---------- Runtime Data ----------
  let catalog = null;
  let dailyVerses = [];
  const bibleBooksMap = new Map(); // bookId -> { id, name, order, chapters: [{ c, verses: [{ v, t }] }] }
  let fullBibleLoaded = false;
  let fullBibleLoadingPromise = null;
  let deferredInstallPrompt = null;
  let toastTimer = null;
  let pulpitInterval = null;

  // ---------- Default Persistent User State (100% compatible with Android .qvp.json v2) ----------
  function defaultState() {
    return {
      prefs: {
        readerTheme: 'LIGHT', // LIGHT | SEPIA | AMOLED
        darkBatteryMode: false,
        fontOption: 'SANS', // SANS | SERIF
        fontSizePx: 19,
        lineHeight: 1.72,
        focusRule: false,
        lastBookId: '1JN',
        lastChapter: 1,
        weeklyGoalDays: 4,
        installBannerDismissed: false,
      },
      progress: [],      // { unitId, bookId, chapter, unitIndex, completedAt, completedHour }
      highlights: {},    // verseKey -> { verseKey, bookId, bookName, chapter, verse, colorKey, verseText, createdAt }
      notes: [],         // { id, verseKey, bookId, bookName, chapter, verse, content, createdAt, updatedAt }
      quickThoughts: [], // { id, bookId, bookName, chapter, verse, content, createdAt }
      reflections: {},   // promptKey ("bookId:chapter") -> { promptKey, bookId, chapter, question, answer, updatedAt }
      quizzes: {},       // quizKey ("bookId:chapter") -> { quizKey, bookId, chapter, selectedIndex, isCorrect, answeredAt }
      activityDays: {},  // epochDayString -> { epochDay, unitsCompleted, earliestHour }
      medals: {},        // medalId -> { medalId, unlockedAt }
      glossaryLookups: [], // termId[]
      studies: [],       // { id, title, passageRef, passageText, authorAndAudience, historicalContext, crossReferences, centralIdea, aboutGod, timelessPrinciple, introduction, outlinePoints: [{title,ref,explanation,illustration}], application, prayerCall, targetMinutes, createdAt, updatedAt }
    };
  }

  let state = loadState();

  // ---------- Ephemeral UI Navigation State ----------
  const ui = {
    view: 'HOME', // HOME | PLAN | BIBLE | NOTEBOOK | MEDALS | READER | PULPIT
    notebookTab: 'NOTES', // NOTES | HIGHLIGHTS | REFLECTIONS | THOUGHTS | STUDIES
    bibleTestament: 'ALL', // ALL | OLD | NEW
    bibleSelectedBookId: null,
    searchQuery: '',
    dailyIndex: 0,
    readerBookId: state.prefs.lastBookId || '1JN',
    readerChapter: state.prefs.lastChapter || 1,
    readerTargetVerse: null,
    readerFocusedVerse: null,
    pulpitStudyId: null,
    pulpitSeconds: 0,
    pulpitRunning: false,
    pulpitFontSize: 22,
    sheet: null, // { type, payload }
  };

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultState();
      const parsed = JSON.parse(raw);
      const base = defaultState();
      return {
        ...base,
        ...parsed,
        prefs: { ...base.prefs, ...(parsed.prefs || {}) },
      };
    } catch {
      return defaultState();
    }
  }

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      showToast('Espacio local lleno; exporta un respaldo.');
    }
  }

  function esc(str) {
    return String(str ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function normalizeText(s) {
    return String(s || '')
      .toLowerCase()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '');
  }

  function todayEpochDay() {
    const now = new Date();
    const localMidnight = Date.UTC(now.getFullYear(), now.getMonth(), now.getDate());
    return Math.floor(localMidnight / 86400000);
  }

  function dayOfYear() {
    const now = new Date();
    const start = new Date(now.getFullYear(), 0, 0);
    return Math.floor((now - start) / 86400000);
  }

  function showToast(msg) {
    const root = document.getElementById('toast-root');
    if (!root) return;
    root.innerHTML = `<div class="toast" role="status">${esc(msg)}</div>`;
    if (toastTimer) clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
      root.innerHTML = '';
    }, 2800);
  }

  function applyThemeAndTypography() {
    const theme = state.prefs.darkBatteryMode ? 'AMOLED' : (state.prefs.readerTheme || 'LIGHT');
    document.body.setAttribute('data-theme', theme);
    const meta = document.getElementById('theme-color-meta');
    if (meta) {
      meta.setAttribute('content', theme === 'AMOLED' ? '#000000' : theme === 'SEPIA' ? '#F5ECD8' : '#1B4332');
    }
    const root = document.documentElement;
    root.style.setProperty(
      '--reader-font',
      state.prefs.fontOption === 'SERIF'
        ? 'Georgia, "Times New Roman", serif'
        : '"Plus Jakarta Sans", -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif'
    );
    root.style.setProperty('--reader-size', `${state.prefs.fontSizePx || 19}px`);
    root.style.setProperty('--reader-lh', String(state.prefs.lineHeight || 1.72));
  }

  // ---------- Catalog & Bible Helpers ----------
  function isInGuidedPlan(bookId) {
    return catalog.planBooks.some((b) => b.id === bookId);
  }

  function getBookMeta(bookId) {
    return (
      catalog.planBooks.find((b) => b.id === bookId) ||
      catalog.allBooks.find((b) => b.id === bookId) ||
      catalog.planBooks[0]
    );
  }

  function getStageForBook(bookId) {
    const pb = catalog.planBooks.find((b) => b.id === bookId);
    if (!pb) return null;
    return catalog.stages.find((s) => s.number === pb.stageNumber) || catalog.stages[0];
  }

  function getStudyGuide(bookId, chapter) {
    const key = `${bookId}:${chapter}`;
    if (catalog.curatedGuides[key]) return catalog.curatedGuides[key];
    const book = getBookMeta(bookId);
    const stage = getStageForBook(bookId);
    const where = !stage
      ? `Lectura libre en ${book.name}. Subraya y anota lo que hable hoy a tu corazón.`
      : chapter > 1
        ? `Seguimos avanzando en ${book.name} (capítulo ${chapter} de ${book.chapters}).`
        : `Comenzamos ${book.name} dentro de la Etapa ${stage.number} (${stage.title}).`;
    return {
      bookId,
      chapter,
      title: `${book.name} ${chapter}`,
      contextSummary: book.tagline || `Estudio de ${book.name} ${chapter}`,
      whereWereWe: where,
      reflectionPrompt: `¿Qué palabra o enseñanza de ${book.name} ${chapter} puedes aplicar hoy en tu vida?`,
      quiz: stage
        ? {
            key,
            question: `¿Cuál es la actitud central que invita a vivir ${book.name} ${chapter}?`,
            options: [
              'Conocer más a Jesús y poner a Dios primero en la vida diaria',
              'Leer de prisa sin detenerse a reflexionar',
              'Guardar la fe solo como teoría sin amor práctico',
            ],
            correctIndex: 0,
            explanation: 'Toda la Escritura nos acerca al corazón de Dios y transforma nuestra vida cotidiana.',
          }
        : null,
    };
  }

  function completedChapterSet() {
    return new Set(state.progress.map((p) => `${p.bookId}:${p.chapter}`));
  }

  function isChapterDone(bookId, chapter) {
    return completedChapterSet().has(`${bookId}:${chapter}`);
  }

  function nextUncompletedTarget(fromBookId, fromChapter) {
    if (!isInGuidedPlan(fromBookId)) return null;
    const done = completedChapterSet();
    const ordered = [];
    for (const b of catalog.planBooks) {
      for (let c = 1; c <= b.chapters; c++) {
        ordered.push({ bookId: b.id, chapter: c });
      }
    }
    const idx = ordered.findIndex((x) => x.bookId === fromBookId && x.chapter === fromChapter);
    if (idx >= 0) {
      for (let i = idx + 1; i < ordered.length; i++) {
        if (!done.has(`${ordered[i].bookId}:${ordered[i].chapter}`)) return ordered[i];
      }
      for (let i = 0; i < idx; i++) {
        if (!done.has(`${ordered[i].bookId}:${ordered[i].chapter}`)) return ordered[i];
      }
    }
    return null;
  }

  function advanceSavedPositionIfCompleted() {
    const bId = state.prefs.lastBookId;
    const ch = state.prefs.lastChapter;
    if (isInGuidedPlan(bId) && isChapterDone(bId, ch)) {
      const next = nextUncompletedTarget(bId, ch);
      if (next) {
        state.prefs.lastBookId = next.bookId;
        state.prefs.lastChapter = next.chapter;
        saveState();
      }
    }
  }

  async function ensureFullBibleLoaded() {
    if (fullBibleLoaded) return true;
    if (fullBibleLoadingPromise) return fullBibleLoadingPromise;
    fullBibleLoadingPromise = fetch('./data/vbl_bible.json')
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (data && Array.isArray(data.books)) {
          data.books.forEach((b) => bibleBooksMap.set(b.id, b));
          fullBibleLoaded = true;
        }
        return fullBibleLoaded;
      })
      .catch(() => false);
    return fullBibleLoadingPromise;
  }

  async function getChapterVerses(bookId, chapter) {
    if (!bibleBooksMap.has(bookId)) {
      await ensureFullBibleLoaded();
    }
    const book = bibleBooksMap.get(bookId);
    if (!book) return [];
    const chObj = book.chapters.find((c) => c.c === chapter);
    return chObj ? chObj.verses : [];
  }

  // ---------- Medals Evaluation (20 Real Medals) ----------
  function evaluateMedals() {
    const doneChapters = completedChapterSet();
    const planChaptersDone = catalog.planBooks.reduce((acc, b) => {
      let c = 0;
      for (let i = 1; i <= b.chapters; i++) {
        if (doneChapters.has(`${b.id}:${i}`)) c++;
      }
      return acc + c;
    }, 0);

    const stageComplete = (num) => {
      const st = catalog.stages.find((s) => s.number === num);
      if (!st) return false;
      return st.bookIds.every((bid) => {
        const b = getBookMeta(bid);
        for (let i = 1; i <= b.chapters; i++) {
          if (!doneChapters.has(`${bid}:${i}`)) return false;
        }
        return true;
      });
    };

    const activeDays = Object.values(state.activityDays);
    const earlyBird = activeDays.some((d) => d.earliestHour < 9);
    const hlColors = new Set(Object.values(state.highlights).map((h) => h.colorKey));
    const otBookIds = new Set(catalog.allBooks.filter((b) => b.testament === 'OLD').map((b) => b.id));
    const planIds = new Set(catalog.planBooks.map((b) => b.id));
    const exploredBookIds = new Set([
      ...state.progress.map((p) => p.bookId),
      ...Object.values(state.highlights).map((h) => h.bookId),
      ...state.notes.map((n) => n.bookId),
    ]);
    const otExplored = Array.from(exploredBookIds).some((id) => otBookIds.has(id));
    const extraBooksCount = Array.from(exploredBookIds).filter((id) => !planIds.has(id)).length;

    const rules = {
      first_step: state.progress.length >= 1,
      stage_1: stageComplete(1),
      stage_2: stageComplete(2),
      stage_3: stageComplete(3),
      stage_4: stageComplete(4),
      plan_complete: planChaptersDone >= 124,
      early_bird: earlyBird,
      consistent_3: activeDays.length >= 3,
      consistent_7: activeDays.length >= 7,
      consistent_30: activeDays.length >= 30,
      comeback: activeDays.length >= 2,
      scribe: state.notes.length >= 10,
      rainbow: hlColors.size >= 4,
      reflective: Object.keys(state.reflections).length >= 15,
      explorer: state.glossaryLookups.length >= 10,
      quick_mind: state.quickThoughts.length >= 5,
      quiz_master: Object.keys(state.quizzes).length >= 5,
      ot_explorer: otExplored,
      full_bible: extraBooksCount >= 3,
      exegete: state.studies.length >= 1,
      preacher: state.studies.length >= 3,
    };

    const newlyUnlocked = [];
    for (const medal of catalog.medals) {
      if (rules[medal.id] && !state.medals[medal.id]) {
        state.medals[medal.id] = { medalId: medal.id, unlockedAt: Date.now() };
        newlyUnlocked.push(medal);
      }
    }
    if (newlyUnlocked.length > 0) {
      saveState();
      openSheet('MEDAL_PROMISE', { medal: newlyUnlocked[0], isNew: true });
    }
    return newlyUnlocked;
  }

  // ---------- Actions ----------
  async function openReader(bookId, chapter, targetVerse = null) {
    AUDIO.stopTts();
    ui.readerBookId = bookId;
    ui.readerChapter = chapter;
    ui.readerTargetVerse = targetVerse;
    ui.readerFocusedVerse = targetVerse;
    ui.view = 'READER';

    // Save reading position only if uncompleted (never rewind backward when reviewing an older chapter!)
    if (isInGuidedPlan(bookId)) {
      const done = completedChapterSet();
      if (!done.has(`${bookId}:${chapter}`) || done.size >= 124) {
        state.prefs.lastBookId = bookId;
        state.prefs.lastChapter = chapter;
        saveState();
      }
    }

    render();
    const verses = await getChapterVerses(bookId, chapter);
    render(verses);
    window.scrollTo({ top: 0, behavior: 'instant' });

    if (targetVerse) {
      setTimeout(() => {
        const el = document.getElementById(`verse-${targetVerse}`);
        if (el) el.scrollIntoView({ behavior: 'smooth', block: 'center' });
      }, 80);
    }
  }

  function toggleChapterComplete() {
    const bookId = ui.readerBookId;
    const chapter = ui.readerChapter;
    const unitId = `${bookId}:${chapter}:0`;
    const exists = isChapterDone(bookId, chapter);

    if (exists) {
      state.progress = state.progress.filter((p) => !(p.bookId === bookId && p.chapter === chapter));
      if (isInGuidedPlan(bookId)) {
        state.prefs.lastBookId = bookId;
        state.prefs.lastChapter = chapter;
      }
      saveState();
      showToast('Lectura desmarcada');
      render();
      return;
    }

    const now = Date.now();
    const hour = new Date().getHours();
    state.progress.push({
      unitId,
      bookId,
      chapter,
      unitIndex: 0,
      completedAt: now,
      completedHour: hour,
    });

    const dayKey = String(todayEpochDay());
    const prevDay = state.activityDays[dayKey];
    state.activityDays[dayKey] = prevDay
      ? { ...prevDay, unitsCompleted: prevDay.unitsCompleted + 1, earliestHour: Math.min(prevDay.earliestHour, hour) }
      : { epochDay: Number(dayKey), unitsCompleted: 1, earliestHour: hour };

    // Auto-advance saved position to next uncompleted chapter in guided plan
    let nextLabel = null;
    if (isInGuidedPlan(bookId)) {
      const next = nextUncompletedTarget(bookId, chapter);
      if (next) {
        state.prefs.lastBookId = next.bookId;
        state.prefs.lastChapter = next.chapter;
        nextLabel = `${getBookMeta(next.bookId).name} ${next.chapter}`;
      }
    }

    saveState();
    const unlocked = evaluateMedals();
    if (unlocked.length === 0) {
      showToast(nextLabel ? `¡Lectura completada! Siguiente: ${nextLabel} ✓` : '¡Lectura completada! Gran paso hoy ✓');
    }
    render();
  }

  function goToAdjacentChapter(delta) {
    const bookId = ui.readerBookId;
    const chapter = ui.readerChapter;
    const book = getBookMeta(bookId);
    const list = isInGuidedPlan(bookId) ? catalog.planBooks : catalog.allBooks;
    const bIdx = list.findIndex((b) => b.id === bookId);

    if (delta > 0) {
      if (chapter < book.chapters) {
        openReader(bookId, chapter + 1);
      } else if (bIdx >= 0 && bIdx + 1 < list.length) {
        openReader(list[bIdx + 1].id, 1);
      } else {
        showToast('¡Llegaste al último capítulo del plan! 🎉');
      }
    } else {
      if (chapter > 1) {
        openReader(bookId, chapter - 1);
      } else if (bIdx > 0) {
        const prev = list[bIdx - 1];
        openReader(prev.id, prev.chapters);
      }
    }
  }

  function setHighlight(verseObj, colorKey) {
    const book = getBookMeta(ui.readerBookId);
    const key = `${ui.readerBookId}:${ui.readerChapter}:${verseObj.v}`;
    if (!colorKey) {
      delete state.highlights[key];
      showToast('Resaltado quitado');
    } else {
      state.highlights[key] = {
        verseKey: key,
        bookId: ui.readerBookId,
        bookName: book.name,
        chapter: ui.readerChapter,
        verse: verseObj.v,
        colorKey,
        verseText: verseObj.t,
        createdAt: Date.now(),
      };
      showToast('Versículo resaltado ✓');
    }
    saveState();
    evaluateMedals();
    closeSheet();
    render();
  }

  function saveNoteForVerse(verseObj, content) {
    const trimmed = content.trim();
    if (!trimmed) return;
    const book = getBookMeta(ui.readerBookId);
    const key = `${ui.readerBookId}:${ui.readerChapter}:${verseObj.v}`;
    const now = Date.now();
    state.notes.unshift({
      id: now,
      verseKey: key,
      bookId: ui.readerBookId,
      bookName: book.name,
      chapter: ui.readerChapter,
      verse: verseObj.v,
      content: trimmed,
      createdAt: now,
      updatedAt: now,
    });
    saveState();
    evaluateMedals();
    showToast('Nota guardada en tu cuaderno ✓');
    closeSheet();
    render();
  }

  function addQuickThought(content) {
    const trimmed = content.trim();
    if (!trimmed) return;
    const book = getBookMeta(ui.readerBookId);
    state.quickThoughts.unshift({
      id: Date.now(),
      bookId: ui.readerBookId,
      bookName: book.name,
      chapter: ui.readerChapter,
      verse: ui.readerFocusedVerse || null,
      content: trimmed,
      createdAt: Date.now(),
    });
    saveState();
    evaluateMedals();
    showToast('Pensamiento capturado ⚡');
    closeSheet();
    render();
  }

  function saveReflection(question, answer) {
    const trimmed = answer.trim();
    if (!trimmed) return;
    const key = `${ui.readerBookId}:${ui.readerChapter}`;
    state.reflections[key] = {
      promptKey: key,
      bookId: ui.readerBookId,
      bookName: getBookMeta(ui.readerBookId).name,
      chapter: ui.readerChapter,
      question,
      answer: trimmed,
      updatedAt: Date.now(),
    };
    saveState();
    evaluateMedals();
    showToast('Reflexión guardada ✓');
    render();
  }

  function submitQuiz(quiz, selectedIdx) {
    state.quizzes[quiz.key] = {
      quizKey: quiz.key,
      bookId: ui.readerBookId,
      chapter: ui.readerChapter,
      selectedIndex: selectedIdx,
      isCorrect: selectedIdx === quiz.correctIndex,
      answeredAt: Date.now(),
    };
    saveState();
    evaluateMedals();
    render();
  }

  async function shareOrCopy(text, title = 'QueVaPrimero') {
    try {
      if (navigator.share) {
        await navigator.share({ title, text });
        return;
      }
    } catch {
      // user cancelled or unavailable -> fallback to clipboard
    }
    try {
      await navigator.clipboard.writeText(text);
      showToast('Copiado al portapapeles ✓');
    } catch {
      showToast('No se pudo copiar automáticamente');
    }
  }

  // ---------- Backup (.qvp.json v2 compatible with Android) & Markdown Export ----------
  function buildAndroidCompatibleBackup() {
    return {
      app: 'QueVaPrimero',
      formatVersion: 2,
      exportedAt: Date.now(),
      preferences: {
        onboardingCompleted: true,
        microBlocksEnabled: false,
        readerTheme: state.prefs.darkBatteryMode ? 'AMOLED_KINDLE' : state.prefs.readerTheme,
        kindleModeEnabled: !!state.prefs.darkBatteryMode,
        tapToPaginate: false,
        disableAnimations: !!state.prefs.darkBatteryMode,
        readerBrightness: -1,
        immersiveReader: false,
        adhdFocusMode: !!state.prefs.focusRule,
        fontOption: state.prefs.fontOption === 'SERIF' ? 'SERIF' : 'LEXEND',
        fontSizeSp: state.prefs.fontSizePx,
        lineHeightMultiplier: state.prefs.lineHeight,
        calmPauseEnabled: false,
        weeklyGoalDays: state.prefs.weeklyGoalDays,
        reminderEnabled: false,
        reminderHour: 7,
        reminderMinute: 30,
        ttsSpeed: AUDIO.getState().ttsSpeed,
        lastBookId: state.prefs.lastBookId,
        lastChapter: state.prefs.lastChapter,
        lastUnitIndex: 0,
        lastVerseNumber: 1,
        comebackCount: 0,
      },
      highlights: Object.values(state.highlights),
      notes: state.notes.map(({ id, ...rest }) => rest),
      quickThoughts: state.quickThoughts.map(({ id, ...rest }) => rest),
      progress: state.progress,
      reflections: Object.values(state.reflections),
      quizzes: Object.values(state.quizzes),
      activityDays: Object.values(state.activityDays),
      medals: Object.values(state.medals),
      glossaryLookups: state.glossaryLookups.map((termId) => ({ termId, viewedAt: Date.now() })),
      studies: state.studies.map((s) => ({
        title: s.title,
        passageRef: s.passageRef,
        passageText: s.passageText || '',
        authorAndAudience: s.authorAndAudience || '',
        historicalContext: s.historicalContext || '',
        originalWordsJson: '[]',
        crossReferences: s.crossReferences || '',
        centralIdea: s.centralIdea || '',
        aboutGod: s.aboutGod || '',
        timelessPrinciple: s.timelessPrinciple || '',
        introduction: s.introduction || '',
        outlinePointsJson: JSON.stringify(s.outlinePoints || []),
        application: s.application || '',
        prayerCall: s.prayerCall || '',
        targetMinutes: s.targetMinutes || 25,
        createdAt: s.createdAt || Date.now(),
        updatedAt: s.updatedAt || Date.now(),
      })),
    };
  }

  function downloadFile(filename, content, mime = 'application/json') {
    const blob = new Blob([content], { type: mime });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    a.remove();
    setTimeout(() => URL.revokeObjectURL(url), 1500);
  }

  function exportBackupJson() {
    const tag = new Date().toISOString().slice(0, 10);
    const payload = buildAndroidCompatibleBackup();
    downloadFile(`QueVaPrimero_Respaldo_${tag}.qvp.json`, JSON.stringify(payload, null, 2));
    showToast('Respaldo .qvp.json descargado ✓');
  }

  function exportNotebookMarkdown() {
    const lines = ['# Mi Cuaderno — QueVaPrimero', '_Dios antes que todo_', ''];
    lines.push(`- Capítulos completados: **${completedChapterSet().size}**`);
    lines.push(`- Notas: **${state.notes.length}** · Resaltados: **${Object.keys(state.highlights).length}** · Estudios: **${state.studies.length}**`, '');

    if (state.notes.length) {
      lines.push('## Notas');
      state.notes.forEach((n) => lines.push(`- **${n.bookName} ${n.chapter}:${n.verse}** — ${n.content}`));
      lines.push('');
    }
    const hls = Object.values(state.highlights);
    if (hls.length) {
      lines.push('## Versículos resaltados');
      hls.forEach((h) => lines.push(`- **${h.bookName} ${h.chapter}:${h.verse}:** "${h.verseText}"`));
      lines.push('');
    }
    const refls = Object.values(state.reflections);
    if (refls.length) {
      lines.push('## Reflexiones');
      refls.forEach((r) => lines.push(`- **${getBookMeta(r.bookId).name} ${r.chapter}** — ${r.answer}`));
      lines.push('');
    }
    if (state.studies.length) {
      lines.push('## Estudios y Prédicas');
      state.studies.forEach((s) => {
        lines.push(`### ${s.title || 'Sin título'} (${s.passageRef})`);
        if (s.centralIdea) lines.push(`**Idea central:** ${s.centralIdea}`);
        if (s.application) lines.push(`**Aplicación:** ${s.application}`);
        lines.push('');
      });
    }
    const tag = new Date().toISOString().slice(0, 10);
    downloadFile(`QueVaPrimero_Cuaderno_${tag}.md`, lines.join('\n'), 'text/markdown;charset=utf-8');
    showToast('Cuaderno Markdown exportado ✓');
  }

  function importBackupFile(file) {
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      try {
        const data = JSON.parse(String(reader.result));
        if (data.app !== 'QueVaPrimero') {
          showToast('Este archivo no es un respaldo válido de QueVaPrimero');
          return;
        }
        const next = defaultState();
        if (data.preferences) {
          const p = data.preferences;
          next.prefs.darkBatteryMode = Boolean(p.kindleModeEnabled || p.readerTheme === 'AMOLED_KINDLE');
          next.prefs.readerTheme = p.readerTheme === 'SEPIA' ? 'SEPIA' : next.prefs.darkBatteryMode ? 'AMOLED' : 'LIGHT';
          next.prefs.fontOption = p.fontOption === 'SERIF' ? 'SERIF' : 'SANS';
          next.prefs.fontSizePx = Math.max(15, Math.min(28, Math.round(p.fontSizeSp || 19)));
          next.prefs.lineHeight = p.lineHeightMultiplier || 1.72;
          next.prefs.lastBookId = p.lastBookId || '1JN';
          next.prefs.lastChapter = p.lastChapter || 1;
        }
        next.progress = Array.isArray(data.progress) ? data.progress : [];
        (data.highlights || []).forEach((h) => { next.highlights[h.verseKey] = h; });
        next.notes = (data.notes || []).map((n, i) => ({ id: Date.now() + i, ...n }));
        next.quickThoughts = (data.quickThoughts || []).map((q, i) => ({ id: Date.now() + i, ...q }));
        (data.reflections || []).forEach((r) => { next.reflections[r.promptKey] = r; });
        (data.quizzes || []).forEach((q) => { next.quizzes[q.quizKey] = q; });
        (data.activityDays || []).forEach((d) => { next.activityDays[String(d.epochDay)] = d; });
        (data.medals || []).forEach((m) => { next.medals[m.medalId] = m; });
        next.glossaryLookups = (data.glossaryLookups || []).map((g) => g.termId);
        next.studies = (data.studies || []).map((s, i) => {
          let pts = [];
          try { pts = JSON.parse(s.outlinePointsJson || '[]'); } catch { pts = []; }
          return { id: Date.now() + i, ...s, outlinePoints: Array.isArray(pts) ? pts : [] };
        });

        state = next;
        advanceSavedPositionIfCompleted();
        saveState();
        applyThemeAndTypography();
        closeSheet();
        showToast('¡Respaldo restaurado correctamente! ✓');
        render();
      } catch {
        showToast('No se pudo leer el archivo .qvp.json');
      }
    };
    reader.readAsText(file);
  }

  // ---------- Reference Parser & Full Bible Search ----------
  function parseReference(raw) {
    const q = normalizeText(raw).trim();
    const m = q.match(/^([1-3]?\s*[a-záéíóúñ]+(?:\s+[a-záéíóúñ]+)*)\s+(\d+)(?::(\d+))?$/);
    if (!m) return null;
    const bookPart = m[1].replace(/\s+/g, ' ').trim();
    const chapter = parseInt(m[2], 10);
    const verse = m[3] ? parseInt(m[3], 10) : null;

    const book = catalog.allBooks.find((b) => {
      const bn = normalizeText(b.name);
      if (bn === bookPart || bn.startsWith(bookPart)) return true;
      return (b.aliases || []).some((a) => normalizeText(a) === bookPart);
    });
    if (!book || chapter < 1 || chapter > book.chapters) return null;
    return { book, chapter, verse };
  }

  function searchBibleVerses(rawQuery) {
    const q = normalizeText(rawQuery).trim();
    if (q.length < 3) return [];
    const results = [];
    for (const book of bibleBooksMap.values()) {
      for (const ch of book.chapters) {
        for (const v of ch.verses) {
          if (normalizeText(v.t).includes(q)) {
            results.push({ bookId: book.id, bookName: book.name, chapter: ch.c, verse: v.v, text: v.t });
            if (results.length >= 40) return results;
          }
        }
      }
    }
    return results;
  }

  // ---------- Study / Sermon Export ----------
  function formatStudyForWhatsApp(study) {
    const lines = [
      `📖 *${study.title || 'Estudio Bíblico'}*`,
      `📍 Pasaje: *${study.passageRef || '—'}*`,
      '',
    ];
    if (study.passageText) lines.push(`"${study.passageText}"`, '');
    if (study.authorAndAudience || study.historicalContext || study.crossReferences) {
      lines.push('🔎 *1. EXÉGESIS (Qué dijo el texto)*');
      if (study.authorAndAudience) lines.push(`• Autor y audiencia: ${study.authorAndAudience}`);
      if (study.historicalContext) lines.push(`• Contexto histórico: ${study.historicalContext}`);
      if (study.crossReferences) lines.push(`• Referencias cruzadas: ${study.crossReferences}`);
      lines.push('');
    }
    if (study.centralIdea || study.aboutGod || study.timelessPrinciple) {
      lines.push('💡 *2. HERMENÉUTICA (Qué significa hoy)*');
      if (study.centralIdea) lines.push(`• Idea central: ${study.centralIdea}`);
      if (study.aboutGod) lines.push(`• Qué revela de Dios: ${study.aboutGod}`);
      if (study.timelessPrinciple) lines.push(`• Principio eterno: ${study.timelessPrinciple}`);
      lines.push('');
    }
    lines.push('🎙️ *3. HOMILÉTICA (Bosquejo)*');
    if (study.introduction) lines.push(`• Introducción: ${study.introduction}`);
    (study.outlinePoints || []).forEach((pt, i) => {
      if (pt.title || pt.explanation) {
        lines.push(`${i + 1}. *${pt.title || 'Punto'}* ${pt.ref ? `(${pt.ref})` : ''}`);
        if (pt.explanation) lines.push(`   ${pt.explanation}`);
      }
    });
    if (study.application) lines.push(`• Aplicación práctica: ${study.application}`);
    if (study.prayerCall) lines.push(`• Oración final: ${study.prayerCall}`);
    lines.push('', '_Preparado en QueVaPrimero · Dios antes que todo_');
    return lines.join('\n');
  }

  // ---------- Bottom Sheets ----------
  function openSheet(type, payload = {}) {
    ui.sheet = { type, payload };
    renderSheet();
  }

  function closeSheet() {
    ui.sheet = null;
    const root = document.getElementById('sheet-root');
    if (root) root.innerHTML = '';
  }

  function renderSheet() {
    const root = document.getElementById('sheet-root');
    if (!root) return;
    if (!ui.sheet) {
      root.innerHTML = '';
      return;
    }

    const { type, payload } = ui.sheet;
    let inner = '';

    if (type === 'APPEARANCE') {
      const theme = state.prefs.darkBatteryMode ? 'AMOLED' : state.prefs.readerTheme;
      inner = `
        <h3 class="sheet-title">Apariencia del lector</h3>
        <span class="field-label">Tema</span>
        <div class="pill-tabs">
          <button class="pill-tab ${theme === 'LIGHT' ? 'active' : ''}" data-set-theme="LIGHT">☀️ Claro</button>
          <button class="pill-tab ${theme === 'SEPIA' ? 'active' : ''}" data-set-theme="SEPIA">📜 Sepia</button>
          <button class="pill-tab ${theme === 'AMOLED' ? 'active' : ''}" data-set-theme="AMOLED">🌑 Modo Libro (AMOLED)</button>
        </div>
        <span class="field-label">Tipografía</span>
        <div class="pill-tabs">
          <button class="pill-tab ${state.prefs.fontOption === 'SANS' ? 'active' : ''}" data-set-font="SANS">Moderna (Sans)</button>
          <button class="pill-tab ${state.prefs.fontOption === 'SERIF' ? 'active' : ''}" data-set-font="SERIF">Clásica (Serif)</button>
        </div>
        <span class="field-label">Tamaño de letra (${state.prefs.fontSizePx} px)</span>
        <input type="range" min="15" max="28" step="1" value="${state.prefs.fontSizePx}" id="rng-fontsize" style="width:100%">
        <span class="field-label">Interlineado (${state.prefs.lineHeight.toFixed(2)}×)</span>
        <input type="range" min="1.4" max="2.1" step="0.08" value="${state.prefs.lineHeight}" id="rng-lh" style="width:100%">
        <div class="setting-row" style="margin-top:10px;">
          <div>
            <strong>Regla de enfoque (opcional)</strong>
            <small>Atenúa los versículos vecinos al tocar un versículo</small>
          </div>
          <input type="checkbox" id="chk-focus" ${state.prefs.focusRule ? 'checked' : ''} style="width:22px;height:22px;">
        </div>
      `;
    } else if (type === 'VERSE_ACTIONS') {
      const v = payload.verse;
      const book = getBookMeta(ui.readerBookId);
      const ref = `${book.name} ${ui.readerChapter}:${v.v}`;
      inner = `
        <h3 class="sheet-title">${esc(ref)}</h3>
        <p class="muted" style="margin:0 0 12px;">"${esc(v.t)}"</p>
        <span class="field-label">Resaltar versículo</span>
        <div class="hl-swatches">
          <button class="hl-swatch" style="background:var(--hl-yellow)" data-hl="YELLOW">Oro</button>
          <button class="hl-swatch" style="background:var(--hl-green)" data-hl="GREEN">Vida</button>
          <button class="hl-swatch" style="background:var(--hl-blue)" data-hl="BLUE">Paz</button>
          <button class="hl-swatch" style="background:var(--hl-pink)" data-hl="PINK">Amor</button>
          <button class="hl-swatch" style="background:var(--surface-alt)" data-hl="">Quitar</button>
        </div>
        <div style="display:grid;gap:8px;margin-top:12px;">
          <button class="btn btn-primary btn-full" id="btn-verse-note">📝 Agregar nota personal</button>
          <button class="btn btn-outline btn-full" id="btn-verse-study">🎙️ Estudiar en Taller de Prédica</button>
          <button class="btn btn-outline btn-full" id="btn-verse-share">📤 Copiar / Compartir versículo</button>
        </div>
      `;
    } else if (type === 'ADD_NOTE') {
      const v = payload.verse;
      const ref = `${getBookMeta(ui.readerBookId).name} ${ui.readerChapter}:${v.v}`;
      inner = `
        <h3 class="sheet-title">Nota en ${esc(ref)}</h3>
        <p class="muted" style="margin:0 0 10px;">"${esc(v.t)}"</p>
        <textarea id="txt-note-content" class="textarea" placeholder="Escribe lo que Dios habló a tu corazón…"></textarea>
        <button class="btn btn-primary btn-full" id="btn-save-note" style="margin-top:12px;">Guardar nota</button>
      `;
    } else if (type === 'QUICK_THOUGHT') {
      inner = `
        <h3 class="sheet-title">⚡ Pensamiento rápido</h3>
        <p class="muted" style="margin:0 0 10px;">Captura una idea u oración breve sin perder el hilo de tu lectura.</p>
        <textarea id="txt-quick-thought" class="textarea" placeholder="Ej. Orar por mi familia hoy…"></textarea>
        <button class="btn btn-primary btn-full" id="btn-save-thought" style="margin-top:12px;">Guardar pensamiento</button>
      `;
    } else if (type === 'MEDAL_PROMISE') {
      const m = payload.medal;
      inner = `
        <div style="text-align:center;margin-bottom:10px;">
          <div style="font-size:2.6rem;">${esc(m.emoji)}</div>
          <h3 class="sheet-title" style="margin:4px 0;">${payload.isNew ? '¡Nueva medalla desbloqueada! ' : ''}${esc(m.title)}</h3>
          <p class="muted" style="margin:0;">${esc(m.subtitle)}</p>
        </div>
        <div class="card" style="background:var(--surface-alt);">
          <div class="daily-label" style="margin-bottom:6px;">Promesa y esperanza · ${esc(m.promiseRef)}</div>
          <p class="daily-quote" style="font-size:1rem;">«${esc(m.promiseText)}»</p>
          <p class="muted" style="margin:0;">${esc(m.hopeNote)}</p>
        </div>
        <div style="display:grid;gap:8px;margin-top:12px;">
          <button class="btn btn-primary btn-full" id="btn-open-promise">📖 Leer ${esc(m.promiseRef)} en contexto</button>
          <button class="btn btn-outline btn-full" id="btn-share-promise">📤 Compartir promesa</button>
        </div>
      `;
    } else if (type === 'MUSIC') {
      const au = AUDIO.getState();
      const mp3Tracks = catalog.musicTracks.filter((t) => t.iosNative);
      const otherTracks = catalog.musicTracks.filter((t) => !t.iosNative);
      inner = `
        <h3 class="sheet-title">🎵 Ambiente Musical Devocional</h3>
        <p class="muted" style="margin:0 0 12px;">Música suave mientras lees. Si activas la lectura en voz alta, el volumen baja automáticamente.</p>
        ${au.activeTrack ? `
          <div class="card" style="background:var(--surface-alt);margin-bottom:12px;">
            <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
              <div>
                <strong>${esc(au.activeTrack.title)}</strong>
                <div class="muted">${au.isPlaying ? 'Reproduciendo ahora' : 'En pausa'}</div>
              </div>
              <div style="display:flex;gap:6px;">
                <button class="btn btn-primary btn-sm" id="btn-music-toggle">${au.isPlaying ? '⏸' : '▶'}</button>
                <button class="btn btn-outline btn-sm" id="btn-music-stop">⏹</button>
              </div>
            </div>
            <span class="field-label">Volumen (${Math.round(au.volume * 100)}%)</span>
            <input type="range" min="0.05" max="1" step="0.05" value="${au.volume}" id="rng-music-vol" style="width:100%">
          </div>
        ` : ''}

        <span class="field-label">Ambientes integrados (100% offline en iPhone y cualquier dispositivo)</span>
        ${au.builtinScapes.map((t) => `
          <button class="book-list-item" data-play-builtin="${t.id}">
            <div><strong>${t.emoji} ${esc(t.title)}</strong><div class="muted">${esc(t.subtitle)}</div></div>
            <span>${au.activeTrack?.id === t.id && au.isPlaying ? '⏸' : '▶'}</span>
          </button>
        `).join('')}

        <span class="field-label">Himno instrumental libre (MP3 compatible con iPhone)</span>
        ${mp3Tracks.map((t) => `
          <button class="book-list-item" data-play-catalog="${t.id}">
            <div><strong>🎻 ${esc(t.title)}</strong><div class="muted">${esc(t.artist)} · ${esc(t.durationLabel)}</div></div>
            <span>${au.activeTrack?.id === t.id && au.isPlaying ? '⏸' : '▶'}</span>
          </button>
        `).join('')}

        <span class="field-label">Tu propia música cristiana del dispositivo (.mp3 / .m4a)</span>
        <label class="btn btn-outline btn-full" style="margin-bottom:8px;">
          📂 Seleccionar canciones desde Archivos
          <input type="file" id="input-local-music" accept="audio/*,.mp3,.m4a,.wav,.aac" multiple style="display:none">
        </label>
        ${au.localFiles.map((t) => `
          <button class="book-list-item" data-play-local="${t.id}">
            <div><strong>🎵 ${esc(t.title)}</strong><div class="muted">Archivo de tu dispositivo</div></div>
            <span>${au.activeTrack?.id === t.id && au.isPlaying ? '⏸' : '▶'}</span>
          </button>
        `).join('')}

        ${!au.isIos ? `
          <span class="field-label">Más pistas instrumentales libres (Wikimedia Commons · OGG)</span>
          ${otherTracks.slice(0, 10).map((t) => `
            <button class="book-list-item" data-play-catalog="${t.id}">
              <div><strong>✨ ${esc(t.title)}</strong><div class="muted">${esc(t.artist)} · ${esc(t.durationLabel)}</div></div>
              <span>${au.activeTrack?.id === t.id && au.isPlaying ? '⏸' : '▶'}</span>
            </button>
          `).join('')}
        ` : `<p class="muted" style="margin-top:8px;">💡 En iPhone Safari funcionan de forma nativa los ambientes offline integrados, el himno MP3 y cualquier canción MP3/M4A que elijas desde tu app Archivos.</p>`}
      `;
    } else if (type === 'GLOSSARY') {
      inner = `
        <h3 class="sheet-title">📚 Glosario Bíblico</h3>
        <p class="muted" style="margin:0 0 12px;">Términos clave de los Evangelios y Cartas explicados con sencillez.</p>
        ${catalog.glossary.map((g) => `
          <div class="card" style="padding:13px;" data-glossary-id="${g.id}">
            <strong>${esc(g.term)}</strong> <span class="muted">(${esc(g.sampleRef)})</span>
            <p style="margin:6px 0 4px;font-size:0.9rem;">${esc(g.shortDefinition)}</p>
            <p class="muted" style="margin:0;">${esc(g.deeperContext)}</p>
          </div>
        `).join('')}
      `;
    } else if (type === 'STUDY_EDITOR') {
      const s = payload.study || {
        id: null,
        title: '',
        passageRef: '',
        passageText: '',
        authorAndAudience: '',
        historicalContext: '',
        crossReferences: '',
        centralIdea: '',
        aboutGod: '',
        timelessPrinciple: '',
        introduction: '',
        outlinePoints: [{ title: '', ref: '', explanation: '' }],
        application: '',
        prayerCall: '',
        targetMinutes: 25,
      };
      const pts = (s.outlinePoints && s.outlinePoints.length) ? s.outlinePoints : [{ title: '', ref: '', explanation: '' }];
      inner = `
        <h3 class="sheet-title">${s.id ? 'Editar estudio / prédica' : 'Nuevo estudio o prédica'}</h3>
        <label class="field-label">Título del mensaje</label>
        <input id="st-title" class="input" value="${esc(s.title)}" placeholder="Ej. Jesús, la Luz del Mundo">
        <label class="field-label">Pasaje bíblico</label>
        <input id="st-ref" class="input" value="${esc(s.passageRef)}" placeholder="Ej. Juan 8:12">
        <label class="field-label">Texto del pasaje</label>
        <textarea id="st-text" class="textarea" placeholder="Texto bíblico base…">${esc(s.passageText)}</textarea>

        <h4 style="margin:16px 0 4px;color:var(--primary);">1. Exégesis (Qué dijo el texto original)</h4>
        <label class="field-label">Autor y audiencia</label>
        <input id="st-author" class="input" value="${esc(s.authorAndAudience)}" placeholder="¿Quién escribió y a quiénes?">
        <label class="field-label">Contexto histórico y cultural</label>
        <textarea id="st-context" class="textarea">${esc(s.historicalContext)}</textarea>
        <label class="field-label">Referencias cruzadas / palabras clave</label>
        <input id="st-xrefs" class="input" value="${esc(s.crossReferences)}" placeholder="Ej. Génesis 1:3, 1 Juan 1:5">

        <h4 style="margin:16px 0 4px;color:var(--primary);">2. Hermenéutica (Qué significa hoy)</h4>
        <label class="field-label">Idea central en una frase</label>
        <input id="st-idea" class="input" value="${esc(s.centralIdea)}">
        <label class="field-label">¿Qué revela sobre el carácter de Dios?</label>
        <input id="st-god" class="input" value="${esc(s.aboutGod)}">
        <label class="field-label">Principio eterno</label>
        <input id="st-principle" class="input" value="${esc(s.timelessPrinciple)}">

        <h4 style="margin:16px 0 4px;color:var(--primary);">3. Homilética (Bosquejo para compartir)</h4>
        <label class="field-label">Introducción</label>
        <textarea id="st-intro" class="textarea">${esc(s.introduction)}</textarea>
        <label class="field-label">Punto principal 1</label>
        <input id="st-p1-title" class="input" value="${esc(pts[0]?.title || '')}" placeholder="Título del punto 1">
        <textarea id="st-p1-exp" class="textarea" style="margin-top:6px;" placeholder="Desarrollo y versículos…">${esc(pts[0]?.explanation || '')}</textarea>
        <label class="field-label">Punto principal 2 (opcional)</label>
        <input id="st-p2-title" class="input" value="${esc(pts[1]?.title || '')}" placeholder="Título del punto 2">
        <textarea id="st-p2-exp" class="textarea" style="margin-top:6px;" placeholder="Desarrollo…">${esc(pts[1]?.explanation || '')}</textarea>
        <label class="field-label">Aplicación práctica</label>
        <textarea id="st-app" class="textarea">${esc(s.application)}</textarea>
        <label class="field-label">Oración / llamado final</label>
        <textarea id="st-prayer" class="textarea">${esc(s.prayerCall)}</textarea>

        <div style="display:grid;gap:8px;margin-top:16px;">
          <button class="btn btn-primary btn-full" id="btn-save-study">💾 Guardar estudio</button>
          ${s.id ? `<button class="btn btn-gold btn-full" id="btn-open-pulpit-from-editor">🎙️ Abrir en Modo Púlpito</button>` : ''}
        </div>
      `;
    } else if (type === 'SETTINGS') {
      inner = `
        <h3 class="sheet-title">⚙️ Ajustes y Respaldo</h3>
        <div class="setting-row">
          <div>
            <strong>Modo Libro (ahorro AMOLED)</strong>
            <small>Fondo negro puro AMOLED y sin animaciones (mismo scroll cómodo)</small>
          </div>
          <input type="checkbox" id="chk-amoled" ${state.prefs.darkBatteryMode ? 'checked' : ''} style="width:22px;height:22px;">
        </div>
        <div class="setting-row">
          <div>
            <strong>Estado sin conexión (Offline)</strong>
            <small>${fullBibleLoaded ? 'Los 66 libros de la Biblia VBL ya están listos offline ✓' : 'Plan guiado listo; toca para descargar los 66 libros ahora'}</small>
          </div>
          <button class="btn btn-outline btn-sm" id="btn-cache-full">${fullBibleLoaded ? 'Listo ✓' : 'Descargar'}</button>
        </div>

        <span class="field-label" style="margin-top:14px;">Tus datos (compatible con QueVaPrimero Android)</span>
        <div style="display:grid;gap:8px;margin-top:6px;">
          <button class="btn btn-primary btn-full" id="btn-export-json">💾 Exportar respaldo (.qvp.json)</button>
          <label class="btn btn-outline btn-full">
            📥 Importar respaldo (.qvp.json)
            <input type="file" id="input-import-json" accept=".json,.qvp.json,application/json" style="display:none">
          </label>
          <button class="btn btn-outline btn-full" id="btn-export-md">📄 Exportar cuaderno en Markdown (.md)</button>
        </div>

        <span class="field-label" style="margin-top:16px;">Apoya este proyecto</span>
        <p class="muted" style="margin:0 0 8px;">QueVaPrimero es gratuita y sin anuncios. Si ha sido de bendición, puedes invitarme un café:</p>
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <a class="btn btn-gold btn-sm" href="https://link.mercadopago.com.mx/cafedehesiquio" target="_blank" rel="noreferrer">☕ Mercado Pago</a>
          <a class="btn btn-outline btn-sm" href="https://www.paypal.com/paypalme/hesiquiozarate" target="_blank" rel="noreferrer">💙 PayPal</a>
          <a class="btn btn-outline btn-sm" href="mailto:hesiquiozarate@gmail.com">✉️ Opiniones</a>
        </div>

        <p class="muted" style="margin-top:16px;font-size:0.78rem;">
          QueVaPrimero Web/iPhone PWA · Texto base: Versión Biblia Libre (VBL, CC BY-SA 4.0) vía eBible.org ·
          <a href="../#privacidad" target="_blank" rel="noreferrer">Privacidad y créditos</a>
        </p>
      `;
    }

    root.innerHTML = `
      <div class="sheet-backdrop" id="sheet-backdrop">
        <div class="sheet-panel" role="dialog" aria-modal="true">
          <div class="sheet-handle"></div>
          ${inner}
        </div>
      </div>
    `;

    // Sheet event bindings
    document.getElementById('sheet-backdrop')?.addEventListener('click', (e) => {
      if (e.target.id === 'sheet-backdrop') closeSheet();
    });

    if (type === 'APPEARANCE') {
      root.querySelectorAll('[data-set-theme]').forEach((b) => {
        b.addEventListener('click', () => {
          const t = b.dataset.setTheme;
          state.prefs.darkBatteryMode = t === 'AMOLED';
          state.prefs.readerTheme = t;
          saveState();
          applyThemeAndTypography();
          renderSheet();
        });
      });
      root.querySelectorAll('[data-set-font]').forEach((b) => {
        b.addEventListener('click', () => {
          state.prefs.fontOption = b.dataset.setFont;
          saveState();
          applyThemeAndTypography();
          renderSheet();
        });
      });
      document.getElementById('rng-fontsize')?.addEventListener('input', (e) => {
        state.prefs.fontSizePx = Number(e.target.value);
        saveState();
        applyThemeAndTypography();
        renderSheet();
      });
      document.getElementById('rng-lh')?.addEventListener('input', (e) => {
        state.prefs.lineHeight = Number(e.target.value);
        saveState();
        applyThemeAndTypography();
        renderSheet();
      });
      document.getElementById('chk-focus')?.addEventListener('change', (e) => {
        state.prefs.focusRule = e.target.checked;
        saveState();
        render();
      });
    } else if (type === 'VERSE_ACTIONS') {
      const v = payload.verse;
      root.querySelectorAll('[data-hl]').forEach((b) => {
        b.addEventListener('click', () => setHighlight(v, b.dataset.hl || null));
      });
      document.getElementById('btn-verse-note')?.addEventListener('click', () => openSheet('ADD_NOTE', { verse: v }));
      document.getElementById('btn-verse-share')?.addEventListener('click', () => {
        const ref = `${getBookMeta(ui.readerBookId).name} ${ui.readerChapter}:${v.v}`;
        shareOrCopy(`«${v.t}» — ${ref} (VBL)\n\nLeído en QueVaPrimero · Dios antes que todo`, ref);
        closeSheet();
      });
      document.getElementById('btn-verse-study')?.addEventListener('click', () => {
        const ref = `${getBookMeta(ui.readerBookId).name} ${ui.readerChapter}:${v.v}`;
        openSheet('STUDY_EDITOR', {
          study: {
            id: null,
            title: `Estudio de ${ref}`,
            passageRef: ref,
            passageText: v.t,
            outlinePoints: [{ title: '', ref: '', explanation: '' }],
          },
        });
      });
    } else if (type === 'ADD_NOTE') {
      document.getElementById('btn-save-note')?.addEventListener('click', () => {
        saveNoteForVerse(payload.verse, document.getElementById('txt-note-content')?.value || '');
      });
    } else if (type === 'QUICK_THOUGHT') {
      document.getElementById('btn-save-thought')?.addEventListener('click', () => {
        addQuickThought(document.getElementById('txt-quick-thought')?.value || '');
      });
    } else if (type === 'MEDAL_PROMISE') {
      const m = payload.medal;
      document.getElementById('btn-open-promise')?.addEventListener('click', () => {
        closeSheet();
        openReader(m.promiseBookId, m.promiseChapter, m.promiseVerse);
      });
      document.getElementById('btn-share-promise')?.addEventListener('click', () => {
        shareOrCopy(`${m.emoji} ${m.title}\n\n«${m.promiseText}» — ${m.promiseRef}\n\n${m.hopeNote}\n\nQueVaPrimero · Dios antes que todo`, m.promiseRef);
      });
    } else if (type === 'MUSIC') {
      document.getElementById('btn-music-toggle')?.addEventListener('click', () => { AUDIO.togglePlayPause(); renderSheet(); });
      document.getElementById('btn-music-stop')?.addEventListener('click', () => { AUDIO.stopMusic(); renderSheet(); });
      document.getElementById('rng-music-vol')?.addEventListener('input', (e) => { AUDIO.setVolume(e.target.value); });
      root.querySelectorAll('[data-play-builtin]').forEach((b) => {
        b.addEventListener('click', () => {
          const track = AUDIO.getState().builtinScapes.find((t) => t.id === b.dataset.playBuiltin);
          if (AUDIO.getState().activeTrack?.id === track.id && AUDIO.getState().isPlaying) AUDIO.togglePlayPause();
          else AUDIO.playTrack(track);
          renderSheet();
        });
      });
      root.querySelectorAll('[data-play-catalog]').forEach((b) => {
        b.addEventListener('click', () => {
          const track = catalog.musicTracks.find((t) => t.id === b.dataset.playCatalog);
          if (AUDIO.getState().activeTrack?.id === track.id && AUDIO.getState().isPlaying) AUDIO.togglePlayPause();
          else AUDIO.playTrack(track);
          renderSheet();
        });
      });
      root.querySelectorAll('[data-play-local]').forEach((b) => {
        b.addEventListener('click', () => {
          const track = AUDIO.getState().localFiles.find((t) => t.id === b.dataset.playLocal);
          if (track) AUDIO.playTrack(track);
          renderSheet();
        });
      });
      document.getElementById('input-local-music')?.addEventListener('change', (e) => {
        const count = AUDIO.addLocalFiles(e.target.files);
        if (count > 0) showToast(`✓ ${count} canción(es) agregada(s)`);
        renderSheet();
      });
    } else if (type === 'GLOSSARY') {
      catalog.glossary.forEach((g) => {
        if (!state.glossaryLookups.includes(g.id)) state.glossaryLookups.push(g.id);
      });
      saveState();
      evaluateMedals();
    } else if (type === 'STUDY_EDITOR') {
      const existing = payload.study;
      document.getElementById('btn-save-study')?.addEventListener('click', () => {
        const now = Date.now();
        const pts = [];
        const p1t = document.getElementById('st-p1-title')?.value.trim() || '';
        const p1e = document.getElementById('st-p1-exp')?.value.trim() || '';
        if (p1t || p1e) pts.push({ title: p1t, ref: '', explanation: p1e });
        const p2t = document.getElementById('st-p2-title')?.value.trim() || '';
        const p2e = document.getElementById('st-p2-exp')?.value.trim() || '';
        if (p2t || p2e) pts.push({ title: p2t, ref: '', explanation: p2e });

        const record = {
          id: existing?.id || now,
          title: document.getElementById('st-title')?.value.trim() || 'Estudio sin título',
          passageRef: document.getElementById('st-ref')?.value.trim() || '',
          passageText: document.getElementById('st-text')?.value.trim() || '',
          authorAndAudience: document.getElementById('st-author')?.value.trim() || '',
          historicalContext: document.getElementById('st-context')?.value.trim() || '',
          crossReferences: document.getElementById('st-xrefs')?.value.trim() || '',
          centralIdea: document.getElementById('st-idea')?.value.trim() || '',
          aboutGod: document.getElementById('st-god')?.value.trim() || '',
          timelessPrinciple: document.getElementById('st-principle')?.value.trim() || '',
          introduction: document.getElementById('st-intro')?.value.trim() || '',
          outlinePoints: pts,
          application: document.getElementById('st-app')?.value.trim() || '',
          prayerCall: document.getElementById('st-prayer')?.value.trim() || '',
          targetMinutes: 25,
          createdAt: existing?.createdAt || now,
          updatedAt: now,
        };
        const idx = state.studies.findIndex((x) => x.id === record.id);
        if (idx >= 0) state.studies[idx] = record;
        else state.studies.unshift(record);
        saveState();
        evaluateMedals();
        closeSheet();
        ui.view = 'NOTEBOOK';
        ui.notebookTab = 'STUDIES';
        showToast('Estudio guardado ✓');
        render();
      });
      document.getElementById('btn-open-pulpit-from-editor')?.addEventListener('click', () => {
        if (existing?.id) {
          closeSheet();
          openPulpit(existing.id);
        }
      });
    } else if (type === 'SETTINGS') {
      document.getElementById('chk-amoled')?.addEventListener('change', (e) => {
        state.prefs.darkBatteryMode = e.target.checked;
        state.prefs.readerTheme = e.target.checked ? 'AMOLED' : 'LIGHT';
        saveState();
        applyThemeAndTypography();
        render();
        renderSheet();
      });
      document.getElementById('btn-cache-full')?.addEventListener('click', async () => {
        showToast('Guardando los 66 libros para uso sin conexión…');
        await ensureFullBibleLoaded();
        if (navigator.serviceWorker?.controller) {
          navigator.serviceWorker.controller.postMessage({ type: 'PRECACHE_FULL_BIBLE' });
        }
        showToast('¡Biblia completa guardada offline! ✓');
        renderSheet();
      });
      document.getElementById('btn-export-json')?.addEventListener('click', exportBackupJson);
      document.getElementById('btn-export-md')?.addEventListener('click', exportNotebookMarkdown);
      document.getElementById('input-import-json')?.addEventListener('change', (e) => {
        importBackupFile(e.target.files?.[0]);
      });
    }
  }

  function openPulpit(studyId) {
    ui.pulpitStudyId = studyId;
    ui.pulpitSeconds = 0;
    ui.pulpitRunning = false;
    if (pulpitInterval) clearInterval(pulpitInterval);
    ui.view = 'PULPIT';
    render();
  }

  function togglePulpitTimer() {
    ui.pulpitRunning = !ui.pulpitRunning;
    if (pulpitInterval) clearInterval(pulpitInterval);
    if (ui.pulpitRunning) {
      pulpitInterval = setInterval(() => {
        ui.pulpitSeconds += 1;
        const el = document.getElementById('pulpit-timer-val');
        if (el) el.textContent = formatTimer(ui.pulpitSeconds);
      }, 1000);
    }
    render();
  }

  function formatTimer(sec) {
    const m = String(Math.floor(sec / 60)).padStart(2, '0');
    const s = String(sec % 60).padStart(2, '0');
    return `${m}:${s}`;
  }

  // ---------- View Renderers ----------
  function renderHome() {
    const doneSet = completedChapterSet();
    const planDoneCount = catalog.planBooks.reduce((acc, b) => {
      let c = 0;
      for (let i = 1; i <= b.chapters; i++) if (doneSet.has(`${b.id}:${i}`)) c++;
      return acc + c;
    }, 0);
    const pct = Math.round((planDoneCount / 124) * 100);

    const curBook = getBookMeta(state.prefs.lastBookId);
    const curStage = getStageForBook(state.prefs.lastBookId) || catalog.stages[0];
    const curGuide = getStudyGuide(state.prefs.lastBookId, state.prefs.lastChapter);
    const dv = dailyVerses[ui.dailyIndex % dailyVerses.length] || dailyVerses[0];

    const isStandalone = window.matchMedia('(display-mode: standalone)').matches || window.navigator.standalone === true;
    const isIos = AUDIO.getState().isIos;
    let installHtml = '';
    if (!isStandalone && !state.prefs.installBannerDismissed) {
      if (isIos) {
        installHtml = `
          <div class="install-banner">
            <div style="font-size:1.4rem;">📲</div>
            <div style="flex:1;">
              <h3>Instala QueVaPrimero en tu iPhone</h3>
              <p>En Safari toca <strong>Compartir (⬆️)</strong> abajo y elige <strong>«Agregar a pantalla de inicio»</strong> para abrirla en pantalla completa y sin conexión.</p>
            </div>
            <button class="dismiss-btn" id="btn-dismiss-install" aria-label="Cerrar">✕</button>
          </div>
        `;
      } else if (deferredInstallPrompt) {
        installHtml = `
          <div class="install-banner">
            <div style="font-size:1.4rem;">📲</div>
            <div style="flex:1;">
              <h3>Instala QueVaPrimero como app</h3>
              <p>Ábrela desde tu pantalla de inicio y lee sin conexión.</p>
              <button class="btn btn-primary btn-sm" id="btn-trigger-install" style="margin-top:8px;">Instalar app</button>
            </div>
            <button class="dismiss-btn" id="btn-dismiss-install" aria-label="Cerrar">✕</button>
          </div>
        `;
      }
    }

    return `
      <header class="top-bar">
        <div class="brand-lockup">
          <img src="./icons/icon-192.png" alt="QueVaPrimero">
          <div>
            <h1 class="brand-title">QueVaPrimero</h1>
            <p class="brand-sub">Dios antes que todo</p>
          </div>
        </div>
        <div class="icon-row">
          <button class="icon-btn ${AUDIO.getState().isPlaying ? 'active' : ''}" id="btn-top-music" aria-label="Música devocional">🎵</button>
          <button class="icon-btn" id="btn-top-glossary" aria-label="Glosario bíblico">📚</button>
          <button class="icon-btn" id="btn-top-settings" aria-label="Ajustes">⚙️</button>
        </div>
      </header>

      ${installHtml}

      <section class="hero-card">
        <div class="hero-top">
          <span class="stage-tag">Etapa ${curStage.number} · ${esc(curStage.title)}</span>
          <span style="font-size:0.8rem;color:#F4D35E;font-weight:700;">${planDoneCount}/124 cap.</span>
        </div>
        <h2 class="hero-chapter">${esc(curBook.name)} ${state.prefs.lastChapter}</h2>
        <p class="hero-guide-title">${esc(curGuide.title)}</p>
        <p class="hero-where">¿Dónde íbamos? ${esc(curGuide.whereWereWe)}</p>
        <button class="btn btn-gold btn-full" id="btn-continue-reading">▶ Continuar donde me quedé</button>
      </section>

      ${dv ? `
        <section class="card">
          <div class="daily-header">
            <span class="daily-label">✨ Versículo para hoy · ${esc(dv.g || 'Palabra viva')}</span>
            <button class="btn btn-outline btn-sm" id="btn-shuffle-daily">🔀 Otro</button>
          </div>
          <p class="daily-quote">«${esc(dv.t)}»</p>
          <p class="daily-ref">${esc(dv.n)} ${dv.c}:${dv.v} (VBL)</p>
          <div class="daily-actions">
            <button class="btn btn-outline btn-sm" id="btn-open-daily">📖 Leer capítulo</button>
            <button class="btn btn-outline btn-sm" id="btn-share-daily">📤 Compartir</button>
          </div>
        </section>
      ` : ''}

      <section class="quick-grid">
        <button class="quick-tile" id="btn-quick-amoled">
          <strong>${state.prefs.darkBatteryMode ? '🌑 Modo Libro: ON' : '🌙 Modo Libro (AMOLED)'}</strong>
          <span>${state.prefs.darkBatteryMode ? 'Negro puro activo · tocar para claro' : 'Negro puro y ahorro de batería'}</span>
        </button>
        <button class="quick-tile" id="btn-quick-workshop">
          <strong>🎙️ Taller de Prédica</strong>
          <span>Exégesis, Hermenéutica y Púlpito</span>
        </button>
        <button class="quick-tile" id="btn-quick-music">
          <strong>🎵 Música Devocional</strong>
          <span>${AUDIO.getState().isPlaying ? esc(AUDIO.getState().activeTrack?.title) : 'Lluvia, pad cálido o tus canciones'}</span>
        </button>
        <button class="quick-tile" id="btn-quick-search">
          <strong>🔎 Buscar en la Biblia</strong>
          <span>66 libros · Antiguo y Nuevo Test.</span>
        </button>
      </section>

      <section class="card">
        <div style="display:flex;justify-content:space-between;align-items:baseline;">
          <strong>Avance del plan «Empezar por Jesús»</strong>
          <span class="muted">${pct}%</span>
        </div>
        <div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div>
        <p class="muted" style="margin:6px 0 0;">
          ${Object.keys(state.medals).length} de ${catalog.medals.length} medallas · ${state.notes.length} notas · ${Object.keys(state.highlights).length} resaltados
        </p>
      </section>
    `;
  }

  function renderPlan() {
    const done = completedChapterSet();
    return `
      <header class="top-bar">
        <div>
          <h1 class="brand-title">Plan: Empezar por Jesús</h1>
          <p class="brand-sub">4 etapas · 8 libros · 124 capítulos</p>
        </div>
      </header>
      ${catalog.stages.map((st) => `
        <section class="stage-card">
          <span class="daily-label">Etapa ${st.number}</span>
          <h3>${esc(st.title)}</h3>
          <p class="muted" style="margin:0;">${esc(st.description)}</p>
          ${st.bookIds.map((bid) => {
            const b = getBookMeta(bid);
            let bDone = 0;
            for (let c = 1; c <= b.chapters; c++) if (done.has(`${bid}:${c}`)) bDone++;
            const chips = [];
            for (let c = 1; c <= b.chapters; c++) {
              const isDone = done.has(`${bid}:${c}`);
              const isCur = state.prefs.lastBookId === bid && state.prefs.lastChapter === c;
              chips.push(`<button class="ch-chip ${isDone ? 'done' : ''} ${isCur ? 'current' : ''}" data-open-book="${bid}" data-open-ch="${c}">${isDone ? '✓' : c}</button>`);
            }
            return `
              <div class="book-block">
                <div class="book-head">
                  <strong>${esc(b.name)}</strong>
                  <span class="muted">${bDone}/${b.chapters} cap.</span>
                </div>
                <div class="chapter-grid">${chips.join('')}</div>
              </div>
            `;
          }).join('')}
        </section>
      `).join('')}
    `;
  }

  function renderBible() {
    const q = ui.searchQuery.trim();
    let resultsHtml = '';

    if (q.length >= 2) {
      const ref = parseReference(q);
      const hits = fullBibleLoaded ? searchBibleVerses(q) : [];
      resultsHtml = `
        ${ref ? `
          <button class="book-list-item" style="border-color:var(--accent);" data-open-book="${ref.book.id}" data-open-ch="${ref.chapter}" data-open-v="${ref.verse || ''}">
            <div>
              <strong>📍 Ir directo a ${esc(ref.book.name)} ${ref.chapter}${ref.verse ? `:${ref.verse}` : ''}</strong>
              <div class="muted">Abrir en el lector</div>
            </div>
            <span>→</span>
          </button>
        ` : ''}
        ${!fullBibleLoaded ? `<p class="muted">Cargando los 66 libros para búsqueda completa…</p>` : ''}
        ${hits.map((h) => `
          <button class="book-list-item" data-open-book="${h.bookId}" data-open-ch="${h.chapter}" data-open-v="${h.verse}">
            <div>
              <strong>${esc(h.bookName)} ${h.chapter}:${h.verse}</strong>
              <div class="muted">${esc(h.text)}</div>
            </div>
          </button>
        `).join('')}
        ${fullBibleLoaded && !ref && hits.length === 0 ? `<div class="empty-state">No encontramos coincidencias para «${esc(q)}».</div>` : ''}
      `;
    } else if (ui.bibleSelectedBookId) {
      const book = getBookMeta(ui.bibleSelectedBookId);
      const done = completedChapterSet();
      const chips = [];
      for (let c = 1; c <= book.chapters; c++) {
        const isDone = done.has(`${book.id}:${c}`);
        chips.push(`<button class="ch-chip ${isDone ? 'done' : ''}" data-open-book="${book.id}" data-open-ch="${c}">${c}</button>`);
      }
      resultsHtml = `
        <button class="btn btn-outline btn-sm" id="btn-bible-back" style="margin-bottom:12px;">← Todos los libros</button>
        <div class="card">
          <h3 style="font-family:var(--font-serif);margin:0 0 4px;">${esc(book.name)}</h3>
          <p class="muted" style="margin:0 0 12px;">${book.chapters} capítulos · Versión Biblia Libre (VBL)</p>
          <div class="chapter-grid">${chips.join('')}</div>
        </div>
      `;
    } else {
      const filtered = catalog.allBooks.filter((b) =>
        ui.bibleTestament === 'ALL' ? true : b.testament === ui.bibleTestament
      );
      resultsHtml = `
        <div class="pill-tabs">
          <button class="pill-tab ${ui.bibleTestament === 'ALL' ? 'active' : ''}" data-testament="ALL">Todos (66)</button>
          <button class="pill-tab ${ui.bibleTestament === 'OLD' ? 'active' : ''}" data-testament="OLD">Antiguo Test. (39)</button>
          <button class="pill-tab ${ui.bibleTestament === 'NEW' ? 'active' : ''}" data-testament="NEW">Nuevo Test. (27)</button>
        </div>
        ${filtered.map((b) => `
          <button class="book-list-item" data-pick-book="${b.id}">
            <div>
              <strong>${esc(b.name)}</strong>
              <div class="muted">${esc(b.group)} · ${b.chapters} cap.</div>
            </div>
            <span>›</span>
          </button>
        `).join('')}
      `;
    }

    return `
      <header class="top-bar">
        <div>
          <h1 class="brand-title">Biblia Completa (VBL)</h1>
          <p class="brand-sub">66 libros · 100% offline</p>
        </div>
      </header>
      <div class="search-row">
        <input id="input-bible-search" class="input" type="search" value="${esc(ui.searchQuery)}" placeholder="Buscar versículo o cita (ej. Juan 3:16, paz)…">
      </div>
      ${resultsHtml}
    `;
  }

  function renderNotebook() {
    let body = '';
    if (ui.notebookTab === 'NOTES') {
      body = state.notes.length
        ? state.notes.map((n) => `
            <div class="card">
              <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:6px;">
                <strong style="color:var(--accent);">${esc(n.bookName)} ${n.chapter}:${n.verse}</strong>
                <div style="display:flex;gap:6px;">
                  <button class="btn btn-outline btn-sm" data-open-book="${n.bookId}" data-open-ch="${n.chapter}" data-open-v="${n.verse}">Abrir</button>
                  <button class="btn btn-danger btn-sm" data-del-note="${n.id}">✕</button>
                </div>
              </div>
              <p style="margin:0;white-space:pre-wrap;">${esc(n.content)}</p>
            </div>
          `).join('')
        : `<div class="empty-state">Aún no tienes notas. Toca cualquier versículo al leer para guardar tu primera nota.</div>`;
    } else if (ui.notebookTab === 'HIGHLIGHTS') {
      const list = Object.values(state.highlights).sort((a, b) => b.createdAt - a.createdAt);
      body = list.length
        ? list.map((h) => `
            <div class="card">
              <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;">
                <strong>${esc(h.bookName)} ${h.chapter}:${h.verse}</strong>
                <button class="btn btn-outline btn-sm" data-open-book="${h.bookId}" data-open-ch="${h.chapter}" data-open-v="${h.verse}">Abrir</button>
              </div>
              <p style="margin:0;padding:8px 10px;border-radius:10px;background:var(--hl-${h.colorKey.toLowerCase()});">«${esc(h.verseText)}»</p>
            </div>
          `).join('')
        : `<div class="empty-state">Aún no tienes versículos resaltados.</div>`;
    } else if (ui.notebookTab === 'REFLECTIONS') {
      const list = Object.values(state.reflections).sort((a, b) => b.updatedAt - a.updatedAt);
      body = list.length
        ? list.map((r) => `
            <div class="card">
              <strong>${esc(getBookMeta(r.bookId).name)} ${r.chapter}</strong>
              <p class="muted" style="margin:4px 0 8px;">${esc(r.question)}</p>
              <p style="margin:0;white-space:pre-wrap;">${esc(r.answer)}</p>
            </div>
          `).join('')
        : `<div class="empty-state">Responde la pregunta de reflexión al final de cualquier capítulo para verla aquí.</div>`;
    } else if (ui.notebookTab === 'THOUGHTS') {
      body = state.quickThoughts.length
        ? state.quickThoughts.map((t) => `
            <div class="card">
              <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:4px;">
                <span class="muted">⚡ ${esc(t.bookName)} ${t.chapter}${t.verse ? `:${t.verse}` : ''}</span>
                <button class="btn btn-danger btn-sm" data-del-thought="${t.id}">✕</button>
              </div>
              <p style="margin:0;">${esc(t.content)}</p>
            </div>
          `).join('')
        : `<div class="empty-state">Usa el botón ⚡ mientras lees para capturar pensamientos rápidos sin distraerte.</div>`;
    } else if (ui.notebookTab === 'STUDIES') {
      body = `
        <button class="btn btn-primary btn-full" id="btn-new-study" style="margin-bottom:12px;">➕ Nuevo estudio o prédica</button>
        ${state.studies.length
          ? state.studies.map((s) => `
              <div class="card">
                <strong style="font-family:var(--font-serif);font-size:1.06rem;">${esc(s.title)}</strong>
                <div class="muted" style="margin:2px 0 8px;">📍 ${esc(s.passageRef || 'Sin pasaje')}</div>
                ${s.centralIdea ? `<p style="margin:0 0 10px;font-size:0.9rem;">${esc(s.centralIdea)}</p>` : ''}
                <div style="display:flex;flex-wrap:wrap;gap:6px;">
                  <button class="btn btn-gold btn-sm" data-pulpit-study="${s.id}">🎙️ Modo Púlpito</button>
                  <button class="btn btn-outline btn-sm" data-edit-study="${s.id}">✏️ Editar</button>
                  <button class="btn btn-outline btn-sm" data-share-study="${s.id}">📤 WhatsApp</button>
                  <button class="btn btn-danger btn-sm" data-del-study="${s.id}">🗑</button>
                </div>
              </div>
            `).join('')
          : `<div class="empty-state">Prepara estudios o prédicas paso a paso en Exégesis, Hermenéutica y Homilética, preséntalos en Modo Púlpito y compártelos por WhatsApp.</div>`}
      `;
    }

    return `
      <header class="top-bar">
        <div>
          <h1 class="brand-title">Cuaderno y Taller</h1>
          <p class="brand-sub">Tus notas, estudios y prédicas</p>
        </div>
        <button class="btn btn-outline btn-sm" id="btn-nb-export">📤 Exportar</button>
      </header>
      <div class="pill-tabs">
        <button class="pill-tab ${ui.notebookTab === 'NOTES' ? 'active' : ''}" data-nb-tab="NOTES">Notas (${state.notes.length})</button>
        <button class="pill-tab ${ui.notebookTab === 'HIGHLIGHTS' ? 'active' : ''}" data-nb-tab="HIGHLIGHTS">Resaltados (${Object.keys(state.highlights).length})</button>
        <button class="pill-tab ${ui.notebookTab === 'STUDIES' ? 'active' : ''}" data-nb-tab="STUDIES">🎙️ Prédicas (${state.studies.length})</button>
        <button class="pill-tab ${ui.notebookTab === 'REFLECTIONS' ? 'active' : ''}" data-nb-tab="REFLECTIONS">Reflexiones</button>
        <button class="pill-tab ${ui.notebookTab === 'THOUGHTS' ? 'active' : ''}" data-nb-tab="THOUGHTS">⚡ Rápidos</button>
      </div>
      ${body}
    `;
  }

  function renderMedals() {
    const unlockedCount = Object.keys(state.medals).length;
    return `
      <header class="top-bar">
        <div>
          <h1 class="brand-title">Medallas y Promesas</h1>
          <p class="brand-sub">${unlockedCount} de ${catalog.medals.length} desbloqueadas · toca cualquiera para ver su promesa</p>
        </div>
      </header>
      <div class="medals-grid">
        ${catalog.medals.map((m) => {
          const isUnlocked = Boolean(state.medals[m.id]);
          return `
            <button class="medal-card ${isUnlocked ? '' : 'locked'}" data-medal-id="${m.id}">
              <span class="medal-emoji">${esc(m.emoji)}</span>
              <span class="medal-title">${esc(m.title)}</span>
              <span class="medal-sub">${esc(m.subtitle)}</span>
              <span style="font-size:0.74rem;font-weight:700;color:var(--accent);margin-top:4px;">
                ${isUnlocked ? `✓ ${esc(m.promiseRef)}` : '🔒 Pendiente'}
              </span>
            </button>
          `;
        }).join('')}
      </div>
    `;
  }

  function renderReader(versesOverride = null) {
    const book = getBookMeta(ui.readerBookId);
    const chapter = ui.readerChapter;
    const guide = getStudyGuide(ui.readerBookId, chapter);
    const done = isChapterDone(ui.readerBookId, chapter);
    const au = AUDIO.getState();

    const bookObj = bibleBooksMap.get(ui.readerBookId);
    const chObj = bookObj ? bookObj.chapters.find((c) => c.c === chapter) : null;
    const verses = versesOverride || (chObj ? chObj.verses : null);

    const notedVerses = new Set(
      state.notes
        .filter((n) => n.bookId === ui.readerBookId && n.chapter === chapter)
        .map((n) => n.verse)
    );
    const existingRefl = state.reflections[`${ui.readerBookId}:${chapter}`]?.answer || '';
    const existingQuiz = guide.quiz ? state.quizzes[guide.quiz.key] : null;

    return `
      <div class="reader-top-sticky">
        <header class="reader-header">
          <button class="icon-btn" id="btn-reader-back" aria-label="Regresar">←</button>
          <div class="reader-title-wrap">
            <h1 class="reader-title">${esc(book.name)} ${chapter}</h1>
            <p class="reader-sub">${esc(guide.title)}</p>
          </div>
          <div class="icon-row">
            <button class="icon-btn ${au.isPlaying ? 'active' : ''}" id="btn-reader-music" aria-label="Música">🎵</button>
            <button class="icon-btn ${au.ttsPlaying ? 'active' : ''}" id="btn-reader-tts" aria-label="Escuchar capítulo">🔊</button>
            <button class="icon-btn ${state.prefs.darkBatteryMode ? 'active' : ''}" id="btn-reader-amoled" aria-label="Modo Libro AMOLED">🌑</button>
            <button class="icon-btn" id="btn-reader-tt" aria-label="Apariencia"><strong>TT</strong></button>
          </div>
        </header>
        <div class="reader-chapter-nav">
          <button class="reader-nav-btn" id="btn-top-prev-ch">← Anterior</button>
          <span class="reader-nav-mid ${done ? 'done' : ''}">${done ? `✓ Cap. ${chapter}/${book.chapters}` : `Cap. ${chapter} / ${book.chapters}`}</span>
          <button class="reader-nav-btn next" id="btn-top-next-ch">Siguiente →</button>
        </div>
        ${au.activeTrack ? `
          <div class="reader-music-strip">
            <span>🎵 ${esc(au.activeTrack.title)}</span>
            <div style="display:flex;gap:6px;">
              <button class="btn btn-outline btn-sm" id="btn-strip-toggle">${au.isPlaying ? '⏸' : '▶'}</button>
              <button class="btn btn-outline btn-sm" id="btn-strip-stop">✕</button>
            </div>
          </div>
        ` : ''}
      </div>

      <article class="reader-body">
        ${verses === null
          ? `<div class="empty-state">Cargando ${esc(book.name)} ${chapter}…</div>`
          : verses.map((v) => {
              const key = `${ui.readerBookId}:${chapter}:${v.v}`;
              const hl = state.highlights[key];
              const isTts = au.ttsPlaying && au.ttsVerseNumber === v.v;
              const isDimmed = state.prefs.focusRule && ui.readerFocusedVerse && ui.readerFocusedVerse !== v.v;
              return `
                <div
                  class="verse-row ${hl ? `hl-${hl.colorKey}` : ''} ${isTts ? 'tts-active' : ''} ${isDimmed ? 'dimmed' : ''}"
                  id="verse-${v.v}"
                  data-verse-num="${v.v}"
                >
                  <span class="verse-num">${v.v}</span>${esc(v.t)}${notedVerses.has(v.v) ? '<span class="verse-note-dot" title="Tiene nota">📝</span>' : ''}
                </div>
              `;
            }).join('')}

        <section class="study-footer-card">
          ${guide.quiz ? `
            <div style="margin-bottom:16px;">
              <span class="daily-label">🎯 Comprensión rápida</span>
              <p style="margin:6px 0 4px;font-weight:600;">${esc(guide.quiz.question)}</p>
              ${guide.quiz.options.map((opt, idx) => {
                let cls = '';
                if (existingQuiz) {
                  if (idx === guide.quiz.correctIndex) cls = 'correct';
                  else if (idx === existingQuiz.selectedIndex) cls = 'wrong';
                }
                return `<button class="quiz-opt ${cls}" data-quiz-opt="${idx}">${esc(opt)}</button>`;
              }).join('')}
              ${existingQuiz ? `<p class="muted" style="margin:8px 0 0;">💡 ${esc(guide.quiz.explanation)}</p>` : ''}
            </div>
          ` : ''}

          <div style="margin-bottom:16px;">
            <span class="daily-label">🪞 Reflexión personal</span>
            <p style="margin:6px 0 8px;font-size:0.92rem;">${esc(guide.reflectionPrompt)}</p>
            <textarea id="txt-chapter-refl" class="textarea" placeholder="Escribe tu reflexión personal…">${esc(existingRefl)}</textarea>
            <button class="btn btn-outline btn-sm" id="btn-save-refl" style="margin-top:8px;">Guardar reflexión</button>
          </div>

          <button class="btn ${done ? 'btn-primary' : 'btn-gold'} btn-full" id="btn-mark-complete">
            ${done ? '✓ Lectura completada (toca para desmarcar)' : '✓ Marcar lectura como completada'}
          </button>

          <div class="reader-nav-row">
            <button class="btn btn-outline" id="btn-prev-ch">← Anterior</button>
            <button class="btn btn-outline" id="btn-next-ch">Siguiente →</button>
          </div>
        </section>
      </article>

      <button class="quick-fab" id="btn-quick-fab" aria-label="Pensamiento rápido">⚡</button>
    `;
  }

  function renderPulpit() {
    const s = state.studies.find((x) => x.id === ui.pulpitStudyId);
    if (!s) {
      ui.view = 'NOTEBOOK';
      return renderNotebook();
    }
    return `
      <div class="pulpit-screen" style="--pulpit-size:${ui.pulpitFontSize}px;">
        <div class="pulpit-toolbar">
          <button class="btn btn-outline btn-sm" id="btn-pulpit-exit">← Salir</button>
          <span class="pulpit-timer" id="pulpit-timer-val">${formatTimer(ui.pulpitSeconds)}</span>
          <div style="display:flex;gap:6px;">
            <button class="btn btn-outline btn-sm" id="btn-pulpit-timer">${ui.pulpitRunning ? '⏸' : '▶'}</button>
            <button class="btn btn-outline btn-sm" id="btn-pulpit-dec">A-</button>
            <button class="btn btn-outline btn-sm" id="btn-pulpit-inc">A+</button>
            <button class="btn btn-outline btn-sm" id="btn-pulpit-dark">🌑</button>
          </div>
        </div>
        <div class="pulpit-body">
          <h1>${esc(s.title)}</h1>
          <p style="color:var(--accent);font-weight:700;margin:0 0 14px;">📖 ${esc(s.passageRef)}</p>
          ${s.passageText ? `<div class="pulpit-section">«${esc(s.passageText)}»</div>` : ''}
          ${s.centralIdea ? `<div class="pulpit-section"><strong>Idea central:</strong><br>${esc(s.centralIdea)}</div>` : ''}
          ${s.introduction ? `<div class="pulpit-section"><strong>Introducción:</strong><br>${esc(s.introduction)}</div>` : ''}
          ${(s.outlinePoints || []).map((pt, i) => `
            <div class="pulpit-section">
              <strong>${i + 1}. ${esc(pt.title || 'Punto')}</strong>
              <p style="margin:8px 0 0;white-space:pre-wrap;">${esc(pt.explanation)}</p>
            </div>
          `).join('')}
          ${s.application ? `<div class="pulpit-section"><strong>Aplicación práctica:</strong><br>${esc(s.application)}</div>` : ''}
          ${s.prayerCall ? `<div class="pulpit-section"><strong>Oración final:</strong><br>${esc(s.prayerCall)}</div>` : ''}
        </div>
      </div>
    `;
  }

  function renderBottomDock() {
    const au = AUDIO.getState();
    const tabs = [
      { id: 'HOME', ico: '🏠', label: 'Inicio' },
      { id: 'PLAN', ico: '🗺️', label: 'Plan' },
      { id: 'BIBLE', ico: '📖', label: 'Biblia' },
      { id: 'NOTEBOOK', ico: '📝', label: 'Cuaderno' },
      { id: 'MEDALS', ico: '🏅', label: 'Medallas' },
    ];
    const musicBar = au.activeTrack
      ? `
        <div class="global-music-bar">
          <button class="global-music-info" id="btn-global-music-open">
            <span class="global-music-title">🎵 ${esc(au.activeTrack.title)}</span>
            <span class="global-music-sub">${au.isPlaying ? 'Sonando · toca para elegir pista' : 'En pausa · toca para elegir pista'}</span>
          </button>
          <div class="global-music-actions">
            <button class="btn btn-primary btn-sm" id="btn-global-music-toggle" aria-label="${au.isPlaying ? 'Pausar música' : 'Reanudar música'}">${au.isPlaying ? '⏸' : '▶'}</button>
            <button class="btn btn-outline btn-sm" id="btn-global-music-stop" aria-label="Detener música">✕</button>
          </div>
        </div>
      `
      : '';

    return `
      <div class="bottom-dock">
        ${musicBar}
        <nav class="bottom-tabs" aria-label="Navegación de la aplicación">
          <div class="bottom-tabs-inner">
            ${tabs.map((t) => `
              <button class="tab-btn ${ui.view === t.id ? 'active' : ''}" data-nav-tab="${t.id}">
                <span class="tab-ico">${t.ico}</span>
                <span>${t.label}</span>
              </button>
            `).join('')}
          </div>
        </nav>
      </div>
    `;
  }

  // ---------- Master Render + Event Binding ----------
  function render(versesOverride = null) {
    if (!catalog) return;
    const appEl = document.getElementById('app');
    if (!appEl) return;

    const showTabs = ui.view !== 'READER' && ui.view !== 'PULPIT';
    const hasGlobalMusic = showTabs && Boolean(AUDIO.getState().activeTrack);
    let content = '';
    if (ui.view === 'HOME') content = renderHome();
    else if (ui.view === 'PLAN') content = renderPlan();
    else if (ui.view === 'BIBLE') content = renderBible();
    else if (ui.view === 'NOTEBOOK') content = renderNotebook();
    else if (ui.view === 'MEDALS') content = renderMedals();
    else if (ui.view === 'READER') content = renderReader(versesOverride);
    else if (ui.view === 'PULPIT') content = renderPulpit();

    appEl.innerHTML = `
      <main class="app-main ${showTabs ? '' : 'no-tabs'} ${hasGlobalMusic ? 'has-music' : ''}">${content}</main>
      ${showTabs ? renderBottomDock() : ''}
    `;

    bindEvents(appEl);
  }

  function bindEvents(root) {
    // Persistent global mini music bar
    document.getElementById('btn-global-music-open')?.addEventListener('click', () => openSheet('MUSIC'));
    document.getElementById('btn-global-music-toggle')?.addEventListener('click', () => { AUDIO.togglePlayPause(); render(); });
    document.getElementById('btn-global-music-stop')?.addEventListener('click', () => { AUDIO.stopMusic(); render(); });

    // Bottom tabs
    root.querySelectorAll('[data-nav-tab]').forEach((b) => {
      b.addEventListener('click', () => {
        if (pulpitInterval) clearInterval(pulpitInterval);
        ui.view = b.dataset.navTab;
        if (ui.view === 'BIBLE') ensureFullBibleLoaded().then(() => { if (ui.view === 'BIBLE' && ui.searchQuery) render(); });
        render();
        window.scrollTo({ top: 0, behavior: 'instant' });
      });
    });

    // Open any book+chapter button across Home, Plan, Bible, Notebook
    root.querySelectorAll('[data-open-book]').forEach((b) => {
      b.addEventListener('click', () => {
        const v = b.dataset.openV ? Number(b.dataset.openV) : null;
        openReader(b.dataset.openBook, Number(b.dataset.openCh), v);
      });
    });

    // Home bindings
    document.getElementById('btn-top-music')?.addEventListener('click', () => openSheet('MUSIC'));
    document.getElementById('btn-top-glossary')?.addEventListener('click', () => openSheet('GLOSSARY'));
    document.getElementById('btn-top-settings')?.addEventListener('click', () => openSheet('SETTINGS'));
    document.getElementById('btn-continue-reading')?.addEventListener('click', () => {
      openReader(state.prefs.lastBookId, state.prefs.lastChapter);
    });
    document.getElementById('btn-dismiss-install')?.addEventListener('click', () => {
      state.prefs.installBannerDismissed = true;
      saveState();
      render();
    });
    document.getElementById('btn-trigger-install')?.addEventListener('click', async () => {
      if (!deferredInstallPrompt) return;
      deferredInstallPrompt.prompt();
      await deferredInstallPrompt.userChoice;
      deferredInstallPrompt = null;
      render();
    });
    document.getElementById('btn-shuffle-daily')?.addEventListener('click', () => {
      ui.dailyIndex = Math.floor(Math.random() * dailyVerses.length);
      render();
    });
    document.getElementById('btn-open-daily')?.addEventListener('click', () => {
      const dv = dailyVerses[ui.dailyIndex % dailyVerses.length];
      if (dv) openReader(dv.b, dv.c, dv.v);
    });
    document.getElementById('btn-share-daily')?.addEventListener('click', () => {
      const dv = dailyVerses[ui.dailyIndex % dailyVerses.length];
      if (dv) shareOrCopy(`«${dv.t}» — ${dv.n} ${dv.c}:${dv.v} (VBL)\n\nQueVaPrimero · Dios antes que todo`, `${dv.n} ${dv.c}:${dv.v}`);
    });
    document.getElementById('btn-quick-amoled')?.addEventListener('click', () => {
      state.prefs.darkBatteryMode = !state.prefs.darkBatteryMode;
      state.prefs.readerTheme = state.prefs.darkBatteryMode ? 'AMOLED' : 'LIGHT';
      saveState();
      applyThemeAndTypography();
      render();
    });
    document.getElementById('btn-quick-workshop')?.addEventListener('click', () => {
      ui.view = 'NOTEBOOK';
      ui.notebookTab = 'STUDIES';
      render();
    });
    document.getElementById('btn-quick-music')?.addEventListener('click', () => openSheet('MUSIC'));
    document.getElementById('btn-quick-search')?.addEventListener('click', () => {
      ui.view = 'BIBLE';
      ensureFullBibleLoaded();
      render();
      setTimeout(() => document.getElementById('input-bible-search')?.focus(), 60);
    });

    // Bible tab bindings
    const searchEl = document.getElementById('input-bible-search');
    if (searchEl) {
      searchEl.addEventListener('input', (e) => {
        ui.searchQuery = e.target.value;
        const pos = e.target.selectionStart;
        ensureFullBibleLoaded().then(() => {
          if (ui.view === 'BIBLE') {
            render();
            const el = document.getElementById('input-bible-search');
            if (el) {
              el.focus();
              el.setSelectionRange(pos, pos);
            }
          }
        });
      });
    }
    root.querySelectorAll('[data-testament]').forEach((b) => {
      b.addEventListener('click', () => {
        ui.bibleTestament = b.dataset.testament;
        render();
      });
    });
    root.querySelectorAll('[data-pick-book]').forEach((b) => {
      b.addEventListener('click', () => {
        ui.bibleSelectedBookId = b.dataset.pickBook;
        render();
      });
    });
    document.getElementById('btn-bible-back')?.addEventListener('click', () => {
      ui.bibleSelectedBookId = null;
      render();
    });

    // Notebook bindings
    root.querySelectorAll('[data-nb-tab]').forEach((b) => {
      b.addEventListener('click', () => {
        ui.notebookTab = b.dataset.nbTab;
        render();
      });
    });
    document.getElementById('btn-nb-export')?.addEventListener('click', () => openSheet('SETTINGS'));
    document.getElementById('btn-new-study')?.addEventListener('click', () => openSheet('STUDY_EDITOR', { study: null }));
    root.querySelectorAll('[data-del-note]').forEach((b) => {
      b.addEventListener('click', () => {
        state.notes = state.notes.filter((n) => String(n.id) !== b.dataset.delNote);
        saveState();
        render();
      });
    });
    root.querySelectorAll('[data-del-thought]').forEach((b) => {
      b.addEventListener('click', () => {
        state.quickThoughts = state.quickThoughts.filter((t) => String(t.id) !== b.dataset.delThought);
        saveState();
        render();
      });
    });
    root.querySelectorAll('[data-edit-study]').forEach((b) => {
      b.addEventListener('click', () => {
        const st = state.studies.find((x) => String(x.id) === b.dataset.editStudy);
        if (st) openSheet('STUDY_EDITOR', { study: st });
      });
    });
    root.querySelectorAll('[data-pulpit-study]').forEach((b) => {
      b.addEventListener('click', () => {
        const st = state.studies.find((x) => String(x.id) === b.dataset.pulpitStudy);
        if (st) openPulpit(st.id);
      });
    });
    root.querySelectorAll('[data-share-study]').forEach((b) => {
      b.addEventListener('click', () => {
        const st = state.studies.find((x) => String(x.id) === b.dataset.shareStudy);
        if (st) shareOrCopy(formatStudyForWhatsApp(st), st.title);
      });
    });
    root.querySelectorAll('[data-del-study]').forEach((b) => {
      b.addEventListener('click', () => {
        state.studies = state.studies.filter((x) => String(x.id) !== b.dataset.delStudy);
        saveState();
        showToast('Estudio eliminado');
        render();
      });
    });

    // Medals bindings
    root.querySelectorAll('[data-medal-id]').forEach((b) => {
      b.addEventListener('click', () => {
        const m = catalog.medals.find((x) => x.id === b.dataset.medalId);
        if (m) openSheet('MEDAL_PROMISE', { medal: m, isNew: false });
      });
    });

    // Reader bindings
    document.getElementById('btn-reader-back')?.addEventListener('click', () => {
      AUDIO.stopTts();
      ui.view = 'HOME';
      render();
      window.scrollTo({ top: 0, behavior: 'instant' });
    });
    document.getElementById('btn-reader-music')?.addEventListener('click', () => openSheet('MUSIC'));
    document.getElementById('btn-reader-tt')?.addEventListener('click', () => openSheet('APPEARANCE'));
    document.getElementById('btn-reader-amoled')?.addEventListener('click', () => {
      state.prefs.darkBatteryMode = !state.prefs.darkBatteryMode;
      state.prefs.readerTheme = state.prefs.darkBatteryMode ? 'AMOLED' : 'LIGHT';
      saveState();
      applyThemeAndTypography();
      render();
    });
    document.getElementById('btn-reader-tts')?.addEventListener('click', async () => {
      const verses = await getChapterVerses(ui.readerBookId, ui.readerChapter);
      const ok = AUDIO.toggleTts(verses, 0);
      if (!ok) showToast('Tu navegador no soporta lectura en voz alta');
      render();
    });
    document.getElementById('btn-strip-toggle')?.addEventListener('click', () => { AUDIO.togglePlayPause(); render(); });
    document.getElementById('btn-strip-stop')?.addEventListener('click', () => { AUDIO.stopMusic(); render(); });
    document.getElementById('btn-quick-fab')?.addEventListener('click', () => openSheet('QUICK_THOUGHT'));
    document.getElementById('btn-mark-complete')?.addEventListener('click', toggleChapterComplete);
    document.getElementById('btn-top-prev-ch')?.addEventListener('click', () => goToAdjacentChapter(-1));
    document.getElementById('btn-top-next-ch')?.addEventListener('click', () => goToAdjacentChapter(1));
    document.getElementById('btn-prev-ch')?.addEventListener('click', () => goToAdjacentChapter(-1));
    document.getElementById('btn-next-ch')?.addEventListener('click', () => goToAdjacentChapter(1));
    document.getElementById('btn-save-refl')?.addEventListener('click', () => {
      const guide = getStudyGuide(ui.readerBookId, ui.readerChapter);
      saveReflection(guide.reflectionPrompt, document.getElementById('txt-chapter-refl')?.value || '');
    });
    root.querySelectorAll('[data-quiz-opt]').forEach((b) => {
      b.addEventListener('click', () => {
        const guide = getStudyGuide(ui.readerBookId, ui.readerChapter);
        if (guide.quiz) submitQuiz(guide.quiz, Number(b.dataset.quizOpt));
      });
    });
    root.querySelectorAll('[data-verse-num]').forEach((row) => {
      row.addEventListener('click', async () => {
        const vNum = Number(row.dataset.verseNum);
        ui.readerFocusedVerse = vNum;
        const verses = await getChapterVerses(ui.readerBookId, ui.readerChapter);
        const verseObj = verses.find((x) => x.v === vNum);
        if (verseObj) openSheet('VERSE_ACTIONS', { verse: verseObj });
        if (state.prefs.focusRule) render();
      });
    });

    // Pulpit bindings
    document.getElementById('btn-pulpit-exit')?.addEventListener('click', () => {
      if (pulpitInterval) clearInterval(pulpitInterval);
      ui.pulpitRunning = false;
      ui.view = 'NOTEBOOK';
      ui.notebookTab = 'STUDIES';
      render();
    });
    document.getElementById('btn-pulpit-timer')?.addEventListener('click', togglePulpitTimer);
    document.getElementById('btn-pulpit-dec')?.addEventListener('click', () => {
      ui.pulpitFontSize = Math.max(16, ui.pulpitFontSize - 2);
      render();
    });
    document.getElementById('btn-pulpit-inc')?.addEventListener('click', () => {
      ui.pulpitFontSize = Math.min(34, ui.pulpitFontSize + 2);
      render();
    });
    document.getElementById('btn-pulpit-dark')?.addEventListener('click', () => {
      state.prefs.darkBatteryMode = !state.prefs.darkBatteryMode;
      state.prefs.readerTheme = state.prefs.darkBatteryMode ? 'AMOLED' : 'LIGHT';
      saveState();
      applyThemeAndTypography();
      render();
    });
  }

  // ---------- Bootstrap ----------
  async function init() {
    applyThemeAndTypography();

    window.addEventListener('beforeinstallprompt', (e) => {
      e.preventDefault();
      deferredInstallPrompt = e;
      if (ui.view === 'HOME') render();
    });

    AUDIO.subscribe(() => {
      if (ui.view !== 'PULPIT') render();
    });

    try {
      const [catResp, dailyResp, planResp] = await Promise.all([
        fetch('./data/catalog.json'),
        fetch('./data/daily_verses.json'),
        fetch('./data/plan_bible.json'),
      ]);
      catalog = await catResp.json();
      dailyVerses = await dailyResp.json();
      const planBible = await planResp.json();
      (planBible.books || []).forEach((b) => bibleBooksMap.set(b.id, b));

      ui.dailyIndex = (dayOfYear() - 1) % Math.max(1, dailyVerses.length);
      advanceSavedPositionIfCompleted();
      render();

      // Register offline Service Worker & warm full 66-book Bible cache quietly in the background
      if ('serviceWorker' in navigator) {
        navigator.serviceWorker.register('./sw.js').then((reg) => {
          setTimeout(() => {
            ensureFullBibleLoaded().then(() => {
              const target = reg.active || navigator.serviceWorker.controller;
              if (target) target.postMessage({ type: 'PRECACHE_FULL_BIBLE' });
            });
          }, 1800);
        }).catch(() => {});
      } else {
        setTimeout(() => ensureFullBibleLoaded(), 1800);
      }
    } catch {
      const appEl = document.getElementById('app');
      if (appEl) {
        appEl.innerHTML = `<div class="empty-state"><h3>Sin conexión en la primera carga</h3><p>Conéctate una sola vez para guardar QueVaPrimero en tu dispositivo y luego podrás leer 100% offline.</p></div>`;
      }
    }
  }

  document.addEventListener('DOMContentLoaded', init);
})();
