// The theme switch, the menu's current section, GitHub stars, the hero phones trading places and sections fading in.
// Without JS (or with Reduce Motion) everything is simply visible.
(() => {
  const root = document.documentElement;
  const reduce = matchMedia('(prefers-reduced-motion: reduce)').matches;

  // Theme: the system decides until the visitor flips the switch; their choice is remembered.
  const toggle = document.querySelector('[data-theme-toggle]');
  const stored = () => { try { return localStorage.getItem('theme'); } catch (e) { return null; } };
  const apply = (t) => {
    root.dataset.theme = t;
    document.querySelector('meta[name="theme-color"]').content = t === 'dark' ? '#0A0A0A' : '#FFFFFF';
    toggle.setAttribute('aria-pressed', String(t === 'dark'));
  };
  apply(root.dataset.theme);
  matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
    if (!['light', 'dark'].includes(stored())) apply(e.matches ? 'dark' : 'light');
  });
  toggle.addEventListener('click', () => {
    const next = root.dataset.theme === 'dark' ? 'light' : 'dark';
    try { localStorage.setItem('theme', next); } catch (e) {}
    if (reduce || !document.startViewTransition) apply(next);
    else document.startViewTransition(() => apply(next));
  });

  // The other theme's pictures load once the page is done, so the switch never shows a gap.
  addEventListener('load', () => setTimeout(() => {
    document.querySelectorAll('.phone img[loading]').forEach((img) => { img.loading = 'eager'; });
  }, 1200));

  // The menu marks the section in the middle of the screen.
  const links = [...document.querySelectorAll('.nav a')];
  if ('IntersectionObserver' in window) {
    const spy = new IntersectionObserver((entries) => entries.forEach((e) => {
      const link = links.find((a) => a.hash === `#${e.target.id}`);
      if (e.isIntersecting) link.setAttribute('aria-current', 'true'); else link.removeAttribute('aria-current');
    }), { rootMargin: '-45% 0px -55% 0px' });
    links.forEach((a) => { const s = document.querySelector(`main ${a.hash}`); if (s) spy.observe(s); });
  }

  // Stars of the app's repository, from our own address (worker.js); without them just the icon.
  const stars = document.querySelector('[data-stars]');
  fetch('/api/stars').then((r) => (r.ok ? r.json() : null)).then((d) => {
    if (!d || !Number.isInteger(d.stars)) return;
    stars.querySelector('b').textContent = d.stars > 999 ? `${(d.stars / 1000).toFixed(1)}k` : d.stars;
    stars.classList.add('on');
    stars.parentElement.setAttribute('aria-label', `Source code on GitHub, ${d.stars} stars`);
  }).catch(() => {});

  // Hero phones: tap one at the back and it trades places with the one in front.
  const phones = [...document.querySelectorAll('.hero-phones .phone')];
  const slotOf = (el) => ['ph-left', 'ph-main', 'ph-right'].find((c) => el.classList.contains(c));
  const sync = () => phones.forEach((el) => {
    if (slotOf(el) === 'ph-main') { el.removeAttribute('role'); el.removeAttribute('tabindex'); } else { el.setAttribute('role', 'button'); el.tabIndex = 0; }
  });
  const front = (el) => {
    const main = phones.find((p) => slotOf(p) === 'ph-main');
    if (main === el) return;
    const slot = slotOf(el);
    main.classList.replace('ph-main', slot);
    el.classList.replace(slot, 'ph-main');
    sync();
  };
  phones.forEach((el) => {
    el.addEventListener('click', () => front(el));
    el.addEventListener('keydown', (e) => { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); front(el); } });
  });
  sync();

  if (reduce || !('IntersectionObserver' in window)) return;
  const io = new IntersectionObserver((entries) => entries.forEach((e) => {
    if (!e.isIntersecting) return;
    e.target.classList.add('in');
    io.unobserve(e.target);
  }), { rootMargin: '0px 0px -6% 0px' });
  document.querySelectorAll('.head, .row-copy, .pair, .solo, .adv-list article, .shots').forEach((el) => {
    el.classList.add('reveal');
    io.observe(el);
  });
})();
