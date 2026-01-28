import React, { useState } from 'react';
import { Users, BarChart2, Calendar, Sparkles } from 'lucide-react';
import SearchBar from './SearchBar';

const Dashboard = ({ user, handleJoinSession, handleCreateClick, callGeminiAPI }) => {
  if (!user) return null; // safety guard

  const safeUser = {
    ...user,
    stats: {
      attended: user?.stats?.attended ?? 0,
      performance: user?.stats?.performance ?? "N/A",
      hosted: user?.stats?.hosted ?? 0
    }
  };

  const [dailyTopic, setDailyTopic] = useState(null);
  const [isTopicLoading, setIsTopicLoading] = useState(false);

  const generateDailyTopic = async () => {
    setIsTopicLoading(true);

    const prompt =
      "Give me a unique, controversial Group Discussion topic. " +
      "Format exactly: Topic: [Name] | Context: [20 words] | Question: [Provocative question]";

    const result = await callGeminiAPI(prompt);

    let parsed = { title: "AI Generated Topic", context: result, question: "" };

    if (result.includes("|")) {
      const parts = result.split("|");
      parsed = {
        title: parts[0]?.replace("Topic:", "").trim(),
        context: parts[1]?.replace("Context:", "").trim(),
        question: parts[2]?.replace("Question:", "").trim(),
      };
    }

    setDailyTopic(parsed);
    setIsTopicLoading(false);
  };

  return (
    <div className="container py-5">
      {/* Stats */}
      <div className="row g-4 mb-5">
        <div className="col-md-4">
          <div className="card bg-primary text-white shadow-sm">
            <div className="card-body d-flex align-items-center">
              <Users className="me-3" />
              <div>
                <h3 className="mb-0">{safeUser.stats.attended}</h3>
                <small>GDs Attended</small>
              </div>
            </div>
          </div>
        </div>

        <div className="col-md-4">
          <div className="card bg-success text-white shadow-sm">
            <div className="card-body d-flex align-items-center">
              <BarChart2 className="me-3" />
              <div>
                <h3 className="mb-0">{safeUser.stats.performance}</h3>
                <small>Performance</small>
              </div>
            </div>
          </div>
        </div>

        <div className="col-md-4">
          <div className="card bg-warning text-dark shadow-sm">
            <div className="card-body d-flex align-items-center">
              <Calendar className="me-3" />
              <div>
                <h3 className="mb-0">{safeUser.stats.hosted}</h3>
                <small>Sessions Hosted</small>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* AI Daily Topic */}
      <div className="card shadow-sm mb-5">
        <div className="card-body">
          <div className="d-flex justify-content-between align-items-center mb-3">
            <h5 className="fw-bold d-flex align-items-center">
              <Sparkles className="me-2 text-warning" /> Daily Practice
            </h5>
            <button
              className="btn btn-outline-primary btn-sm"
              onClick={generateDailyTopic}
              disabled={isTopicLoading}
            >
              {isTopicLoading ? 'Generating...' : 'Generate Topic'}
            </button>
          </div>

          {dailyTopic && (
            <div className="bg-light p-3 rounded">
              <h5 className="ai-text-gradient">{dailyTopic.title}</h5>
              <p className="text-muted">{dailyTopic.context}</p>
              <strong>"{dailyTopic.question}"</strong>
            </div>
          )}
        </div>
      </div>

      {/* Search */}
      <SearchBar />

      {/* Actions */}
      <div className="row mt-4 g-3">
        <div className="col-md-6">
          <button className="btn btn-outline-primary w-100" onClick={handleJoinSession}>
            Join Public Session
          </button>
        </div>
        <div className="col-md-6">
          <button className="btn btn-primary w-100" onClick={handleCreateClick}>
            Create Private Session
          </button>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
