import { getHomeSchool, getSession } from "../api/session";

const session = getSession();
const homeSchool = getHomeSchool();

const initialState = {
  sidebarCollapased: false,
  username: session?.username,
  token: session?.token?.split(" ")[1],
  message: "",
  role: session?.role,
  mySchool: homeSchool?.currenthomeSchool,
  schoolDistrict: homeSchool?.currenthomeDistrict,
  createGameObj: [],
};

const userReducer = (state = initialState, action) => {
  switch (action.type) {
    case "LOGIN_ACTION":
      return {
        ...state,
        username: action.username,
        message: action.message,
        role: action.role,
        token: action.token,
      };

    case "PASS_GAME":
      return {
        ...state,
        createGameObj: action.gObject,
      };
    case "LOGIN_ERROR":
      return {
        ...state,
        message: action.message,
      };
    case "LOG_OFF":
      return {
        ...initialState,
        username: "",
        token: "",
        role: "",
        mySchool: undefined,
        schoolDistrict: undefined,
      };
    case "SIDEBAR_TOGGLE":
      return {
        ...state,
        sidebarCollapased: !state.sidebarCollapased,
      };
    case "SCHOOL_AND_DISTRICT":
      return {
        ...state,
        mySchool: action.school,
        schoolDistrict: action.district,
      };
    default:
      return state;
  }
};

export default userReducer;
