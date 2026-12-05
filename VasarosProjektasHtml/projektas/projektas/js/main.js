document.addEventListener('DOMContentLoaded', () => {
  /* ---------- Mobile nav toggle ---------- */
  const navToggle = document.querySelector('.nav-toggle');
  const mainNav = document.querySelector('.main-nav');

  if (navToggle && mainNav) {
    navToggle.addEventListener('click', () => {
      const isOpen = mainNav.classList.toggle('is-open');
      navToggle.classList.toggle('is-open', isOpen);
      document.body.style.overflow = isOpen ? 'hidden' : '';
    });

    mainNav.querySelectorAll('a').forEach((link) => {
      link.addEventListener('click', () => {
        mainNav.classList.remove('is-open');
        navToggle.classList.remove('is-open');
        document.body.style.overflow = '';
      });
    });
  }

  /* ---------- Director card flip ---------- */
  document.querySelectorAll('.director-toggle').forEach((btn) => {
    btn.addEventListener('click', () => {
      const card = btn.closest('.director-card');
      if (card) card.classList.toggle('is-flipped');
    });
  });

  /* ---------- Contact form ---------- */
  const contactForm = document.querySelector('.contact-form');
  if (contactForm) {
    contactForm.addEventListener('submit', (e) => {
      e.preventDefault();
      const status = contactForm.querySelector('.form-status');
      if (status) {
        status.textContent = "Thanks! We'll be in touch soon.";
        status.classList.add('is-visible');
      }
      contactForm.reset();
    });
  }
});
