import { useEffect, useState } from "react";
import Navbar from "./components/Navbar";
import LoginModal from "./components/LoginModal";
import Footer from "./components/Footer";
import LandingPage from "./components/LandingPage";
import Dashboard from "./components/Dashboard";
import CreateSession from "./components/CreateSession";
import MeetingPage from "./components/MeetingPage";

// Simple room ID generator
function generateRoomId() {
  return Math.random().toString(36).substring(2, 10).toUpperCase();
}

export default function App() {
  const [currentView, setCurrentView] = useState("landing");
  const [showLoginModal, setShowLoginModal] = useState(false);
  const [user, setUser] = useState(null);

  const [sessionDetails, setSessionDetails] = useState(null);
  const [pinnedUser, setPinnedUser] = useState(null);

  // ---------------- AI ----------------
  const callGeminiAPI = async (prompt) => {
    try {
      const apiKey = import.meta.env.VITE_GEMINI_API_KEY;

      if (!apiKey || apiKey === "YOUR_GEMINI_API_KEY_HERE") {
        alert("Please set VITE_GEMINI_API_KEY in your frontend .env file");
        return "API key missing";
      }

      const response = await fetch(
        `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=${apiKey}`,
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            contents: [{ parts: [{ text: prompt }] }]
          })
        }
      );

      const data = await response.json();
      return (
        data.candidates?.[0]?.content?.parts?.[0]?.text ||
        "No response from AI"
      );
    } catch (error) {
      console.error("AI API Error:", error);
      return "Error connecting to AI service.";
    }
  };

  async function getOrCreateMeeting() {
    const token = localStorage.getItem("discoursify_jwt");

    const headers = {
      "Content-Type": "application/json",
      "Authorization": `Bearer ${token}`
    };

    // 1. Try to find public active meeting
    const activeRes = await fetch(
      `${CONFIG.API_BASE}/meetings/public/active`,
      { headers }
    );

    if (activeRes.ok) {
      const activeMeeting = await activeRes.json();

      if (activeMeeting?.meetingCode) {
        return activeMeeting;
      }
    }

    // 2. Otherwise create new meeting
    const createRes = await fetch(
      `${CONFIG.API_BASE}/meetings`,
      {
        method: "POST",
        headers,
        body: JSON.stringify({
          title: "DISC-2026 Live Room",
          topic: "Open Discussion",
          privacy: "PUBLIC",
          maxParticipants: 10
        })
      }
    );

    return await createRes.json();
  }


  // ---------------- SESSION FLOW ----------------
  const handleJoinSession = async () => {
    if (!user) {
      setShowLoginModal(true);
      return;
    }

    try {
      const meeting = await getOrCreateMeeting();

      localStorage.setItem("discoursify_room", meeting.meetingCode);
      localStorage.setItem("discoursify_meeting_id", meeting.id);

      setSessionDetails(meeting);
      setCurrentView("meeting");
    } catch (err) {
      alert("Failed to join meeting");
      console.error(err);
    }
  };


  const handleCreateClick = () => {
    if (!user) {
      setShowLoginModal(true);
    } else {
      setCurrentView("create-session");
    }
  };

  // ---------------- AUTH PERSIST ----------------
  useEffect(() => {
    const room = localStorage.getItem("discoursify_room");
    const meetingId = localStorage.getItem("discoursify_meeting_id");

    if (room && meetingId && user) {
      setSessionDetails({ id: meetingId });
      setCurrentView("meeting");
    }
  }, [user]);


  function handleLoginSuccess(userObj) {
    setUser(userObj);

    localStorage.setItem("discoursify_user", JSON.stringify(userObj));
    localStorage.setItem(
      "discoursify_user_id",
      String(userObj.id || userObj.userId || userObj.name)
    );

    setCurrentView("dashboard");
  }

  function handleLogout() {
    localStorage.removeItem("discoursify_user");
    localStorage.removeItem("discoursify_user_id");
    localStorage.removeItem("discoursify_jwt");
    localStorage.removeItem("discoursify_room");

    setUser(null);
    setCurrentView("landing");
  }

  const handleScrollToFooter = () => {
    document.getElementById("footer")?.scrollIntoView({ behavior: "smooth" });
  };

  return (
    <div className="d-flex flex-column min-vh-100 bg-light">
      <Navbar
        {...{ user, setShowLoginModal, setCurrentView, handleScrollToFooter }}
        handleLogout={handleLogout}
      />
      <LoginModal
        {...{ showLoginModal, setShowLoginModal, handleLoginSuccess }}
      />

      <main className="flex-grow-1">
        {currentView === "landing" && (
          <LandingPage
            handleJoinSession={handleJoinSession}
            handleCreateClick={handleCreateClick}
          />
        )}

        {currentView === "dashboard" && (
          <Dashboard
            user={user}
            handleJoinSession={handleJoinSession}
            handleCreateClick={handleCreateClick}
            callGeminiAPI={callGeminiAPI}
          />
        )}

        {currentView === "create-session" && (
          <CreateSession
            callGeminiAPI={callGeminiAPI}
            setSessionDetails={setSessionDetails}
            setCurrentView={setCurrentView}
          />
        )}

        {currentView === "meeting" && (
          <MeetingPage
            sessionDetails={sessionDetails}
            pinnedUser={pinnedUser}
            setPinnedUser={setPinnedUser}
            setCurrentView={setCurrentView}
            callGeminiAPI={callGeminiAPI}
          />
        )}
      </main>

      {currentView !== "meeting" && <Footer />}
    </div>
  );
}
