import { compare, ratioStatus } from "./statistics";
import { useState } from "react";
import type { Run } from "./Flags";
type Credential = { id: string; kind: string; created_at: string };
type Study = {
  id: string;
  name: string;
  flag_key: string;
  version: number;
  status: string;
  minimum: number;
  metric: string;
  hypothesis: string;
};
type Arm = {
  points: number;
  variation: string;
  exposed: number;
  converted: number;
  rate: number | null;
  lower: number | null;
  upper: number | null;
};
function pct(n: number | null) {
  return n === null ? "—" : (n * 100).toFixed(2) + "%";
}
export function Developer({
  env,
  run,
  flag,
  version,
}: {
  env: string;
  run: Run;
  flag: string;
  version: number;
}) {
  const root = "environments/" + env;
  const [keys, setKeys] = useState<Credential[]>([]);
  const [secret, reveal] = useState("");
  const [studies, list] = useState<Study[]>([]);
  const [result, chart] = useState<{ id: string; arms: Arm[] }>();
  const [note, say] = useState("");
  function issue(kind: string, replace?: string) {
    reveal("");
    void run(root + "/keys", { kind, replace }, (data) => {
      setKeys([]);
      reveal(data.key);
    });
  }
  return (
    <>
      <details
        onToggle={(e) => {
          if (!e.currentTarget.open) reveal("");
        }}
      >
        <summary>SDK access</summary>
        <p>
          Owners and administrators can issue keys. Use public keys for browser
          evaluation. Keep server keys private.
        </p>
        <div className="bar">
          {["PUBLIC", "SERVER"].map((k) => (
            <button key={k} onClick={() => issue(k)}>
              Issue {k.toLowerCase()} key
            </button>
          ))}
          <button
            onClick={() =>
              run(root + "/keys", undefined, (rows) => {
                setKeys(rows);
                say(rows.length ? "" : "No active keys.");
              })
            }
          >
            List keys
          </button>
        </div>
        {secret && (
          <output>
            Save this key securely. It is shown once.<pre>{secret}</pre>
            <button onClick={() => reveal("")}>Dismiss key</button>
          </output>
        )}
        {keys.map((k) => (
          <div key={k.id} className="bar">
            <p>
              {k.kind} · {k.id}
            </p>
            <button
              onClick={() => {
                if (confirm("Revoke the old key and issue a replacement?"))
                  issue(k.kind, k.id);
              }}
            >
              Rotate
            </button>
            <button
              onClick={() => {
                if (confirm("Revoke this key?"))
                  void run(root + "/keys/" + k.id + "/revoke", {}, () => {
                    reveal("");
                    setKeys(keys.filter((key) => key.id !== k.id));
                  });
              }}
            >
              Revoke
            </button>
          </div>
        ))}
      </details>
      <details>
        <summary>Experiments</summary>
        <p>
          Save an enabled experiment with weights totaling 10,000 before
          starting. Counts include distinct visitors exposed through server SDK
          calls.
        </p>
        {version > 0 && (
          <form
            onSubmit={(event) => {
              event.preventDefault();
              const form = new FormData(event.currentTarget);
              void run(
                root + "/experiments",
                {
                  key: flag,
                  version,
                  name: form.get("name"),
                  metric: form.get("metric"),
                  hypothesis: form.get("hypothesis"),
                  minimum: Number(form.get("minimum")),
                  hours: Number(form.get("hours")),
                },
                () =>
                  say("Study started. Load experiments to inspect results."),
              );
            }}
          >
            <label>
              Study name
              <input name="name" required maxLength={100} />
            </label>
            <label>
              Hypothesis
              <input name="hypothesis" required />
            </label>
            <label>
              Conversion metric
              <input name="metric" required />
            </label>
            <label>
              Minimum per arm
              <input
                name="minimum"
                type="number"
                min={10}
                required
                defaultValue="100"
              />
            </label>
            <label>
              Hours
              <input
                name="hours"
                type="number"
                min={1}
                max={8760}
                required
                defaultValue="24"
              />
            </label>
            <button>
              Start study for {flag} v{version}
            </button>
          </form>
        )}
        <button
          onClick={() =>
            run(root + "/experiments", undefined, (rows) => {
              list(rows);
              say(rows.length ? "" : "No studies yet.");
              chart(undefined);
            })
          }
        >
          Load experiments
        </button>
        {studies.map((s) => (
          <article key={s.id}>
            <h2>
              {s.name} · {s.status}
            </h2>
            <p>{s.hypothesis}</p>
            <p>
              {s.flag_key} v{s.version} · {s.metric}
            </p>
            <div className="bar">
              <button
                onClick={() =>
                  run(root + "/experiments/" + s.id, undefined, (arms) =>
                    chart({ id: s.id, arms }),
                  )
                }
              >
                Results
              </button>
              {s.status === "ACTIVE" && (
                <button
                  onClick={() => {
                    if (
                      confirm(
                        "Stop collecting study data? Flag allocation will continue.",
                      )
                    )
                      void run(
                        root + "/experiments/" + s.id + "/cancel",
                        {},
                        () =>
                          list(
                            studies.map((x) =>
                              x.id === s.id ? { ...x, status: "CANCELLED" } : x,
                            ),
                          ),
                      );
                  }}
                >
                  Cancel study
                </button>
              )}
            </div>
            {result?.id === s.id && (
              <>
                <p>Allocation check · {ratioStatus(result.arms)}</p>
                {result.arms.slice(1).map((arm, i) => {
                  const stats = compare(
                    result.arms,
                    i + 1,
                    s.minimum,
                    s.status === "ENDED",
                  );
                  return (
                    <p key={arm.variation}>
                      {arm.variation} vs {result.arms[0].variation} ·{" "}
                      {stats ? (
                        <>
                          {(stats.diff * 100).toFixed(2)} percentage points ·{" "}
                          {pct(stats.relative)} relative lift ·{" "}
                          {stats.adjustedP === null
                            ? "Inference withheld"
                            : "Adjusted p = " +
                              stats.adjustedP.toPrecision(3) +
                              (stats.adjustedP < 0.05
                                ? " (significant at 5%)"
                                : " (inconclusive)")}
                        </>
                      ) : (
                        "Awaiting exposures"
                      )}
                    </p>
                  );
                })}
                {result.arms.map((arm) => (
                  <div key={arm.variation}>
                    <p>
                      {arm.variation} · {arm.converted} / {arm.exposed} ·{" "}
                      {pct(arm.rate)} · 95% Wilson interval {pct(arm.lower)} to{" "}
                      {pct(arm.upper)}
                    </p>
                    {arm.rate !== null && (
                      <meter
                        aria-label={arm.variation}
                        min={0}
                        max={1}
                        value={arm.rate}
                      />
                    )}
                    {arm.exposed < s.minimum && (
                      <p>Below planned sample size</p>
                    )}
                  </div>
                ))}
                <p>
                  First arm is control. Inference requires a completed study
                  with adequate samples and allocation checks. Repeated checks
                  before the planned end can lead to false conclusions.
                </p>
              </>
            )}
          </article>
        ))}
      </details>
      <p role="status">{note}</p>
    </>
  );
}
