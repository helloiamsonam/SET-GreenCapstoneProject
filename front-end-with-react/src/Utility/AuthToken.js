import api, { API_BASE_URL } from "../api/client";
import { clearSession, getSession } from "../api/session";

/**
 * Helpers kept for older components. New code should use `api` from src/api/client.js,
 * which adds the token automatically.
 */
const AuthToken = {
  getBaseUrl: () => API_BASE_URL,
  getUserInfo: () => getSession() ?? { token: "" },
  getUserRole: () => getSession()?.role,
  getAuthHeader: () => ({ headers: { Authorization: getSession()?.token } }),
  login: (credentials) => api.post("/api/auth/login", credentials),
  logOut: clearSession,
  getAuthenticationStatus: () => Boolean(getSession()),
};

export default AuthToken;
