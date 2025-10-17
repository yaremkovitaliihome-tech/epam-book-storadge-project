document.addEventListener("DOMContentLoaded", () => loadUsers());

async function loadUsers() {
  const token = localStorage.getItem("token");
  const container = document.getElementById("users-container");

  if (!token) {
    container.innerHTML = `<p>${i18n.pleaseLogin.replace('{login}', '<a href="/login">login</a>')}</p>`;
    return;
  }

  try {
    const response = await fetch(`/users`, {
      headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
      }
    });

    if (!response.ok) throw new Error(i18n.errorLoad);

    const users = await response.json();
    container.innerHTML = "";

    if (users.length === 0) {
      container.innerHTML = `<p>${i18n.empty}</p>`;
      return;
    }

    const table = document.createElement("table");
    const headerRow = `
      <tr>
        <th>${i18n.name}</th>
        <th>${i18n.email}</th>
        <th>${i18n.phone}</th>
        <th>${i18n.role}</th>
        <th>${i18n.balance}</th>
        <th>${i18n.status}</th>
        <th>${i18n.action}</th>
      </tr>
    `;
    table.innerHTML = headerRow;

    users.forEach(user => {
      const tr = document.createElement("tr");
      tr.dataset.id = user.id;

      const statusText = user.enabled ? i18n.active : i18n.blocked;
      const actionText = user.enabled ? i18n.block : i18n.unblock;
      const actionClass = user.enabled ? "block-btn" : "unblock-btn";

      tr.innerHTML = `
        <td>${user.name ?? "—"}</td>
        <td>${user.email}</td>
        <td>${user.phone ?? "—"}</td>
        <td>${user.role}</td>
        <td>$${user.balance ?? 0}</td>
        <td class="user-status">${statusText}</td>
        <td><button class="${actionClass}" data-id="${user.id}">${actionText}</button></td>
      `;

      table.appendChild(tr);
    });

    container.appendChild(table);

  } catch (err) {
    container.innerHTML = `<p style="color:red">${err.message}</p>`;
  }
}

document.addEventListener("click", async (event) => {
  if (event.target.classList.contains("block-btn") || event.target.classList.contains("unblock-btn")) {
    const token = localStorage.getItem("token");
    const userId = event.target.dataset.id;
    const isBlock = event.target.classList.contains("block-btn");

    if (!token || !userId) return;

    try {
      const url = isBlock ? `/users/${userId}/disable` : `/users/${userId}/enable`;
      const response = await fetch(url, {
        method: "PATCH",
        headers: { "Authorization": "Bearer " + token }
      });

      if (!response.ok) throw new Error(i18n.updateFail);

      const row = event.target.closest("tr");
      const statusCell = row.querySelector(".user-status");

      if (isBlock) {
        statusCell.textContent = i18n.blocked;
        event.target.textContent = i18n.unblock;
        event.target.classList.remove("block-btn");
        event.target.classList.add("unblock-btn");
      } else {
        statusCell.textContent = i18n.active;
        event.target.textContent = i18n.block;
        event.target.classList.remove("unblock-btn");
        event.target.classList.add("block-btn");
      }

    } catch (err) {
      alert("Error: " + err.message);
    }
  }
});
