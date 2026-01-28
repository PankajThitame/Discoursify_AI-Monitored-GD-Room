import React from 'react';
import { Globe, Lock } from 'lucide-react';
import SearchBar from './SearchBar';

const LandingPage = ({ handleJoinSession, handleCreateClick }) => {
  return (
    <>
      <section className="hero-section text-center">
        <div className="container">
          <h1 className="display-4 fw-bold mb-3">Elevate Your Discussions</h1>
          <p className="lead mb-5 opacity-75">
            Join the conversation. Lead the change.
          </p>
          <div className="row justify-content-center">
            <div className="col-md-8">
              <SearchBar />
            </div>
          </div>
        </div>
      </section>

      <div className="container my-5">
        <div className="row g-4">
          <div className="col-md-6">
            <div className="card h-100 border-0 shadow-sm card-hover">
              <div className="card-body p-4 text-center">
                <div className="bg-success bg-opacity-10 text-success rounded-circle p-3 d-inline-block mb-3">
                  <Globe size={32} />
                </div>
                <h3>Public Live Sessions</h3>
                <p className="text-muted">
                  Join trending topics and debate with the world.
                </p>
                <button
                  className="btn btn-success rounded-pill px-4"
                  onClick={handleJoinSession}
                >
                  Join Now
                </button>
              </div>
            </div>
          </div>

          <div className="col-md-6">
            <div className="card h-100 border-0 shadow-sm card-hover">
              <div className="card-body p-4 text-center">
                <div className="bg-primary bg-opacity-10 text-primary rounded-circle p-3 d-inline-block mb-3">
                  <Lock size={32} />
                </div>
                <h3>Private Session</h3>
                <p className="text-muted">
                  Host a secure room for your team or class.
                </p>
                <button
                  className="btn btn-primary rounded-pill px-4"
                  onClick={handleCreateClick}
                >
                  Create Session
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </>
  );
};

export default LandingPage;
