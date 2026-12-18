document.addEventListener("DOMContentLoaded", async () => {
  setupHeader();
  if (!requireLogin()) return;

  const cartList = document.querySelector(".list");
  const subtotalElement = document.querySelector(".subtotalElement");
  const totalElement = document.querySelector(".totalElement");
  let cart = null;

  async function loadCart() {
    try {
      cart = await apiRequest("/api/cart");
      renderCart();
    } catch (error) {
      alert(error.message);
      if (error.status === 401) goToLogin();
    }
  }

  function renderCart() {
    cartList.innerHTML = "";

    cart.items.forEach((item) => {
      const row = document.createElement("tr");
      row.innerHTML = `
        <td><img width="70px" src="${escapeHtml(item.imageUrl || PLACEHOLDER_IMG)}" alt=""> <span>${escapeHtml(item.brand)} ${escapeHtml(item.model)}</span></td>
        <td class="price">${formatPrice(item.price)}$</td>
        <td><input class="form-control quantity" min="1" style="width: 60px;" type="number" value="${item.quantity}" data-id="${item.id}"></td>
        <td class="subtotal">${formatPrice(item.subtotal)}$</td>
        <td><button class="btn btn-danger btn-sm remove-item" data-id="${item.id}">Remove</button></td>
      `;
      cartList.appendChild(row);
    });

    subtotalElement.innerText = `$${formatPrice(cart.totalPrice)}`;
    totalElement.innerText = `$${formatPrice(cart.totalPrice)}`;
  }

  cartList.addEventListener("change", async (event) => {
    if (!event.target.classList.contains("quantity")) return;
    let quantity = parseInt(event.target.value);
    if (isNaN(quantity) || quantity < 1) quantity = 1;
    try {
      cart = await apiRequest("/api/cart/items/" + event.target.dataset.id, {
        method: "PUT",
        body: { quantity },
      });
      renderCart();
    } catch (error) {
      alert(error.message);
      loadCart();
    }
  });

  cartList.addEventListener("click", async (event) => {
    const button = event.target.closest(".remove-item");
    if (!button) return;
    try {
      cart = await apiRequest("/api/cart/items/" + button.dataset.id, { method: "DELETE" });
      renderCart();
    } catch (error) {
      alert(error.message);
    }
  });

  document.querySelector(".checkoutBtn").addEventListener("click", () => {
    if (!cart || cart.items.length === 0) {
      alert("Корзина пуста");
      return;
    }
    window.location.href = "../checkout/checkout.html";
  });

  loadCart();
});
