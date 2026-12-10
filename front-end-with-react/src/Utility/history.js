// Lets code outside React components (redux actions, the API client) change the page.
// <NavigationBridge /> registers React Router's navigate function on startup.
let navigateFn = null;

export const registerNavigate = (navigate) => {
  navigateFn = navigate;
};

const history = {
  push(path) {
    const target = typeof path === "string" ? path.replace(/^\.\//, "/") : path;
    if (navigateFn) {
      navigateFn(target);
    } else {
      window.location.assign(target);
    }
  },
  replace(path) {
    if (navigateFn) {
      navigateFn(path, { replace: true });
    } else {
      window.location.replace(path);
    }
  },
  goBack() {
    if (navigateFn) {
      navigateFn(-1);
    } else {
      window.history.back();
    }
  },
};

export default history;
