document.addEventListener("DOMContentLoaded", () => loadClientOrders());

async function loadClientOrders() {
  const token = localStorage.getItem("token");
  const container = document.getElementById("orders-container");

  if (!token) {
    container.innerHTML = `<p>${i18n.pleaseLogin.replace('{login}', '<a href="/login">login</a>')}</p>`;
    return;
  }

  try {
    const response = await fetch(`/orders/user`, {
      headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
      }
    });

    if (!response.ok) throw new Error(i18n.errorLoad);

    const orders = await response.json();
    container.innerHTML = "";

    if (orders.length === 0) {
      container.innerHTML = `<p>${i18n.empty}</p>`;
      return;
    }

    orders.sort((a, b) => new Date(b.orderDate) - new Date(a.orderDate));

    orders.forEach(order => {
      const div = document.createElement("div");
      div.classList.add("order-card");

      const booksHtml = (order.cart ?? [])
        .map(item => `
          <li>
            <b>${item.bookName}</b> — ${item.quantity} × $${item.price}
          </li>
        `)
        .join("");

      div.innerHTML = `
        <p><b>${i18n.date}:</b> ${new Date(order.orderDate).toLocaleString()}</p>
        <p><b>${i18n.status}:</b> <span class="status ${order.status.toLowerCase()}">${order.status}</span></p>
        <p><b>${i18n.total}:</b> $${order.price}</p>
        <details>
          <summary>${i18n.books}</summary>
          <ul>${booksHtml}</ul>
        </details>
      `;

      container.appendChild(div);
    });
  } catch (err) {
    container.innerHTML = `<p style="color:red">${err.message}</p>`;
  }
}
