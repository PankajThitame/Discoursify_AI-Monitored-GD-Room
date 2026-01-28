import CONFIG from "../config";

export class RoomSocket {
  constructor(roomId, token, userId) {
    this.roomId = roomId;
    this.token = token;
    this.userId = String(userId); // Ensure userId is always a string

    this.ws = null;
    this.onMessage = null;
    this.reconnectAttempts = 0;
    this.heartbeatInterval = null;
  }

  connect(onMessage) {
    this.onMessage = onMessage;

    const url = `${CONFIG.WS_BASE}?roomId=${this.roomId}&token=${this.token}`;
    this.ws = new WebSocket(url);

    this.ws.onopen = () => {
      console.log("🔌 WS Connected");
      this.reconnectAttempts = 0;

      // Mandatory JOIN handshake (FLAT JSON, NOT NESTED)
      this.send("JOIN", {
        roomId: this.roomId,
        userId: this.userId
      });

      this.startHeartbeat();
    };

    this.ws.onmessage = (e) => {
      try {
        const msg = JSON.parse(e.data);
        this.onMessage?.(msg);
      } catch {
        console.warn("⚠️ Invalid WS message", e.data);
      }
    };

    this.ws.onclose = (e) => {
      console.warn("🔴 WS Disconnected", e.code, e.reason);
      this.stopHeartbeat();
      this.tryReconnect();
    };

    this.ws.onerror = (e) => {
      console.error("❌ WS Error", e);
      this.ws?.close();
    };
  }

  // Sends nested { type, payload } format as expected by backend
  send(type, payload = {}) {
    if (this.ws?.readyState === WebSocket.OPEN) {
      this.ws.send(
        JSON.stringify({
          type,
          payload
        })
      );
    } else {
      console.warn("⚠️ Cannot send message, socket not open:", type);
    }
  }


  startHeartbeat() {
    this.heartbeatInterval = setInterval(() => {
      this.send("PING");
    }, 15000);
  }

  stopHeartbeat() {
    clearInterval(this.heartbeatInterval);
    this.heartbeatInterval = null;
  }

  tryReconnect() {
    if (this.reconnectAttempts >= 5) return;

    setTimeout(() => {
      this.reconnectAttempts++;
      this.connect(this.onMessage);
    }, 1000 * this.reconnectAttempts);
  }

  close() {
    this.stopHeartbeat();
    this.ws?.close();
  }
}
