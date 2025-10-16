document.addEventListener("DOMContentLoaded", () => loadNotCreatedOrders());

async function loadNotCreatedOrders() {
  const token = localStorage.getItem("token");
  const container = document.getElementById("work-orders-container");

  if (!token) {
    container.innerHTML = `<p>Please <a href="/login">log in</a> to view the board.</p>`;
    return;
  }

  try {
    const response = await fetch(`/orders/status/not-created`, {
      headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
      }
    });

    if (!response.ok) throw new Error("Failed to load orders");

    const orders = await response.json();
    container.innerHTML = "";

    if (orders.length === 0) {
      container.innerHTML = "<p>No active orders.</p>";
      return;
    }

    // сортуємо — нові зверху
    orders.sort((a, b) => new Date(b.orderDate) - new Date(a.orderDate));

    orders.forEach(order => {
      const div = document.createElement("div"); // створюємо новий div для кожного ордера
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
            <button class="delete-item-btn" data-id="${book.bookItemId}">Delete</button>
          </li>
        `)
        .join("");

      const clientHtml = `
        <p><b>Client:</b> ${order.clientName}</p>
        <p><b>Client email:</b> ${order.clientEmail}</p>
        <p><b>Phone:</b> ${order.clientPhone}</p>
      `;

      const employeeHtml = `
        <p><b>Employee:</b> ${order.employeeName ?? "—"}</p>
        <p><b>Employee email:</b> ${order.employeeEmail ?? "—"}</p>
      `;

      div.innerHTML = `
        <p><b>Order ID:</b> ${order.orderId}</p>
        ${clientHtml}
        ${employeeHtml}
        <p><b>Date:</b> ${new Date(order.orderDate).toLocaleString()}</p>
        <p class="order-status"><b>Status:</b> ${order.status}</p>
        <p class="total-price"><b>Total Price:</b> $${order.totalPrice}</p>
        <details>
          <summary>Books</summary>
          <ul>${booksHtml}</ul>
        </details>
        <button class="complete-btn" data-id="${order.orderId}">Mark as Completed</button>
        <button class="cancel-btn" data-id="${order.orderId}">Cancel Order</button>
      `;

      container.appendChild(div);
    });

    // обробники кнопок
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

    if (!response.ok) throw new Error("Failed to update order status");

    const updatedOrder = await response.json();

    // оновлюємо статус прямо на сторінці
    const div = document.querySelector(`[data-id="${orderId}"]`).closest("div");
    const statusElem = div.querySelector(".order-status");
    if (statusElem) {
      statusElem.innerHTML = `<b>Status:</b> ${updatedOrder.status}`;
    }

  } catch (err) {
    alert("Error: " + err.message);
  }
}

// слухач для зміни quantity
document.addEventListener("input", async (event) => {
  if (event.target.classList.contains("quantity-input")) {
    const token = localStorage.getItem("token");
    const itemId = event.target.dataset.id;
    const newQuantity = parseInt(event.target.value, 10);

    if (!token || !itemId || isNaN(newQuantity) || newQuantity < 1) return;

    try {
      // 1) PATCH — оновлення кількості
      const patchResp = await fetch(`/orders/items/${itemId}`, {
        method: "PATCH",
        headers: {
          "Authorization": "Bearer " + token,
          "Content-Type": "application/json"
        },
        body: JSON.stringify({ quantity: newQuantity })
      });

      if (!patchResp.ok) throw new Error("Failed to update quantity");

      // 2) GET — оновлення поточних ордерів і цін
      await refreshOrdersData(token);

    } catch (err) {
      alert("Error updating quantity: " + err.message);
    }
  }
});

// підтягнути актуальні total price і кількість
async function refreshOrdersData(token) {
  try {
    const response = await fetch(`/orders/status/not-created`, {
      headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
      }
    });

    if (!response.ok) throw new Error("Failed to refresh data");

    const updatedOrders = await response.json();

    updatedOrders.forEach(order => {
      // шукаємо відповідний div
      const orderDiv = [...document.querySelectorAll("#work-orders-container > div")]
        .find(d => d.innerHTML.includes(order.orderId));
      if (!orderDiv) return;

      // оновити total price
      const totalElem = orderDiv.querySelector(".total-price");
      if (totalElem) {
        totalElem.innerHTML = `<b>Total Price:</b> $${order.totalPrice}`;
      }

      // оновити кількість у кожній книжці
      const inputs = orderDiv.querySelectorAll(".quantity-input");
      order.books.forEach(book => {
        const input = [...inputs].find(i => i.dataset.id === book.bookItemId);
        if (input) input.value = book.quantity;
      });
    });

  } catch (err) {
    console.error("Failed to refresh orders:", err);
  }
}
// слухач для кнопки видалення book item
document.addEventListener("click", async (event) => {
  if (event.target.classList.contains("delete-item-btn")) {
    const token = localStorage.getItem("token");
    const itemId = event.target.dataset.id;

    if (!token || !itemId) return;

    if (!confirm("Are you sure you want to delete this item?")) return;

    try {
      const response = await fetch(`/orders/items/${itemId}`, {
        method: "DELETE",
        headers: { "Authorization": "Bearer " + token }
      });

      if (!response.ok) throw new Error("Failed to delete item");

      // видалити <li> з DOM
      const li = event.target.closest("li");
      if (li) li.remove();

      // підтягнути нові дані (оновити total price)
      await refreshOrdersData(token);

    } catch (err) {
      alert("Error deleting item: " + err.message);
    }
  }
});
