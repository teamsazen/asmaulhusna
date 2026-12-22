// Builds asmaulhusna.teamsazen.com, the app's landing page, into dist/.
//   /  /privacy/  /terms/  /404.html  /sitemap.xml
// Each page is a template in src/ (or a text in legal/) set inside src/layout.html.
// Run: node build.mjs
import { createHash } from 'node:crypto';
import { cp, mkdir, readFile, rm, writeFile } from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
const dist = path.join(here, 'dist');
const SITE = 'https://asmaulhusna.teamsazen.com';
const PLAY = 'https://play.google.com/store/apps/details?id=com.muzamil.asmaulhusna';
const NAME = "Asma'ul Husna: 99 Names";

const src = (file) => readFile(path.join(here, file), 'utf8');
const esc = (s) => String(s).replace(/[&<>"]/g, (c) => `&#${c.charCodeAt(0)};`);
const hash = (s) => createHash('sha256').update(s).digest('hex').slice(0, 8);
const fill = (template, html) => template.replace(/\{\{([A-Z]+)\}\}/g, (_, key) => {
  if (key in html) return html[key];
  throw new Error(`Unknown placeholder {{${key}}}`);
});

const [layout, index, missing, privacy, terms, css, js, altText] = await Promise.all(
  ['src/layout.html', 'src/index.html', 'src/404.html', 'legal/privacy-policy/index.html', 'legal/terms/index.html', 'public/styles.css', 'public/site.js', '../store/playstore/alt-text.txt'].map(src));

await rm(dist, { recursive: true, force: true });
await cp(path.join(here, 'public'), dist, { recursive: true });

// {{PHONE file class "alt" eager}}: a screen in the phone frame (scripts/phones.sh).
// "daily/dark" shows the first in the light theme and the second in the dark one.
const phone = (_, files, cls, alt, eager) => {
  const pics = files.split('/').map((file, i, all) =>
    `<img${all.length > 1 ? ` class="${i ? 'th-dark' : 'th-light'}"` : ''} src="/img/phone/${file}.webp" alt="${alt}" width="780" height="1570" ${eager ? '' : 'loading="lazy" '}decoding="async">`);
  return `<div class="phone ${cls}">${pics.join('')}</div>`;
};
const marquee = ['Name of the day', 'Memorise', 'Tasbeeh', '<i lang="ur">اردو</i>', 'Favourites', 'Share as a picture', 'Daily reminder', 'Widget'];
// The Play Store pictures, with the store's own descriptions.
const alts = [...altText.matchAll(/^(\d\d)\s+(.+)$/gm)];
if (alts.length !== 8) throw new Error(`Expected 8 descriptions in alt-text.txt, found ${alts.length}`);

const home = fill(index.replace(/\{\{PHONE ([\w/]+) ([\w-]+) "([^"]*)"( eager)?\}\}/g, phone), {
  DOWNLOAD: `<a class="dl-btn" href="${PLAY}" rel="noopener" aria-label="Download ${NAME} for Android, free on Google Play"><svg class="dl-icon" aria-hidden="true"><use href="#gp-logo"/></svg><span class="dl-text"><small>Free on Google Play</small><b>Android</b></span><svg class="ic dl-arrow" aria-hidden="true"><use href="#i-down"/></svg></a>`,
  MARQUEE: marquee.map((t) => `<span>${t}</span>`).join(''),
  SHOTS: alts.map(([, id, alt]) => `      <img src="/img/app/${id}.webp" alt="${esc(alt)}" width="540" height="960" loading="lazy" decoding="async">`).join('\n'),
});

const urls = [];
const write = async (url, title, desc, main, ld) => {
  const html = fill(layout, {
    TITLE: esc(title), DESC: esc(desc), URL: SITE + url, SITE, PLAY, MAIN: main, CSSV: hash(css), JSV: hash(js),
    LD: ld ? `<script type="application/ld+json">${JSON.stringify({ '@context': 'https://schema.org', '@graph': ld }).replace(/</g, '\\u003c')}</script>` : '',
  });
  const file = path.join(dist, url.endsWith('/') ? `${url}index.html` : url);
  await mkdir(path.dirname(file), { recursive: true });
  await writeFile(file, html);
  if (url.endsWith('/')) urls.push(url);
};

await write('/', "Asma'ul Husna: 99 Names of Allah app for Android",
  'Learn the 99 Names of Allah (Asmaul Husna) in Arabic with English and Urdu meanings, flashcards and a tasbeeh counter. Free Android app, offline, no ads.', home, [
    { '@type': 'WebSite', name: NAME, alternateName: ['Asmaul Husna', '99 Names of Allah'], url: `${SITE}/` },
    {
      '@type': 'MobileApplication', name: NAME, url: `${SITE}/`, image: `${SITE}/og.png`, operatingSystem: 'Android', applicationCategory: 'EducationalApplication',
      inLanguage: ['en', 'ur', 'ar'], offers: { '@type': 'Offer', price: '0', priceCurrency: 'USD' }, downloadUrl: PLAY,
      publisher: { '@type': 'Organization', name: 'Sazen', url: 'https://teamsazen.com' },
    },
  ]);
await write('/privacy/', `Privacy Policy · ${NAME}`, `Privacy policy for the ${NAME} app and website. No account and no ads. The app sends anonymous usage statistics; the website has no Firebase and no cookies of its own.`, privacy);
await write('/terms/', `Terms & Conditions · ${NAME}`, `Terms for using the ${NAME} app, the website and their content.`, terms);
await write('/404.html', `Page not found · ${NAME}`, 'This page is not here.', missing);

await writeFile(path.join(dist, 'sitemap.xml'), `<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
${urls.map((u) => `  <url><loc>${SITE}${u}</loc></url>`).join('\n')}
</urlset>
`);
console.log(`dist/ built: ${urls.length} pages`);
