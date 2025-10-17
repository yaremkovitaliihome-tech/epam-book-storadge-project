document.addEventListener("DOMContentLoaded", () => loadCart());

async function loadCart() {
  const token = localStorage.getItem("token");
  const container = document.getElementById("cart-container");
  const placeOrderBtn = document.getElementById("place-order-btn");
  const clearCartBtn = document.getElementById("clear-cart-btn");

  if (!token) {
    container.innerHTML = `<p>${i18n.pleaseLogin.replace('{login}', '<a href="/login">login</a>')}</p>`;
    return;
  }

  try {
    const response = await fetch("/cart", {
      headers: { "Authorization": "Bearer " + token }
    });
    if (!response.ok) throw new Error(i18n.errorLoad);

    const cartItems = await response.json();
    container.innerHTML = "";

    if (cartItems.length === 0) {
      container.innerHTML = `<p>${i18n.empty}</p>`;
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
        <p><b>${i18n.author}:</b> ${item.book.author}</p>
        <p><b>${i18n.price}:</b> $${item.book.price}</p>
        <label>${i18n.quantity}:
          <input type="number" min="1" value="${item.quantity}" style="width:60px"
                 onchange="updateQuantity('${item.id}', this.value)">
        </label>
        <button onclick="removeItem('${item.id}')">${i18n.remove}</button>
      `;
      container.appendChild(div);
    });

    const summary = document.createElement("p");
    summary.innerHTML = `<b>${i18n.total}:</b> $${total.toFixed(2)}`;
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
      if (!r.ok) throw new Error(i18n.updateFail);
      return r.json();
    })
    .then(() => loadCart())
    .catch(() => {});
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
  btn.textContent = i18n.placing;

  fetch("/orders/user/cart", {
    method: "POST",
    headers: { "Authorization": "Bearer " + token }
  })
    .then(r => {
      if (!r.ok) throw new Error(i18n.orderFail);
      return r.json();
    })
    .then(() => {
      msg.textContent = i18n.orderSuccess;
      setTimeout(() => (window.location.href = "/"), 500);
    })
    .catch(() => {
      msg.textContent = i18n.orderFail;
    })
    .finally(() => {
      btn.disabled = false;
      btn.textContent = i18n.placeOrder;
    });
}
