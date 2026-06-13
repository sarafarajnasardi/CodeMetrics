import { useEffect, useState } from "react";
import { AlertCircle, Code, Loader, Lock, Mail, User } from "lucide-react";
import { useNavigate } from "react-router-dom";
import { currentUser, login, refreshCsrf, register } from "../utils/auth";

export default function AuthPage() {
  const navigate = useNavigate();
  const [isLogin, setIsLogin] = useState(true);
  const [form, setForm] = useState({ username: "", email: "", password: "" });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    refreshCsrf()
      .then(currentUser)
      .then((result) => result.success && navigate("/dashboard", { replace: true }));
  }, [navigate]);

  const update = (event) =>
    setForm((previous) => ({ ...previous, [event.target.name]: event.target.value }));

  const submit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setError("");
    const result = isLogin
      ? await login(form.username, form.password)
      : await register(form.username, form.email, form.password);
    setLoading(false);
    if (result.success) navigate("/dashboard");
    else setError(result.message);
  };

  return (
    <main className="min-h-screen bg-gradient-to-br from-gray-950 via-blue-950 to-gray-950 text-white flex items-center justify-center p-4">
      <section className="w-full max-w-md bg-black/35 border border-blue-500/20 rounded-2xl shadow-2xl p-7">
        <div className="flex items-center justify-center gap-3 mb-8">
          <Code className="text-cyan-400" size={38} />
          <h1 className="text-3xl font-extrabold bg-gradient-to-r from-blue-300 to-cyan-300 text-transparent bg-clip-text">CodeMetrics</h1>
        </div>
        <div className="grid grid-cols-2 mb-7 border-b border-gray-700">
          {["Login", "Register"].map((label, index) => (
            <button key={label} onClick={() => { setIsLogin(index === 0); setError(""); }} className={`py-3 ${isLogin === (index === 0) ? "text-cyan-300 border-b-2 border-cyan-400" : "text-gray-400"}`}>
              {label}
            </button>
          ))}
        </div>
        {error && <div className="mb-4 p-3 rounded-lg bg-red-950/60 text-red-200 flex gap-2"><AlertCircle size={18} />{error}</div>}
        <form onSubmit={submit} className="space-y-4">
          <Field icon={<User size={18} />} name="username" value={form.username} onChange={update} placeholder="App username" autoComplete="username" />
          {!isLogin && <Field icon={<Mail size={18} />} name="email" type="email" value={form.email} onChange={update} placeholder="Email address" autoComplete="email" />}
          <Field icon={<Lock size={18} />} name="password" type="password" value={form.password} onChange={update} placeholder="Password" autoComplete={isLogin ? "current-password" : "new-password"} minLength={isLogin ? undefined : 8} />
          <button disabled={loading} className="w-full py-3 rounded-lg bg-gradient-to-r from-blue-600 to-cyan-600 font-semibold disabled:opacity-60">
            {loading ? <Loader className="animate-spin mx-auto" size={20} /> : isLogin ? "Log in" : "Create account"}
          </button>
        </form>
      </section>
    </main>
  );
}

function Field({ icon, ...props }) {
  return (
    <label className="flex items-center gap-3 rounded-lg bg-gray-900/70 border border-gray-700 px-3 focus-within:border-cyan-500">
      <span className="text-gray-400">{icon}</span>
      <input required className="w-full py-3 bg-transparent outline-none" {...props} />
    </label>
  );
}
