import type { Project, Sprint, Task } from "../types";

const BASE = (import.meta.env.VITE_API_BASE_URL || "").replace(/\/$/, "");
const AUTH_BASE = (import.meta.env.VITE_AUTH_BASE_URL || "").replace(/\/$/, "");
const KEY = "sprintpulse_token";

export function getToken(): string | null {
  const raw = localStorage.getItem(KEY); if (!raw || raw === "null" || raw === "undefined") return null; return raw.replace(/^"+|"+$/g, "");
}

export const token = getToken;

export function setToken(t: string | null): void {
  if (t) {
    localStorage.setItem(KEY, t);
  } else {
    localStorage.removeItem(KEY);
  }
}

async function req<T>(path: string, opts: RequestInit = {}): Promise<T> {
  const headers = new Headers(opts.headers);
  if (!headers.has("Content-Type") && opts.body) {
    headers.set("Content-Type", "application/json");
  }
  const authToken = getToken();
  if (authToken && !headers.has("Authorization")) {
    headers.set("Authorization", `Bearer ${authToken}`);
  }

  const res = await fetch(`${BASE}${path}`, { ...opts, headers });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `HTTP ${res.status}`);
  }
  if (res.status === 204) {
    return undefined as T;
  }
  return res.json() as Promise<T>;
}

export async function login(email: string, password: string) {
  const res = await fetch(`${AUTH_BASE}/api/v1/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, password }),
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `HTTP ${res.status}`);
  }
  const r = (await res.json()) as { accessToken?: string; token?: string };
  const access = r.accessToken ?? r.token ?? null;
  setToken(access);
  return r;
}

export function logout(): void {
  setToken(null);
}

export const projects = () => req<Project[]>("/api/v1/projects");

export const addProject = (x: { name: string; projectKey: string; description?: string }) =>
  req<Project>("/api/v1/projects", {
    method: "POST",
    body: JSON.stringify(x),
  });

export const sprints = (projectId: string | number) =>
  req<Sprint[]>(`/api/v1/projects/${projectId}/sprints`);

export const tasks = (projectId: string | number) =>
  req<Task[]>(`/api/v1/projects/${projectId}/tasks`);

export const addTask = (
  projectId: string | number,
  x: { title: string; assigneeEmail?: string; priority?: string; status?: string }
) =>
  req<Task>(`/api/v1/projects/${projectId}/tasks`, {
    method: "POST",
    body: JSON.stringify(x),
  });

export const editTask = (
  projectId: string | number,
  taskId: string | number,
  x: Partial<Task>
) =>
  req<Task>(`/api/v1/projects/${projectId}/tasks/${taskId}`, {
    method: "PATCH",
    body: JSON.stringify(x),
  });

