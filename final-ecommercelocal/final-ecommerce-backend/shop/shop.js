document.addEventListener("DOMContentLoaded", async () => {
  setupHeader();

  const searchInput = document.getElementById("searchInput");
  const productsContainer = document.getElementById("products-container");
  const categoryList = document.querySelector(".list-group");
  const ratings = document.querySelectorAll(".rating-filter");

  const sortDropdown = document.createElement("select");
  sortDropdown.innerHTML = `
      <option value="">Sort by</option>
      <option value="low">Price: Low to High</option>
      <option value="high">Price: High to Low</option>
      <option value="rate">Rating: High to Low</option>
  `;
  sortDropdown.classList.add("form-select", "mt-3");
  categoryList.insertAdjacentElement("afterend", sortDropdown);

  let categories = [];
  let products = [];
  let activeCategoryId = "";
  let searchTimer = null;

  productsContainer.innerHTML = "<p class='text-muted'>Loading...</p>";

  try {
    categories = await apiRequest("/api/categories");
    categoryList.innerHTML = '<li class="list-group-item active">All</li>';
    categories.forEach((category) => {
      const item = document.createElement("li");
      item.className = "list-group-item";
      item.dataset.id = category.id;
      item.textContent = category.name;
      categoryList.appendChild(item);
    });
  } catch (error) {
    console.error(error);
  }

  const categoryItems = categoryList.querySelectorAll(".list-group-item");
  categoryItems.forEach((item) => {
    item.addEventListener("click", () => {
      categoryItems.forEach((i) => i.classList.remove("active"));
      item.classList.add("active");
      activeCategoryId = item.dataset.id || "";
      if (!activeCategoryId) sortDropdown.value = "";
      loadProducts();
    });
  });

  async function loadProducts() {
    const params = new URLSearchParams({ page: 0, size: 100 });
    const search = searchInput.value.trim();
    if (search) params.set("search", search);
    if (activeCategoryId) params.set("categoryId", activeCategoryId);

    if (sortDropdown.value === "low") {
      params.set("sortBy", "price");
      params.set("direction", "asc");
    } else if (sortDropdown.value === "high") {
      params.set("sortBy", "price");
      params.set("direction", "desc");
    } else if (sortDropdown.value === "rate") {
      params.set("sortBy", "rating");
      params.set("direction", "desc");
    }

    try {
      const result = await apiRequest("/api/products/filter?" + params.toString());
      products = result.content;
      renderProducts();
    } catch (error) {
      productsContainer.innerHTML = `<p class='text-danger'>${escapeHtml(error.message)}</p>`;
    }
  }

  function renderProducts() {
    const activeRating = document.querySelector(".rating-filter.active")?.dataset.rating || "";
    const visible = products.filter(
      (product) => activeRating === "" || String(ratingToStars(product.rating)) === activeRating
    );

    if (visible.length === 0) {
      productsContainer.innerHTML = "<p class='text-muted'>No products found.</p>";
      return;
    }

    productsContainer.innerHTML = visible
      .map((product) => {
        const stars = ratingToStars(product.rating);
        return `
        <div class="col-md-3 product mb-3" data-category="${escapeHtml(product.category)}" data-rating="${stars}">
          <div class="card">
            <a href="../productpage.html?id=${product.id}">
              <img src="${escapeHtml(product.imageUrl || PLACEHOLDER_IMG)}" class="card-img-top" alt="${escapeHtml(product.model)}">
            </a>
            <div class="card-body">
              <h5 class="card-title">${escapeHtml(product.brand)} ${escapeHtml(product.model)}</h5>
              <p class="card-text">${formatPrice(product.price)}$</p>
              <p class="rating">
                <span class="stars" style="color: gold;">${starsText(stars)}</span>
                <span class="rating-value">(${product.rating ?? 0})</span>
              </p>
              <button class="btn btn-dark add-to-cart-btn" data-id="${product.id}">Add to cart</button>
            </div>
          </div>
        </div>`;
      })
      .join("");
  }

  productsContainer.addEventListener("click", (event) => {
    const button = event.target.closest(".add-to-cart-btn");
    if (button) addToCart(button.dataset.id, 1);
  });

  searchInput.addEventListener("input", () => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(loadProducts, 300);
  });

  sortDropdown.addEventListener("change", loadProducts);

  ratings.forEach((rating) => {
    rating.addEventListener("click", function () {
      const wasActive = this.classList.contains("active");
      ratings.forEach((item) => {
        item.classList.remove("active");
        item.style.color = "";
        item.style.backgroundColor = "";
      });
      if (!wasActive) {
        this.classList.add("active");
        this.style.color = "gold";
        this.style.backgroundColor = "black";
      }
      renderProducts();
    });
  });

  loadProducts();
});
