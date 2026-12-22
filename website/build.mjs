// Builds 99.teamsazen.com into dist/. The 99 Names come straight from the app's Names.kt, so
// the site never drifts from the app; the names of the Prophet come from src/nabi.json.
// Each page is a template in src/ (or a text in legal/) set inside src/layout.html:
//   /  /names/<name>  /memorise/  /tasbeeh/                          the 99 Names (blue)
//   /asmaun-nabi/  /asmaun-nabi/<name>  /asmaun-nabi/memorise/       the Prophet's names (green)
//   /privacy/  /terms/  /404.html  /sitemap.xml
// Run: node build.mjs
import { createHash } from 'node:crypto';
import { cp, mkdir, readFile, rm, writeFile } from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
const SITE = 'https://99.teamsazen.com';

// Kotlin string literal, with escapes.
const literal = String.raw`"(?:[^"\\]|\\.)*"`;
const unquote = (s) => s.slice(1, -1).replace(/\\(.)/g, '$1');

const kotlin = await readFile(path.join(here, '..', 'native/app/src/main/java/com/muzamil/asmaulhusna/data/Names.kt'), 'utf8');
const entry = new RegExp(
  String.raw`DivineName\(\s*(\d+),\s*(${literal}),\s*(${literal}),\s*(${literal}),\s*(${literal}),?\s*\)`,
  'g',
);
const names = [...kotlin.matchAll(entry)].map((m) => ({
  number: Number(m[1]),
  arabic: unquote(m[2]),
  transliteration: unquote(m[3]),
  english: unquote(m[4]),
  urdu: unquote(m[5]),
}));
if (names.length !== 99) throw new Error(`Expected 99 names in Names.kt, found ${names.length}`);

