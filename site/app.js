const STORAGE_KEY = "ironkey-color-scheme";
const colorMeta = document.querySelector('meta[name="color-scheme"]');
const themeToggle = document.getElementById("theme-toggle");

function getSystemScheme() {
  return window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
}

function getRenderedScheme() {
  const content = colorMeta?.getAttribute("content");
  if (content === "light" || content === "dark") return content;
  return getSystemScheme();
}

function applyStoredScheme() {
  if (!colorMeta) return;
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    colorMeta.setAttribute("content", saved === "light" || saved === "dark" ? saved : "light dark");
  } catch {
    colorMeta.setAttribute("content", "light dark");
  }
}

if (themeToggle && colorMeta) {
  themeToggle.addEventListener("click", () => {
    const target = getRenderedScheme() === "dark" ? "light" : "dark";
    const system = getSystemScheme();
    try {
      if (target === system) {
        localStorage.removeItem(STORAGE_KEY);
        colorMeta.setAttribute("content", "light dark");
      } else {
        localStorage.setItem(STORAGE_KEY, target);
        colorMeta.setAttribute("content", target);
      }
    } catch {
      colorMeta.setAttribute("content", target);
    }
  });

  window.addEventListener("storage", (event) => {
    if (event.key === STORAGE_KEY) applyStoredScheme();
  });
}

// Horizontal app screenshot carousel
const carousel = document.querySelector(".showcase-section");
const track = carousel?.querySelector(".carousel-track");
const slides = track ? Array.from(track.querySelectorAll(".shot-card")) : [];
const prevBtn = carousel?.querySelector('[data-direction="previous"]');
const nextBtn = carousel?.querySelector('[data-direction="next"]');
const markersNav = carousel?.querySelector(".carousel-markers");
const statusRegion = carousel?.querySelector('[role="status"]');

if (track && slides.length > 0 && markersNav) {
  let activeIndex = 0;
  let lastSettledIndex = 0;
  let pendingIndex = null;
  let rafPending = false;
  let scrollFallbackTimer = 0;

  const markers = slides.map((slide, idx) => {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.setAttribute("aria-label", slide.getAttribute("data-marker-name") || `Slide ${idx + 1}`);
    if (idx === 0) btn.setAttribute("aria-current", "true");
    btn.addEventListener("click", () => scrollToSlide(idx));
    markersNav.appendChild(btn);
    return btn;
  });

  function setActiveMarker(idx) {
    if (idx === activeIndex && markers[idx]?.getAttribute("aria-current") === "true") return;
    activeIndex = idx;
    markers.forEach((m, i) => {
      if (i === idx) {
        m.setAttribute("aria-current", "true");
      } else {
        m.removeAttribute("aria-current");
      }
    });
  }

  function getNearestSlideIndex() {
    const center = track.scrollLeft + track.clientWidth / 2;
    let bestIdx = 0;
    let bestDist = Infinity;
    slides.forEach((slide, i) => {
      const slideCenter = slide.offsetLeft + slide.offsetWidth / 2;
      const dist = Math.abs(slideCenter - center);
      if (dist < bestDist) {
        bestDist = dist;
        bestIdx = i;
      }
    });
    return bestIdx;
  }

  function scrollToSlide(idx) {
    const clamped = ((idx % slides.length) + slides.length) % slides.length;
    pendingIndex = clamped;
    setActiveMarker(clamped);
    const target = slides[clamped];
    const delta = target.offsetLeft + target.offsetWidth / 2 - (track.scrollLeft + track.clientWidth / 2);
    track.scrollBy({ left: delta });
  }

  function onScrollSettled() {
    const settled = pendingIndex !== null ? pendingIndex : getNearestSlideIndex();
    pendingIndex = null;
    setActiveMarker(settled);
    if (settled !== lastSettledIndex) {
      lastSettledIndex = settled;
      if (statusRegion) {
        statusRegion.textContent = `Slide ${settled + 1} of ${slides.length}`;
      }
    }
  }

  prevBtn?.addEventListener("click", () => {
    const base = pendingIndex !== null ? pendingIndex : getNearestSlideIndex();
    scrollToSlide(base - 1);
  });

  nextBtn?.addEventListener("click", () => {
    const base = pendingIndex !== null ? pendingIndex : getNearestSlideIndex();
    scrollToSlide(base + 1);
  });

  track.addEventListener("scroll", () => {
    if (pendingIndex === null && !rafPending) {
      rafPending = true;
      requestAnimationFrame(() => {
        rafPending = false;
        setActiveMarker(getNearestSlideIndex());
      });
    }
    if (!("onscrollend" in window)) {
      clearTimeout(scrollFallbackTimer);
      scrollFallbackTimer = window.setTimeout(onScrollSettled, 140);
    }
  }, { passive: true });

  if ("onscrollend" in window) {
    track.addEventListener("scrollend", onScrollSettled);
  }
}
