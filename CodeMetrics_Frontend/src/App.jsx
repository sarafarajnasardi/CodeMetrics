import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import AuthPage from "./pages/authpage";
import Dashboard from "./pages/dashboard";
import Leaderboard from "./pages/Leaderboard";
import UsernameManagementPage from "./pages/username_management";
import UserDetailsPage from "./pages/codeforces_profile";

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<AuthPage />} />
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/leaderboard" element={<Leaderboard />} />
        <Route path="/competitors" element={<UsernameManagementPage />} />
        <Route path="/user-detail/:username" element={<UserDetailsPage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
