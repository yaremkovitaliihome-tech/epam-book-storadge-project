document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('registerForm');
  const message = document.getElementById('message');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    message.textContent = '';
    message.style.color = 'red';

    const name = document.getElementById('name').value.trim();
    const email = document.getElementById('email').value.trim();
    const phone = document.getElementById('phone').value.trim();
    const password = document.getElementById('password').value;
    const confirm = document.getElementById('confirm').value;

    // Перевірка email
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
      message.textContent = "Invalid email format.";
      return;
    }

    // Перевірка телефону — мінімум 10 символів (будь-яких)
    if (phone.length < 10) {
      message.textContent = "Phone must contain at least 10 characters.";
      return;
    }

    // Перевірка пароля
    const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$/;
    if (!passwordRegex.test(password)) {
      message.textContent =
        "Password must be at least 8 chars, include upper, lower case letters and a number.";
      return;
    }

    if (password !== confirm) {
      message.textContent = "Passwords do not match!";
      return;
    }

    try {
      const response = await fetch('/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, email, phone, password })
      });

    if (!response.ok) {
      const errText = await response.text();
      const code = response.status;

      if (code === 409) throw new Error("A user with this email already exists.");
      if (code === 400) throw new Error("Invalid registration data.");
      if (code === 500) throw new Error("Server error, please try again later.");

      try {
        const errJson = JSON.parse(errText);
        throw new Error(errJson.message || 'Registration failed');
      } catch {
        const match = errText.match(/"message"\s*:\s*"([^"]+)"/);
        if (match) throw new Error(match[1]);
        throw new Error('Registration failed');
      }
    }


      message.style.color = 'green';
      message.textContent = "Registration successful! Redirecting to login...";
      setTimeout(() => window.location.href = '/login', 1500);
    } catch (err) {
      message.style.color = 'red';
      message.textContent = err.message;
    }
  });
});
