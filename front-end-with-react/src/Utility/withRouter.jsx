import { useEffect } from "react";
import { useLocation, useNavigate, useParams } from "react-router";
import history, { registerNavigate } from "./history";

/**
 * Gives class components the `history`, `location` and `match` props that React Router 5 used
 * to provide.
 */
export function withRouter(Component) {
  function ComponentWithRouter(props) {
    const location = useLocation();
    const params = useParams();
    return <Component {...props} history={history} location={location} match={{ params }} />;
  }
  ComponentWithRouter.displayName = `withRouter(${Component.displayName || Component.name})`;
  return ComponentWithRouter;
}

/** Registers React Router's navigate function for `history.push` outside components. */
export function NavigationBridge() {
  const navigate = useNavigate();
  useEffect(() => {
    registerNavigate(navigate);
    return () => registerNavigate(null);
  }, [navigate]);
  return null;
}
