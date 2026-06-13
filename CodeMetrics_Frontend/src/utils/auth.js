import axios from "axios";

const api = axios.create({
  baseURL: import.meta.env.PROD ? import.meta.env.VITE_BACKEND_LINK || "" : "",
  withCredentials: true,
  // Spring supplies the CSRF header explicitly below. Do not let Axios
  // overwrite it with the raw cookie value during request resolution.
  xsrfCookieName: null,
});

let csrf;
let csrfRequest;

const errorMessage = (error) =>
  error.response?.data?.error || error.message || "Server error";

const refreshCsrf = async () => {
  if (!csrfRequest) {
    csrfRequest = api.get("/api/auth/csrf")
      .then((response) => {
        csrf = response.data;
        return csrf;
      })
      .finally(() => {
        csrfRequest = undefined;
      });
  }
  return csrfRequest;
};

api.interceptors.request.use(async (config) => {
  const method = config.method?.toUpperCase();
  if (method && !["GET", "HEAD", "OPTIONS"].includes(method)) {
    const currentCsrf = await refreshCsrf();
    config.headers[currentCsrf.headerName] = currentCsrf.token;
  }
  return config;
});

const login = async (username, password) => {
  try {
    const response = await api.post("/api/auth/login", { username, password });
    await refreshCsrf();
    return { success: true, user: response.data };
  } catch (error) {
    return { success: false, message: errorMessage(error) };
  }
};

const register = async (username, email, password) => {
  try {
    await api.post("/api/auth/register", { username, email, password });
    return login(username, password);
  } catch (error) {
    return { success: false, message: errorMessage(error) };
  }
};

const currentUser = async () => {
  try {
    const response = await api.get("/api/auth/session");
    return response.data.authenticated
      ? { success: true, user: response.data }
      : { success: false, message: "Not authenticated" };
  } catch (error) {
    return { success: false, message: errorMessage(error) };
  }
};

const logout = async () => {
  try {
    await api.post("/api/auth/logout");
    csrf = undefined;
    csrfRequest = undefined;
    await refreshCsrf();
    return { success: true };
  } catch (error) {
    return { success: false, message: errorMessage(error) };
  }
};

export { api, currentUser, errorMessage, login, logout, refreshCsrf, register };