// URL slug from the transliteration ("Al-Mu'min" -> "al-mumin"). Two Names share
// the transliteration Al-Majid, so a slug used more than once gets the number too.
const slugOf = (t) => t.normalize('NFKD').replace(/[̀-ͯ]/g, '').toLowerCase()
  .replace(/['’‘]/g, '').replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
const counts = {};
for (const n of names) counts[slugOf(n.transliteration)] = (counts[slugOf(n.transliteration)] ?? 0) + 1;
for (const n of names) {
  const s = slugOf(n.transliteration);
  n.slug = counts[s] > 1 ? `${s}-${n.number}` : s;
  n.path = `/names/${n.slug}`;
}

const nabi = JSON.parse(await readFile(path.join(here, 'src/nabi.json'), 'utf8'));
for (const n of nabi) n.path = `/asmaun-nabi/${slugOf(n.transliteration)}`;
if (new Set(nabi.map((n) => n.path)).size !== nabi.length) throw new Error('Two names in nabi.json share a slug');

const PLAY = 'https://play.google.com/store/apps/details?id=com.muzamil.asmaulhusna';
const esc = (s) => String(s).replace(/[&<>"]/g, (c) => `&#${c.charCodeAt(0)};`);
const src = (file) => readFile(path.join(here, file), 'utf8');
const hash = (s) => createHash('sha256').update(s).digest('hex').slice(0, 8);
// {{KEY}} from values; {{KEY}} in `html` is inserted as it is, everything else is escaped.
const fill = (template, values, html = {}) => template.replace(/\{\{([A-Z0-9_]+)\}\}/g, (_, key) => {
  if (key in html) return html[key];
  if (key in values) return esc(values[key]);
  throw new Error(`Unknown placeholder {{${key}}}`);
});

const sets = {
  husna: {
    names, home: '/', brand: "Asma'ul Husna", sub: '99 Names', logo: 'logo', og: 'og.png',
    links: [['/', 'Names'], ['/memorise/', 'Memorise'], ['/tasbeeh/', 'Tasbeeh']],
  },
  nabi: {
    names: nabi, home: '/asmaun-nabi/', brand: "Asma'un Nabi", sub: 'Names of the Prophet', logo: 'logo-nabi', og: 'og-nabi.png',
    links: [['/asmaun-nabi/', 'Names'], ['/asmaun-nabi/memorise/', 'Memorise']],
  },
};

const letters = (s) => s.replace(/[^\u0621-\u064A]/g, '').length;
const data = Object.fromEntries(Object.entries(sets).map(([k, s]) => [k, s.names.map((n) => ({
  n: n.number, ar: n.arabic, tr: n.transliteration, en: n.english, ur: n.urdu, path: n.path,
  ...(letters(n.arabic) > 9 && { long: true }), ...(n.source && { src: n.source }),
}))]));
const namesJs = (await src('src/names.js')).replace('/*SETS*/{}', JSON.stringify(data));

const dist = path.join(here, 'dist');
await rm(dist, { recursive: true, force: true });
await cp(path.join(here, 'public'), dist, { recursive: true });
await writeFile(path.join(dist, 'names.js'), namesJs);

const [layout, homeT, nameT, memoriseT, tasbeehT, missingT, appT, css, js] = await Promise.all(
  ['src/layout.html', 'src/home.html', 'src/name.html', 'src/memorise.html', 'src/tasbeeh.html', 'src/404.html', 'src/app.html', 'public/styles.css', 'public/site.js'].map(src));
const urls = [];
const write = async (url, { set = 'husna', title, desc, main, ld = [], collection = true, body = '' }) => {
  const s = sets[set];
  const file = url.endsWith('/') ? `${url}index.html` : url.endsWith('.html') ? url : `${url}.html`;
  const html = fill(layout, {
    SET: set, TITLE: title, DESC: desc, URL: SITE + url, THEME: '#F7F4EF', OG: s.og, HOME: s.home, LOGO: s.logo, BRAND: s.brand, BRAND_SUB: s.sub,
    BODY: body, CSSV: hash(css), JSV: hash(js), NAMESV: hash(namesJs),
  }, {
    MAIN: main,
    LD: ld.map((d) => `<script type="application/ld+json">${JSON.stringify({ '@context': 'https://schema.org', ...d }).replace(/</g, '\\u003c')}</script>`).join('\n'),
    GET: set === 'husna' ? `    <a class="get" href="${PLAY}" rel="noopener" data-get="header"><svg aria-hidden="true"><use href="#gp-logo"/></svg>Get the app</a>\n` : '',
    LINKS: s.links.map(([href, label]) => `<a href="${href}"${href === url ? ' aria-current="page"' : ''}>${label}</a>`).join(''),
    ON_HUSNA: collection && set === 'husna' ? ' aria-current="true"' : '', ON_NABI: collection && set === 'nabi' ? ' aria-current="true"' : '',
  });
  await mkdir(path.dirname(path.join(dist, file)), { recursive: true });
  await writeFile(path.join(dist, file), html);
  if (!url.endsWith('.html')) urls.push(url);
};

const row = (n) => `<li class="row" id="n${n.number}"><a href="${n.path}"><span class="num">${n.number}</span><span class="txt"><b class="t-tr">${esc(n.transliteration)}</b><span class="t-en">${esc(n.english)}</span></span><span class="ur t-ur" lang="ur" dir="rtl">${esc(n.urdu)}</span><span class="ar" lang="ar" dir="rtl">${esc(n.arabic)}</span></a><button type="button" class="heart" data-fav="${n.number}" aria-pressed="false" aria-label="Favourite ${esc(n.transliteration)}"><svg class="ic" aria-hidden="true"><use href="#i-heart"/></svg></button></li>`;
const rows = (list) => `<ol class="rows">\n${list.map(row).join('\n')}\n</ol>`;

// The Play Store pictures, with the store's own descriptions.
const alts = [...(await src('../store/playstore/alt-text.txt')).matchAll(/^(\d\d)\s+(.+)$/gm)];
if (alts.length !== 8) throw new Error(`Expected 8 descriptions in alt-text.txt, found ${alts.length}`);
const app = fill(appT, { PLAY }, { SHOTS: alts.map(([, id, alt]) => `<img src="/img/app/${id}.webp" alt="${esc(alt)}" width="540" height="960" loading="lazy" decoding="async">`).join('\n') });

const home = (set, values, html) => {
  const s = sets[set], first = s.names[0];
  return fill(homeT, {
    HOME: s.home, COUNT: s.names.length, FIRST_PATH: first.path, FIRST_AR: first.arabic, FIRST_TR: first.transliteration, FIRST_EN: first.english, ...values,
  }, { APP: '', ...html });
};
const crumbs = (...items) => ({ '@type': 'BreadcrumbList', itemListElement: items.map(([name, url], i) => ({ '@type': 'ListItem', position: i + 1, name, item: SITE + url })) });
const termSet = (set, name) => ({ '@type': 'DefinedTermSet', name, url: SITE + sets[set].home });
const HUSNA_SET = "The 99 Names of Allah (Asma'ul Husna)", NABI_SET = "Names of the Prophet Muhammad (Asma'un Nabi)";

await write('/', {
  title: "Asma'ul Husna: 99 Names of Allah with meanings",
  desc: 'Read the 99 Names of Allah (Asmaul Husna) in Arabic with English and Urdu meanings. Search, memorise with flashcards and count with a tasbeeh. Free, no ads.',
  ld: [
    { '@type': 'WebSite', name: "Asma'ul Husna: 99 Names", alternateName: ['Asmaul Husna', '99 Names of Allah', 'الأسماء الحسنى'], url: `${SITE}/`, inLanguage: ['en', 'ur', 'ar'] },
    { '@type': 'MobileApplication', name: "Asma'ul Husna: 99 Names", operatingSystem: 'Android', applicationCategory: 'EducationalApplication', inLanguage: ['en', 'ur', 'ar'], offers: { '@type': 'Offer', price: '0', priceCurrency: 'USD' }, downloadUrl: PLAY, publisher: { '@type': 'Organization', name: 'Sazen', url: 'https://teamsazen.com' } },
  ],
  main: home('husna', { H1: '99 Names', H1_REST: 'of Allah', INTRO: 'Every Name in Arabic, with its meaning in English and Urdu. Keep your favourites, learn them by heart and count your tasbeeh, right here.' }, {
    LIST: rows(names),
    AFTER: `<div class="verse"><p class="ur" lang="ur" dir="rtl">اور اللہ کے سب نام اچھے ہی اچھے ہیں، تو اسے انہی ناموں سے پکارو</p><a href="https://quran.com/7/180" rel="noopener">Al-A'raf 7:180</a></div>`,
    APP: app,
  }),
});

const group = (key, title, text) => `<section data-group><h2 class="group-h">${title}</h2><p class="group-p">${text}</p>${rows(nabi.filter((n) => n.group === key))}</section>`;
await write('/asmaun-nabi/', {
  set: 'nabi',
  title: "Asma'un Nabi: Names of Prophet Muhammad ﷺ with sources",
  desc: `The names and descriptions of Prophet Muhammad ﷺ found in the Qur'an, Sahih al-Bukhari and Sahih Muslim, in Arabic with English and Urdu meanings and references.`,
  ld: [termSet('nabi', NABI_SET), crumbs(["Asma'ul Husna: 99 Names", '/'], ["Asma'un Nabi", '/asmaun-nabi/'])],
  main: home('nabi', { H1: "Asma'un Nabi", INTRO: "The names and descriptions of Prophet Muhammad ﷺ found in the Qur'an and in sahih hadith, each with its reference." }, {
    H1_REST: '<span class="hon">ﷺ</span>',
    LIST: group('name', 'His names, in sahih hadith', 'From Sahih al-Bukhari and Sahih Muslim.')
      + group('description', "How the Qur'an describes him", "Many scholars count these as descriptions, not names."),
    AFTER: `<div class="about"><h2>Why not 99?</h2><p>No sahih hadith gives a list of 99 names for the Prophet ﷺ. The lists of 99, 200 or more come from later books such as Dala'il al-Khayrat, and scholars differ about many of the names in them. This page keeps to what has a reference in the Qur'an, Sahih al-Bukhari or Sahih Muslim. <a href="https://islamqa.info/en/answers/139531" rel="noopener">Read more on IslamQA</a></p></div>`,
  }),
});

const clip = (s, max) => (s.length <= max ? s : `${s.slice(0, s.lastIndexOf(' ', max - 1))}…`);
for (const [set, s] of Object.entries(sets)) {
  const count = s.names.length;
  for (const [i, n] of s.names.entries()) {
    const prev = s.names[(i + count - 1) % count], next = s.names[(i + 1) % count];
    const husna = set === 'husna';
    const main = fill(nameT, {
      HOME: s.home, COUNT: count, N: n.number, PCT: Math.round((n.number / count) * 100), TR: n.transliteration, AR: n.arabic, EN: n.english, UR: n.urdu,
      PREV_URL: prev.path, PREV_TR: prev.transliteration, NEXT_URL: next.path, NEXT_TR: next.transliteration,
    }, {
      EXTRA: husna
        ? `<a class="pill" href="/tasbeeh/?n=${n.number}"><svg class="ic" aria-hidden="true"><use href="#i-beads"/></svg>Tasbeeh</a>`
        : `<section class="card"><h2>Source</h2><blockquote>“${esc(n.quote)}”</blockquote><p><a href="${n.sourceUrl}" rel="noopener">${esc(n.source)}</a></p>${n.also ? `<p>Also in <a href="${n.alsoUrl}" rel="noopener">${esc(n.also)}</a></p>` : ''}</section>`,
    }).replace(letters(n.arabic) > 9 ? 'class="hero-ar ar"' : /$^/, 'class="hero-ar ar" data-long');
    await write(n.path, {
      set, main,
      title: husna ? `${n.transliteration} meaning: ${n.english} · 99 Names of Allah` : `${n.transliteration}: ${n.english} · Names of Prophet Muhammad ﷺ`,
      desc: clip(husna
        ? `${n.transliteration} (${n.english}) is Name ${n.number} of the 99 Names of Allah: its Arabic, transliteration, and English and Urdu meanings.`
        : `${n.transliteration} (${n.english}), a ${n.group} of Prophet Muhammad ﷺ in ${n.source}: its Arabic, and English and Urdu meanings.`, 160),
      ld: [
        { '@type': 'DefinedTerm', name: n.transliteration, alternateName: n.arabic, description: `${n.english}. ${n.urdu}`, termCode: String(n.number), url: SITE + n.path, inDefinedTermSet: termSet(set, husna ? HUSNA_SET : NABI_SET) },
        crumbs(["Asma'ul Husna: 99 Names", '/'], ...(husna ? [] : [["Asma'un Nabi", '/asmaun-nabi/']]), [n.transliteration, n.path]),
      ],
    });
  }
  await write(`${s.home}memorise/`, {
    set, main: fill(memoriseT, { HOME: s.home, COUNT: count, FIRST_AR: s.names[0].arabic }),
    title: set === 'husna' ? 'Memorise the 99 Names of Allah with flashcards' : "Memorise the names of Prophet Muhammad ﷺ",
    desc: set === 'husna' ? 'Learn the 99 Names of Allah by heart with free flashcards: Arabic on the front, English and Urdu meanings on the back. Your progress is kept.' : 'Flashcards for the names of Prophet Muhammad ﷺ: Arabic on the front, English and Urdu meanings on the back.',
  });
}
await write('/tasbeeh/', {
  main: tasbeehT, title: 'Tasbeeh counter for the 99 Names of Allah',
  desc: 'A free online tasbeeh for each of the 99 Names of Allah. Count to 33, 99, 100 or without a target; your totals are kept.',
});
await write('/privacy/', { main: await src('legal/privacy-policy/index.html'), collection: false, title: "Privacy Policy · Asma'ul Husna: 99 Names", desc: "Privacy policy for the Asma'ul Husna: 99 Names app and website. No account, no ads; anonymous usage statistics with Firebase Analytics." });
await write('/terms/', { main: await src('legal/terms/index.html'), collection: false, title: "Terms & Conditions · Asma'ul Husna: 99 Names", desc: "Terms for using the Asma'ul Husna: 99 Names app, the website and their content." });
await write('/404.html', { main: missingT, collection: false, title: "Page not found · Asma'ul Husna: 99 Names", desc: 'This page is not here.' });

await writeFile(path.join(dist, 'sitemap.xml'), `<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
${urls.map((u) => `  <url><loc>${SITE}${u}</loc></url>`).join('\n')}
</urlset>
`);
console.log(`dist/ built: ${names.length} Names of Allah, ${nabi.length} names of the Prophet, ${urls.length} pages`);
