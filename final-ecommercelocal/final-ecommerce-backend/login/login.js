async function login(event) {
  event.preventDefault();

  const username = document.getElementById("username").value.trim();
  const password = document.getElementById("password").value;

  try {
    const data = await apiRequest("/api/auth/login", {
      method: "POST",
      body: { username, password },
    });
    saveSession(data);
    alert("Вы успешно вошли!");
    window.location.href = "../home/home.html";
  } catch (error) {
    if (error.status === 401) {
      alert("Неверный логин или пароль!");
    } else {
      alert(error.message);
    }
  }
}
