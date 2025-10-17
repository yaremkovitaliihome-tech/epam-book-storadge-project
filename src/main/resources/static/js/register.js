document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('registerForm');
  const message = document.getElementById('message');

  const nameInput = document.getElementById('name');
  const emailInput = document.getElementById('email');
  const phoneInput = document.getElementById('phone');
  const passwordInput = document.getElementById('password');
  const confirmInput = document.getElementById('confirm');

  // --- Кастомні тексти для required полів ---
  const requiredFields = [nameInput, emailInput, phoneInput, passwordInput, confirmInput];
  requiredFields.forEach(input => {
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

    const name = nameInput.value.trim();
    const email = emailInput.value.trim();
    const phone = phoneInput.value.trim();
    const password = passwordInput.value;
    const confirm = confirmInput.value;

    // --- Перевірки ---
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
      message.textContent = i18n.invalidEmail;
      emailInput.focus();
      return;
    }

    if (phone.length < 10) {
      message.textContent = i18n.invalidPhone;
      phoneInput.focus();
      return;
    }

    const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$/;
    if (!passwordRegex.test(password)) {
      message.textContent = i18n.invalidPassword;
      passwordInput.focus();
      return;
    }

    if (password !== confirm) {
      message.textContent = i18n.passwordMismatch;
      confirmInput.focus();
      return;
    }

    // --- Запит до бекенду ---
    try {
      const response = await fetch('/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, email, phone, password })
      });

      if (!response.ok) {
        const code = response.status;
        if (code === 409) throw new Error(i18n.userExists);
        if (code === 400) throw new Error(i18n.invalidData);
        if (code === 500) throw new Error(i18n.serverError);
        throw new Error(i18n.failed);
      }

      message.style.color = 'green';
      message.textContent = i18n.success;
      setTimeout(() => window.location.href = '/login', 1500);

    } catch (err) {
      message.style.color = 'red';
      message.textContent = err.message;
    }
  });
});
