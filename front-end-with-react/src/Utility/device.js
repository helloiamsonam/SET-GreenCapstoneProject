// Small replacement for react-device-detect: decides layout from the viewport width.
const matches = (query) =>
  typeof window !== "undefined" && typeof window.matchMedia === "function"
    ? window.matchMedia(query).matches
    : false;

export const isMobile = matches("(max-width: 767px)");
export const isTablet = matches("(min-width: 768px) and (max-width: 1024px)");
