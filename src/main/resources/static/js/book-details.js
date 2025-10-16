document.addEventListener("DOMContentLoaded", async () => {
    const pathParts = window.location.pathname.split("/");
    const bookId = pathParts[pathParts.length - 1];
    const container = document.getElementById("book-details");

    try {
        const response = await fetch(`/books/${bookId}`);
        if (!response.ok) throw new Error("Failed to load book details");

        const book = await response.json();

        container.innerHTML = `
            <h2>${book.name}</h2>
            <p><strong>Author:</strong> ${book.author}</p>
            <p><strong>Genre:</strong> ${book.genre}</p>
            <p><strong>Language:</strong> ${book.language}</p>
            <p><strong>Age Group:</strong> ${book.ageGroup}</p>
            <p><strong>Pages:</strong> ${book.pages}</p>
            <p><strong>Price:</strong> $${book.price}</p>
            <p><strong>Publication Date:</strong> ${book.publicationDate}</p>
            <p><strong>Description:</strong> ${book.description}</p>
            <button onclick="window.history.back()">Back</button>
            <button onclick="addToCart('${book.id}')">Buy</button>
        `;
    } catch (err) {
        container.innerHTML = `<p style="color:red">${err.message}</p>`;
    }
});

function addToCart(bookId) {
  const token = localStorage.getItem("token");
  if (!token) {
    alert("Please log in to add books to your cart.");
    window.location.href = "/login";
    return;
  }

  const payload = JSON.parse(atob(token.split(".")[1]));
  const userId = payload.id;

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
      if (!r.ok) throw new Error("Failed to add book to cart");
      return r.json();
    })
    .then(data => alert(`Book "${data.book.name}" added to cart!`))
    .catch(err => alert(err.message));
}

