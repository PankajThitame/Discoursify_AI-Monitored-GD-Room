import React, { useEffect, useRef, useState, useCallback } from "react";
import { Send, Sparkles, FileText } from "lucide-react";
import DeviceCheck from "./DeviceCheck";
import { RoomSocket } from "../realtime/socketClient";
import { PeerManager } from "../realtime/webrtcPeer";

const MeetingPage = ({
  sessionDetails,
  pinnedUser,
  setPinnedUser,
  setCurrentView,
  callGeminiAPI
}) => {
  // ---------------- STATE ----------------
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState("");
  const [showAICoach, setShowAICoach] = useState(false);
  const [aiQuery, setAiQuery] = useState("");
  const [aiResponse, setAiResponse] = useState(null);
  const [isAiThinking, setIsAiThinking] = useState(false);

  const [ready, setReady] = useState(false);
  const [remoteStreams, setRemoteStreams] = useState({});

  // ---------------- REFS ----------------
  const localStreamRef = useRef(null);
  const localVideoRef = useRef(null);
  const socketRef = useRef(null);
  const peerManagerRef = useRef(null);
  const isInitializedRef = useRef(false);

  // ---------------- AUTH / SESSION ----------------
  const userId = String(localStorage.getItem("discoursify_user_id") || "");
  const token = localStorage.getItem("discoursify_jwt");
  const roomId = sessionDetails?.roomId;

  // ---------------- UTILS ----------------
  function shouldCreateOffer(localId, remoteId) {
    return String(localId) < String(remoteId);
  }

  // ---------------- CHAT ----------------
  const sendMessage = (e) => {
    e.preventDefault();
    if (!newMessage.trim()) return;

    socketRef.current?.send("CHAT", {
      user: userId,
      message: newMessage
    });

    setNewMessage("");
  };

  // ---------------- AI ----------------
  const handleAskAICoach = async (e) => {
    e.preventDefault();
    if (!aiQuery.trim()) return;

    setIsAiThinking(true);
    const prompt = `You are an expert debate coach. Topic: "${sessionDetails?.title}". Question: "${aiQuery}". Answer in max 40 words.`;
    const result = await callGeminiAPI(prompt);

    setAiResponse(result);
    setIsAiThinking(false);
  };

  const handleSummarizeChat = async () => {
    setIsAiThinking(true);

    const chat = messages.map((m) => `${m.user}: ${m.text}`).join("\n");
    const prompt = `Summarize the following discussion into 2 bullet points (max 30 words):\n${chat}`;
    const result = await callGeminiAPI(prompt);

    setAiResponse(result);
    setIsAiThinking(false);
  };

  // ---------------- MEDIA ----------------
  async function startLocalMedia() {
    if (localStreamRef.current) return localStreamRef.current;

    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: true,
        audio: true
      });

      localStreamRef.current = stream;

      if (localVideoRef.current) {
        localVideoRef.current.srcObject = stream;
      }

      return stream;
    } catch (error) {
      console.error("Failed to get user media:", error);
      throw error;
    }
  }

  // ---------------- SIGNAL HANDLER (Memoized to prevent stale closures) ----------------
  const handleSocketMessage = useCallback((msg) => {
    console.log("WS IN:", msg);

    // Handle both nested { type, payload } and flat messages
    let type, payload;
    if (msg.type && msg.payload !== undefined) {
      type = msg.type;
      payload = msg.payload;
    } else {
      // Fallback for flat messages (shouldn't happen, but defensive)
      type = msg.type || msg.event;
      payload = msg;
    }

    // Safety check: ensure peer manager is initialized
    if (!peerManagerRef.current && type !== "CHAT") {
      console.warn("⚠️ Received signal before peer manager initialized:", type);
      return;
    }

    switch (type) {
      case "USER_JOINED": {
        const remoteId = String(payload?.userId || payload?.user);
        if (!remoteId || remoteId === userId) break;

        // Deterministic offer creation
        if (shouldCreateOffer(userId, remoteId)) {
          console.log("🎯 Creating OFFER for", remoteId);
          peerManagerRef.current?.createOffer(remoteId).catch((err) => {
            console.error("Failed to create offer:", err);
          });
        } else {
          console.log("⏳ Waiting for OFFER from", remoteId);
        }
        break;
      }

      case "OFFER": {
        const remoteId = String(payload?.userId || payload?.user);
        if (!remoteId || !payload?.sdp) {
          console.warn("Invalid OFFER message:", payload);
          break;
        }
        console.log("📥 Handling OFFER from", remoteId);
        peerManagerRef.current?.handleOffer(payload).catch((err) => {
          console.error("Failed to handle offer:", err);
        });
        break;
      }

      case "ANSWER": {
        const remoteId = String(payload?.userId || payload?.user);
        if (!remoteId || !payload?.sdp) {
          console.warn("Invalid ANSWER message:", payload);
          break;
        }
        console.log("📥 Handling ANSWER from", remoteId);
        peerManagerRef.current?.handleAnswer(payload).catch((err) => {
          console.error("Failed to handle answer:", err);
        });
        break;
      }

      case "ICE": {
        const remoteId = String(payload?.userId || payload?.user);
        if (!remoteId || !payload?.candidate) {
          console.warn("Invalid ICE message:", payload);
          break;
        }
        peerManagerRef.current?.handleIce(payload).catch((err) => {
          console.error("Failed to handle ICE:", err);
        });
        break;
      }

      case "CHAT": {
        if (payload?.user && payload?.message) {
          setMessages((m) => [...m, { user: payload.user, text: payload.message }]);
        }
        break;
      }

      default:
        console.log("Unknown message type:", type);
        break;
    }
  }, [userId]);

  // ---------------- BOOTSTRAP ----------------
  useEffect(() => {
    if (!ready || !roomId || !token || !userId) return;
    if (isInitializedRef.current) return; // Prevent double initialization

    let active = true;
    isInitializedRef.current = true;

    async function boot() {
      try {
        // 1️⃣ Start camera/mic FIRST
        console.log("🎥 Starting local media...");
        const stream = await startLocalMedia();
        if (!active || !stream) {
          console.warn("Media initialization cancelled or failed");
          return;
        }

        // 2️⃣ Create Peer Manager (WITH STREAM) BEFORE WebSocket
        console.log("🔧 Creating PeerManager...");
        const peerManager = new PeerManager({
          localStream: stream,
          userId,
          sendSignal: (type, payload) => {
            if (socketRef.current?.ws?.readyState === WebSocket.OPEN) {
              socketRef.current.send(type, payload);
            } else {
              console.warn("⚠️ Cannot send signal, socket not open:", type);
            }
          },
          onRemoteStream: (remoteId, stream) => {
            if (active) {
              setRemoteStreams((prev) => ({
                ...prev,
                [remoteId]: stream
              }));
            }
          }
        });

        peerManagerRef.current = peerManager;

        // 3️⃣ Connect WebSocket AFTER PeerManager exists
        console.log("🔌 Connecting WebSocket...");
        const socket = new RoomSocket(roomId, token, userId);
        socket.connect(handleSocketMessage);
        socketRef.current = socket;

        // Debug access
        if (typeof window !== "undefined") {
          window.roomSocket = socket;
          window.peerManager = peerManager;
        }

        console.log("✅ Meeting initialized");
      } catch (error) {
        console.error("❌ Failed to initialize meeting:", error);
        isInitializedRef.current = false;
        active = false;
      }
    }

    boot();

    return () => {
      active = false;
      isInitializedRef.current = false;

      console.log("🧹 Cleaning up meeting...");

      // Stop local stream tracks
      if (localStreamRef.current) {
        localStreamRef.current.getTracks().forEach((track) => track.stop());
        localStreamRef.current = null;
      }

      // Close socket
      if (socketRef.current) {
        socketRef.current.close();
        socketRef.current = null;
      }

      // Close peer manager
      if (peerManagerRef.current) {
        peerManagerRef.current.close();
        peerManagerRef.current = null;
      }

      // Clear debug refs
      if (typeof window !== "undefined") {
        window.roomSocket = null;
        window.peerManager = null;
      }
    };
  }, [ready, roomId, token, userId, handleSocketMessage]);

  // ---------------- DEVICE CHECK ----------------
  if (!ready) {
    return (
      <DeviceCheck
        onJoin={() => {
          setReady(true);
        }}
      />
    );
  }

  // ---------------- UI ----------------
  return (
    <div className="container-fluid py-3 position-relative">
      <div className="d-flex justify-content-between mb-3">
        <h4>{sessionDetails?.title || "Live Discussion"}</h4>
        <button
          className="btn btn-danger btn-sm"
          onClick={() => setCurrentView("dashboard")}
        >
          Leave Meeting
        </button>
      </div>

      <div className="row g-3">
        {/* Local Video */}
        <div className="col-lg-3">
          <h6>You</h6>
          <video
            ref={localVideoRef}
            autoPlay
            muted
            playsInline
            className="w-100 rounded"
          />
        </div>

        {/* Remote Grid */}
        <div className="col-lg-6">
          <div className="row g-2">
            {Object.entries(remoteStreams).map(([id, stream]) => (
              <div key={id} className="col-6">
                <video
                  autoPlay
                  playsInline
                  ref={(el) => {
                    if (el) el.srcObject = stream;
                  }}
                  className="w-100 rounded"
                />
                <small className="text-muted">User {id}</small>
              </div>
            ))}
          </div>
        </div>

        {/* AI Panel */}
        <div className="col-lg-3">
          <button
            className={`btn w-100 mb-2 ${
              showAICoach ? "btn-warning" : "btn-outline-secondary"
            }`}
            onClick={() => setShowAICoach(!showAICoach)}
          >
            <Sparkles /> AI Coach
          </button>

          {showAICoach && (
            <div className="border p-2 rounded">
              <div className="small bg-light p-2 mb-2">
                {isAiThinking ? "Thinking..." : aiResponse || "Ask something"}
              </div>

              <button
                className="btn btn-outline-secondary btn-sm w-100 mb-2"
                onClick={handleSummarizeChat}
              >
                <FileText size={12} /> Summarize
              </button>

              <form onSubmit={handleAskAICoach}>
                <div className="input-group input-group-sm">
                  <input
                    className="form-control"
                    value={aiQuery}
                    onChange={(e) => setAiQuery(e.target.value)}
                    placeholder="Ask a question"
                  />
                  <button className="btn btn-primary" type="submit">
                    <Send size={12} />
                  </button>
                </div>
              </form>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default MeetingPage;
