document.addEventListener("DOMContentLoaded", () => loadNotCreatedOrders());

async function loadNotCreatedOrders() {
  const token = localStorage.getItem("token");
  const container = document.getElementById("work-orders-container");

  if (!token) {
    container.innerHTML = `<p>${i18n.pleaseLogin.replace('{login}', '<a href="/login">login</a>')}</p>`;
    return;
  }

  try {
    const response = await fetch(`/orders/status/not-created`, {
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
      div.classList.add("work-order-card");

      const booksHtml = (order.books ?? [])
        .map(book => `
          <li>
            <b>${book.name}</b> —
            <input type="number"
                   class="quantity-input"
                   data-id="${book.bookItemId}"
                   value="${book.quantity}"
                   min="1" />
            × $${book.price}
            <button class="delete-item-btn" data-id="${book.bookItemId}">${i18n.deleteItem}</button>
          </li>
        `)
        .join("");

      const clientHtml = `
        <p><b>${i18n.client}:</b> ${order.clientName}</p>
        <p><b>${i18n.clientEmail}:</b> ${order.clientEmail}</p>
        <p><b>${i18n.phone}:</b> ${order.clientPhone}</p>
      `;

      const employeeHtml = `
        <p><b>${i18n.employee}:</b> ${order.employeeName ?? "—"}</p>
        <p><b>${i18n.employeeEmail}:</b> ${order.employeeEmail ?? "—"}</p>
      `;

      div.innerHTML = `
        <p><b>${i18n.orderId}:</b> ${order.orderId}</p>
        ${clientHtml}
        ${employeeHtml}
        <p><b>${i18n.date}:</b> ${new Date(order.orderDate).toLocaleString()}</p>
        <p class="order-status"><b>${i18n.status}:</b> ${order.status}</p>
        <p class="total-price"><b>${i18n.total}:</b> $${order.totalPrice}</p>
        <details>
          <summary>${i18n.books}</summary>
          <ul>${booksHtml}</ul>
        </details>
        <button class="complete-btn" data-id="${order.orderId}">${i18n.complete}</button>
        <button class="cancel-btn" data-id="${order.orderId}">${i18n.cancel}</button>
      `;

      container.appendChild(div);
    });

    document.querySelectorAll(".complete-btn").forEach(btn =>
      btn.addEventListener("click", async () =>
        await updateOrderStatus(btn.dataset.id, "COMPLETED", token)
      )
    );

    document.querySelectorAll(".cancel-btn").forEach(btn =>
      btn.addEventListener("click", async () =>
        await updateOrderStatus(btn.dataset.id, "CANCELLED", token)
      )
    );

  } catch (err) {
    container.innerHTML = `<p style="color:red">${err.message}</p>`;
  }
}

async function updateOrderStatus(orderId, status, token) {
  try {
    const response = await fetch(`/orders/status/${orderId}`, {
      method: "PATCH",
      headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({ status })
    });

    if (!response.ok) throw new Error(i18n.updateFail);

    const updatedOrder = await response.json();

    const div = document.querySelector(`[data-id="${orderId}"]`)?.closest("div");
    const statusElem = div?.querySelector(".order-status");
    if (statusElem) {
      statusElem.innerHTML = `<b>${i18n.status}:</b> ${updatedOrder.status}`;
    }

  } catch (err) {
    alert("Error: " + err.message);
  }
}

document.addEventListener("input", async (event) => {
  if (event.target.classList.contains("quantity-input")) {
    const token = localStorage.getItem("token");
    const itemId = event.target.dataset.id;
    const newQuantity = parseInt(event.target.value, 10);

    if (!token || !itemId || isNaN(newQuantity) || newQuantity < 1) return;

    try {
      const patchResp = await fetch(`/orders/items/${itemId}`, {
        method: "PATCH",
        headers: {
          "Authorization": "Bearer " + token,
          "Content-Type": "application/json"
        },
        body: JSON.stringify({ quantity: newQuantity })
      });

      if (!patchResp.ok) throw new Error(i18n.updateFail);
      await refreshOrdersData(token);
    } catch (err) {
      alert(i18n.updateFail + ": " + err.message);
    }
  }
});

async function refreshOrdersData(token) {
  try {
    const response = await fetch(`/orders/status/not-created`, {
      headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
      }
    });

    if (!response.ok) throw new Error(i18n.refreshFail);

    const updatedOrders = await response.json();

    updatedOrders.forEach(order => {
      const orderDiv = [...document.querySelectorAll("#work-orders-container > div")]
        .find(d => d.innerHTML.includes(order.orderId));
      if (!orderDiv) return;

      const totalElem = orderDiv.querySelector(".total-price");
      if (totalElem) totalElem.innerHTML = `<b>${i18n.total}:</b> $${order.totalPrice}`;

      const inputs = orderDiv.querySelectorAll(".quantity-input");
      order.books.forEach(book => {
        const input = [...inputs].find(i => i.dataset.id === book.bookItemId);
        if (input) input.value = book.quantity;
      });
    });

  } catch (err) {
    console.error(i18n.refreshFail, err);
  }
}

document.addEventListener("click", async (event) => {
  if (event.target.classList.contains("delete-item-btn")) {
    const token = localStorage.getItem("token");
    const itemId = event.target.dataset.id;

    if (!token || !itemId) return;
    if (!confirm(i18n.confirmDelete)) return;

    try {
      const response = await fetch(`/orders/items/${itemId}`, {
        method: "DELETE",
        headers: { "Authorization": "Bearer " + token }
      });

      if (!response.ok) throw new Error(i18n.deleteFail);

      const li = event.target.closest("li");
      if (li) li.remove();
      await refreshOrdersData(token);

    } catch (err) {
      alert(i18n.deleteFail + ": " + err.message);
    }
  }
});
