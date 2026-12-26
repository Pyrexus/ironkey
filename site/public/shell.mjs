import { resolveDownloads } from './releases.mjs';

const cinema = document.getElementById('cinema');
const video = cinema.querySelector('video');
const overview = document.getElementById('overview');
document.addEventListener('show-overview', () => {
  overview.querySelector('img').src = 'hero.webp';
  overview.showModal();
});
overview.addEventListener('click', () => overview.close());
document.addEventListener('play-film', () => {
  cinema.showModal();
  video.play().catch(() => { /* Native controls remain available if playback needs another tap. */ });
});
cinema.addEventListener('click', event => { if (event.target === cinema) cinema.close(); });
cinema.addEventListener('close', () => video.pause());

const root = document.documentElement;
root.dataset.motion = matchMedia('(prefers-reduced-motion: reduce)').matches ? 'reduce' : 'full';
root.dataset.mode = matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
try {
  root.dataset.mode = localStorage.getItem('ironkey-color-scheme') || root.dataset.mode;
  root.dataset.palette = localStorage.getItem('ironkey-palette') || 'Ocean';
} catch { /* Storage is optional. */ }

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
