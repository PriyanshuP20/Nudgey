export type JsonObject = Record<string, unknown>;

export interface AdminIdentity {
  uid: string;
  email?: string | null;
  roles: string[];
}

export interface AdminConfig {
  revision: number;
  env: string;
  state: string;
  authorUid?: string | null;
  notes?: string | null;
  publishedAtEpochMillis?: number | null;
  payload: JsonObject;
}

export interface ConfigVersionSummary {
  revision: number;
  env: string;
  state: string;
  authorUid?: string | null;
  notes?: string | null;
  createdAtEpochMillis?: number | null;
  publishedAtEpochMillis?: number | null;
  supersededAtEpochMillis?: number | null;
}

export interface AuditEntry {
  id: string;
  actorUid: string;
  action: string;
  entity: string;
  entityId?: string | null;
  before?: unknown;
  after?: unknown;
  createdAtEpochMillis?: number | null;
}

export interface RegistryEntry {
  key: string;
  kind: string;
  type: string;
  description?: string | null;
  platform?: string | null;
  introducedIn?: string | null;
  removedIn?: string | null;
  owner?: string | null;
  constraints: JsonObject;
}

export interface AdminRole {
  uid: string;
  role: string;
  grantedBy?: string | null;
  grantedAtEpochMillis?: number | null;
  revokedAtEpochMillis?: number | null;
}

export interface ConfigDraft {
  env: string;
  baseRevision: number;
  updatedBy: string;
  updatedAtEpochMillis?: number | null;
  payload: JsonObject;
}

export interface ItemsResponse<T> {
  items: T[];
}

export interface DraftEnvelope {
  draft: ConfigDraft | null;
}

export interface ConfigDiffEntry {
  path: string;
  kind: "added" | "removed" | "changed" | string;
  before?: unknown;
  after?: unknown;
}

export interface ConfigPreview {
  valid: boolean;
  baseRevision: number;
  proposedRevision: number;
  errors: string[];
  diff: ConfigDiffEntry[];
}

export class AdminApiError extends Error {
  constructor(
    readonly status: number,
    readonly code: string,
    message: string,
  ) {
    super(message);
    this.name = "AdminApiError";
  }
}

const API_BASE = (process.env.NEXT_PUBLIC_API_BASE_URL ?? "https://nudgey.onrender.com")
  .trim()
  .replace(/\/+$/, "");

function parseJson(text: string): unknown {
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}

async function request<T>(
  token: string,
  path: string,
  init: { method?: string; body?: unknown } = {},
): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`${API_BASE}/v1${path}`, {
      method: init.method ?? "GET",
      headers: {
        Authorization: `Bearer ${token}`,
        Accept: "application/json",
        ...(init.body === undefined ? {} : { "Content-Type": "application/json" }),
      },
      body: init.body === undefined ? undefined : JSON.stringify(init.body),
      cache: "no-store",
    });
  } catch {
    throw new AdminApiError(0, "E-NETWORK", "Could not reach the Nudgey API.");
  }

  const text = await response.text();
  const body = text ? (parseJson(text) as Record<string, unknown> | null) : null;

  if (!response.ok) {
    const problem = (body?.error ?? body ?? {}) as Record<string, unknown>;
    const code = typeof problem.code === "string" ? problem.code : "E-UNKNOWN";
    const detail =
      typeof problem.detail === "string"
        ? problem.detail
        : typeof problem.message === "string"
          ? problem.message
          : `Request failed (${response.status})`;
    throw new AdminApiError(response.status, code, detail);
  }

  return (body?.data ?? body) as T;
}

export function adminApi(token: string) {
  return {
    me: () => request<AdminIdentity>(token, "/admin/me"),
    config: () => request<AdminConfig>(token, "/admin/config"),
    history: (limit = 50) =>
      request<ItemsResponse<ConfigVersionSummary>>(
        token,
        `/admin/config/history?limit=${limit}`,
      ),
    audit: (limit = 100) =>
      request<ItemsResponse<AuditEntry>>(token, `/admin/config/audit?limit=${limit}`),
    registry: () => request<ItemsResponse<RegistryEntry>>(token, "/admin/registry"),
    roles: () => request<ItemsResponse<AdminRole>>(token, "/admin/roles"),
    draft: () => request<DraftEnvelope>(token, "/admin/config/draft"),
    revision: (revision: number) =>
      request<AdminConfig>(token, `/admin/config/revisions/${revision}`),
    saveDraft: (expectedRevision: number, payload: JsonObject) =>
      request<ConfigDraft>(token, "/admin/config/draft", {
        method: "PUT",
        body: { expectedRevision, payload },
      }),
    discardDraft: () =>
      request<DraftEnvelope>(token, "/admin/config/draft", { method: "DELETE" }),
    preview: (payload: JsonObject, baseRevision?: number) =>
      request<ConfigPreview>(token, "/admin/config/preview", {
        method: "POST",
        body: { payload, baseRevision },
      }),
    publish: (expectedRevision: number, payload: JsonObject, notes?: string) =>
      request<AdminConfig>(token, "/admin/config/publish", {
        method: "POST",
        body: { expectedRevision, payload, notes },
      }),
    rollback: (expectedRevision: number, targetRevision: number, notes?: string) =>
      request<AdminConfig>(token, "/admin/config/rollback", {
        method: "POST",
        body: { expectedRevision, targetRevision, notes },
      }),
  };
}

export function formatDateTime(epochMillis?: number | null): string {
  if (!epochMillis) return "—";
  const date = new Date(epochMillis);
  if (Number.isNaN(date.getTime())) return "—";
  return new Intl.DateTimeFormat(undefined, {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(date);
}

export function formatRelative(epochMillis?: number | null): string {
  if (!epochMillis) return "—";
  const delta = Date.now() - epochMillis;
  const minutes = Math.round(delta / 60_000);
  if (Math.abs(minutes) < 1) return "just now";
  if (Math.abs(minutes) < 60) return `${minutes}m ago`;
  const hours = Math.round(minutes / 60);
  if (Math.abs(hours) < 24) return `${hours}h ago`;
  const days = Math.round(hours / 24);
  return `${days}d ago`;
}
