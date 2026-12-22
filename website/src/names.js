// Runs before first paint: the visitor's settings, both sets of Names (filled by build.mjs)
// and the Name of the day. Everything else is in site.js.
const Site = (() => {
  const root = document.documentElement;
  const read = (k, d) => { try { return JSON.parse(localStorage.getItem(k)) ?? d; } catch { return d; } };
  const write = (k, v) => { try { localStorage.setItem(k, JSON.stringify(v)); } catch { /* private window */ } };
  const prefs = { ar: 1, tr: true, en: true, ur: true, stats: true, ...read('prefs', {}) };
  const dark = matchMedia('(prefers-color-scheme: dark)');
  let theme = 'system';
  try { theme = localStorage.getItem('theme') || 'system'; } catch { /* private window */ }
  const site = {
    sets: /*SETS*/{}, set: root.dataset.set, prefs, read, write,
    get theme() { return theme; },
    setTheme(t) { theme = t; try { t === 'system' ? localStorage.removeItem('theme') : localStorage.setItem('theme', t); } catch { /* private window */ } site.apply(); },
    apply() {
      root.dataset.theme = theme === 'system' ? (dark.matches ? 'dark' : 'light') : theme;
      root.style.setProperty('--ar-scale', prefs.ar);
      for (const k of ['tr', 'en', 'ur']) root.classList.toggle(`no-${k}`, !prefs[k]);
      const nabi = site.set === 'nabi', night = root.dataset.theme === 'dark';
      document.querySelector('meta[name="theme-color"]').content = night ? (nabi ? '#07150E' : '#080F22') : '#F7F4EF';
    },
    // The same Name for everyone on a given day, as in the app (data/Logic.kt).
    nameOfTheDay(now = new Date()) {
      const day = Date.UTC(now.getFullYear(), now.getMonth(), now.getDate()) / 864e5;
      return site.names[day % site.names.length];
    },
    today() {
      const n = site.nameOfTheDay(), el = document.getElementById('today');
      el.href = n.path;
      const put = (k, v) => { const t = el.querySelector(`[data-t="${k}"]`); t.textContent = v; return t; };
      put('n', `${n.n} / ${site.names.length}`); put('tr', n.tr); put('en', n.en);
      put('ar', n.ar).toggleAttribute('data-long', n.long);
    },
  };
  site.names = site.sets[site.set];
  dark.addEventListener('change', site.apply);
  site.apply();
  return site;
})();
