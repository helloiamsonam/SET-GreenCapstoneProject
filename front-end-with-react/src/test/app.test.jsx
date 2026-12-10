import { render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router";
import { Provider } from "react-redux";
import { configureStore } from "@reduxjs/toolkit";
import RequireAuth from "../Utility/RequireAuth";
import { toCsv } from "../Utility/CsvLink";
import { menus } from "../components/Layout/RoleBasedSidebar/menuConfig";
import api from "../api/client";

const storeWith = (user) =>
  configureStore({ reducer: { userReducer: () => user, gameReducer: () => ({}) } });

const renderAt = (user, roles) =>
  render(
    <Provider store={storeWith(user)}>
      <MemoryRouter initialEntries={["/secret"]}>
        <Routes>
          <Route path="/" element={<p>home page</p>} />
          <Route path="/dashboard" element={<p>dashboard</p>} />
          <Route
            path="/secret"
            element={
              <RequireAuth roles={roles}>
                <p>secret page</p>
              </RequireAuth>
            }
          />
        </Routes>
      </MemoryRouter>
    </Provider>
  );

describe("RequireAuth", () => {
  it("sends signed-out visitors home", () => {
    renderAt({ username: "" });
    expect(screen.getByText("home page")).toBeInTheDocument();
  });

  it("shows the page to a signed-in user", () => {
    renderAt({ username: "coach@school.org", role: "USER" });
    expect(screen.getByText("secret page")).toBeInTheDocument();
  });

  it("keeps schedulers out of staff pages", () => {
    renderAt({ username: "coach@school.org", role: "USER" }, ["ADMIN", "ASSIGNOR"]);
    expect(screen.getByText("dashboard")).toBeInTheDocument();
  });
});

describe("toCsv", () => {
  it("quotes values and neutralises formulas", () => {
    const csv = toCsv(
      [
        { label: "Team", key: "team" },
        { label: "Note", key: "note" },
      ],
      [{ team: "Tigers, Jr", note: "=HYPERLINK(\"x\")" }]
    );
    expect(csv).toBe('Team,Note\r\n"Tigers, Jr","\'=HYPERLINK(""x"")"');
  });
});

describe("menus", () => {
  it("has a menu for every role", () => {
    for (const role of ["ADMIN", "ASSIGNOR", "USER", "GUEST"]) {
      expect(menus[role].length).toBeGreaterThan(1);
    }
  });
});

describe("api client", () => {
  beforeEach(() => localStorage.clear());

  it("adds the stored token to requests", async () => {
    localStorage.setItem("userInfo", JSON.stringify({ username: "a", token: "Bearer abc", role: "USER" }));
    const config = await api.interceptors.request.handlers[0].fulfilled({ headers: {} });
    expect(config.headers.Authorization).toBe("Bearer abc");
  });

  it("sends no token when signed out", async () => {
    const config = await api.interceptors.request.handlers[0].fulfilled({ headers: {} });
    expect(config.headers.Authorization).toBeUndefined();
  });
});
