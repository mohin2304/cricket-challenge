// Talks to my Spring Boot API. Same address as the page, so the login cookie is sent automatically.

// Task 17: log in (S1)
async function login() {
    // 1. read what the user typed
    const username = document.getElementById("username").value;
    const password = document.getElementById("password").value;

    // 2. send it to my API, just like Postman did
    const response = await fetch("/api/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username: username, password: password })
    });

    // 3. right password (200): swap screens. Wrong (401): show the server's message in red
    if (response.ok) {
        document.getElementById("login-screen").classList.add("hidden");
        document.getElementById("match-screen").classList.remove("hidden");
        document.getElementById("who").textContent = username;
        document.body.classList.remove("login-mode");   // swap the photo for the green outfield
    } else {
        const message = document.getElementById("login-message");
        message.textContent = await response.text();
        message.className = "error";
    }
}
