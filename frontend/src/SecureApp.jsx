import React, {useState} from "react";
import App from "./App.jsx";
import {api, setCredentials, clearCredentials} from "./api.js";
import "./security.css";
export default function SecureApp() {
    const [user, setUser] = useState(null);
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [busy, setBusy] = useState(false);
    async function login(e) {
        e.preventDefault(); setBusy(true); setError("");
        try { setCredentials(username, password); setUser(await api.me()); }
        catch (err) { clearCredentials(); setError(err.message); }
        finally { setPassword(""); setBusy(false); }
    }
    function logout() { clearCredentials(); setUser(null); setUsername(""); setPassword(""); }
    if (user) return <><div className="security-session"><span>{user.username} · {user.roles.join(", ")}</span><button onClick={logout}>Déconnexion</button></div><App /></>;
    return <main className="security-page"><form className="security-card" onSubmit={login}>
        <div className="security-logo">EB</div><h1>ENSET Bank</h1><p>Connexion à votre espace bancaire</p>
        <label htmlFor="bank-user">Identifiant</label><input id="bank-user" autoComplete="username" value={username} onChange={e=>setUsername(e.target.value)} required />
        <label htmlFor="bank-password">Mot de passe</label><input id="bank-password" type="password" autoComplete="current-password" value={password} onChange={e=>setPassword(e.target.value)} required />
        {error && <p role="alert" className="security-error">{error}</p>}
        <button disabled={busy}>{busy ? "Connexion..." : "Se connecter"}</button><small>Application POC — accès local</small>
    </form></main>;
}
