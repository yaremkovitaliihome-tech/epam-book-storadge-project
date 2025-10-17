document.addEventListener("DOMContentLoaded", () => loadCreatedOrders());

async function loadCreatedOrders() {
  const token = localStorage.getItem("token");
  const container = document.getElementById("orders-container");

  if (!token) {
    container.innerHTML = `<p>${i18n.pleaseLogin.replace('{login}', '<a href="/login">login</a>')}</p>`;
    return;
  }

  try {
    const response = await fetch(`/orders/status/created`, {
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
      div.classList.add("employee-order-card");

      const booksHtml = (order.books ?? [])
        .map(book => `
          <li><b>${book.name}</b> — ${book.quantity} × $${book.price}</li>
        `)
        .join("");

      div.innerHTML = `
        <div class="order-top">
          <p><b>${i18n.client}:</b> ${order.clientName}</p>
          <p><b>${i18n.clientEmail}:</b> ${order.clientEmail}</p>
          <p><b>${i18n.phone}:</b> ${order.clientPhone}</p>
          <p><b>${i18n.date}:</b> ${new Date(order.orderDate).toLocaleString()}</p>
          <p><b>${i18n.total}:</b> $${order.totalPrice}</p>
        </div>
        <details>
          <summary>${i18n.books}</summary>
          <ul>${booksHtml}</ul>
        </details>
        <button class="accept-btn" data-id="${order.orderId}">${i18n.accept}</button>
      `;

      container.appendChild(div);
    });

    document.querySelectorAll(".accept-btn").forEach(btn =>
      btn.addEventListener("click", async () => await acceptOrder(btn.dataset.id, token))
    );

  } catch (err) {
    container.innerHTML = `<p style="color:red">${err.message}</p>`;
  }
}

async function acceptOrder(orderId, token) {
  try {
    const assignResp = await fetch(`/orders/assign/${orderId}`, {
      method: "PATCH",
      headers: { "Authorization": "Bearer " + token }
    });

    if (!assignResp.ok) throw new Error(i18n.assignFail);

    const statusResp = await fetch(`/orders/status/${orderId}`, {
      method: "PATCH",
      headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({ status: "IN_PROGRESS" })
    });

    if (!statusResp.ok) throw new Error(i18n.updateFail);

    document.querySelector(`[data-id="${orderId}"]`).closest(".employee-order-card").remove();

  } catch (err) {
    alert("Error: " + err.message);
  }
}
