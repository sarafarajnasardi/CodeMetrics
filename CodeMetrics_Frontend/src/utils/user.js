import { api, errorMessage } from "./auth";

const fetchLeaderboard = async () => {
  try {
    const response = await api.get("/api/leaderboard");
    return { success: true, entries: response.data };
  } catch (error) {
    return { success: false, message: errorMessage(error) };
  }
};

const add = async (handle) => {
  try {
    const response = await api.post("/api/leaderboard/handles", { handle });
    return { success: true, entry: response.data };
  } catch (error) {
    return { success: false, message: errorMessage(error) };
  }
};

const remove = async (handle) => {
  try {
    await api.delete(`/api/leaderboard/handles/${encodeURIComponent(handle)}`);
    return { success: true };
  } catch (error) {
    return { success: false, message: errorMessage(error) };
  }
};

export { add, fetchLeaderboard, remove };
