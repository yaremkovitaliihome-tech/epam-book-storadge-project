document.addEventListener("DOMContentLoaded", () => loadClientOrders());

async function loadClientOrders() {
  const token = localStorage.getItem("token");
  const container = document.getElementById("orders-container");

  if (!token) {
    container.innerHTML = `<p>Please <a href="/login">log in</a> to view your orders.</p>`;
    return;
  }

  try {
    const response = await fetch(`/orders/user`, {
      headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
      }
    });

    if (!response.ok) throw new Error("Failed to load orders");

    const orders = await response.json();
    container.innerHTML = "";

    if (orders.length === 0) {
      container.innerHTML = "<p>You have no orders yet.</p>";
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
        <p><b>Date:</b> ${new Date(order.orderDate).toLocaleString()}</p>
        <p><b>Status:</b> <span class="status ${order.status.toLowerCase()}">${order.status}</span></p>
        <p><b>Total Price:</b> $${order.price}</p>
        <details>
          <summary>Books</summary>
          <ul>${booksHtml}</ul>
        </details>
      `;

      container.appendChild(div);
    });
  } catch (err) {
    container.innerHTML = `<p style="color:red">${err.message}</p>`;
  }
}
