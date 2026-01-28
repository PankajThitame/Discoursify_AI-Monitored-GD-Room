import CONFIG from "../config";

export async function createSessionBackend(sessionData) {
  const token = localStorage.getItem("discoursify_jwt");

  const res = await fetch(`${CONFIG.API_BASE}/meetings`, {
    method: "POST",
    headers: {
      "Authorization": `Bearer ${token}`,
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      title: sessionData.title,
      topic: sessionData.topic,
      description: sessionData.description,
      maxParticipants: 10,
      privacy: "PUBLIC"
    })
  });

  if (!res.ok) {
    throw new Error("Backend session creation failed");
  }

  return res.json(); 
  // Expected: { roomId: "DISC-ROOM-123" }
}
