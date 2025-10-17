document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('loginForm');
  const message = document.getElementById('message');
  const emailInput = document.getElementById('email');
  const passwordInput = document.getElementById('password');

  // --- Кастомні required-повідомлення ---
  [emailInput, passwordInput].forEach(input => {
    input.addEventListener('invalid', function () {
      this.setCustomValidity(i18n.requiredField);
    });
    input.addEventListener('input', function () {
      this.setCustomValidity('');
    });
  });

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    message.textContent = '';
    message.style.color = 'red';

    const email = emailInput.value.trim();
    const password = passwordInput.value.trim();

    if (!email || !password) return; // якщо поля порожні, браузер покаже наше повідомлення

    try {
      const response = await fetch('/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
      });

      if (!response.ok) {
        const text = await response.text();
        try {
          const json = JSON.parse(text);
          throw new Error(json.message || i18n.loginFailed);
        } catch {
          throw new Error(i18n.invalidCredentials);
        }
      }

      const data = await response.json();
      localStorage.setItem('token', data.token);

      message.style.color = 'green';
      message.textContent = i18n.successRedirect;
      setTimeout(() => (window.location.href = '/'), 700);
    } catch (err) {
      message.style.color = 'red';
      message.textContent = err.message || i18n.unexpectedError;
    }
  });
});
