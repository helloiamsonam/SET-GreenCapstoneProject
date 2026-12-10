import { useEffect, useState } from "react";
import { useSelector } from "react-redux";
import { Card, Descriptions } from "antd";
import api from "../../api/client";

/** Shows the signed-in user's account details. */
export default function UserProfile() {
  const { username, role, mySchool, schoolDistrict } = useSelector((state) => state.userReducer);
  const [user, setUser] = useState(null);

  useEffect(() => {
    if (!username) return;
    api
      .post("/api/auth/find/email", { data: username })
      .then((res) => {
        if (res.data.httpStatusCode === 202) setUser(res.data.result);
      })
      .catch(() => setUser(null));
  }, [username]);

  const items = [
    { key: "username", label: "Username", children: username },
    { key: "role", label: "User role", children: role },
    { key: "name", label: "Name", children: user ? `${user.firstname} ${user.lastname}` : "" },
  ];
  if (role === "USER" && mySchool) {
    items.push(
      { key: "school", label: "School", children: mySchool.name },
      { key: "district", label: "District", children: schoolDistrict?.districtName }
    );
  }

  return (
    <div style={{ padding: 20 }}>
      <Card title="User Profile">
        <Descriptions column={1} items={items} bordered />
      </Card>
    </div>
  );
}
