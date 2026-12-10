import {
  AppstoreOutlined,
  ApartmentOutlined,
  CalendarOutlined,
  CheckOutlined,
  ClockCircleOutlined,
  DashboardOutlined,
  DownloadOutlined,
  EyeOutlined,
  FileAddOutlined,
  HomeOutlined,
  InsertRowBelowOutlined,
  LoginOutlined,
  LogoutOutlined,
  NotificationOutlined,
  SolutionOutlined,
  TeamOutlined,
  UserAddOutlined,
  WarningOutlined,
} from "@ant-design/icons";

// Sidebar menus per role. A leaf's key is the route it opens; "logout" signs out.
const item = (key, label, Icon) => ({ key, label, icon: <Icon /> });
const group = (key, label, Icon, children) => ({ key, label, icon: <Icon />, children });

const exportMenu = group("export", "Export CSV", DownloadOutlined, [
  item("exportCSVGeneral", "General Export", DownloadOutlined),
  item("exportCSV", "Fully Approved", DownloadOutlined),
]);

const teamMenu = group("manageTeam", "Manage Team", ApartmentOutlined, [
  item("addDistrict", "Add District", FileAddOutlined),
  item("addSchool", "Add School", FileAddOutlined),
  item("addTeam", "Add Team", FileAddOutlined),
]);

const accountItems = [
  item("userProfile", "User Profile", SolutionOutlined),
  item("logout", "Log Out", LogoutOutlined),
];

export const menus = {
  ADMIN: [
    item("dashboard", "Dashboard", DashboardOutlined),
    item("adminCalendar", "Game Calendar", CalendarOutlined),
    group("manageGame", "Manage Game", AppstoreOutlined, [
      item("adminCreateGame", "Create Game", FileAddOutlined),
      item("adminGameView", "View Game", EyeOutlined),
    ]),
    teamMenu,
    group("manageUsers", "Manage User", TeamOutlined, [
      item("manageUser", "Unverified User", UserAddOutlined),
      item("allUsers", "All Users", UserAddOutlined),
      item("inviteToSystem", "Invite User", UserAddOutlined),
      item("inviteAssignor", "Invite Assignor", UserAddOutlined),
    ]),
    group("manageNotice", "Manage Notice", InsertRowBelowOutlined, [
      item("addNotice", "Add Notice", FileAddOutlined),
    ]),
    item("addEventDay", "Block Days", CheckOutlined),
    exportMenu,
    ...accountItems,
  ],
  ASSIGNOR: [
    item("dashboard", "Dashboard", DashboardOutlined),
    item("adminCalendar", "Game Calendar", CalendarOutlined),
    group("manageGame", "Manage Game", AppstoreOutlined, [
      item("adminGameView", "View Game", EyeOutlined),
    ]),
    teamMenu,
    group("manageUsers", "Manage User", TeamOutlined, [
      item("manageUser", "Unverified User", UserAddOutlined),
      item("allUsers", "All Users", UserAddOutlined),
      item("inviteToSystem", "Invite User", UserAddOutlined),
    ]),
    item("addEventDay", "Block Days", WarningOutlined),
    exportMenu,
    ...accountItems,
  ],
  USER: [
    item("dashboard", "Dashboard", DashboardOutlined),
    item("notification", "Notification", NotificationOutlined),
    group("calendar", "Calendar", AppstoreOutlined, [
      item("calendarP", "Personalized Calendar", TeamOutlined),
      item("calendarG", "General Calendar", CalendarOutlined),
    ]),
    item("createGame", "Create Game", FileAddOutlined),
    item("viewAllGames", "View All Game", EyeOutlined),
    group("restriction", "Restriction", AppstoreOutlined, [
      item("addGoodDay", "Add Good Day", CheckOutlined),
      item("addBadDay", "Add Bad Day", ClockCircleOutlined),
    ]),
    item("exportCSVGeneral", "Export CSV", DownloadOutlined),
    ...accountItems,
  ],
  GUEST: [item("", "HOME", HomeOutlined), item("login", "LOG IN", LoginOutlined)],
};
