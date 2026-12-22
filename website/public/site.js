// The app's screens in the browser: search, favourites, settings, sharing, Memorise and
// Tasbeeh. Pages are complete without it; everything is saved in this browser only.
(() => {
  const { names, set, prefs, read, write } = Site;
  const $ = (s, el = document) => el.querySelector(s);
  const $$ = (s, el = document) => [...el.querySelectorAll(s)];
  const reduce = matchMedia('(prefers-reduced-motion: reduce)').matches;

  // ---- Firebase Analytics: the web stream (99.teamsazen.com) of the app's own Firebase project.
  // No ads features. No cookies in the EEA, UK or Switzerland. Off when the visitor turns it off in Settings.
  const GA = 'G-L5XPJELQFF';
  window.dataLayer = window.dataLayer || [];
  function gtag() { dataLayer.push(arguments); }
  let tracking = false;
  const startStats = () => {
    if (tracking || !prefs.stats || location.hostname !== '99.teamsazen.com') return;
    tracking = true;
    const ads = { ad_storage: 'denied', ad_user_data: 'denied', ad_personalization: 'denied' };
    gtag('consent', 'default', { ...ads, analytics_storage: 'granted' });
    gtag('consent', 'default', { ...ads, analytics_storage: 'denied', region: 'AT BE BG HR CY CZ DK EE FI FR DE GR HU IE IT LV LT LU MT NL PL PT RO SK SI ES SE IS LI NO GB CH'.split(' ') });
    gtag('js', new Date());
    gtag('config', GA, { allow_google_signals: false, allow_ad_personalization_signals: false });
    const s = document.createElement('script');
    s.async = true; s.src = `https://www.googletagmanager.com/gtag/js?id=${GA}`;
    document.head.append(s);
  };
  const log = (event, params = {}) => { if (tracking && prefs.stats) gtag('event', event, { collection: set, ...params }); };
  window[`ga-disable-${GA}`] = !prefs.stats;
  startStats();

  let toastTimer;
  const toast = (text) => {
    const t = $('#toast');
    t.textContent = text; t.classList.add('on');
    clearTimeout(toastTimer); toastTimer = setTimeout(() => t.classList.remove('on'), 2200);
  };

  // ---- Saved Names
  const favs = new Set(read(`fav.${set}`, []));
  const learned = new Set(read(`learned.${set}`, []));
  const showFavs = () => {
    for (const b of $$('[data-fav]')) {
      const n = names[b.dataset.fav - 1], on = favs.has(n.n);
      b.setAttribute('aria-pressed', on);
      b.setAttribute('aria-label', `Favourite ${n.tr}`);
    }
    const c = $('[data-fav-count]'); if (c) c.textContent = favs.size;
  };
  const showLearned = () => {
    for (const b of $$('[data-learned-bar]')) b.style.width = `${(learned.size / names.length) * 100}%`;
    for (const c of $$('[data-learned-count]')) c.textContent = `${learned.size}/${names.length}`;
    for (const c of $$('[data-learned-n]')) c.textContent = learned.size;
  };
  showFavs(); showLearned();
  // Another tab, or the back button, may have changed them.
  addEventListener('pageshow', (e) => { if (e.persisted) location.reload(); });

  document.addEventListener('click', (e) => {
    const b = e.target.closest('[data-fav]');
    if (b) {
      const n = Number(b.dataset.fav), add = !favs.has(n);
      add ? favs.add(n) : favs.delete(n);
      write(`fav.${set}`, [...favs]);
      log(add ? 'favourite_add' : 'favourite_remove', { number: n });
      showFavs(); filter?.();
    }
    const g = e.target.closest('[data-get]');
    if (g) log('get_app', { source: g.dataset.get });
  });

  // ---- Settings
  const dlg = $('#settings'), form = $('form', dlg);
  $('[data-settings]').addEventListener('click', () => {
    form.theme.value = Site.theme;
    form.ar.value = prefs.ar;
    for (const k of ['tr', 'en', 'ur', 'stats']) form[k].checked = prefs[k];
    dlg.showModal();
  });
  dlg.addEventListener('click', (e) => { if (e.target === dlg) dlg.close(); });
  form.addEventListener('input', (e) => {
    const { name, type, value, checked } = e.target;
    if (name === 'theme') { Site.setTheme(value); return; }
    prefs[name] = type === 'checkbox' ? checked : Number(value);
    write('prefs', prefs);
    Site.apply();
    if (name === 'stats') { window[`ga-disable-${GA}`] = !checked; startStats(); }
  });

  // ---- Home: search and favourites, matching as the app does (data/Logic.kt)
  let filter;
  const q = $('#q');
  if (q) {
    const plain = (s) => s.toLowerCase().replace(/[\u064B-\u0670\u06D6-\u06ED\u0640]/g, '').replace(/[ٱآأإ]/g, 'ا').replace(/[\s\-'’ʿ،,.]/g, '');
    const keys = names.map((n) => [n.tr, n.en, n.ar, n.ur].map(plain));
    const rows = $$('.row');
    let tab = 'all';
    filter = () => {
      const term = plain(q.value);
      let shown = 0;
      rows.forEach((row, i) => {
        const n = i + 1;
        const hit = (!term || String(n) === term || keys[i].some((k) => k.includes(term))) && (tab === 'all' || favs.has(n));
        row.hidden = !hit; shown += hit;
      });
      for (const g of $$('[data-group]')) g.hidden = !$('.row:not([hidden])', g);
      $('[data-all]').textContent = term && tab === 'all' ? `Results ${shown}` : `All ${names.length}`;
      const empty = $('#empty');
      empty.hidden = shown > 0;
      const none = tab === 'fav' && !term;
      $('b', empty).textContent = none ? 'No favourites yet' : 'No matching names';
      $('p', empty).textContent = none ? 'Tap the heart beside a Name to keep it here.' : 'Try a transliteration, an English meaning or a number.';
    };
    const toList = () => { const y = $('.reading').getBoundingClientRect().top + scrollY - $('.top').offsetHeight; if (scrollY > y) scrollTo({ top: y }); };
    q.addEventListener('input', () => { filter(); toList(); });
    for (const b of $$('[data-tab]')) b.addEventListener('click', () => {
      tab = b.dataset.tab;
      for (const o of $$('[data-tab]')) o.setAttribute('aria-pressed', o === b);
      filter(); toList();
    });
    if (q.value) filter();
  }

  // ---- A Name: copy, share as a picture, arrow keys
  const page = $('[data-name]');
  if (page) {
    const n = names[page.dataset.name - 1];
    log('open_name', { number: n.n });
    const words = `${n.tr} (${n.ar}): ${n.en}`;
    const url = location.origin + n.path;
    $('[data-copy]').addEventListener('click', async () => {
      try { await navigator.clipboard.writeText(`${n.n}. ${n.ar}\n${n.tr} — ${n.en}\n${n.ur}`); toast(`Copied ${n.tr}`); } catch { toast('Could not copy'); }
    });
    // Drawn ahead of the tap: Safari only opens the share sheet straight from a tap.
    let picture;
    const prepare = () => { picture ??= drawPicture(n).catch(() => null); return picture; };
    const share = $('[data-share]');
    share.addEventListener('pointerenter', prepare);
    share.addEventListener('focus', prepare);
    share.addEventListener('click', async () => {
      log('share_name', { number: n.n });
      const blob = await prepare();
      if (!blob) { picture = undefined; toast('Could not make the picture'); return; }
      const file = new File([blob], `${n.path.split('/').pop()}.png`, { type: 'image/png' });
      if (matchMedia('(pointer: coarse)').matches && navigator.canShare?.({ files: [file] })) {
        try { await navigator.share({ files: [file], text: `${words}\n${url}` }); return; } catch (e) { if (e.name === 'AbortError') return; }
      }
      const a = document.createElement('a');
      a.href = URL.createObjectURL(blob); a.download = file.name; a.click();
      setTimeout(() => URL.revokeObjectURL(a.href), 1e4);
      toast('Picture saved');
    });
    addEventListener('keydown', (e) => {
      if (dlg.open || e.altKey || e.ctrlKey || e.metaKey) return;
      if (e.key === 'ArrowLeft') $('[rel="prev"].pill').click();
      if (e.key === 'ArrowRight') $('[rel="next"].pill').click();
    });
  }

  // The app's 4:5 picture (NameImage.kt).
  async function drawPicture(n) {
    const css = getComputedStyle(document.documentElement);
    const col = (k) => css.getPropertyValue(`--${k}`).trim();
    const fonts = { ar: 'Harmattan', ur: 'Nastaleeq', sans: '"Google Sans"' };
    await Promise.all([document.fonts.load(`232px ${fonts.ar}`, n.ar), document.fonts.load(`76px ${fonts.ur}`, n.ur), document.fonts.load(`700 80px ${fonts.sans}`)]);
    const W = 1080, H = 1350, c = document.createElement('canvas');
    c.width = W; c.height = H;
    const x = c.getContext('2d');
    x.fillStyle = col('bg'); x.fillRect(0, 0, W, H);
    for (const right of [0, 1]) {
      x.save(); x.translate(right ? W : 0, 205); x.scale(right ? -3.6 : 3.6, 3.6);
      x.strokeStyle = x.fillStyle = col('leaf'); x.lineWidth = 1.6;
      x.stroke(new Path2D('M-4 164C50 136 0 94 28 60'));
      x.fill(new Path2D('M22 125C25 103 52 103 48 76C44 88 15 90 22 125M21 139C14 113-4 117-8 90C-8 122 1 138 21 139M31 41Q30 26 44 16Q40 32 31 41'));
      x.fillStyle = col('accent'); x.fill(new Path2D('M27 64C14 57 24 39 22 32Q31 37 29 49Q40 35 47 35C35 45 45 61 27 64'));
      x.fillStyle = col('gold');
      for (const [cx, cy, r] of [[46, 61, 2.5], [12, 75, 2]]) { x.beginPath(); x.arc(cx, cy, r, 0, 7); x.fill(); }
      x.restore();
    }
    x.strokeStyle = col('leaf'); x.lineWidth = 2; x.globalAlpha = .65;
    x.beginPath(); x.moveTo(412, 724); x.lineTo(512, 724); x.moveTo(568, 724); x.lineTo(668, 724); x.stroke(); x.globalAlpha = 1;
    x.save(); x.translate(540, 724); x.rotate(Math.PI / 4); x.fillStyle = col('gold'); x.fillRect(-10, -10, 20, 20); x.restore();
    const text = (s, px, py, size, font, color, { weight = 400, max = 1e4, align = 'center', middle = false } = {}) => {
      x.direction = middle ? 'rtl' : 'ltr'; x.textAlign = align; x.fillStyle = col(color);
      x.font = `${weight} ${size}px ${font}`;
      const w = x.measureText(s).width;
      if (w > max) x.font = `${weight} ${(size * max) / w}px ${font}`;
      const m = x.measureText(s);
      x.fillText(s, px, middle ? py + (m.actualBoundingBoxAscent - m.actualBoundingBoxDescent) / 2 : py);
    };
    const nabi = set === 'nabi';
    text(nabi ? "Asma'un Nabi" : "Asma'ul Husna", 72, 114, 40, fonts.sans, 'title', { weight: 700, align: 'left' });
    text(nabi ? 'Names of the Prophet' : '99 Names', 72, 156, 30, fonts.sans, 'leaf', { align: 'left' });
    text(nabi ? n.src : `${n.n} of ${names.length}`, W - 72, 136, 32, fonts.sans, 'muted', { weight: 600, align: 'right' });
    text(n.ar, W / 2, 478, 232, fonts.ar, 'accent', { max: W - 400, middle: true });
    text(n.tr, W / 2, 878, 80, fonts.sans, 'title', { weight: 700, max: W - 160 });
    text(n.en, W / 2, 963, 48, fonts.sans, 'muted', { max: W - 160 });
    text(n.ur, W / 2, 1092, 76, fonts.ur, 'title', { max: W - 200, middle: true });
    text('99.teamsazen.com', W / 2, 1270, 32, fonts.sans, 'leaf', { weight: 600 });
    return new Promise((done, fail) => c.toBlob((b) => (b ? done(b) : fail()), 'image/png'));
  }

  // ---- Memorise: names not yet learned, in order; "Still learning" goes to the back
  const learn = $('[data-memorise]');
  if (learn) {
    const flash = $('#flash'), f = (k) => $(`[data-f="${k}"]`, flash);
    const all = names.map((n) => n.n);
    let pile = all.filter((n) => !learned.has(n)), back = false;
    const show = (move) => {
      const n = names[pile[0] - 1];
      showLearned();
      flash.hidden = $('.learn-actions').hidden = !n;
      $('#done').hidden = !!n;
      if (!n) return;
      f('n').textContent = n.n;
      const face = f('face');
      face.classList.toggle('back', back);
      face.replaceChildren(...[['span', 'ar', n.ar, 'ar'], ...(back ? [['b', '', n.tr], ['span', 'en', n.en], ['span', 'ur', n.ur, 'ur']] : [])].map(([tag, cls, text, lang]) => {
        const el = document.createElement(tag);
        el.className = cls; el.textContent = text;
        if (cls === 'ar' && n.long) el.classList.add('long');
        if (lang) { el.lang = lang; el.dir = 'rtl'; }
        return el;
      }));
      f('hint').textContent = back ? 'Tap to see the Arabic' : 'Tap to see its meaning';
      flash.classList.remove('turn', 'deal');
      if (move) { void flash.offsetWidth; flash.classList.add(move); }
    };
    flash.addEventListener('click', () => { back = !back; show('turn'); });
    for (const b of $$('[data-know]')) b.addEventListener('click', () => {
      const n = pile.shift(), known = b.dataset.know === '1';
      if (known && !learned.has(n)) log('memorise_learned', { number: n });
      if (known) learned.add(n); else { learned.delete(n); pile.push(n); }
      write(`learned.${set}`, [...learned]);
      back = false; show('deal');
    });
    $('[data-review]').addEventListener('click', () => { pile = [...all]; back = false; show('deal'); });
    // Starting again forgets what was learned, so it asks for a second tap.
    let sure = 0;
    $('[data-restart]').addEventListener('click', () => {
      if (learned.size && Date.now() - sure > 3000) { sure = Date.now(); toast('Tap again to start over'); return; }
      learned.clear(); write(`learned.${set}`, []); log('memorise_reset');
      pile = [...all]; back = false; show('deal');
    });
    show();
  }

  // ---- Tasbeeh: a string of beads (TasbeehScreen.kt). Swipe down, tap or press Space.
  const tas = $('[data-tasbeeh]');
  if (tas) {
    const t = (k) => $(`[data-t="${k}"]`, tas);
    const totals = read('tasbeeh', {});
    const pick = $('#t-name'), btn = $('#beads'), cv = $('canvas', btn), x = cv.getContext('2d');
    let target = read('target', 33), count = 0, rounds = 0, shift = 0, raf = 0, sliding = false, w = 0, h = 0;
    pick.append(...names.map((n) => new Option(`${n.n}. ${n.tr}`, n.n)));
    const asked = Number(new URLSearchParams(location.search).get('n'));
    pick.value = asked >= 1 && asked <= names.length ? asked : Site.nameOfTheDay().n;
    if (asked) $('[data-back]').href = names[pick.value - 1].path;
    const name = () => names[pick.value - 1];
    const label = () => {
      t('count').textContent = count;
      t('label').innerHTML = !count && !rounds ? 'Swipe down<br>or tap' : !target ? 'No target' : count >= target ? 'Complete' : `of ${target}`;
      t('round').textContent = rounds ? `Round ${rounds + 1}` : '';
      t('total').textContent = `Total for ${name().tr}: ${(totals[name().n] || 0).toLocaleString('en')}`;
      $('[data-arc]').style.strokeDasharray = `${target && count ? Math.min(1, count / target) * 100 : 0} 200`;
      $('[data-arc]').style.opacity = target && count ? 1 : 0;
    };
    const D = 34, GAP = 1.7, R = D / 2;
    const hex = (k) => { const s = getComputedStyle(document.documentElement).getPropertyValue(`--${k}`).trim(); return [1, 3, 5].map((i) => parseInt(s.slice(i, i + 2), 16)); };
    const mix = (a, b, k) => `rgb(${a.map((v, i) => Math.round(v + (b - v) * k)).join()})`;
    const draw = () => {
      const night = document.documentElement.dataset.theme === 'dark', leaf = hex('leaf'), gold = hex('gold');
      x.clearRect(0, 0, w, h);
      const px = (y) => w * .78 - 26 * Math.sin(Math.PI * (y / h));
      x.beginPath(); for (let y = 0; y <= h; y += 6) x.lineTo(px(y), y);
      x.strokeStyle = `rgb(${hex('title').join(' ')} / .22)`; x.lineWidth = 1.6; x.stroke();
      const mark = (k) => target !== 0 && ((k % target) + target) % target === 0;
      const top = h / 2 - (D * GAP) / 2 - R, bottom = h / 2 + (D * GAP) / 2 + R;
      const bead = (y, m, lift = 0) => {
        const a = Math.max(0, Math.min(1, y / 64, (h - y) / 64));
        if (!a) return;
        const cx = px(y), s = R * (m ? 1.1 : .96) * (1 + .05 * lift), base = m ? gold : leaf;
        x.globalAlpha = a * (night ? .5 : .16); x.fillStyle = night ? '#000' : '#102D64';
        x.beginPath(); x.arc(cx + s * (.12 + .1 * lift), y + s * (.22 + .16 * lift), s, 0, 7); x.fill();
        x.globalAlpha = a;
        const g = x.createRadialGradient(cx - s * .36, y - s * .42, 0, cx - s * .36, y - s * .42, s * 1.55);
        g.addColorStop(0, mix(base, 255, night ? .5 : .42)); g.addColorStop(.5, mix(base, 0, 0)); g.addColorStop(1, mix(base, 0, night ? .5 : .38));
        x.fillStyle = g; x.beginPath(); x.arc(cx, y, s, 0, 7); x.fill();
        x.globalAlpha = a * .38; x.fillStyle = '#fff'; x.beginPath(); x.arc(cx - s * .4, y - s * .44, s * .16, 0, 7); x.fill();
        x.globalAlpha = 1;
      };
      const list = [];
      for (let i = 1; ; i++) { const y = top - (i - shift) * D; if (y < -D) break; list.push([y, mark(count + 1 + i)]); }
      for (let j = 0; ; j++) { const y = bottom + (j + shift) * D; if (y > h + D) break; list.push([y, mark(count - j) && j < count]); }
      list.sort((a, b) => a[1] - b[1]).forEach(([y, m]) => bead(y, m));
      bead(top + shift * D * (1 + GAP), mark(count + 1), Math.sin(Math.PI * shift));
    };
    const land = () => {
      cancelAnimationFrame(raf); shift = 0; sliding = false;
      if (target && count >= target) { count = 0; rounds++; }
      count++;
      totals[name().n] = (totals[name().n] || 0) + 1; write('tasbeeh', totals);
      const full = target && count === target;
      navigator.vibrate?.(full ? [30, 60, 60] : 12);
      if (full) log('tasbeeh_round', { number: name().n, target });
      label(); draw();
    };
    const glide = (to, ms, end) => {
      const from = shift, t0 = performance.now();
      const step = (now) => {
        const k = Math.min(1, Math.max(0, now - t0) / ms);
        shift = from + (to - from) * (1 - (1 - k) ** 3); draw();
        if (k < 1) raf = requestAnimationFrame(step); else end?.();
      };
      raf = requestAnimationFrame(step);
    };
    const slide = () => {
      if (sliding) land();
      if (reduce) { land(); return; }
      cancelAnimationFrame(raf); sliding = true; glide(1, Math.max(90, 240 * (1 - shift)), land);
    };
    let startY = null, moved = false, landed = false;
    btn.addEventListener('pointerdown', (e) => { if (e.button) return; if (sliding) land(); cancelAnimationFrame(raf); btn.setPointerCapture(e.pointerId); startY = e.clientY; moved = landed = false; });
    btn.addEventListener('pointermove', (e) => {
      if (startY === null || landed) return;
      const dy = e.clientY - startY;
      if (Math.abs(dy) > 6) moved = true;
      if (!moved) return;
      shift = Math.max(0, dy / (D * (1 + GAP)));
      if (shift >= 1) { landed = true; land(); } else draw();
    });
    const up = (e) => {
      if (startY === null) return;
      startY = null;
      if (landed) return;
      if (e.type === 'pointerup' && (!moved || shift > .35)) slide(); else glide(0, 180);
    };
    btn.addEventListener('pointerup', up); btn.addEventListener('pointercancel', up);
    btn.addEventListener('click', (e) => { if (e.detail === 0) slide(); }); // keyboard and screen readers
    for (const r of $$('#target input')) {
      r.checked = Number(r.value) === target;
      r.addEventListener('change', () => { target = Number(r.value); write('target', target); if (target && count >= target) count = 0; label(); draw(); });
    }
    const show = () => { t('ar').textContent = name().ar; t('en').textContent = name().en; label(); draw(); };
    const reset = () => { cancelAnimationFrame(raf); sliding = false; shift = count = rounds = 0; show(); };
    pick.addEventListener('change', () => { $('[data-back]').href = name().path; history.replaceState(null, '', `?n=${name().n}`); reset(); });
    $('[data-restart]').addEventListener('click', reset);
    new ResizeObserver(() => {
      const d = devicePixelRatio || 1; w = btn.clientWidth; h = btn.clientHeight;
      cv.width = w * d; cv.height = h * d; x.setTransform(d, 0, 0, d, 0, 0); draw();
    }).observe(btn);
    new MutationObserver(draw).observe(document.documentElement, { attributeFilter: ['data-theme'] });
    show();
  }
})();
