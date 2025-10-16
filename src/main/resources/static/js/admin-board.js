document.addEventListener("DOMContentLoaded", () => loadUsers());

async function loadUsers() {
  const token = localStorage.getItem("token");
  const container = document.getElementById("users-container");

  if (!token) {
    container.innerHTML = `<p>Please <a href="/login">log in</a> as admin to access this board.</p>`;
    return;
  }

  try {
    const response = await fetch(`/users`, {
      headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
      }
    });

    if (!response.ok) throw new Error("Failed to load users");

    const users = await response.json();
    container.innerHTML = "";

    if (users.length === 0) {
      container.innerHTML = "<p>No users found.</p>";
      return;
    }

    // таблиця користувачів
    const table = document.createElement("table");
    const headerRow = `
      <tr>
        <th>Name</th>
        <th>Email</th>
        <th>Phone</th>
        <th>Role</th>
        <th>Balance</th>
        <th>Status</th>
        <th>Action</th>
      </tr>
    `;
    table.innerHTML = headerRow;

    users.forEach(user => {
      const tr = document.createElement("tr");
      tr.dataset.id = user.id;

      const statusText = user.enabled ? "Active" : "Blocked";
      const actionText = user.enabled ? "Block" : "Unblock";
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

// слухач для кнопок Block / Unblock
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

      if (!response.ok) throw new Error("Failed to update user status");

      // оновити UI без перезавантаження
      const row = event.target.closest("tr");
      const statusCell = row.querySelector(".user-status");

      if (isBlock) {
        statusCell.textContent = "Blocked";
        event.target.textContent = "Unblock";
        event.target.classList.remove("block-btn");
        event.target.classList.add("unblock-btn");
      } else {
        statusCell.textContent = "Active";
        event.target.textContent = "Block";
        event.target.classList.remove("unblock-btn");
        event.target.classList.add("block-btn");
      }

    } catch (err) {
      alert("Error: " + err.message);
    }
  }
});
