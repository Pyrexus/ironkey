import { resolveDownloads } from './releases.mjs';

const cinema = document.getElementById('cinema');
const video = cinema.querySelector('video');
const inlineFilm = document.getElementById('inline-film');
const overview = document.getElementById('overview');
document.addEventListener('show-overview', () => {
  overview.querySelector('img').src = 'hero.webp';
  overview.showModal();
});
let lastInlineFilm = null;
const applyInlineFilm = detail => {
  if (!inlineFilm) return;
  if (!detail?.visible || cinema.open || overview.open) {
    inlineFilm.pause();
    inlineFilm.style.display = 'none';
    return;
  }
  const { left, top, width, height, clipTop = 0, radius = 34, shouldPlay = false } = detail;
  inlineFilm.style.left = left + 'px';
  inlineFilm.style.top = top + 'px';
  inlineFilm.style.width = width + 'px';
  inlineFilm.style.height = height + 'px';
  inlineFilm.style.borderRadius = `${radius}px ${radius}px 0 0`;
  inlineFilm.style.clipPath = clipTop > 0 ? `inset(${clipTop}px 0 0 0)` : '';
  inlineFilm.style.display = 'block';
  if (shouldPlay && inlineFilm.paused) {
    inlineFilm.play().catch(() => { /* Autoplay may be blocked in restricted contexts. */ });
  } else if (!shouldPlay && !inlineFilm.paused) {
    inlineFilm.pause();
  }
};
overview.addEventListener('click', () => overview.close());
overview.addEventListener('close', () => applyInlineFilm(lastInlineFilm));
const openCinema = () => {
  if (inlineFilm) { inlineFilm.pause(); inlineFilm.style.display = 'none'; }
  cinema.showModal();
  video.play().catch(() => { /* Native controls remain available if playback needs another tap. */ });
};
document.addEventListener('play-film', openCinema);
inlineFilm?.addEventListener('click', openCinema);
cinema.addEventListener('click', event => { if (event.target === cinema) cinema.close(); });
cinema.addEventListener('close', () => { video.pause(); applyInlineFilm(lastInlineFilm); });

document.addEventListener('sync-inline-film', event => {
  lastInlineFilm = event.detail || null;
  applyInlineFilm(lastInlineFilm);
});

const root = document.documentElement;
root.dataset.motion = matchMedia('(prefers-reduced-motion: reduce)').matches ? 'reduce' : 'full';
root.dataset.mode = matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
try {
  const savedMode = localStorage.getItem('ironkey-color-scheme');
  if (savedMode === 'light' || savedMode === 'dark' || savedMode === 'amoled') {
    root.dataset.mode = savedMode;
  }
  root.dataset.palette = localStorage.getItem('ironkey-palette') || 'Ocean';
} catch { /* Storage is optional. */ }

const themeMeta = document.querySelector('meta[name="theme-color"]');
const syncThemeColor = () => {
  if (!themeMeta) return;
  const m = root.dataset.mode;
  themeMeta.setAttribute('content', m === 'amoled' ? '#000000' : m === 'dark' ? '#10131a' : '#f5f7ff');
};
syncThemeColor();
new MutationObserver(syncThemeColor).observe(root, { attributes: true, attributeFilter: ['data-mode'] });

try {
  const files = await resolveDownloads();
  for (const [key, file] of Object.entries(files)) {
    const link = document.getElementById(key);
    link.hidden = !file;
    if (file) {
      link.href = file.url;
      link.dataset.version = file.tag + (file.preview ? ' preview' : '');
    }
  }
  document.getElementById('release').textContent = files.apk
    ? 'Android · ' + document.getElementById('apk').dataset.version
    : 'No Android release available';
} catch { /* Keep the explicitly labelled archived links on rate limits or offline visits. */ }
document.dispatchEvent(new Event('releases-ready'));
