export const gameAction = (game) => (dispatch) => {
  dispatch({ type: "ADD_USER_GAME", userGame: game });
};

export const teamAction = (myTeam) => (dispatch) => {
  dispatch({ type: "ADD_HOMME_TEAM", userGame: myTeam });
};
