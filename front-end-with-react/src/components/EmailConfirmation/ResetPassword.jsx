import { useState } from "react";
import { useSearchParams } from "react-router";
import { Alert, Button, Form, Input, Layout, Result } from "antd";
import api from "../../api/client";

const { Content } = Layout;

/** Landing page of the password reset email (/resetPassword?pwd=token). */
export default function ResetPassword() {
  const [params] = useSearchParams();
  const [status, setStatus] = useState("form");
  const [loading, setLoading] = useState(false);
  const accessKey = params.get("pwd");

  const onFinish = ({ newPassword }) => {
    setLoading(true);
    api
      .post("/api/auth/resetPassword", { accessKey, newPassword })
      .then((res) => setStatus(res.data.httpStatusCode === 202 ? "done" : "invalid"))
      .catch(() => setStatus("invalid"))
      .finally(() => setLoading(false));
  };

  if (status === "done") {
    return (
      <Content style={{ padding: 24 }}>
        <Result
          status="success"
          title="Password changed"
          extra={
            <Button type="primary" href="/login">
              Sign in
            </Button>
          }
        />
      </Content>
    );
  }

  return (
    <Content className="site-layout-background" style={{ padding: 24, margin: 0, minHeight: 580 }}>
      <Form layout="vertical" onFinish={onFinish} style={{ maxWidth: 420, margin: "80px auto" }}>
        <h3>Choose a new password</h3>
        {status === "invalid" && (
          <Alert
            type="error"
            showIcon
            style={{ marginBottom: 16 }}
            message="This link is invalid or has expired. Request a new one from the sign in page."
          />
        )}
        <Form.Item
          label="New password"
          name="newPassword"
          rules={[{ required: true, min: 8, message: "Use at least 8 characters" }]}
        >
          <Input.Password autoComplete="new-password" />
        </Form.Item>
        <Form.Item
          label="Confirm password"
          name="confirm"
          dependencies={["newPassword"]}
          rules={[
            { required: true },
            ({ getFieldValue }) => ({
              validator: (_, value) =>
                !value || getFieldValue("newPassword") === value
                  ? Promise.resolve()
                  : Promise.reject(new Error("The passwords do not match")),
            }),
          ]}
        >
          <Input.Password autoComplete="new-password" />
        </Form.Item>
        <Button type="primary" htmlType="submit" loading={loading} disabled={!accessKey}>
          Change password
        </Button>
      </Form>
    </Content>
  );
}
