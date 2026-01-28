import CONFIG from "../config";

function authHeader() {
  return {
    "Authorization": `Bearer ${localStorage.getItem("discoursify_jwt")}`,
    "Content-Type": "application/json"
  };
}

export async function createSession(payload) {
  const res = await fetch(`${CONFIG.API_BASE}/meetings`, {
    method: "POST",
    headers: authHeader(),
    body: JSON.stringify(payload)
  });

  if (!res.ok) throw new Error("Session create failed");
  return res.json();
}

export async function joinSession(id) {
  const res = await fetch(`${CONFIG.API_BASE}/meetings/${id}/join`, {
    method: "POST",
    headers: authHeader()
  });

  if (!res.ok) throw new Error("Join failed");
}
