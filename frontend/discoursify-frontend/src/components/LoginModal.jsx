import { useState } from "react";
import { registerUser, loginUser } from "../services/authService";

export default function LoginModal({
  showLoginModal,
  setShowLoginModal,
  handleLoginSuccess
}) {
  const [isSignup, setIsSignup] = useState(false);

  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  if (!showLoginModal) return null;

  async function handleSubmit(e) {
  e.preventDefault();
  setError("");
  setLoading(true);

  try {
    let result;

    if (isSignup) {
      await registerUser({ name, email, password });
      result = await loginUser({ email, password });
    } else {
      result = await loginUser({ email, password });
    }

    const userObj = {
      id: result.userId,
      name: isSignup
        ? name
        : result.name || email.split("@")[0]
    };

    // Store auth
    localStorage.setItem("discoursify_jwt", result.token);
    localStorage.setItem("discoursify_user", JSON.stringify(userObj));

    handleLoginSuccess(userObj);
    setShowLoginModal(false);
  } catch (err) {
    setError(err.message || "Auth failed");
  } finally {
    setLoading(false);
  }
}


  return (
    <div className="modal show d-block modal-overlay">
      <div className="modal-dialog modal-dialog-centered">
        <div className="modal-content">
          <div className="modal-header border-0">
            <h5>{isSignup ? "Join Discoursify" : "Welcome Back"}</h5>
            <button
              className="btn-close"
              onClick={() => setShowLoginModal(false)}
            />
          </div>

          <form onSubmit={handleSubmit}>
            <div className="modal-body">
              {error && (
                <div className="alert alert-danger py-1 small">
                  {error}
                </div>
              )}

              {isSignup && (
                <input
                  className="form-control mb-2"
                  placeholder="Full Name"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  required
                />
              )}

              <input
                className="form-control mb-2"
                placeholder="Email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />

              <input
                className="form-control mb-2"
                type="password"
                placeholder="Password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />

              <button
                className="btn btn-primary w-100"
                disabled={loading}
              >
                {loading
                  ? "Please wait..."
                  : isSignup
                  ? "Sign Up"
                  : "Login"}
              </button>
            </div>
          </form>

          <div className="modal-footer border-0 justify-content-center">
            <button
              className="btn btn-link"
              onClick={() => setIsSignup(!isSignup)}
            >
              {isSignup
                ? "Already have an account?"
                : "New here? Create account"}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
