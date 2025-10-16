let currentPage = 0;
let totalPages = 1;

document.addEventListener('DOMContentLoaded', () => loadBooks(currentPage));

async function loadBooks(page, params = '') {
  try {
    const response = await fetch(`/books?page=${page}&${params}`);
    if (!response.ok) throw new Error('Failed to load books');

    const data = await response.json();
    const books = data.content;
    totalPages = data.totalPages;
    currentPage = data.number;

    const list = document.getElementById('book-list');
    list.innerHTML = '';

    if (!books || books.length === 0) {
      list.innerHTML = '<p>No books found</p>';
      renderPagination();
      return;
    }

    books.forEach(book => {
      const div = document.createElement('div');
      div.classList.add('book');
      div.innerHTML = `
        <h3>${book.name}</h3>
        <p><b>Author:</b> ${book.author}</p>
        <p><b>Genre:</b> ${book.genre}</p>
        <p><b>Language:</b> ${book.language}</p>
        <p><b>Age Group:</b> ${book.ageGroup}</p>
        <p><b>Price:</b> $${book.price}</p>
        <button onclick="viewDetails('${book.id}')">Details</button>
        <button onclick="addToCart('${book.id}')">Buy</button>
        <hr>
      `;
      list.appendChild(div);
    });

    renderPagination(params);
  } catch (err) {
    document.getElementById('book-list').innerHTML = `<p style="color:red">${err.message}</p>`;
  }
}

function renderPagination(params = '') {
  const container = document.getElementById('pagination');
  container.innerHTML = '';

  const prev = document.createElement('button');
  prev.textContent = 'Prev';
  prev.disabled = currentPage === 0;
  prev.onclick = () => loadBooks(currentPage - 1, params);
  container.appendChild(prev);

  const start = Math.max(0, currentPage - 2);
  const end = Math.min(totalPages - 1, currentPage + 2);

  for (let i = start; i <= end; i++) {
    const btn = document.createElement('button');
    btn.textContent = i + 1;
    if (i === currentPage) btn.disabled = true;
    btn.onclick = () => loadBooks(i, params);
    container.appendChild(btn);
  }

  if (end < totalPages - 1) {
    const dots = document.createElement('span');
    dots.textContent = '...';
    container.appendChild(dots);

    const last = document.createElement('button');
    last.textContent = totalPages;
    last.onclick = () => loadBooks(totalPages - 1, params);
    container.appendChild(last);
  }

  const next = document.createElement('button');
  next.textContent = 'Next';
  next.disabled = currentPage >= totalPages - 1;
  next.onclick = () => loadBooks(currentPage + 1, params);
  container.appendChild(next);
}

function applyFilters() {
  const search = document.getElementById('search').value;
  const minPrice = document.getElementById('minPrice').value;
  const maxPrice = document.getElementById('maxPrice').value;

  const genres = Array.from(document.querySelectorAll('input[name="genre"]:checked')).map(e => e.value);
  const ageGroups = Array.from(document.querySelectorAll('input[name="ageGroup"]:checked')).map(e => e.value);
  const languages = Array.from(document.querySelectorAll('input[name="language"]:checked')).map(e => e.value);

  const params = new URLSearchParams();
  if (search) params.append('search', search);
  genres.forEach(g => params.append('genres', g));
  ageGroups.forEach(a => params.append('ageGroups', a));
  languages.forEach(l => params.append('languages', l));
  if (minPrice) params.append('minPrice', minPrice);
  if (maxPrice) params.append('maxPrice', maxPrice);

  loadBooks(0, params.toString());
}

function viewDetails(id) {
  window.location.href = `/books/view/${id}`;
}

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
