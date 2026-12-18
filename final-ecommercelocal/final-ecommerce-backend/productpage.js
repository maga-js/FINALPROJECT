document.addEventListener("DOMContentLoaded", async () => {
  setupHeader();

  const productId = new URLSearchParams(window.location.search).get("id");

  try {
    const product = await apiRequest("/api/products/" + encodeURIComponent(productId));

    document.getElementById("product-image").src = product.imageUrl || PLACEHOLDER_IMG;
    document.getElementById("product-title").textContent = `${product.brand} ${product.model}`;
    document.getElementById("product-price").textContent = `$${formatPrice(product.price)}`;
    document.getElementById("product-rating").textContent = starsText(ratingToStars(product.rating));
    document.getElementById("product-description").textContent = product.description;

    document.getElementById("add-to-cart").addEventListener("click", () => {
      addToCart(product.id, 1);
    });
  } catch (error) {
    document.body.innerHTML = "<h2 class='text-center text-danger'>Product not found</h2>";
  }
});
