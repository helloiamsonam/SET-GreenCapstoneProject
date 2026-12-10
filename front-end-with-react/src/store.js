import { configureStore } from "@reduxjs/toolkit";
import userReducer from "./reducers/userReducer";
import gameReducer from "./reducers/gameReducer";

export function createStore() {
  return configureStore({
    reducer: { userReducer, gameReducer },
    // The game objects stored in redux hold dayjs values coming from forms.
    middleware: (getDefault) => getDefault({ serializableCheck: false }),
  });
}

export default createStore();
