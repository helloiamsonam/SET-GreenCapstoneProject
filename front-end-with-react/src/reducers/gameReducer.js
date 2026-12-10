const readStoredTeam = () => {
  try {
    return JSON.parse(localStorage.getItem("games"))?.myTeamId;
  } catch {
    return undefined;
  }
};

const game = {
  myTeam: readStoredTeam(),
};
const gameReducer = (state = game, action) => {
  switch (action.type) {
    case "ADD_USER_GAME":
      return {
        ...state,
        userGame: action.userGame,
      };
    case "ADD_HOMME_TEAM":
      return {
        ...state,
        myTeam: action.userGame,
      };
    default:
      return state;
  }
};
export default gameReducer;
