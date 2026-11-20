"use client";

import { Gauge, Wrench } from "lucide-react";
import { Badge, Card, CardTitle } from "@/components/admin/admin-ui";
import type { JsonObject } from "@/lib/admin/api";
import {
  localizedText,
  record,
  withMaintenance,
  withMaintenanceMessage,
  withUpdateCopy,
  withUpdatePolicy,
} from "@/lib/admin/config";

export function AdminRelease({
  payload,
  onChange,
}: {
  payload: JsonObject;
  onChange: (payload: JsonObject) => void;
}) {
  const policy = record(payload.updatePolicy);
  const android = record(policy.android);
  const maintenance = record(payload.maintenance);

  const setPolicy = (patch: Record<string, unknown>) =>
    onChange(withUpdatePolicy(payload, patch));
  const setMaintenance = (patch: Record<string, unknown>) =>
    onChange(withMaintenance(payload, patch));

  return (
    <div className="grid gap-5 xl:grid-cols-2">
      <Card>
        <CardTitle
          action={
            <Badge tone={android.forceUpdateEnabled === true ? "danger" : "muted"}>
              {android.forceUpdateEnabled === true ? "force on" : "force off"}
            </Badge>
          }
        >
          <span className="flex items-center gap-2">
            <Gauge className="h-4 w-4 text-lime" aria-hidden="true" />
            Android update policy
          </span>
        </CardTitle>

        <div className="space-y-3">
          <div className="grid gap-3 sm:grid-cols-3">
            <NumberField
              label="Min version code"
              value={android.minSupportedVersionCode}
              onChange={(value) => setPolicy({ minSupportedVersionCode: value })}
              hint={
                typeof android.minSupportedVersion === "string"
                  ? `v1: ${android.minSupportedVersion}`
                  : undefined
              }
            />
            <NumberField
              label="Soft prompt code"
              value={android.softPromptVersionCode}
              onChange={(value) => setPolicy({ softPromptVersionCode: value })}
              hint={
                typeof android.softPromptVersion === "string"
                  ? `v1: ${android.softPromptVersion}`
                  : undefined
              }
            />
            <NumberField
              label="Latest version code"
              value={android.latestVersionCode}
              onChange={(value) => setPolicy({ latestVersionCode: value })}
              hint={
                typeof android.latestVersion === "string"
                  ? `v1: ${android.latestVersion}`
                  : undefined
              }
            />
          </div>

          <div className="grid gap-3 sm:grid-cols-2">
            <TextField
              label="Latest version name"
              value={android.latestVersionName}
              placeholder="1.0.1"
              onChange={(value) => setPolicy({ latestVersionName: value })}
            />
            <TextField
              label="Store URL"
              value={android.storeUrl}
              placeholder="https://play.google.com/store/apps/details?id=…"
              onChange={(value) => setPolicy({ storeUrl: value })}
            />
            <NumberField
              label="Remind after hours"
              value={android.remindAfterHours}
              onChange={(value) => setPolicy({ remindAfterHours: value })}
            />
            <NumberField
              label="Max prompts / version"
              value={android.maxPromptsPerVersion}
              onChange={(value) => setPolicy({ maxPromptsPerVersion: value })}
            />
            <ListField
              label="Channels"
              value={android.channels}
              placeholder="play, internal"
              onChange={(items) => setPolicy({ channels: items.length ? items : undefined })}
            />
          </div>

          <div className="flex flex-wrap gap-5 rounded-xl border border-white/[0.07] bg-black/15 px-3 py-3 text-sm">
            <Checkbox
              label="Force update enabled"
              checked={android.forceUpdateEnabled === true}
              onChange={(checked) => setPolicy({ forceUpdateEnabled: checked })}
            />
            <Checkbox
              label="Soft update enabled"
              checked={android.softUpdateEnabled !== false}
              onChange={(checked) => setPolicy({ softUpdateEnabled: checked })}
            />
          </div>

          <div className="grid gap-3">
            <TextArea
              label="Forced update title (en)"
              value={localizedText(android.title) ?? ""}
              onChange={(value) => onChange(withUpdateCopy(payload, "title", "en", value))}
              rows={2}
            />
            <TextArea
              label="Forced update message (en)"
              value={localizedText(android.message) ?? ""}
              onChange={(value) => onChange(withUpdateCopy(payload, "message", "en", value))}
              rows={3}
            />
          </div>
        </div>
      </Card>

      <Card>
        <CardTitle
          action={
            <Badge tone={maintenance.enabled === true ? "warn" : "muted"}>
              {maintenance.enabled === true ? "active" : "off"}
            </Badge>
          }
        >
          <span className="flex items-center gap-2">
            <Wrench className="h-4 w-4 text-lime" aria-hidden="true" />
            Maintenance mode
          </span>
        </CardTitle>

        <div className="space-y-3">
          <div className="rounded-xl border border-white/[0.07] bg-black/15 px-3 py-3">
            <Checkbox
              label="Maintenance enabled"
              checked={maintenance.enabled === true}
              onChange={(checked) => setMaintenance({ enabled: checked })}
            />
            <p className="mt-2 text-xs text-sage">
              Protected routes return <code>503 E-MAINTENANCE</code>. Config, health, auth and
              admin routes stay exempt.
            </p>
          </div>

          <TextArea
            label="Message (en)"
            value={localizedText(maintenance.message) ?? ""}
            rows={3}
            onChange={(value) => onChange(withMaintenanceMessage(payload, value))}
          />

          <div className="grid gap-3 sm:grid-cols-2">
            <TextField
              label="Recovery at (ISO)"
              value={maintenance.recoveryAt}
              placeholder="2026-11-21T10:00:00Z"
              onChange={(value) => setMaintenance({ recoveryAt: value })}
            />
            <NumberField
              label="Retry after seconds"
              value={maintenance.retryAfterSeconds}
              onChange={(value) => setMaintenance({ retryAfterSeconds: value })}
            />
          </div>
        </div>
      </Card>
    </div>
  );
}

