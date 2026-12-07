const BASE = import.meta.env.VITE_API_URL || "http://localhost:8888";

async function request(path, method = "GET", body) {
    const response = await fetch(`${BASE}${path}`, {
        method,
        headers: {
            "Content-Type": "application/json"
        },
        ...(body !== undefined && {
            body: JSON.stringify(body)
        })
    });

    const text = await response.text();

    let data;
    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        data = text;
    }

    if (!response.ok) {
        throw new Error(
            data?.error || data?.message ||
            `Erreur HTTP ${response.status}`
        );
    }

    return data;
}

export const api = {
    beneficiaries: () =>
        request("/api/beneficiaries"),

    createBeneficiary: body =>
        request("/api/beneficiaries", "POST", body),

    transfers: () =>
        request("/api/transfers"),

    createTransfer: body =>
        request("/api/transfers", "POST", body),

    updateStatus: (id, status) =>
        request(`/api/transfers/${id}/status`,
            "PUT", { status }),

    chat: message =>
        request("/api/chat", "POST", { message })
};