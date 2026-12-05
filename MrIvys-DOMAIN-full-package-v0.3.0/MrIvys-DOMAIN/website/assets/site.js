// Small progressive enhancement: smooth-scroll links and visible download feedback.
document.querySelectorAll('a[download]').forEach(link => {
  link.addEventListener('click', () => {
    const original = link.innerHTML;
    link.innerHTML = 'Preparing download ✓';
    window.setTimeout(() => { link.innerHTML = original; }, 1800);
  });
});
