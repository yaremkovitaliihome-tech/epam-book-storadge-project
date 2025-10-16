document.addEventListener("DOMContentLoaded", () => loadCreatedOrders());

async function loadCreatedOrders() {
  const token = localStorage.getItem("token");
  const container = document.getElementById("orders-container");

  if (!token) {
    container.innerHTML = `<p>Please <a href="/login">log in</a> to view the board.</p>`;
    return;
  }

  try {
    const response = await fetch(`/orders/status/created`, {
      headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
      }
    });

    if (!response.ok) throw new Error("Failed to load orders");

    const orders = await response.json();
    container.innerHTML = "";

    if (orders.length === 0) {
      container.innerHTML = "<p>No new orders available.</p>";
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
          <p><b>Client:</b> ${order.clientName}</p>
          <p><b>Email:</b> ${order.clientEmail}</p>
          <p><b>Phone:</b> ${order.clientPhone}</p>
          <p><b>Date:</b> ${new Date(order.orderDate).toLocaleString()}</p>
          <p><b>Total:</b> $${order.totalPrice}</p>
        </div>
        <details>
          <summary>Books</summary>
          <ul>${booksHtml}</ul>
        </details>
        <button class="accept-btn" data-id="${order.orderId}">Accept</button>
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

    if (!assignResp.ok) throw new Error("Failed to assign order");

    const statusResp = await fetch(`/orders/status/${orderId}`, {
      method: "PATCH",
      headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({ status: "IN_PROGRESS" })
    });

    if (!statusResp.ok) throw new Error("Failed to update status");

    document.querySelector(`[data-id="${orderId}"]`).closest(".employee-order-card").remove();

  } catch (err) {
    alert("Error: " + err.message);
  }
}
