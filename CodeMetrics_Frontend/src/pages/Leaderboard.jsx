import { useCallback, useEffect, useState } from "react";
import { ArrowLeft, ExternalLink, Loader, Medal, Plus, RefreshCw, Trophy } from "lucide-react";
import { useNavigate } from "react-router-dom";
import { fetchLeaderboard } from "../utils/user";

export default function Leaderboard() {
  const navigate = useNavigate();
  const [entries, setEntries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const load = useCallback(async () => {
    setLoading(true);
    const result = await fetchLeaderboard();
    setLoading(false);
    if (result.success) { setEntries(result.entries); setError(""); }
    else if (result.message.includes("401")) navigate("/", { replace: true });
    else setError(result.message);
  }, [navigate]);

  useEffect(() => { load(); }, [load]);

  return (
    <main className="min-h-screen bg-gradient-to-br from-gray-950 via-blue-950 to-gray-950 text-white p-5">
      <div className="max-w-5xl mx-auto">
        <header className="flex flex-wrap gap-3 items-center justify-between mb-8">
          <div className="flex items-center gap-3"><button onClick={() => navigate("/dashboard")} className="p-2 bg-gray-800 rounded-full"><ArrowLeft /></button><div><h1 className="text-3xl font-bold">Your Leaderboard</h1><p className="text-gray-400">Private to your account</p></div></div>
          <div className="flex gap-2"><button onClick={() => navigate("/competitors")} className="flex gap-2 items-center px-4 py-2 bg-blue-600 rounded-lg"><Plus size={17} /> Manage</button><button onClick={load} className="p-2 bg-gray-800 rounded-lg"><RefreshCw className={loading ? "animate-spin" : ""} /></button></div>
        </header>
        {error && <p className="p-3 bg-red-950 text-red-200 rounded-lg mb-4">{error}</p>}
        <section className="bg-black/30 border border-gray-700 rounded-2xl overflow-hidden">
          {loading ? <Loader className="animate-spin mx-auto my-20 text-cyan-400" /> : entries.length === 0 ? <p className="text-center text-gray-400 my-20">No handles tracked yet.</p> : (
            <div className="overflow-x-auto"><table className="w-full"><thead className="text-gray-400 bg-gray-900/70"><tr><th className="p-4 text-left">Position</th><th className="p-4 text-left">Handle</th><th className="p-4 text-left">Rating</th><th className="p-4 text-left">Rank</th></tr></thead><tbody>{entries.map((entry) => <tr key={entry.handle} className="border-t border-gray-800"><td className="p-4">{entry.position <= 3 ? <MedalIcon position={entry.position} /> : `#${entry.position}`}</td><td className="p-4 font-semibold"><a className="text-cyan-300 flex items-center gap-2" href={`https://codeforces.com/profile/${entry.handle}`} target="_blank" rel="noreferrer">{entry.handle}<ExternalLink size={14} /></a></td><td className="p-4">{entry.rating}</td><td className="p-4 capitalize">{entry.rank || "unrated"}</td></tr>)}</tbody></table></div>
          )}
        </section>
      </div>
    </main>
  );
}

function MedalIcon({ position }) {
  if (position === 1) return <Trophy className="text-yellow-400" />;
  return <Medal className={position === 2 ? "text-gray-300" : "text-orange-400"} />;
}
