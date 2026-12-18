document.addEventListener("DOMContentLoaded", async () => {
  setupHeader();
  if (!requireLogin()) return;

  const form = document.querySelector(".form");
  const imageInput = document.querySelector(".imageInput");
  const imagePreview = document.querySelector(".imageInForm");
  const categoryInput = document.querySelector(".categoryInput");

  const productId = new URLSearchParams(window.location.search).get("id");
  let categories = [];

  try {
    categories = await apiRequest("/api/categories");
    const datalist = document.createElement("datalist");
    datalist.id = "categoryOptions";
    datalist.innerHTML = categories.map((c) => `<option value="${escapeHtml(c.name)}"></option>`).join("");
    categoryInput.setAttribute("list", "categoryOptions");
    categoryInput.insertAdjacentElement("afterend", datalist);
  } catch (error) {
    console.error(error);
  }

  if (productId) {
    imageInput.required = false;
    try {
      const product = await apiRequest("/api/products/" + encodeURIComponent(productId));
      document.querySelector(".brandInput").value = product.brand;
      document.querySelector(".modelInput").value = product.model;
      categoryInput.value = product.category;
      document.querySelector(".descriptionInput").value = product.description;
      document.querySelector(".priceInput").value = product.price;
      document.querySelector(".amountInput").value = product.amount;
      document.querySelector(".rateInput").value = product.rating ?? "";
      if (product.imageUrl) imagePreview.src = product.imageUrl;
    } catch (error) {
      alert(error.message);
      window.location.href = "userproducts.html";
      return;
    }
  }

  imageInput.addEventListener("change", () => {
    const file = imageInput.files[0];
    if (file) imagePreview.src = URL.createObjectURL(file);
  });

  form.addEventListener("submit", async (event) => {
    event.preventDefault();

    if (!form.checkValidity()) {
      form.classList.add("was-validated");
      return;
    }

    const categoryName = categoryInput.value.trim().toLowerCase();
    const category = categories.find((c) => c.name.toLowerCase() === categoryName);
    if (!category) {
      alert("Категория не найдена. Доступные: " + categories.map((c) => c.name).join(", "));
      return;
    }

    const body = {
      brand: document.querySelector(".brandInput").value.trim(),
      model: document.querySelector(".modelInput").value.trim(),
      description: document.querySelector(".descriptionInput").value.trim(),
      price: Number(document.querySelector(".priceInput").value),
      amount: Number(document.querySelector(".amountInput").value),
      rating: Number(document.querySelector(".rateInput").value),
      categoryId: category.id,
    };

    try {
      const saved = productId
        ? await apiRequest("/api/products/" + productId, { method: "PUT", body })
        : await apiRequest("/api/products", { method: "POST", body });

      const file = imageInput.files[0];
      if (file) {
        const formData = new FormData();
        formData.append("file", file);
        await apiRequest(`/api/products/${saved.id}/image`, { method: "POST", body: formData });
      }

      alert("Product saved successfully!");
      window.location.href = "userproducts.html";
    } catch (error) {
      alert(error.status === 403 ? "Добавлять и менять товары могут только пользователи с ролью SELLER или ADMIN" : error.message);
    }
  });
});
