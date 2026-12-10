import { Button, Space, Typography } from "antd";
import { ArrowLeftOutlined } from "@ant-design/icons";

/**
 * Page title bar. antd removed its PageHeader component in v5; this keeps the props the pages use.
 */
export default function PageHeader({ title, subTitle, onBack, extra, className, style, children }) {
  return (
    <div className={className} style={{ padding: "16px 24px", ...style }}>
      <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", gap: 12, flexWrap: "wrap" }}>
        <Space align="center" size="middle">
          {onBack && <Button type="text" icon={<ArrowLeftOutlined />} onClick={onBack} aria-label="Back" />}
          {title && (
            <Typography.Title level={4} style={{ margin: 0 }}>
              {title}
            </Typography.Title>
          )}
          {subTitle && <Typography.Text type="secondary">{subTitle}</Typography.Text>}
        </Space>
        {extra && <Space wrap>{extra}</Space>}
      </div>
      {children && <div style={{ marginTop: 12 }}>{children}</div>}
    </div>
  );
}