function NumberField({
  label,
  value,
  onChange,
  hint,
}: {
  label: string;
  value: unknown;
  onChange: (value: number | undefined) => void;
  hint?: string;
}) {
  return (
    <label className="text-[0.68rem] text-sage">
      {label}
      <input
        type="number"
        value={typeof value === "number" ? value : ""}
        onChange={(event) =>
          onChange(event.target.value === "" ? undefined : Number(event.target.value))
        }
        className="mt-1 h-9 w-full rounded-lg border border-white/10 bg-black/25 px-2 text-xs text-cream outline-none focus:border-lime/50"
      />
      {hint ? <span className="mt-0.5 block text-[0.62rem] text-sage-dim">{hint}</span> : null}
    </label>
  );
}

function ListField({
  label,
  value,
  placeholder,
  onChange,
}: {
  label: string;
  value: unknown;
  placeholder: string;
  onChange: (items: string[]) => void;
}) {
  const text = Array.isArray(value)
    ? value.filter((item): item is string => typeof item === "string").join(", ")
    : "";
  return (
    <label className="text-[0.68rem] text-sage">
      {label}
      <input
        value={text}
        placeholder={placeholder}
        onChange={(event) =>
          onChange(
            event.target.value
              .split(",")
              .map((item) => item.trim())
              .filter(Boolean),
          )
        }
        className="mt-1 h-9 w-full rounded-lg border border-white/10 bg-black/25 px-2 text-xs text-cream outline-none placeholder:text-sage-dim focus:border-lime/50"
      />
    </label>
  );
}

function TextField({
  label,
  value,
  placeholder,
  onChange,
}: {
  label: string;
  value: unknown;
  placeholder?: string;
  onChange: (value: string) => void;
}) {  return (
    <label className="text-[0.68rem] text-sage">
      {label}
      <input
        value={typeof value === "string" ? value : ""}
        placeholder={placeholder}
        onChange={(event) => onChange(event.target.value)}
        className="mt-1 h-9 w-full rounded-lg border border-white/10 bg-black/25 px-2 text-xs text-cream outline-none placeholder:text-sage-dim focus:border-lime/50"
      />
    </label>
  );
}

function TextArea({
  label,
  value,
  rows,
  onChange,
}: {
  label: string;
  value: string;
  rows: number;
  onChange: (value: string) => void;
}) {
  return (
    <label className="block text-[0.68rem] text-sage">
      {label}
      <textarea
        value={value}
        rows={rows}
        onChange={(event) => onChange(event.target.value)}
        className="mt-1 w-full rounded-lg border border-white/10 bg-black/25 px-2 py-1.5 text-xs text-cream outline-none focus:border-lime/50"
      />
    </label>
  );
}

function Checkbox({
  label,
  checked,
  onChange,
}: {
  label: string;
  checked: boolean;
  onChange: (checked: boolean) => void;
}) {  return (
    <label className="flex items-center gap-2 text-xs text-cream/85">
      <input
        type="checkbox"
        checked={checked}
        onChange={(event) => onChange(event.target.checked)}
        className="h-4 w-4 accent-lime"
      />
      {label}
    </label>
  );
}
