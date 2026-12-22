// /api/stars: how many stars the app's repository has, for the header. Asked from here, so
// visitors' browsers never contact GitHub, and kept for an hour.
const REPO = 'teamsazen/asmaulhusna';
const SOURCES = [
  [`https://api.github.com/repos/${REPO}`, (d) => d.stargazers_count],
  // GitHub limits requests by address, and Cloudflare's are shared.
  [`https://img.shields.io/github/stars/${REPO}.json`, (d) => (/^\d+$/.test(d.value) ? Number(d.value) : null)],
];

export default {
  async fetch(request, env, ctx) {
    const { pathname, origin } = new URL(request.url);
    if (pathname !== '/api/stars') return new Response('Not found', { status: 404 });
    const key = new Request(`${origin}/api/stars`);
    const kept = await caches.default.match(key);
    if (kept) return kept;
    for (const [url, read] of SOURCES) {
      try {
        const res = await fetch(url, { headers: { 'User-Agent': 'website', Accept: 'application/json' }, signal: AbortSignal.timeout(4000) });
        const stars = res.ok ? read(await res.json()) : null;
        if (!Number.isInteger(stars)) continue;
        const answer = Response.json({ stars }, { headers: { 'Cache-Control': 'public, max-age=3600' } });
        ctx.waitUntil(caches.default.put(key, answer.clone()));
        return answer;
      } catch {}
    }
    return Response.json({ stars: null }, { status: 503, headers: { 'Cache-Control': 'no-store' } });
  },
};
