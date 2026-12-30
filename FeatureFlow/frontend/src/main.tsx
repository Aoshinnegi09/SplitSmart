import { WorkspacePanel } from "./Workspace";
import { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import { GitBranch, FlaskConical } from "lucide-react";
import { bucket, included } from "./allocate";
import "./style.css";
import "./console.css";

function Preview() {
  const [fields, setFields] = useState<
    [string, string, string, string, string]
  >(["store", "staging", "quick-checkout", "v1", "visitor-42"]);
  const [percent, setPercent] = useState(25);
  const [slot, setSlot] = useState<number>();
  const [error, setError] = useState("");
  const [status, setStatus] = useState("Checking API");
  useEffect(() => {
    let current = true;
    fetch("/actuator/health", { signal: AbortSignal.timeout(3000) })
      .then((r) => r.json())
      .then((data) => {
        if (current)
          setStatus(data.status === "UP" ? "API healthy" : "API unavailable");
      })
      .catch(() => {
        if (current) setStatus("API unavailable");
      });
    return () => {
      current = false;
    };
  }, []);
  useEffect(() => {
    let current = true;
    setSlot(undefined);
    setError("");
    bucket(...fields)
      .then((n) => {
        if (current) setSlot(n);
      })
      .catch((e) => {
        if (current) setError(e.message);
      });
    return () => {
      current = false;
    };
  }, [fields]);
  const active = slot !== undefined && included(slot, percent * 100);
  return (
    <main>
      <header>
        <GitBranch size={32} /> FeatureFlow <small>{status}</small>
      </header>
      <WorkspacePanel />
      <details className="sdk-intro">
        <summary>Developer guide · connect an application</summary>
        <p>
          Use Credentials to issue a key in the environment that owns the flag.
          Keep server keys on your server. The public client returns decisions
          without targeting rules.
        </p>
        <pre>
          {
            'import { FeatureFlow } from "./sdk/javascript/client.mjs";\nconst client = new FeatureFlow(location.origin, publicKey);\nconst enabled = await client.get("quick-checkout", {id: visitorId, attributes: {}}, false);\nclient.close();'
          }
        </pre>
        <p>
          Choose a safe default. A missing key, unknown flag or unavailable
          service can return that default. See the SDK guide in the console for
          server integration.
        </p>
      </details>
      <h1>Rollout preview</h1>
      <p>Try a release on one visitor. Inputs stay in this browser.</p>
      <section>
        <article>
          <h2>Allocation settings</h2>
          {[
            "Project",
            "Environment",
            "Flag key",
            "Allocation salt",
            "Visitor ID",
          ].map((name, i) => (
            <label key={name}>
              {name}
              <input
                value={fields[i]}
                maxLength={128}
                onChange={(event) => {
                  const copy: typeof fields = [...fields];
                  copy[i] = event.target.value;
                  setFields(copy);
                }}
              />
            </label>
          ))}
        </article>
        <article>
          <h2>
            <FlaskConical /> Local simulation
          </h2>
          <label>
            Rollout <b>{percent}%</b>
            <input
              type="range"
              value={percent}
              onChange={(e) => setPercent(+e.target.value)}
            />
          </label>
          <div className="grid grid-cols-10 gap-1" aria-hidden>
            {Array.from({ length: 100 }, (_, i) => (
              <i
                key={i}
                className={
                  (i < percent ? "on " : "") +
                  (slot !== undefined && Math.floor(slot / 100) === i
                    ? "current"
                    : "")
                }
              />
            ))}
          </div>
          <output aria-live="polite">
            {error ||
              (slot === undefined
                ? "Calculating…"
                : (active ? "Included" : "Excluded") + " · Bucket " + slot)}
          </output>
          <p>
            Each tile represents 100 buckets. The outlined tile contains this
            visitor. Buckets below {percent * 100} receive the feature.
          </p>
        </article>
      </section>
    </main>
  );
}
createRoot(document.getElementById("root")!).render(<Preview />);
