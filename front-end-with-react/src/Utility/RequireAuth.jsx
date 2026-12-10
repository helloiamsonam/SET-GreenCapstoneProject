import { Navigate, useLocation } from "react-router";
import { useSelector } from "react-redux";

/**
 * Renders its children only for a signed-in user, optionally only for some roles.
 * Others are sent to the home page.
 */
export default function RequireAuth({ children, roles }) {
  const { username, role } = useSelector((state) => state.userReducer);
  const location = useLocation();
  if (!username) {
    return <Navigate to="/" replace state={{ from: location }} />;
  }
  if (roles && !roles.includes(role)) {
    return <Navigate to="/dashboard" replace />;
  }
  return children;
}
