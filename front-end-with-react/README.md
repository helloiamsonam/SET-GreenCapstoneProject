# SET-Green frontend

React 19 single-page app built with Vite, Ant Design 6, React Router 8 and Redux Toolkit.

## Run locally

Requires Node.js 22.22 or newer.

```bash
cp .env.example .env    # set VITE_API_BASE_URL if the API is not on http://localhost:8080
npm install
npm run dev             # http://localhost:5173
```

## Scripts

| Command         | What it does                         |
| --------------- | ------------------------------------ |
| `npm run dev`   | Development server with hot reload   |
| `npm run build` | Production build into `build/`       |
| `npm run preview` | Serves the production build        |
| `npm test`      | Unit tests (Vitest + Testing Library) |
| `npm run lint`  | ESLint                               |

## Structure

- `src/api/` – the axios client (adds the login token, handles expired sessions) and session storage
- `src/Utility/` – route guard (`RequireAuth`), navigation helpers, CSV export
- `src/components/` – pages, grouped by area (games, teams, users, restrictions, notices)
- `src/reducers/`, `src/actions/`, `src/store.js` – Redux state for the signed-in user
