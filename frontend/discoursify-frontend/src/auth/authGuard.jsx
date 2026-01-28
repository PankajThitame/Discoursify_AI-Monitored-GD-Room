import { Navigate } from "react-router-dom";

export default function AuthGuard({ children }) {
  const token = localStorage.getItem("discoursify_jwt");
  return token ? children : <Navigate to="/login" />;
}
