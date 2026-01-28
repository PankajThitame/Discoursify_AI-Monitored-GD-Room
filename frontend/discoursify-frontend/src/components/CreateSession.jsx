import React, { useState } from "react";
import { Sparkles } from "lucide-react";
import { createSessionBackend } from "../services/sessionService";


const CreateSession = ({
  callGeminiAPI, setSessionDetails, setCurrentView
}) => {
  const [topic, setTopic] = useState("Impact of AI on Jobs");
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [isAiLoading, setIsAiLoading] = useState(false);

  const handleAIGenerate = async () => {
    if (!topic) return;
    setIsAiLoading(true);

    const prompt = `Based on the topic "${topic}", generate a catchy, professional Session Title (max 10 words) and a engaging session description (max 40 words). Format exactly: "Title: [Title] | Description: [Description]"`;

    const result = await callGeminiAPI(prompt);

    if (result.includes("|")) {
      const parts = result.split("|");
      setTitle(parts[0].replace("Title:", "").trim());
      setDescription(parts[1].replace("Description:", "").trim());
    } else {
      setDescription(result);
    }

    setIsAiLoading(false);
  };

  const handleSubmit = async (e) => {
  e.preventDefault();

  const sessionPayload = {
    title: title || topic,
    topic,
    description
  };

  try {
    // Keep his local state logic
    setSessionDetails(sessionPayload);

    // NEW: Backend session creation
    const backendSession = await createSessionBackend(sessionPayload);

    // Store room ID for meeting page
    localStorage.setItem("discoursify_room", backendSession.meetingCode);

    // Move to meeting view (his navigation logic stays)
    setCurrentView("meeting");
  } catch (err) {
    alert("Failed to create session. Please try again.");
    console.error(err);
  }
};


  return (
    <div className="container py-5">
      <h3>Create a New Session</h3>

      <form onSubmit={handleSubmit}>
        <input
          className="form-control my-2"
          value={topic}
          onChange={(e) => setTopic(e.target.value)}
        />

        <button
          type="button"
          className="btn ai-btn-gradient my-2"
          onClick={handleAIGenerate}
          disabled={isAiLoading}
        >
          {isAiLoading ? "Generating..." : <Sparkles size={16} />}
          Auto Generate
        </button>

        <input
          className="form-control my-2"
          placeholder="Session Title"
          value={title}
          onChange={(e) => setTitle(e.target.value)}
        />

        <textarea
          className="form-control my-2"
          placeholder="Description"
          value={description}
          onChange={(e) => setDescription(e.target.value)}
        />

        <button className="btn btn-primary">Start Session</button>
      </form>
    </div>
  );
};

export default CreateSession;
