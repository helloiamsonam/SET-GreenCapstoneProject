import { useEffect, useState } from "react";
import { useSearchParams } from "react-router";
import { Button, Layout, Result } from "antd";
import { LoadingOutlined } from "@ant-design/icons";
import api from "../../api/client";
import { saveSession } from "../../api/session";
import "../../App.css";
import "../../stylesheets/layout.css";

const { Content } = Layout;

/**
 * Landing page of the invitation email (/verify/login?u=email&p=one-time-password).
 * Signs the user in once and sends them to choose their own password.
 */
export default function VerifyAccount() {
  const [params] = useSearchParams();
  const username = params.get("u");
  const password = params.get("p");
  const [failed, setFailed] = useState(!username || !password);

  useEffect(() => {
    if (!username || !password) {
      return;
    }
    api
      .post("/api/auth/login/invite", { username, password })
      .then((res) => {
        saveSession({ username, token: res.data.token, role: res.data.roles[0].authority });
        // Full reload so the store picks up the new session.
        window.location.assign("/changePassword");
      })
      .catch(() => setFailed(true));
  }, [username, password]);

  return (
    <Content className="site-layout-background" style={{ padding: 24, margin: 0, minHeight: 580 }}>
      {failed ? (
        <Result
          status="warning"
          title="This invitation link is not valid any more"
          subTitle="It may already have been used. Sign in with your password, or ask your assignor for a new invitation."
          extra={
            <Button type="primary" href="/login">
              Go to sign in
            </Button>
          }
        />
      ) : (
        <Result
          icon={<LoadingOutlined />}
          title="Welcome to the system"
          subTitle="Signing you in. You will then choose your own password to complete registration."
        />
      )}
    </Content>
  );
}
