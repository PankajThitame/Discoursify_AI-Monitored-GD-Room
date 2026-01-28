import { Globe } from "lucide-react";

export default function Navbar({
  user,
  setShowLoginModal,
  handleLogout,
  setCurrentView,
  handleScrollToFooter,
}) {
  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark sticky-top shadow-sm">
      <div className="container-fluid px-4">
        <div className="d-flex align-items-center">
          {user && (
            <div className="d-flex align-items-center me-4">
              <div className="avatar-circle me-2 bg-warning text-dark">
                {String(user?.name || "U").charAt(0)}
              </div>
              <span className="text-white d-none d-md-block">
                Hi, {String(user?.name || "User")}
              </span>
            </div>
          )}

          {/* <button
            className="btn btn-link nav-link"
            onClick={handleScrollToFooter}
          >
            About
          </button>
          <button
            className="btn btn-link nav-link"
            onClick={handleScrollToFooter}
          >
            Contact
          </button> */}
          <ul className="navbar-nav">
        <li className="nav-item">
          <button className="btn btn-link nav-link" onClick={handleScrollToFooter}>
            About
          </button>
        </li>
        <li className="nav-item">
          <button className="btn btn-link nav-link" onClick={handleScrollToFooter}>
            Contact
          </button>
        </li>
      </ul>

        </div>

        <div className="d-flex align-items-center ms-auto">
          {!user ? (
            <button
              className="btn btn-outline-light btn-sm me-3"
              onClick={() => setShowLoginModal(true)}
            >
              Login
            </button>
          ) : (
            <button
              className="btn btn-outline-danger btn-sm me-3"
              onClick={handleLogout}
            >
              Logout
            </button>
          )}
          <span
            className="navbar-brand fw-bold cursor-pointer"
            onClick={() => setCurrentView(user ? "dashboard" : "landing")}
          >
            Discoursify <Globe size={18} />
          </span>
        </div>
      </div>
    </nav>
  );
}
