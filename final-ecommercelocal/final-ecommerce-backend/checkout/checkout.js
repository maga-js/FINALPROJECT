document.addEventListener("DOMContentLoaded", async () => {
  setupHeader();
  if (!requireLogin()) return;

  const subtotalElement = document.querySelector(".subtotal");
  const totalElement = document.querySelector(".total");
  const form = document.querySelector("form.needs-validation");

  try {
    const cart = await apiRequest("/api/cart");
    if (cart.items.length === 0) {
      alert("Корзина пуста");
      window.location.href = "../cart/cart.html";
      return;
    }
    subtotalElement.innerText = `$${formatPrice(cart.totalPrice)}`;
    totalElement.innerText = `$${formatPrice(cart.totalPrice)}`;
  } catch (error) {
    alert(error.message);
    return;
  }

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    form.classList.add("was-validated");
    if (!form.checkValidity()) return;

    const field = (name) => form.elements[name].value.trim();

    try {
      await apiRequest("/api/orders", {
        method: "POST",
        body: {
          name: field("name"),
          surname: field("surname"),
          email: field("email"),
          phone: field("tel"),
          country: field("state"),
          city: field("city"),
          address: field("address"),
          zipCode: field("zip"),
        },
      });
      alert("✅ Ваш заказ принят!");
      window.location.href = "../orders.html";
    } catch (error) {
      alert(error.message);
    }
  });
});
