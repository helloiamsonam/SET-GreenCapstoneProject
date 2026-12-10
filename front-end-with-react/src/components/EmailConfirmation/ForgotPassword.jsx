import { useState } from "react";
import { Button, Form, Input, Layout, Result } from "antd";
import api from "../../api/client";

const { Content } = Layout;

/** Asks for an email address and requests a password reset link for it. */
export default function ForgotPassword() {
  const [sent, setSent] = useState(false);
  const [loading, setLoading] = useState(false);

  const onFinish = ({ email }) => {
    setLoading(true);
    api
      .post("/api/auth/forgotPassword", { email })
      .finally(() => {
        setLoading(false);
        setSent(true);
      });
  };

  return (
    <Content className="site-layout-background" style={{ padding: 24, margin: 0, minHeight: 580 }}>
      {sent ? (
        <Result
          status="success"
          title="Check your email"
          subTitle="If an account exists for that address, we sent a link to reset the password. The link is valid for one hour."
        />
      ) : (
        <Form layout="vertical" onFinish={onFinish} style={{ maxWidth: 420, margin: "80px auto" }}>
          <h3>Reset your password</h3>
          <Form.Item label="Email" name="email" rules={[{ required: true, type: "email" }]}>
            <Input autoComplete="email" />
          </Form.Item>
          <Button type="primary" htmlType="submit" loading={loading}>
            Send reset link
          </Button>
        </Form>
      )}
    </Content>
  );
}
