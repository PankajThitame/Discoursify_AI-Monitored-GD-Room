import CONFIG from "../config";

export async function registerUser({ name, email, password }) {
  const res = await fetch(`${CONFIG.API_BASE}/auth/register`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      name,
      email,
      password,
      role: "USER"
    })
  });

  if (!res.ok) {
    const err = await res.text();
    throw new Error(err || "Registration failed");
  }

  return res.json();
}

export async function loginUser({ email, password }) {
  const res = await fetch(`${CONFIG.API_BASE}/auth/login`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ email, password })
  });

  if (!res.ok) {
    const err = await res.text();
    throw new Error(err || "Login failed");
  }

  return res.json();
}
