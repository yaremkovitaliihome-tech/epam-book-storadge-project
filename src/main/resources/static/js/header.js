document.addEventListener("DOMContentLoaded", () => {
  const token = localStorage.getItem("token");

  const loginLink = document.getElementById("login-link");
  const registerLink = document.getElementById("register-link");
  const logoutLink = document.getElementById("logout-link");
  const cartLink = document.getElementById("cart-link");
  const ordersLink = document.getElementById("orders-link");
  const employeeBoardLink = document.getElementById("employee-board-link");
  const workBoardLink = document.getElementById("work-board-link");
  const adminBoardLink = document.getElementById("admin-board-link");

  // Сховати все за замовчуванням
  loginLink.style.display = "inline";
  registerLink.style.display = "inline";
  logoutLink.style.display = "none";
  cartLink.style.display = "none";
  ordersLink.style.display = "none";
  employeeBoardLink.style.display = "none";
  workBoardLink.style.display = "none";
  adminBoardLink.style.display = "none";

  if (token) {
    const payload = JSON.parse(atob(token.split(".")[1]));
    const role = payload.role;

    // Авторизований користувач
    loginLink.style.display = "none";
    registerLink.style.display = "none";
    logoutLink.style.display = "inline";

    if (role === "CLIENT") {
      cartLink.style.display = "inline";
      ordersLink.style.display = "inline";
    }

    if (role === "EMPLOYEE" || role === "ADMIN") {
      employeeBoardLink.style.display = "inline";
      workBoardLink.style.display = "inline";
    }

    if (role === "ADMIN") {
      adminBoardLink.style.display = "inline";
    }
  }

  // Обробка логауту
  logoutLink.addEventListener("click", (e) => {
    e.preventDefault();
    localStorage.removeItem("token");
    window.location.href = "/";
  });
});
  // Перемикання мови
  const langLinks = document.querySelectorAll('#lang-switch a');
  langLinks.forEach(link => {
    link.addEventListener('click', (e) => {
      e.preventDefault();
      const lang = e.target.getAttribute('data-lang');
      const url = new URL(window.location.href);
      url.searchParams.set('lang', lang);
      window.location.href = url.toString();
    });
  });
