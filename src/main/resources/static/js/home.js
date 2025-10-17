let currentPage = 0;
let totalPages = 1;

document.addEventListener('DOMContentLoaded', () => loadBooks(currentPage));

async function loadBooks(page, params = '') {
  try {
    const response = await fetch(`/books?page=${page}&${params}`);
    if (!response.ok) throw new Error(i18n.errorLoad);

    const data = await response.json();
    const books = data.content;
    totalPages = data.totalPages;
    currentPage = data.number;

    const list = document.getElementById('book-list');
    list.innerHTML = '';

    if (!books || books.length === 0) {
      list.innerHTML = `<p>${i18n.noBooks}</p>`;
      renderPagination();
      return;
    }

    books.forEach(book => {
      const div = document.createElement('div');
      div.classList.add('book');
      div.innerHTML = `
        <h3>${book.name}</h3>
        <p><b>${i18n.author}:</b> ${book.author}</p>
        <p><b>${i18n.genre}:</b> ${book.genre}</p>
        <p><b>${i18n.language}:</b> ${book.language}</p>
        <p><b>${i18n.ageGroup}:</b> ${book.ageGroup}</p>
        <p><b>${i18n.price}:</b> $${book.price}</p>
        <button onclick="viewDetails('${book.id}')">${i18n.details}</button>
        <button onclick="addToCart('${book.id}')">${i18n.buy}</button>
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
  prev.textContent = i18n.prev;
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

  const next = document.createElement('button');
  next.textContent = i18n.next;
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
      if (!r.ok) throw new Error(i18n.failedToAdd);
      return r.json();
    })
    .then(data => alert(`${i18n.addedToCart.replace('{book}', data.book.name)}`))
    .catch(err => alert(err.message));
}
