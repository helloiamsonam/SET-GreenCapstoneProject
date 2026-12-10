import axios from "axios";
import { clearSession, getSession } from "./session";
import history from "../Utility/history";

/** Base URL of the backend, set with VITE_API_BASE_URL at build time. */
export const API_BASE_URL = (
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080"
).replace(/\/$/, "");

/**
 * Axios instance used for every API call. It adds the signed-in user's token and sends the
 * user back to the login page when the token is rejected.
 */
const api = axios.create({ baseURL: API_BASE_URL });

api.interceptors.request.use((config) => {
  const token = getSession()?.token;
  if (token && !config.headers.Authorization) {
    config.headers.Authorization = token.startsWith("Bearer ") ? token : `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && getSession()) {
      clearSession();
      history.push("/login");
    }
    return Promise.reject(error);
  }
);

export default api;

/** Replacement for the removed axios.spread: `Promise.all([...]).then(spread((a, b) => ...))`. */
export const spread = (fn) => (results) => fn(...results);
