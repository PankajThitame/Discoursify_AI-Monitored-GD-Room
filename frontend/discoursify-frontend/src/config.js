const CONFIG = {
  API_BASE: import.meta.env.VITE_API_BASE || "http://localhost:8080/api",
  WS_BASE: import.meta.env.VITE_WS_BASE || "ws://localhost:8080/ws"
};

export default CONFIG;
