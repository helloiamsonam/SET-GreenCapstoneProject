// The signed-in user is kept in localStorage so a page reload keeps the session.
const USER_KEY = "userInfo";
const SCHOOL_KEY = "homeSchool";

function read(key) {
  try {
    return JSON.parse(localStorage.getItem(key));
  } catch {
    return null;
  }
}

/** @returns {{username: string, token: string, role: string} | null} */
export const getSession = () => read(USER_KEY);

export const saveSession = (session) => localStorage.setItem(USER_KEY, JSON.stringify(session));

/** @returns {{currenthomeSchool: object, currenthomeDistrict: object} | null} */
export const getHomeSchool = () => read(SCHOOL_KEY);

export const saveHomeSchool = (school) => localStorage.setItem(SCHOOL_KEY, JSON.stringify(school));

export const clearSession = () => localStorage.clear();
