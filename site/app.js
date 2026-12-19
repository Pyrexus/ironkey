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
