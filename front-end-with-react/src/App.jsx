import { Layout } from "antd";
import { Route, Routes } from "react-router";
import "./App.css";
import "./stylesheets/mediaQue.css";

import RequireAuth from "./Utility/RequireAuth";
import SidebarComp from "./components/Layout/SidebarComp";
import FooterComp from "./components/Layout/FooterComp";
import Home from "./components/Layout/Home";
import Error404 from "./components/Layout/Error";
import LoggedInUserDashboard from "./components/Layout/LoggedInUser";
import Login from "./components/Project/TestLogin";
import VerifyAccount from "./components/EmailConfirmation/VerifyAccount";
import ChangePassword from "./components/EmailConfirmation/ChangePassword";
import ForgotPassword from "./components/EmailConfirmation/ForgotPassword";
import ResetPassword from "./components/EmailConfirmation/ResetPassword";
import CreateGame from "./components/Project/CreateGame";
import AcceptedGame from "./components/Project/AcceptedGame";
import ApprovedGame from "./components/Project/ApprovedGame";
import RequestedGames from "./components/Project/RequestedGame";
import RejectedGames from "./components/Project/RejectedGames";
import PendingGames from "./components/Project/TestPending";
import AllGames from "./components/Project/AllGames";
import AllGamesAdmin from "./components/Project/AllGamesAdmin";
import AdminViewGame from "./components/Project/AdminShowGames";
import AdminCreateGame from "./components/Project/AdminGameCreate";
import UserProfile from "./components/Project/UserProfile";
import UserNotification from "./components/Project/UserNotification";
import Cal from "./components/Project/Cal";
import GeneralCalendar from "./components/Project/GeneralCalendar";
import AdminCalendar from "./components/Project/AdminCalendar";
import ExportCSV from "./components/Project/ExportToCSV";
import GeneralExport from "./components/Project/ExportCSVUser";
import AddDistrict from "./components/ManageTeam/AddDistrict";
import AddSchool from "./components/ManageTeam/AddSchool";
import AddTeam from "./components/ManageTeam/AddTeam";
import InviteToSystem from "./components/ManageUser/InviteToSystem";
import InviteAssignor from "./components/ManageUser/InviteAssignor";
import ManageUser from "./components/ManageUser/MangeUser";
import ShowAllUser from "./components/ManageUser/ShowAllUser";
import AddNotice from "./components/ManageNotice/AddNotice";
import ViewNotice from "./components/ManageNotice/ViewNotice";
import AddGoodDay from "./components/ManageRestriction/AddGoodDay";
import AddBadDay from "./components/ManageRestriction/AddBadDay";
import AddEventDay from "./components/ManageRestriction/AddEventDay";

const STAFF = ["ADMIN", "ASSIGNOR"];

/** Pages that need a signed-in user. `roles` limits a page to some roles. */
const protectedRoutes = [
  { path: "/dashboard", Component: LoggedInUserDashboard },
  { path: "/changePassword", Component: ChangePassword },
  { path: "/userProfile", Component: UserProfile },
  { path: "/notification", Component: UserNotification },
  // Games
  { path: "/createGame", Component: CreateGame },
  { path: "/acceptedGame", Component: AcceptedGame },
  { path: "/approvedGames", Component: ApprovedGame },
  { path: "/requestedGames", Component: RequestedGames },
  { path: "/rejectedGames", Component: RejectedGames },
  { path: "/viewGames", Component: PendingGames },
  { path: "/viewAllGames", Component: AllGames },
  { path: "/calendarP", Component: Cal },
  { path: "/calendarG", Component: GeneralCalendar },
  { path: "/exportCSVGeneral", Component: GeneralExport },
  { path: "/addGoodDay", Component: AddGoodDay },
  { path: "/addBadDay", Component: AddBadDay },
  { path: "/viewNotice", Component: ViewNotice },
  // Assignors and admins
  { path: "/adminViewGame", Component: AdminViewGame, roles: STAFF },
  { path: "/adminGameView", Component: AllGamesAdmin, roles: STAFF },
  { path: "/adminCalendar", Component: AdminCalendar, roles: STAFF },
  { path: "/adminCreateGame", Component: AdminCreateGame, roles: STAFF },
  { path: "/exportCSV", Component: ExportCSV, roles: STAFF },
  { path: "/addEventDay", Component: AddEventDay, roles: STAFF },
  { path: "/addDistrict", Component: AddDistrict, roles: STAFF },
  { path: "/addSchool", Component: AddSchool, roles: STAFF },
  { path: "/addTeam", Component: AddTeam, roles: STAFF },
  { path: "/inviteToSystem", Component: InviteToSystem, roles: STAFF },
  { path: "/inviteAssignor", Component: InviteAssignor, roles: STAFF },
  { path: "/manageUser", Component: ManageUser, roles: STAFF },
  { path: "/allUsers", Component: ShowAllUser, roles: STAFF },
  { path: "/addNotice", Component: AddNotice, roles: STAFF },
];

export default function App() {
  return (
    <>
      <Layout style={{ minHeight: "100vh" }}>
        <SidebarComp />
        <Layout className="site-layout">
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/login" element={<Login />} />
            <Route path="/verify/login" element={<VerifyAccount />} />
            <Route path="/forgotPassword" element={<ForgotPassword />} />
            <Route path="/resetPassword" element={<ResetPassword />} />
            {protectedRoutes.map(({ path, Component, roles }) => (
              <Route
                key={path}
                path={path}
                element={
                  <RequireAuth roles={roles}>
                    <Component />
                  </RequireAuth>
                }
              />
            ))}
            <Route path="*" element={<Error404 />} />
          </Routes>
        </Layout>
      </Layout>
      <FooterComp />
    </>
  );
}
