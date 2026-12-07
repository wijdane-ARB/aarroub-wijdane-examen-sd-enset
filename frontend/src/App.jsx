import { useState, useEffect } from "react";
import { api } from "./api";
import "./App.css";

const emptyBeneficiary = {
    firstName: "",
    lastName: "",
    rib: "",
    type: "PHYSICAL"
};

const emptyTransfer = {
    beneficiaryId: "",
    sourceRib: "",
    amount: "",
    description: "",
    type: "NORMAL"
};

const money = value =>
    Number(value || 0).toLocaleString("fr-MA", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    }) + " DH";

const statusLabels = {
    PENDING: "En attente",
    EXECUTED: "Execute",
    REJECTED: "Rejete",
    CANCELED: "Annule"
};

export default function App() {
    const [page, setPage] = useState("dashboard");
    const [beneficiaries, setBeneficiaries] = useState([]);
    const [transfers, setTransfers] = useState([]);
    const [beneficiary, setBeneficiary] =
        useState(emptyBeneficiary);
    const [transfer, setTransfer] =
        useState(emptyTransfer);
    const [notice, setNotice] = useState("");
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(false);
    const [messages, setMessages] = useState([
        {
            role: "assistant",
            text: "Bonjour ! Je suis votre assistant bancaire. Comment puis-je vous aider ?"
        }
    ]);

    async function refresh() {
        try {
            const [b, t] = await Promise.all([
                api.beneficiaries(),
                api.transfers()
            ]);

            setBeneficiaries(b || []);
            setTransfers(t || []);
        } catch (e) {
            setError(e.message);
        }
    }

    useEffect(() => {
        refresh();
    }, []);

    function navigate(nextPage) {
        setPage(nextPage);
        setNotice("");
        setError("");
        if (nextPage !== "chat") refresh();
    }

    async function mutate(action, success) {
        setError("");
        setNotice("");
        try {
            await action();
            setNotice(success);
            await new Promise(r => setTimeout(r, 1000));
            await refresh();
            return true;
        } catch (e) {
            setError(e.message);
            return false;
        }
    }

    async function createBeneficiary(e) {
        e.preventDefault();

        const ok = await mutate(
            () => api.createBeneficiary(beneficiary),
            "Beneficiaire ajoute avec succes."
        );

        if (ok) setBeneficiary(emptyBeneficiary);
    }

    async function createTransfer(e) {
        e.preventDefault();

        const ok = await mutate(
            () => api.createTransfer({
                ...transfer,
                amount: Number(transfer.amount)
            }),
            "Virement cree avec succes."
        );

        if (ok) setTransfer(emptyTransfer);
    }

    async function changeStatus(id, status) {
        await mutate(
            () => api.updateStatus(id, status),
            "Statut du virement mis a jour."
        );
    }

    async function sendMessage(e) {
        e.preventDefault();
        if (!message.trim() || loading) return;

        const question = message.trim();

        setMessages(old => [
            ...old,
            { role: "user", text: question }
        ]);

        setMessage("");
        setLoading(true);

        try {
            const result = await api.chat(question);

            setMessages(old => [
                ...old,
                {
                    role: "assistant",
                    text: result.response
                }
            ]);
        } catch (e) {
            setMessages(old => [
                ...old,
                {
                    role: "assistant",
                    text: "Erreur : " + e.message
                }
            ]);
        } finally {
            setLoading(false);
        }
    }

    const total = transfers
        .filter(t => t.status === "EXECUTED")
        .reduce((sum, t) => sum + Number(t.amount), 0);

    const pending = transfers
        .filter(t => t.status === "PENDING").length;

    const beneficiaryName = id => {
        const b = beneficiaries.find(b => b.id === id);
        return b ? `${b.firstName} ${b.lastName}` : id;
    };

    function transferTable(rows, actions = false) {
        return (
            <div className="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Beneficiaire</th>
                            <th>Montant</th>
                            <th>Type</th>
                            <th>Date</th>
                            <th>Statut</th>
                            {actions && <th>Actions</th>}
                        </tr>
                    </thead>
                    <tbody>
                        {rows.map(t => (
                            <tr key={t.id}>
                                <td>{beneficiaryName(t.beneficiaryId)}</td>
                                <td className="amount">{money(t.amount)}</td>
                                <td>{t.type}</td>
                                <td>{new Date(t.date).toLocaleDateString("fr-FR")}</td>
                                <td>
                                    <span className={`badge ${t.status.toLowerCase()}`}>
                                        {statusLabels[t.status]}
                                    </span>
                                </td>
                                {actions && (
                                    <td>
                                        {t.status === "PENDING" ? (
                                            <div className="actions">
                                                <button className="small"
                                                    onClick={() => changeStatus(t.id, "EXECUTED")}>
                                                    Executer
                                                </button>
                                                <button className="small danger"
                                                    onClick={() => changeStatus(t.id, "REJECTED")}>
                                                    Rejeter
                                                </button>
                                                <button className="small secondary"
                                                    onClick={() => changeStatus(t.id, "CANCELED")}>
                                                    Annuler
                                                </button>
                                            </div>
                                        ) : "-"}
                                    </td>
                                )}
                            </tr>
                        ))}
                    </tbody>
                </table>
                {!rows.length &&
                    <p className="empty">Aucun virement.</p>}
            </div>
        );
    }

    return (
        <div className="layout">
            <aside className="sidebar">
                <div className="brand">
                    <span className="logo">EB</span>
                    <div>
                        <strong>ENSET Bank</strong>
                        <small>Digital Banking</small>
                    </div>
                </div>

                <div className="nav-title">ESPACE BANCAIRE</div>

                {[
                    ["dashboard", "Tableau de bord"],
                    ["beneficiaries", "Beneficiaires"],
                    ["transfers", "Virements"],
                    ["chat", "Assistant IA"]
                ].map(([id, label]) => (
                    <button key={id}
                        className={`nav ${page === id ? "active" : ""}`}
                        onClick={() => navigate(id)}>
                        {label}
                    </button>
                ))}

                <div className="profile">
                    <span className="avatar">WA</span>
                    <div>
                        <strong>Wijdane Aarroub</strong>
                        <small>Application POC</small>
                    </div>
                </div>
            </aside>

            <main>
                <header className="topbar">
                    <span>ENSET / Espace client</span>
                    <span className="online">Application bancaire</span>
                </header>

                <section className="content">
                    {notice && <div className="notice">{notice}</div>}
                    {error && <div className="error">{error}</div>}

                    {page === "dashboard" && <>
                        <h1>Tableau de bord</h1>
                        <p className="subtitle">
                            Bienvenue dans votre espace bancaire.
                        </p>

                        <div className="stats">
                            {[
                                ["Beneficiaires", beneficiaries.length],
                                ["Virements", transfers.length],
                                ["Total execute", money(total)],
                                ["En attente", pending]
                            ].map(([label, value]) => (
                                <div className="stat" key={label}>
                                    <p>{label}</p>
                                    <h2>{value}</h2>
                                </div>
                            ))}
                        </div>

                        <div className="panel">
                            <h2>Derniers virements</h2>
                            {transferTable(
                                [...transfers]
                                    .sort((a, b) =>
                                        new Date(b.date) - new Date(a.date))
                                    .slice(0, 5)
                            )}
                        </div>

                        <div className="panel assistant-banner">
                            <div>
                                <h2>Votre assistant bancaire IA</h2>
                                <p>Consultez vos beneficiaires et virements
                                    avec Ollama et MCP.</p>
                            </div>
                            <button onClick={() => navigate("chat")}>
                                Ouvrir assistant
                            </button>
                        </div>
                    </>}

                    {page === "beneficiaries" && <>
                        <h1>Beneficiaires</h1>
                        <p className="subtitle">
                            Consultez et ajoutez vos beneficiaires.
                        </p>

                        <form className="panel"
                            onSubmit={createBeneficiary}>
                            <h2>Nouveau beneficiaire</h2>

                            <div className="form-grid">
                                <label>Prenom
                                    <input required
                                        value={beneficiary.firstName}
                                        onChange={e => setBeneficiary({
                                            ...beneficiary,
                                            firstName: e.target.value
                                        })}/>
                                </label>

                                <label>Nom
                                    <input required
                                        value={beneficiary.lastName}
                                        onChange={e => setBeneficiary({
                                            ...beneficiary,
                                            lastName: e.target.value
                                        })}/>
                                </label>

                                <label>RIB (24 chiffres)
                                    <input required
                                        pattern="[0-9]{24}"
                                        maxLength={24}
                                        value={beneficiary.rib}
                                        onChange={e => setBeneficiary({
                                            ...beneficiary,
                                            rib: e.target.value
                                        })}/>
                                </label>

                                <label>Type
                                    <select
                                        value={beneficiary.type}
                                        onChange={e => setBeneficiary({
                                            ...beneficiary,
                                            type: e.target.value
                                        })}>
                                        <option value="PHYSICAL">
                                            Personne physique
                                        </option>
                                        <option value="LEGAL">
                                            Personne morale
                                        </option>
                                    </select>
                                </label>
                            </div>

                            <button>Ajouter le beneficiaire</button>
                        </form>

                        <div className="panel">
                            <h2>Liste des beneficiaires</h2>
                            <div className="table-wrap">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>Prenom</th>
                                            <th>Nom</th>
                                            <th>RIB</th>
                                            <th>Type</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {beneficiaries.map(b => (
                                            <tr key={b.id}>
                                                <td>{b.firstName}</td>
                                                <td>{b.lastName}</td>
                                                <td>{b.rib}</td>
                                                <td>{b.type === "PHYSICAL"
                                                    ? "Physique" : "Morale"}</td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </>}

                    {page === "transfers" && <>
                        <h1>Virements</h1>
                        <p className="subtitle">
                            Creez et gerez vos virements bancaires.
                        </p>

                        <form className="panel"
                            onSubmit={createTransfer}>
                            <h2>Nouveau virement</h2>

                            <div className="form-grid">
                                <label>Beneficiaire
                                    <select required
                                        value={transfer.beneficiaryId}
                                        onChange={e => setTransfer({
                                            ...transfer,
                                            beneficiaryId: e.target.value
                                        })}>
                                        <option value="">Selectionner</option>
                                        {beneficiaries.map(b => (
                                            <option key={b.id} value={b.id}>
                                                {b.firstName} {b.lastName}
                                            </option>
                                        ))}
                                    </select>
                                </label>

                                <label>RIB source
                                    <input required
                                        pattern="[0-9]{24}"
                                        maxLength={24}
                                        value={transfer.sourceRib}
                                        onChange={e => setTransfer({
                                            ...transfer,
                                            sourceRib: e.target.value
                                        })}/>
                                </label>

                                <label>Montant (DH)
                                    <input required type="number"
                                        min="100.01"
                                        step="0.01"
                                        value={transfer.amount}
                                        onChange={e => setTransfer({
                                            ...transfer,
                                            amount: e.target.value
                                        })}/>
                                </label>

                                <label>Type
                                    <select value={transfer.type}
                                        onChange={e => setTransfer({
                                            ...transfer,
                                            type: e.target.value
                                        })}>
                                        <option value="NORMAL">Normal</option>
                                        <option value="INSTANT">Instantane</option>
                                    </select>
                                </label>

                                <label className="full">Description
                                    <input value={transfer.description}
                                        onChange={e => setTransfer({
                                            ...transfer,
                                            description: e.target.value
                                        })}/>
                                </label>
                            </div>

                            <button>Creer le virement</button>
                        </form>

                        <div className="panel">
                            <h2>Historique des virements</h2>
                            {transferTable(transfers, true)}
                        </div>
                    </>}

                    {page === "chat" && <>
                        <h1>Assistant IA</h1>
                        <p className="subtitle">
                            Assistant conversationnel - Ollama et MCP
                        </p>

                        <div className="panel chat-panel">
                            <div className="chat-heading">
                                <span className="avatar">IA</span>
                                <div>
                                    <strong>Assistant bancaire</strong>
                                    <small>Qwen 2.5 - Consultation uniquement</small>
                                </div>
                            </div>

                            <div className="messages">
                                {messages.map((m, i) => (
                                    <div key={i}
                                        className={`bubble ${m.role}`}>
                                        {m.text}
                                    </div>
                                ))}

                                {loading && (
                                    <div className="bubble assistant">
                                        Analyse de votre demande...
                                    </div>
                                )}
                            </div>

                            <div className="suggestions">
                                {[
                                    "Quels sont mes beneficiaires ?",
                                    "Liste mes virements.",
                                    "Quel est le total des virements executes ?"
                                ].map(q => (
                                    <button key={q}
                                        className="secondary small"
                                        onClick={() => setMessage(q)}>
                                        {q}
                                    </button>
                                ))}
                            </div>

                            <form className="chat-form"
                                onSubmit={sendMessage}>
                                <input
                                    placeholder="Posez votre question..."
                                    value={message}
                                    onChange={e => setMessage(e.target.value)}
                                />
                                <button disabled={loading}>
                                    Envoyer
                                </button>
                            </form>
                        </div>
                    </>}
                </section>

                <footer>
                    ENSET Bank - Systemes Distribues Agentiques
                    | Wijdane Aarroub
                </footer>
            </main>
        </div>
    );
}