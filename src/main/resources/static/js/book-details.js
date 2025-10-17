document.addEventListener("DOMContentLoaded", async () => {
    const pathParts = window.location.pathname.split("/");
    const bookId = pathParts[pathParts.length - 1];
    const container = document.getElementById("book-details");

    try {
        const response = await fetch(`/books/${bookId}`);
        if (!response.ok) throw new Error(i18n.errorLoad);

        const book = await response.json();

        container.innerHTML = `
            <h2>${book.name}</h2>
            <p><strong>${i18n.author}:</strong> ${book.author}</p>
            <p><strong>${i18n.genre}:</strong> ${book.genre}</p>
            <p><strong>${i18n.language}:</strong> ${book.language}</p>
            <p><strong>${i18n.ageGroup}:</strong> ${book.ageGroup}</p>
            <p><strong>${i18n.pages}:</strong> ${book.pages}</p>
            <p><strong>${i18n.price}:</strong> $${book.price}</p>
            <p><strong>${i18n.publicationDate}:</strong> ${book.publicationDate}</p>
            <p><strong>${i18n.description}:</strong> ${book.description}</p>
            <button onclick="window.history.back()">${i18n.back}</button>
            <button onclick="addToCart('${book.id}')">${i18n.buy}</button>
        `;
    } catch (err) {
        container.innerHTML = `<p style="color:red">${err.message}</p>`;
    }
});

function addToCart(bookId) {
  const token = localStorage.getItem("token");
  if (!token) {
    alert(i18n.pleaseLogin);
    window.location.href = "/login";
    return;
  }

  fetch(`/cart`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Authorization": "Bearer " + token
    },
    body: JSON.stringify({
      bookId: bookId,
      quantity: 1
    })
  })
    .then(r => {
      if (!r.ok) throw new Error(i18n.addFail);
      return r.json();
    })
    .then(data => alert(i18n.addSuccess.replace("{name}", data.book.name)))
    .catch(err => alert(err.message));
}
