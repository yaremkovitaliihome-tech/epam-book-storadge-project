document.addEventListener('click', e => {
  const link = e.target.closest('#lang-switch a');
  if (!link) return;

  e.preventDefault();
  const lang = link.getAttribute('data-lang');
  const url = new URL(window.location.href);
  url.searchParams.set('lang', lang);
  window.location.href = url.toString();
});