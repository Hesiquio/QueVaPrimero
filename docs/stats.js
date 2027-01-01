(() => {
  const REPO = 'Hesiquio/QueVaPrimero';
  const GOATCOUNTER_SITE = 'https://hesiquio.goatcounter.com';
  const FALLBACK_TAG = 'v1.4.5';
  const FALLBACK_RAW_APK = `https://github.com/${REPO}/raw/${FALLBACK_TAG}/releases/QueVaPrimero-${FALLBACK_TAG}-release.apk`;
  const FALLBACK_ASSET_APK = `https://github.com/${REPO}/releases/download/${FALLBACK_TAG}/QueVaPrimero-${FALLBACK_TAG}-release.apk`;

  const numberFormatter = new Intl.NumberFormat('es-MX');

  function formatNumber(n) {
    return typeof n === 'number' && Number.isFinite(n) ? numberFormatter.format(n) : null;
  }

  function setStat(id, value) {
    const el = document.getElementById(id);
    if (!el || value === null || value === undefined || value === '') return;
    el.textContent = String(value);
    el.classList.remove('stat-pending');
  }

  async function fetchJson(url, timeoutMs = 8000) {
    const response = await fetch(url, {
      credentials: 'omit',
      referrerPolicy: 'no-referrer',
      signal: AbortSignal.timeout(timeoutMs),
    });
    if (!response.ok) return null;
    return response.json();
  }

  // 1. Track APK download button clicks in GoatCounter (cookieless, privacy-friendly)
  let currentReleaseTag = FALLBACK_TAG;

  function wireDownloadTracking() {
    const buttons = document.querySelectorAll('[data-track-download]');
    buttons.forEach((btn) => {
      btn.addEventListener('click', () => {
        if (window.goatcounter && typeof window.goatcounter.count === 'function') {
          window.goatcounter.count({
            path: 'clic-descargar-apk',
            title: 'Clic descargar APK QueVaPrimero',
            event: true,
          });
          window.goatcounter.count({
            path: `clic-descargar-apk-${currentReleaseTag}`,
            title: `Clic descargar APK ${currentReleaseTag}`,
            event: true,
          });
        }
      });
    });

    document.querySelectorAll('[data-track-pwa]').forEach((btn) => {
      btn.addEventListener('click', () => {
        if (window.goatcounter && typeof window.goatcounter.count === 'function') {
          window.goatcounter.count({
            path: 'clic-abrir-pwa-iphone',
            title: 'Abrir PWA iPhone / Web',
            event: true,
          });
        }
      });
    });
  }

  // 2. Copy SHA-256 fingerprint helper
  function wireShaCopy() {
    const copyBtn = document.getElementById('copy-sha-btn');
    const shaEl = document.getElementById('apk-sha256');
    if (!copyBtn || !shaEl) return;

    copyBtn.addEventListener('click', async () => {
      const value = shaEl.textContent.trim();
      try {
        await navigator.clipboard.writeText(value);
        const original = copyBtn.textContent;
        copyBtn.textContent = 'Copiado ✓';
        setTimeout(() => {
          copyBtn.textContent = original;
        }, 2000);
      } catch {
        // Fallback silently if clipboard permission is unavailable
      }
    });
  }

  // 3. Load live release version, direct asset URL, and GitHub download counts
  async function loadGitHubReleaseStats() {
    try {
      const releases = await fetchJson(`https://api.github.com/repos/${REPO}/releases?per_page=30`);
      if (!Array.isArray(releases) || releases.length === 0) return;

      const published = releases.filter((r) => !r.draft && !r.prerelease);
      if (published.length === 0) return;

      const latest = published[0];
      currentReleaseTag = latest.tag_name || FALLBACK_TAG;
      setStat('stat-version', currentReleaseTag);

      // Update version labels in hero and download section
      document.querySelectorAll('[data-latest-version]').forEach((el) => {
        el.textContent = currentReleaseTag;
      });

      // Find official Release Asset APK on latest release (GitHub tracks download_count on release assets)
      const latestApkAsset = Array.isArray(latest.assets)
        ? latest.assets.find((a) => typeof a?.name === 'string' && a.name.endsWith('.apk'))
        : null;

      const bestDownloadUrl = latestApkAsset?.browser_download_url ||
        (currentReleaseTag === FALLBACK_TAG ? FALLBACK_RAW_APK : `https://github.com/${REPO}/releases/latest`);

      document.querySelectorAll('[data-track-download]').forEach((link) => {
        link.setAttribute('href', bestDownloadUrl);
      });

      if (latestApkAsset && typeof latestApkAsset.size === 'number' && latestApkAsset.size > 0) {
        const mb = (latestApkAsset.size / (1024 * 1024)).toFixed(1);
        document.querySelectorAll('[data-apk-size]').forEach((el) => {
          el.textContent = `${mb} MB`;
        });
      }

      // Sum total APK downloads across all GitHub Releases assets
      let totalApkDownloads = 0;
      let foundAnyAsset = false;
      for (const rel of published) {
        if (!Array.isArray(rel.assets)) continue;
        for (const asset of rel.assets) {
          if (typeof asset?.name === 'string' && asset.name.endsWith('.apk')) {
            foundAnyAsset = true;
            if (Number.isSafeInteger(asset.download_count)) {
              totalApkDownloads += asset.download_count;
            }
          }
        }
      }

      if (foundAnyAsset) {
        setStat('stat-github-downloads', formatNumber(totalApkDownloads));
      }
    } catch {
      // Keep graceful fallback links & labels if GitHub API is unreachable
      document.querySelectorAll('[data-track-download]').forEach((link) => {
        if (!link.getAttribute('href') || link.getAttribute('href') === '#') {
          link.setAttribute('href', FALLBACK_ASSET_APK);
        }
      });
    }
  }

  // 4. Load public GoatCounter visit & click counters (requires "Allow adding visitor counts" in GoatCounter Settings)
  async function loadGoatCounterStats() {
    try {
      const visitPaths = [
        `${GOATCOUNTER_SITE}/counter/TOTAL.json`,
        `${GOATCOUNTER_SITE}/counter/${encodeURIComponent('/QueVaPrimero/')}.json`,
      ];
      for (const url of visitPaths) {
        const data = await fetchJson(url);
        if (data && typeof data.count === 'string' && data.count.trim()) {
          setStat('stat-visits', data.count.trim());
          break;
        }
      }
    } catch {
      // GoatCounter public counter may still be disabled in dashboard settings
    }

    try {
      const clickData = await fetchJson(
        `${GOATCOUNTER_SITE}/counter/${encodeURIComponent('clic-descargar-apk')}.json`
      );
      if (clickData && typeof clickData.count === 'string' && clickData.count.trim()) {
        setStat('stat-clicks', clickData.count.trim());
      }
    } catch {
      // Ignore quietly until first click or public counter toggle is enabled
    }
  }

  document.addEventListener('DOMContentLoaded', () => {
    wireDownloadTracking();
    wireShaCopy();
    loadGitHubReleaseStats();
    loadGoatCounterStats();
  });
})();
