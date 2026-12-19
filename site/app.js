const toggle = document.getElementById('theme-toggle');
if (toggle) {
  const saved = localStorage.getItem('ironkey-site-theme');
  if (saved === 'light' || saved === 'dark') {
    document.documentElement.setAttribute('data-theme', saved);
  }
  toggle.addEventListener('click', () => {
    const current = document.documentElement.getAttribute('data-theme');
    const next = current === 'dark' ? 'light' : 'dark';
    document.documentElement.setAttribute('data-theme', next);
    localStorage.setItem('ironkey-site-theme', next);
  });
}

const tabs = document.querySelectorAll('.shot-tab');
const showcaseImg = document.getElementById('showcase-img');
const showcaseCaption = document.getElementById('showcase-caption');

tabs.forEach((tab) => {
  tab.addEventListener('click', () => {
    const src = tab.getAttribute('data-src');
    const caption = tab.getAttribute('data-caption');
    if (!src || !showcaseImg || !showcaseCaption) return;
    tabs.forEach((t) => {
      t.classList.remove('active');
      t.setAttribute('aria-selected', 'false');
    });
    tab.classList.add('active');
    tab.setAttribute('aria-selected', 'true');
    showcaseImg.setAttribute('src', src);
    showcaseCaption.textContent = caption ?? '';
  });
});
