/**
 * QueVaPrimero PWA Audio Engine
 * - Built-in 100% offline Web Audio API soundscapes (works natively on every iPhone Safari!)
 * - Supports native MP3/M4A/WAV playback + user's own local audio files from iPhone Files app
 * - Web Speech API Spanish TTS with automatic 25% ambient music ducking
 */
window.QvpAudio = (() => {
  const BUILTIN_SCAPES = [
    {
      id: 'builtin_rain',
      title: 'Lluvia suave de oración',
      subtitle: 'Lluvia cálida continua · 100% offline en iPhone',
      artist: 'QueVaPrimero Ambiente',
      category: 'BUILTIN',
      emoji: '🌧️',
      durationLabel: 'Continuo',
      iosNative: true,
    },
    {
      id: 'builtin_pad',
      title: 'Acordes serenos de adoración',
      subtitle: 'Pad instrumental cálido en Re mayor · 100% offline',
      artist: 'QueVaPrimero Ambiente',
      category: 'BUILTIN',
      emoji: '🎹',
      durationLabel: 'Continuo',
      iosNative: true,
    },
    {
      id: 'builtin_breeze',
      title: 'Quietud y brisa suave',
      subtitle: 'Armonía sutil para meditar sin distracciones · Offline',
      artist: 'QueVaPrimero Ambiente',
      category: 'BUILTIN',
      emoji: '✨',
      durationLabel: 'Continuo',
      iosNative: true,
    },
  ];

  const isIos = /iPad|iPhone|iPod/.test(navigator.userAgent) ||
    (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1);

  let audioCtx = null;
  let synthMasterGain = null;
  let synthNodes = [];
  let synthTimer = null;

  let htmlAudio = new Audio();
  htmlAudio.preload = 'auto';

  let localFiles = []; // { id, title, url, isLocal: true }
  let activeTrack = null;
  let isPlaying = false;
  let volume = 0.45;
  let isDucked = false;
  let listeners = [];

  // TTS state
  let ttsPlaying = false;
  let ttsVerses = [];
  let ttsIndex = 0;
  let ttsSpeed = 1.0;

  function emit() {
    const snapshot = getState();
    listeners.forEach((fn) => fn(snapshot));
  }

  function effectiveVolume() {
    return Math.max(0.02, Math.min(1, volume * (isDucked ? 0.25 : 1)));
  }

  function applyVolume() {
    htmlAudio.volume = effectiveVolume();
    if (synthMasterGain && audioCtx) {
      synthMasterGain.gain.setTargetAtTime(effectiveVolume() * 0.45, audioCtx.currentTime, 0.15);
    }
  }

  function stopSynth() {
    if (synthTimer) {
      clearInterval(synthTimer);
      synthTimer = null;
    }
    synthNodes.forEach((node) => {
      try {
        if (typeof node.stop === 'function') node.stop();
        if (typeof node.disconnect === 'function') node.disconnect();
      } catch {
        // ignore
      }
    });
    synthNodes = [];
  }

  function ensureAudioContext() {
    const Ctx = window.AudioContext || window.webkitAudioContext;
    if (!audioCtx) {
      audioCtx = new Ctx();
      synthMasterGain = audioCtx.createGain();
      synthMasterGain.gain.value = effectiveVolume() * 0.45;
      synthMasterGain.connect(audioCtx.destination);
    }
    if (audioCtx.state === 'suspended') {
      audioCtx.resume();
    }
  }

  function startRainSynth() {
    ensureAudioContext();
    stopSynth();
    const bufferSize = audioCtx.sampleRate * 3;
    const buffer = audioCtx.createBuffer(2, bufferSize, audioCtx.sampleRate);
    for (let ch = 0; ch < 2; ch++) {
      const data = buffer.getChannelData(ch);
      let b0 = 0, b1 = 0, b2 = 0, b3 = 0, b4 = 0, b5 = 0, b6 = 0;
      for (let i = 0; i < bufferSize; i++) {
        const white = Math.random() * 2 - 1;
        b0 = 0.99886 * b0 + white * 0.0555179;
        b1 = 0.99332 * b1 + white * 0.0750759;
        b2 = 0.96900 * b2 + white * 0.1538520;
        b3 = 0.86650 * b3 + white * 0.3104856;
        b4 = 0.55000 * b4 + white * 0.5329522;
        b5 = -0.7616 * b5 - white * 0.0168980;
        data[i] = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.045;
        b6 = white * 0.115926;
      }
    }
    const src = audioCtx.createBufferSource();
    src.buffer = buffer;
    src.loop = true;

    const filter = audioCtx.createBiquadFilter();
    filter.type = 'lowpass';
    filter.frequency.value = 1150;

    src.connect(filter);
    filter.connect(synthMasterGain);
    src.start();
    synthNodes = [src, filter];
    applyVolume();
  }

  function startPadSynth(mode = 'pad') {
    ensureAudioContext();
    stopSynth();

    // Peaceful worship chord progression in D major: Dmaj7 -> Bm7 -> Gmaj7 -> A6
    const chords = mode === 'pad'
      ? [
          [146.83, 220.0, 277.18, 369.99],
          [123.47, 185.0, 220.0, 293.66],
          [196.0, 246.94, 293.66, 369.99],
          [110.0, 164.81, 220.0, 277.18],
        ]
      : [
          [130.81, 196.0, 261.63, 329.63],
          [146.83, 220.0, 293.66, 349.23],
        ];

    const filter = audioCtx.createBiquadFilter();
    filter.type = 'lowpass';
    filter.frequency.value = mode === 'pad' ? 680 : 520;
    filter.connect(synthMasterGain);

    const oscs = [];
    const gains = [];
    chords[0].forEach((freq) => {
      const osc = audioCtx.createOscillator();
      osc.type = mode === 'pad' ? 'triangle' : 'sine';
      osc.frequency.value = freq;

      const g = audioCtx.createGain();
      g.gain.value = 0.14;

      osc.connect(g);
      g.connect(filter);
      osc.start();
      oscs.push(osc);
      gains.push(g);
    });

    let step = 0;
    synthTimer = setInterval(() => {
      step = (step + 1) % chords.length;
      const chord = chords[step];
      const now = audioCtx.currentTime;
      oscs.forEach((osc, i) => {
        osc.frequency.setTargetAtTime(chord[i], now, 1.4);
      });
    }, 7500);

    synthNodes = [...oscs, ...gains, filter];
    applyVolume();
  }

  function playTrack(track) {
    if (!track) return;
    stopMusic(false);
    activeTrack = track;

    if (track.category === 'BUILTIN') {
      if (track.id === 'builtin_rain') startRainSynth();
      else if (track.id === 'builtin_pad') startPadSynth('pad');
      else startPadSynth('breeze');
      isPlaying = true;
      emit();
      return;
    }

    htmlAudio.src = track.url;
    htmlAudio.loop = true;
    applyVolume();
    htmlAudio
      .play()
      .then(() => {
        isPlaying = true;
        emit();
      })
      .catch(() => {
        isPlaying = false;
        emit();
      });
  }

  function togglePlayPause() {
    if (!activeTrack) {
      playTrack(BUILTIN_SCAPES[1]); // Default to warm worship pad
      return;
    }
    if (isPlaying) {
      if (activeTrack.category === 'BUILTIN') {
        stopSynth();
      } else {
        htmlAudio.pause();
      }
      isPlaying = false;
      emit();
    } else {
      playTrack(activeTrack);
    }
  }

  function stopMusic(notify = true) {
    stopSynth();
    try {
      htmlAudio.pause();
      htmlAudio.currentTime = 0;
    } catch {
      // ignore
    }
    isPlaying = false;
    if (notify) {
      activeTrack = null;
      emit();
    }
  }

  function setVolume(val) {
    volume = Math.max(0.05, Math.min(1, Number(val) || 0.45));
    applyVolume();
    emit();
  }

  function addLocalFiles(fileList) {
    const added = [];
    Array.from(fileList || []).forEach((file) => {
      const url = URL.createObjectURL(file);
      const cleanName = file.name.replace(/\.[^.]+$/, '');
      const item = {
        id: `local_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
        title: cleanName,
        subtitle: 'Archivo local de tu dispositivo',
        artist: 'Tu música',
        category: 'LOCAL',
        emoji: '🎵',
        durationLabel: 'Local',
        url,
        iosNative: true,
        isLocal: true,
      };
      localFiles.push(item);
      added.push(item);
    });
    if (added.length > 0) {
      playTrack(added[0]);
    }
    emit();
    return added.length;
  }

  // Web Speech API TTS (reads Bible chapter aloud in Spanish)
  function speakNextVerse() {
    if (!ttsPlaying || ttsIndex >= ttsVerses.length) {
      stopTts();
      return;
    }
    const v = ttsVerses[ttsIndex];
    const utter = new SpeechSynthesisUtterance(v.t);
    utter.lang = 'es-MX';
    utter.rate = ttsSpeed;
    const voices = window.speechSynthesis.getVoices();
    const esVoice = voices.find((vo) => vo.lang && vo.lang.toLowerCase().startsWith('es'));
    if (esVoice) utter.voice = esVoice;

    utter.onend = () => {
      if (!ttsPlaying) return;
      ttsIndex += 1;
      emit();
      speakNextVerse();
    };
    utter.onerror = () => {
      stopTts();
    };
    emit();
    window.speechSynthesis.speak(utter);
  }

  function toggleTts(verses, startIdx = 0) {
    if (!('speechSynthesis' in window)) return false;
    if (ttsPlaying) {
      stopTts();
      return true;
    }
    window.speechSynthesis.cancel();
    ttsVerses = verses || [];
    ttsIndex = Math.max(0, startIdx);
    if (ttsVerses.length === 0) return false;
    ttsPlaying = true;
    isDucked = true;
    applyVolume();
    speakNextVerse();
    return true;
  }

  function stopTts() {
    if ('speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
    ttsPlaying = false;
    isDucked = false;
    applyVolume();
    emit();
  }

  function setTtsSpeed(speed) {
    ttsSpeed = Math.max(0.7, Math.min(1.6, Number(speed) || 1.0));
    emit();
  }

  function getState() {
    return {
      isIos,
      builtinScapes: BUILTIN_SCAPES,
      localFiles,
      activeTrack,
      isPlaying,
      volume,
      ttsPlaying,
      ttsVerseNumber: ttsPlaying && ttsVerses[ttsIndex] ? ttsVerses[ttsIndex].v : null,
      ttsSpeed,
    };
  }

  function subscribe(fn) {
    listeners.push(fn);
    return () => {
      listeners = listeners.filter((x) => x !== fn);
    };
  }

  return {
    playTrack,
    togglePlayPause,
    stopMusic,
    setVolume,
    addLocalFiles,
    toggleTts,
    stopTts,
    setTtsSpeed,
    getState,
    subscribe,
  };
})();
