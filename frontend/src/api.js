const BASE = (import.meta.env.VITE_API_URL || "http://localhost:8888").replace(/\/$/, "");
let authorization = null;
export function setCredentials(username, password) {
    const bytes = new TextEncoder().encode(`${username}:${password}`);
    authorization = `Basic ${btoa(String.fromCharCode(...bytes))}`;
}
export function clearCredentials() { authorization = null; }
async function request(path, method = "GET", body) {
    const response = await fetch(`${BASE}${path}`, {
        method, credentials: "omit", cache: "no-store",
        headers: { "Content-Type": "application/json", ...(authorization ? {Authorization: authorization} : {}) },
        ...(body !== undefined && {body: JSON.stringify(body)})
    });
    const text = await response.text();
    let data;
    try { data = text ? JSON.parse(text) : null; } catch { data = text; }
    if (!response.ok) {
        if (response.status === 401) throw new Error("Identifiants invalides ou connexion requise (401).");
        if (response.status === 403) throw new Error("Accès refusé : droits insuffisants (403).");
        throw new Error(data?.error || data?.message || `Erreur HTTP ${response.status}`);
    }
    return data;
}
export const api = {
    me: () => request("/api/auth/me"),
    beneficiaries: () => request("/api/beneficiaries"),
    createBeneficiary: body => request("/api/beneficiaries", "POST", body),
    transfers: () => request("/api/transfers"),
    createTransfer: body => request("/api/transfers", "POST", body),
    updateStatus: (id, status) => request(`/api/transfers/${id}/status`, "PUT", {status}),
    chat: message => request("/api/chat", "POST", {message})
};
