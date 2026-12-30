import { useState } from "react";
import type { Run } from "./Flags";
type Review = {
  id: string;
  flag_key: string;
  base: number;
  requester: string;
  state: string;
  proposed: string;
  previous: string | null;
  rationale: string;
  feedback: string;
};
type Feed = {
  required: boolean;
  production: boolean;
  role: string;
  entries: Review[];
  emergencies: {
    actor: string;
    reason: string;
    affected: string;
    created_at: string;
  }[];
};
export function Reviews({
  env,
  run,
  flag,
  version,
  config,
}: {
  env: string;
  run: Run;
  flag: string;
  version: number;
  config: unknown;
}) {
  const path = "environments/" + env + "/reviews";
  const [feed, show] = useState<Feed>();
  const [reason, setReason] = useState("");
  const [keys, setKeys] = useState("");
  const [message, say] = useState("");
  function changed() {
    show(undefined);
    setReason("");
    setKeys("");
    say("Recorded. Refresh reviews and load the latest flags.");
  }
  return (
    <details>
      <summary>Review queue and emergency actions</summary>
      <p>
        Proposals preserve the draft and its base version. Another authorized
        reviewer must approve before publication.
      </p>
      <label>
        Reason or review comment
        <textarea
          maxLength={1000}
          value={reason}
          onChange={(e) => setReason(e.target.value)}
        />
      </label>
      <div className="bar">
        <button
          disabled={!flag || !config || !reason.trim()}
          onClick={() =>
            run(
              path,
              { key: flag, version, config, rationale: reason },
              changed,
            )
          }
        >
          Submit draft for review
        </button>
        <button
          onClick={() =>
            run(path, undefined, (data) => {
              show(data);
              say("");
            })
          }
        >
          Refresh reviews
        </button>
      </div>
      <p role="status">{message}</p>
      {feed && (
        <>
          {feed.production && (
            <>
              <p>
                Two-person review {feed.required ? "required" : "optional"}.
                Required review blocks direct edits. Save rollout drafts in the
                progressive rollout panel for separate review.
              </p>
              {feed.role === "OWNER" && (
                <button
                  onClick={() => {
                    if (confirm("Change production review requirements?"))
                      void run(
                        path + "/policy",
                        { required: !feed.required },
                        changed,
                      );
                  }}
                >
                  {feed.required
                    ? "Make review optional"
                    : "Require two-person review"}
                </button>
              )}
            </>
          )}
          {feed.entries.length === 0 && <p>Queue is empty.</p>}
          {feed.entries.map((entry) => (
            <article key={entry.id}>
              <h2>
                {entry.flag_key} · {entry.state}
              </h2>
              <p>
                Requested by {entry.requester} · {entry.rationale}
              </p>
              <p>{entry.feedback}</p>
              <section>
                <div>
                  Base v{entry.base}
                  <pre>
                    {entry.previous
                      ? JSON.stringify(JSON.parse(entry.previous), null, 2)
                      : "New flag"}
                  </pre>
                </div>
                <div>
                  Proposed
                  <pre>
                    {JSON.stringify(JSON.parse(entry.proposed), null, 2)}
                  </pre>
                </div>
              </section>
              {entry.state === "PENDING" && (
                <div className="bar">
                  {[true, false].map((approve) => (
                    <button
                      key={String(approve)}
                      disabled={!reason.trim()}
                      onClick={() =>
                        run(
                          path + "/" + entry.id + "/decision",
                          { approve, comment: reason },
                          changed,
                        )
                      }
                    >
                      {approve ? "Approve and publish" : "Reject"}
                    </button>
                  ))}
                </div>
              )}
            </article>
          ))}
          <label>
            Emergency flag keys, separated by commas
            <input value={keys} onChange={(e) => setKeys(e.target.value)} />
          </label>
          <button
            disabled={!keys.trim() || !reason.trim()}
            onClick={() => {
              if (confirm("Force these flags off in this environment? " + keys))
                void run(
                  path + "/emergency",
                  { keys: keys.split(",").map((k) => k.trim()), reason },
                  changed,
                );
            }}
          >
            Force selected flags off
          </button>
          {feed.emergencies.map((item) => (
            <p key={item.created_at}>
              {item.created_at} · {item.reason} · {item.affected}
            </p>
          ))}
        </>
      )}
    </details>
  );
}
