import "../../App.css";
import React, { Component } from "react";
import "./SignIn";
import { connect } from "react-redux";
import AdminPendingGames from "./AdminShowGames";
import AdminApprovedGames from "./AdminApprovedGames";
import AdminRejectedGames from "./AdminRejectedGames";

import {
  CheckCircleTwoTone,
  CloseCircleTwoTone,
  ExclamationCircleTwoTone,
} from "@ant-design/icons";
import {
  Tabs,
  Row,
  Layout,
  Col,
  Button,
  Table,
  Statistic,
  Descriptions,
} from "antd";
const { Content } = Layout;

function callback(key) {
  console.log(key);
}

class AllGamesAdmin extends Component {
  constructor(props) {
    super(props);
    this.state = {
      loading: true,
    };
  }

  componentDidMount() {
    this.setState({
      game: this.props.userGameRedux,
    });
  }

  render() {
    return (
      <Content
        className="site-layout-background"
        style={{
          padding: 24,
          margin: 0,
          minHeight: 580,
        }}
      >
        <Tabs size="large" defaultActiveKey="1" onChange={callback}
          items={[
            {
              key: "1",
              label: (<h6>
                Pending Games&nbsp;
                <ExclamationCircleTwoTone twoToneColor="#FFA500" />
              </h6>),
              children: <AdminPendingGames />,
            },
            {
              key: "2",
              label: (<h6>
                Approved Games&nbsp;
                <CheckCircleTwoTone twoToneColor="#52c41a" />
              </h6>),
              children: <AdminApprovedGames />,
            },
            {
              key: "3",
              label: (<h6>
                Rejected Games&nbsp;
                <CloseCircleTwoTone twoToneColor="#FF0000" />
              </h6>),
              children: <AdminRejectedGames />,
            },
          ]}
        />
      </Content>
    );
  }
}

const mapStatetoProps = (state) => {
  return {
    token: state.userReducer.token,
  };
};
export default connect(mapStatetoProps, null)(AllGamesAdmin);
