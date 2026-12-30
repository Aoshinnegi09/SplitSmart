import { useState } from "react";
import type { Run } from "./Flags";
type Release = {
  id: string;
  flag_key: string;
  stage: number;
  state: string;
  due: string;
  version: number;
  plan: string;
  review_token: string;
  review_comment?: string;
  mine: boolean;
  actor: string;
  reviewer?: string;
};
type Observation = {
  observed_at: string;
  version: number;
  result: string;
  samples: number;
  conversion_rate?: number | null;
  sdk_error_rate?: number | null;
  error_rate: number | null;
  p95: number | null;
};
export function Releases({
  env,
  flag,
  version,
  run,
}: {
  env: string;
  flag: string;
  version: number;
  run: Run;
}) {
  const base = "environments/" + env + "/releases";
  const [releases, set] = useState<Release[]>([]);
  const [history, view] = useState<{ release: string; rows: Observation[] }>();
  const [comments, comment] = useState<Record<string, string>>({});
  const [notice, say] = useState("");
  function changed() {
    set([]);
    view(undefined);
    say(
      "Change saved. Reload flags and release status to see the current versions.",
    );
  }
  return (
    <details className="releases">
      <summary>Progressive rollout and release safety</summary>
      <p>
        Launch uses the saved flag, enables it and applies the first stage at
        the selected local time, or immediately if blank. A rollback restores
        the pre-launch version as a new revision.
      </p>
      {version > 0 && (
        <form
          id="rollout-editor"
          onSubmit={(event) => {
            event.preventDefault();
            const form = new FormData(event.currentTarget);
            const stages = String(form.get("stages"))
              .split(",")
              .map((s) =>
                /^\d{1,3}(\.\d{1,2})?$/.test(s.trim())
                  ? Math.round(Number(s.trim()) * 100)
                  : NaN,
              );
            if (
              stages.length > 32 ||
              stages.some(
                (s, i) =>
                  !Number.isInteger(s) ||
                  s < 0 ||
                  s > 10000 ||
                  (i > 0 && s <= stages[i - 1]),
              )
            ) {
              say(
                "Enter up to 32 increasing percentages from 0 to 100 with at most two decimal places.",
              );
              return;
            }
            const local = String(form.get("startAt") || "");
            const startAt = local ? new Date(local) : null;
            if (
              startAt &&
              (!Number.isFinite(+startAt) ||
                +startAt <= Date.now() ||
                startAt.getHours() !== Number(local.slice(11, 13)))
            ) {
              say("Choose a future time that exists in your time zone.");
              return;
            }
            const mode = (
              event.nativeEvent as SubmitEvent
            ).submitter?.getAttribute("value");
            const editing = releases.find((r) => r.id === mode);
            if (mode && !startAt) {
              say("Select a future start time for review.");
              return;
            }
            const payload = {
              key: flag,
              startAt: startAt?.toISOString(),
              version,
              plan: {
                stages,
                seconds: Number(form.get("seconds")),
                minimum: Number(form.get("minimum")),
                errorLimit: Number(form.get("error")) / 100,
                latencyLimit: Number(form.get("latency")),
                consecutive: Number(form.get("count")),
                action: form.get("action"),
                automatic: form.has("automatic"),
              },
            };
            if (editing) {
              if (
                confirm(
                  "Replace this plan with the form settings and clear any approval?",
                )
              )
                void run(
                  base + "/" + editing.id + "/review/EDIT",
                  { token: editing.review_token, replacement: payload },
                  changed,
                );
            } else
              void run(
                mode === "draft" ? base + "/drafts" : base,
                payload,
                changed,
              );
          }}
        >
          <label>
            Start time ({Intl.DateTimeFormat().resolvedOptions().timeZone},
            optional)
            <input name="startAt" type="datetime-local" />
          </label>
          <label>
            Stage percentages
            <input name="stages" defaultValue="5, 25, 50, 100" required />
          </label>
          {(
            [
              ["seconds", "Window (seconds)", 60, 30],
              ["minimum", "Minimum samples", 100, 10],
              ["error", "Error limit (%)", 5, 0],
              ["latency", "P95 limit (ms)", 500, 1],
              ["count", "Consecutive breaches", 2, 1],
            ] as const
          ).map(([key, label, value, min]) => (
            <label key={key}>
              {label}
              <input
                name={key}
                type="number"
                defaultValue={value}
                min={min}
                max={
                  {
                    seconds: 86400,
                    minimum: 1000000,
                    error: 100,
                    latency: 2147483647,
                    count: 20,
                  }[key]
                }
                step={key === "error" ? 0.01 : 1}
                required
              />
            </label>
          ))}
          <label>
            On breach
            <select name="action">
              <option>PAUSE</option>
              <option>ALERT</option>
              <option>ROLLBACK</option>
            </select>
          </label>
          <label>
            <input type="checkbox" name="automatic" /> Advance automatically
            after a healthy window
          </label>
          <button value="draft">Save rollout draft</button>
          <button>
            Launch {flag} from v{version}
          </button>
        </form>
      )}
      <button
        onClick={() =>
          run(base, undefined, (rows) => {
            set(rows);
            say(rows.length ? "" : "No releases for this environment.");
            view(undefined);
          })
        }
      >
        Refresh release status
      </button>
      <p role="status">{notice}</p>
      {releases.map((r) => (
        <article key={r.id}>
          <h2>
            {r.flag_key} · {r.state}
          </h2>
          <p>
            Stage {r.stage + 1} · v{r.version} ·{" "}
            {r.state === "ACTIVE"
              ? "Check due " + new Date(r.due).toLocaleString()
              : r.state === "SCHEDULED"
                ? "Starts " + new Date(r.due).toLocaleString()
                : "Monitoring stopped"}
          </p>
          {["DRAFT", "PENDING", "REJECTED", "APPROVED"].includes(r.state) && (
            <>
              <p>
                Proposed start {new Date(r.due).toLocaleString()} · Requested by{" "}
                {r.actor}
              </p>
              {r.review_comment && (
                <p>
                  Review by {r.reviewer} · {r.review_comment}
                </p>
              )}
              {r.mine && r.flag_key === flag && version > 0 && (
                <button form="rollout-editor" value={r.id}>
                  Replace with current form
                </button>
              )}
              {r.state === "PENDING" && !r.mine && (
                <label>
                  Review comment for {r.flag_key}
                  <textarea
                    maxLength={1000}
                    value={comments[r.id] ?? ""}
                    onChange={(e) =>
                      comment({ ...comments, [r.id]: e.target.value })
                    }
                  />
                </label>
              )}
              <div className="bar">
                {(r.mine
                  ? [
                      ...(r.state === "DRAFT"
                        ? ["SUBMIT"]
                        : r.state === "APPROVED"
                          ? ["SCHEDULE"]
                          : []),
                      "CANCEL",
                    ]
                  : r.state === "PENDING"
                    ? ["APPROVE", "REJECT"]
                    : []
                ).map((action) => (
                  <button
                    key={action}
                    disabled={!r.mine && !comments[r.id]?.trim()}
                    onClick={() => {
                      if (confirm(action + " plan for " + r.flag_key + "?"))
                        void run(
                          base + "/" + r.id + "/review/" + action,
                          { token: r.review_token, comment: comments[r.id] },
                          changed,
                        );
                    }}
                  >
                    {action} plan
                  </button>
                ))}
              </div>
            </>
          )}
          <pre>{JSON.stringify(JSON.parse(r.plan), null, 2)}</pre>
          <div className="bar">
            <button
              onClick={() =>
                run(base + "/" + r.id + "/history", undefined, (rows) =>
                  view({ release: r.id, rows }),
                )
              }
            >
              Window history
            </button>
            {["ACTIVE", "PAUSED", "SCHEDULED"].includes(r.state) &&
              (r.state === "SCHEDULED"
                ? ["CANCEL"]
                : [
                    ...(r.state === "ACTIVE"
                      ? ["PAUSE", "ADVANCE"]
                      : ["RESUME"]),
                    "ROLLBACK",
                    "CANCEL",
                  ]
              ).map((cmd) => (
                <button
                  key={cmd}
                  onClick={() => {
                    if (confirm(cmd + " release for " + r.flag_key + "?"))
                      void run(base + "/" + r.id + "/" + cmd, {}, changed);
                  }}
                >
                  {cmd}
                </button>
              ))}
          </div>
          {history?.release === r.id &&
            (history.rows.length ? (
              history.rows.map((row) => (
                <p key={row.observed_at}>
                  {new Date(row.observed_at).toLocaleString()} · {row.result} ·{" "}
                  {row.samples} samples ·{" "}
                  {row.conversion_rate != null &&
                    "Conversion " +
                      (row.conversion_rate * 100).toFixed(1) +
                      "% · "}
                  {row.sdk_error_rate != null &&
                    "SDK errors " +
                      (row.sdk_error_rate * 100).toFixed(1) +
                      "% · "}
                  {row.error_rate === null
                    ? "No data"
                    : (100 * row.error_rate).toFixed(1) +
                      "% errors, p95 " +
                      row.p95 +
                      " ms"}
                </p>
              ))
            ) : (
              <p>No completed windows.</p>
            ))}
        </article>
      ))}
    </details>
  );
}
