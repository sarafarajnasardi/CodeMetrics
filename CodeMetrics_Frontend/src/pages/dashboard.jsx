import { useEffect, useState } from "react";
import { Award, Code, LogOut, Settings, Users } from "lucide-react";
import { useNavigate } from "react-router-dom";
import { currentUser, logout } from "../utils/auth";

export default function Dashboard() {
  const navigate = useNavigate();
  const [username, setUsername] = useState("");

  useEffect(() => {
    currentUser().then((result) => {
      if (!result.success) navigate("/", { replace: true });
      else setUsername(result.user.username);
    });
  }, [navigate]);

  const signOut = async () => {
    await logout();
    navigate("/", { replace: true });
  };

  return (
    <main className="min-h-screen bg-gradient-to-br from-gray-950 via-blue-950 to-gray-950 text-white p-5">
      <div className="max-w-5xl mx-auto">
        <header className="flex items-center justify-between bg-black/30 border border-gray-700/60 rounded-2xl p-5 mb-8">
          <div className="flex items-center gap-3">
            <Code className="text-cyan-400" size={36} />
            <div><h1 className="text-2xl font-bold">CodeMetrics</h1><p className="text-gray-400">Welcome, {username}</p></div>
          </div>
          <button onClick={signOut} className="flex items-center gap-2 px-4 py-2 bg-gray-800 rounded-lg hover:bg-red-900"><LogOut size={17} /> Log out</button>
        </header>
        <section className="grid md:grid-cols-2 gap-6">
          <Card icon={<Award size={58} />} title="Private Leaderboard" text="View your tracked Codeforces handles ranked by current rating." action="View leaderboard" onClick={() => navigate("/leaderboard")} />
          <Card icon={<Users size={58} />} title="Manage Competitors" text="Add or remove the Codeforces handles visible in your private leaderboard." action="Manage handles" onClick={() => navigate("/competitors")} />
        </section>
      </div>
    </main>
  );
}

function Card({ icon, title, text, action, onClick }) {
  return (
    <article className="bg-black/30 border border-blue-500/20 rounded-2xl p-7 shadow-xl">
      <div className="text-cyan-400 mb-5">{icon}</div>
      <h2 className="text-xl font-bold mb-2">{title}</h2>
      <p className="text-gray-400 mb-7">{text}</p>
      <button onClick={onClick} className="w-full py-3 bg-gradient-to-r from-blue-600 to-cyan-600 rounded-lg font-semibold flex items-center justify-center gap-2"><Settings size={17} />{action}</button>
    </article>
  );
}
