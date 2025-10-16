document.addEventListener("DOMContentLoaded", () => loadCart());

async function loadCart() {
  const token = localStorage.getItem("token");
  const container = document.getElementById("cart-container");
  const placeOrderBtn = document.getElementById("place-order-btn");
  const clearCartBtn = document.getElementById("clear-cart-btn");

  if (!token) {
    container.innerHTML = `<p>Please <a href="/login">log in</a> to view your cart.</p>`;
    return;
  }

  try {
    const response = await fetch("/cart", {
      headers: { "Authorization": "Bearer " + token }
    });
    if (!response.ok) throw new Error("Failed to load cart.");

    const cartItems = await response.json();
    container.innerHTML = "";

    if (cartItems.length === 0) {
      container.innerHTML = "<p>Your cart is empty.</p>";
      placeOrderBtn.style.display = "none";
      clearCartBtn.style.display = "none";
      return;
    }

    let total = 0;
    cartItems.forEach(item => {
      total += item.book.price * item.quantity;

      const div = document.createElement("div");
      div.style.borderBottom = "1px solid #ccc";
      div.style.marginBottom = "10px";
      div.style.paddingBottom = "10px";

      div.innerHTML = `
        <h3>${item.book.name}</h3>
        <p><b>Author:</b> ${item.book.author}</p>
        <p><b>Price:</b> $${item.book.price}</p>
        <label>Quantity:
          <input type="number" min="1" value="${item.quantity}" style="width:60px"
                 onchange="updateQuantity('${item.id}', this.value)">
        </label>
        <button onclick="removeItem('${item.id}')">Remove</button>
      `;
      container.appendChild(div);
    });

    const summary = document.createElement("p");
    summary.innerHTML = `<b>Total:</b> $${total.toFixed(2)}`;
    container.appendChild(summary);

    placeOrderBtn.style.display = "inline-block";
    clearCartBtn.style.display = "inline-block";
    placeOrderBtn.onclick = placeOrder;
    clearCartBtn.onclick = clearCart;

  } catch (err) {
    container.innerHTML = `<p style="color:red">${err.message}</p>`;
  }
}

function updateQuantity(cartItemId, quantity) {
  const token = localStorage.getItem("token");
  fetch(`/cart/${cartItemId}/quantity`, {
    method: "PATCH",
    headers: {
      "Content-Type": "application/json",
      "Authorization": "Bearer " + token
    },
    body: JSON.stringify({ quantity: parseInt(quantity) })
  })
    .then(r => {
      if (!r.ok) throw new Error("Failed to update quantity");
      return r.json();
    })
    .then(() => loadCart())
    .catch(() => {}); // без alert
}

function removeItem(cartItemId) {
  const token = localStorage.getItem("token");
  fetch(`/cart/${cartItemId}`, {
    method: "DELETE",
    headers: { "Authorization": "Bearer " + token }
  })
    .then(() => loadCart())
    .catch(() => {});
}

function clearCart() {
  const token = localStorage.getItem("token");
  fetch("/cart", {
    method: "DELETE",
    headers: { "Authorization": "Bearer " + token }
  })
    .then(() => loadCart())
    .catch(() => {});
}

function placeOrder() {
  const token = localStorage.getItem("token");
  const btn = document.getElementById("place-order-btn");
  const msg = document.getElementById("cart-summary-msg");

  btn.disabled = true;
  btn.textContent = "Placing...";

  fetch("/orders/user/cart", {
    method: "POST",
    headers: { "Authorization": "Bearer " + token }
  })
    .then(r => {
      if (!r.ok) throw new Error("Failed to place order");
      return r.json();
    })
    .then(() => {
      if (msg) msg.textContent = "Order placed successfully! Redirecting...";
      setTimeout(() => (window.location.href = "/"), 500);
    })
    .catch(() => {
      if (msg) msg.textContent = "Failed to place order.";
    })
    .finally(() => {
      btn.disabled = false;
      btn.textContent = "Place Order";
    });
}
