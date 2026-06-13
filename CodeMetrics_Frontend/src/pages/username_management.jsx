import { useCallback, useEffect, useState } from "react";
import { ArrowLeft, ExternalLink, Loader, Plus, RefreshCw, Trash2, User } from "lucide-react";
import { useNavigate } from "react-router-dom";
import { add, fetchLeaderboard, remove } from "../utils/user";

export default function UsernameManagementPage() {
  const navigate = useNavigate();
  const [entries, setEntries] = useState([]);
  const [handle, setHandle] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  const load = useCallback(async () => {
    setLoading(true);
    const result = await fetchLeaderboard();
    setLoading(false);
    if (result.success) { setEntries(result.entries); setError(""); }
    else setError(result.message);
  }, []);

  useEffect(() => { load(); }, [load]);

  const addHandle = async (event) => {
    event.preventDefault();
    setSubmitting(true);
    const result = await add(handle.trim());
    setSubmitting(false);
    if (result.success) { setHandle(""); await load(); }
    else setError(result.message);
  };

  const removeHandle = async (name) => {
    const result = await remove(name);
    if (result.success) await load();
    else setError(result.message);
  };

  return (
    <main className="min-h-screen bg-gradient-to-br from-gray-950 via-blue-950 to-gray-950 text-white p-5">
      <div className="max-w-4xl mx-auto">
        <header className="flex items-center justify-between mb-8"><div className="flex gap-3 items-center"><button onClick={() => navigate("/dashboard")} className="p-2 bg-gray-800 rounded-full"><ArrowLeft /></button><div><h1 className="text-3xl font-bold">Manage Competitors</h1><p className="text-gray-400">Changes apply only to your leaderboard.</p></div></div><button onClick={load} className="p-2 bg-gray-800 rounded-lg"><RefreshCw className={loading ? "animate-spin" : ""} /></button></header>
        <form onSubmit={addHandle} className="flex gap-3 bg-black/30 border border-gray-700 rounded-xl p-4 mb-6"><input value={handle} onChange={(event) => setHandle(event.target.value)} required placeholder="Codeforces handle" className="flex-1 bg-gray-900 border border-gray-700 rounded-lg px-4 outline-none focus:border-cyan-500" /><button disabled={submitting} className="flex items-center gap-2 bg-blue-600 rounded-lg px-5 py-3 disabled:opacity-60">{submitting ? <Loader size={18} className="animate-spin" /> : <Plus size={18} />}Add</button></form>
        {error && <p className="p-3 bg-red-950 text-red-200 rounded-lg mb-4">{error}</p>}
        <section className="bg-black/30 border border-gray-700 rounded-xl overflow-hidden">
          {loading ? <Loader className="animate-spin mx-auto my-16 text-cyan-400" /> : entries.length === 0 ? <p className="text-center text-gray-400 my-16">Add your first Codeforces handle above.</p> : <ul>{entries.map((entry) => <li key={entry.handle} className="flex items-center justify-between border-b last:border-0 border-gray-800 p-4"><a href={`https://codeforces.com/profile/${entry.handle}`} target="_blank" rel="noreferrer" className="flex items-center gap-3 text-cyan-300"><User size={19} />{entry.handle}<ExternalLink size={14} /></a><button onClick={() => removeHandle(entry.handle)} className="p-2 text-red-400 hover:bg-red-950 rounded-lg"><Trash2 size={18} /></button></li>)}</ul>}
        </section>
      </div>
    </main>
  );
}
