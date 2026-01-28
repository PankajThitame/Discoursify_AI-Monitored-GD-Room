export const ICE = {
  iceServers: [
    { urls: "stun:stun.l.google.com:19302" },
    {
      urls: "turn:localhost:3478",
      username: "discoursify",
      credential: "turnpass"
    }
  ]
};
