document.addEventListener("DOMContentLoaded", async () => {
  setupHeader();
  if (!requireLogin()) return;

  const tbody = document.querySelector(".tbody");
  let products = [];

  async function loadProducts() {
    try {
      products = await apiRequest("/api/products/my");
      renderProducts();
    } catch (error) {
      alert(error.message);
    }
  }

  function renderProducts() {
    tbody.innerHTML = products
      .map(
        (product) => `
        <tr>
          <td>${product.id}</td>
          <td>${escapeHtml(product.brand)}</td>
          <td>${escapeHtml(product.model)}</td>
          <td>${escapeHtml(product.category)}</td>
          <td><img src="${escapeHtml(product.imageUrl || PLACEHOLDER_IMG)}" alt="Product Image" width="50"></td>
          <td>${formatPrice(product.price)}</td>
          <td>${product.rating ?? 0}</td>
          <td>
            <button class="btn btn-warning btn-sm edit-btn" data-id="${product.id}">Edit</button>
            <button class="btn btn-danger btn-sm delete-btn" data-id="${product.id}">Delete</button>
          </td>
        </tr>`
      )
      .join("");
  }

  tbody.addEventListener("click", async (event) => {
    const editBtn = event.target.closest(".edit-btn");
    const deleteBtn = event.target.closest(".delete-btn");

    if (editBtn) {
      window.location.href = "./newproduct.html?id=" + editBtn.dataset.id;
    }

    if (deleteBtn) {
      if (!confirm("Delete this product?")) return;
      try {
        await apiRequest("/api/products/" + deleteBtn.dataset.id, { method: "DELETE" });
        loadProducts();
      } catch (error) {
        alert(error.status === 403 ? "Удалять товары могут только SELLER и ADMIN" : error.message);
      }
    }
  });

  loadProducts();
});
