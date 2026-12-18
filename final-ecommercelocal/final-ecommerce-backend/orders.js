async function renderOrders() {
  const ordersContainer = document.getElementById("orders-container");

  if (!requireLogin()) return;

  let orders;
  try {
    orders = await apiRequest("/api/orders/my");
  } catch (error) {
    ordersContainer.innerHTML = `<p class="text-danger">${escapeHtml(error.message)}</p>`;
    return;
  }

  if (orders.length === 0) {
    ordersContainer.innerHTML = "<p>No orders placed yet.</p>";
    return;
  }

  ordersContainer.innerHTML = "";

  orders
    .slice()
    .sort((a, b) => b.id - a.id)
    .forEach((order) => {
      const orderDiv = document.createElement("div");
      orderDiv.classList.add("order", "mb-4", "p-3", "border", "rounded", "position-relative");

      const date = order.createdAt ? new Date(order.createdAt).toLocaleString() : "";

      let orderHTML = `
        <h4>Order ID: ${order.id}</h4>
        <p><strong>Date:</strong> ${escapeHtml(date)} &nbsp; <strong>Status:</strong> ${escapeHtml(order.status)}</p>
        <table class="table table-striped">
          <thead>
            <tr>
              <th scope="col">Image</th>
              <th scope="col">Product Name</th>
              <th scope="col">Quantity</th>
              <th scope="col">Price</th>
            </tr>
          </thead>
          <tbody>
      `;

      order.items.forEach((item) => {
        const totalItemPrice = (Number(item.price) || 0) * item.quantity;
        orderHTML += `
          <tr>
            <td><img src="${escapeHtml(item.imageUrl || PLACEHOLDER_IMG)}" alt="${escapeHtml(item.model)}" style="max-width: 60px;"></td>
            <td>${escapeHtml(item.brand)} ${escapeHtml(item.model)}</td>
            <td>${item.quantity}</td>
            <td>$${formatPrice(totalItemPrice)}</td>
          </tr>
        `;
      });

      orderHTML += `
          </tbody>
        </table>

        <div class="text-end mt-3">
          <strong>Total: $${formatPrice(order.totalPrice)}</strong>
        </div>
      `;

      orderDiv.innerHTML = orderHTML;
      ordersContainer.appendChild(orderDiv);
    });
}

document.addEventListener("DOMContentLoaded", () => {
  setupHeader();
  renderOrders();
});
