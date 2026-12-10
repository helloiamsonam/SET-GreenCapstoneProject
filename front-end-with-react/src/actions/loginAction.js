import api from "../api/client";
import { clearSession, saveHomeSchool, saveSession } from "../api/session";
import history from "../Utility/history";

/**
 * Signs the user in. Schedulers (role USER) also load their school and district,
 * which most pages need to know which teams are theirs.
 */
export const loginAction = (username, password) => async (dispatch) => {
  try {
    const login = await api.post("/api/auth/login", { username, password });
    if (!login.data.success) {
      throw new Error("Login failed");
    }
    const session = {
      username,
      token: login.data.token,
      role: login.data.roles[0].authority,
    };
    saveSession(session);

    if (session.role === "USER") {
      const me = await api.post("/api/auth/find/email", { data: username });
      const school = me.data.result.roles[0].school;
      saveHomeSchool({ currenthomeSchool: school, currenthomeDistrict: school.district });
      dispatch({ type: "LOGIN_ACTION", username, role: session.role, token: session.token });
      dispatch({ type: "SCHOOL_AND_DISTRICT", school, district: school.district });
    } else {
      dispatch({ type: "LOGIN_ACTION", username, role: session.role, token: session.token });
    }
    history.push("/dashboard");
  } catch {
    clearSession();
    dispatch({ type: "LOGIN_ERROR", message: "Sorry! Wrong password or username" });
  }
};

export const logoutAction = () => (dispatch) => {
  clearSession();
  dispatch({ type: "LOG_OFF" });
};

export const createGameAction = (gameObj) => (dispatch) => {
  dispatch({ type: "PASS_GAME", gObject: gameObj });
};
