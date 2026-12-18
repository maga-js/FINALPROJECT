async function createAccount(event) {
  event.preventDefault();

  const name = document.getElementById("name").value.trim();
  const surname = document.getElementById("surname").value.trim();
  const email = document.getElementById("email").value.trim();
  const username = document.getElementById("username").value.trim();
  const password = document.getElementById("password").value;

  try {
    await apiRequest("/api/auth/register", {
      method: "POST",
      body: { name, surname, email, username, password },
    });
    alert("Аккаунт успешно создан!");
    window.location.href = "../login/login.html";
  } catch (error) {
    alert(error.message);
  }
}
