import "../../App.css";

import logo from "../../assets/website-logo.png";
import { connect } from "react-redux";
import React, { Component } from "react";
import { Link } from "react-router";
import { Menu, Layout, Typography, Tag } from "antd";
import RoleMenu from "./RoleBasedSidebar/RoleMenu";
import { toggleAction } from "../../actions/toggleAction";
import { isMobile, isTablet } from "../../Utility/device";
import device from "../../Utility/media";
import history from "../../Utility/history";
import { HomeOutlined, LogoutOutlined, LoginOutlined } from "@ant-design/icons";
const { Sider, Content } = Layout;
const { Text } = Typography;

class SidebarComp extends Component {
  state = {
    collapsed: false,
    collapsedWidth: 80,
  };

  componentDidMount() {
    if (isMobile) {
      this.setState({ collapsed: true, collapsedWidth: 0 });
    } else if (isTablet) {
      this.setState({ collapsed: true, collapsedWidth: 10 });
    }
    this.checkWidth();
    window.addEventListener("resize", this.handleResize);
  }

  componentWillUnmount() {
    window.removeEventListener("resize", this.handleResize);
  }

  onCollapse = (collapsed) => {
    console.log(collapsed);
    this.setState({ collapsed });
  };

  handleResize = () => this.checkWidth()();

  checkWidth = () => () => {
    if (window.matchMedia(device.mobileL).matches) {
      if (window.matchMedia(device.tablet).matches) {
        console.log("desktop or laptop view");
        this.setState({ collapsed: false, collapsedWidth: 80 });
      } else {
        //for tabletview
        console.log("tablet view");
        this.setState({ collapsed: true, collapsedWidth: 0 });
      }
    } else {
      console.log("mobile view");

      this.setState({ collapsed: true, collapsedWidth: 0 });
    }
  };

  render() {
    return (
      /*
      trigger :  This is for menu icon type. It is to allow use to click on it.
      We are putting it as null because we are using our own trigger symbol.
      */
      <Sider
        collapsible
        collapsed={this.state.collapsed}
        onCollapse={this.onCollapse}
        collapsedWidth={this.state.collapsedWidth}
      >
        <div className="logo">
          <Link to="/">
            <img src={logo} alt="SET-Green home" style={{ width: "60px", height: "60px" }} />
          </Link>
        </div>

        <RoleMenu />
      </Sider>
    );
  }
}

const mapStatetoProps = (state) => {
  return {
    username: state.userReducer.username,
    role: state.userReducer.role,
    toggelState: state.userReducer.sidebarCollapased,
  };
};

const mapDispatchToProps = (dispatch) => {
  return {
    toggle: (argument) => dispatch(toggleAction(argument)),
  };
};

export default connect(mapStatetoProps, mapDispatchToProps)(SidebarComp);
