import { Menu } from "antd";
import { useDispatch, useSelector } from "react-redux";
import { useLocation, useNavigate } from "react-router";
import { logoutAction } from "../../../actions/loginAction";
import { menus } from "./menuConfig";

/** Sidebar menu for the signed-in user's role (or the guest menu). */
export default function RoleMenu() {
  const role = useSelector((state) => state.userReducer.role);
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const location = useLocation();

  const onClick = ({ key }) => {
    if (key === "logout") {
      dispatch(logoutAction());
      navigate("/");
    } else {
      navigate(`/${key}`);
    }
  };

  return (
    <Menu
      mode="inline"
      theme="dark"
      className="sidebarProperty"
      items={menus[role] || menus.GUEST}
      selectedKeys={[location.pathname.slice(1)]}
      onClick={onClick}
      style={{ height: "100%", borderRight: 0 }}
    />
  );
}
