document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('loginForm');
  const message = document.getElementById('message');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();

    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;

    try {
      const response = await fetch('/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
      });

    if (!response.ok) {
      const errText = await response.text();
      try {
        const errJson = JSON.parse(errText);
        throw new Error(errJson.message || 'Login failed');
      } catch {
        throw new Error('Invalid email or password');
      }
    }


      const data = await response.json();
      localStorage.setItem('token', data.token); // JWT зберігаємо тут
      window.location.href = '/'; // після логіну повертаємось на головну
    } catch (err) {
      message.textContent = err.message;
    }
  });
});
