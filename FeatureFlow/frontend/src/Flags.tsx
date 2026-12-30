import { relatives } from "./relatives";
import { Copy } from "./Copy";
import { Targeting } from "./Targeting";
import { Reviews } from "./Reviews";
import { Developer } from "./Developer";
import { Releases } from "./Releases";
import { useEffect, useState } from "react";
type Flag = {
  name: string;
  enabled: boolean;
  killed: boolean;
  salt: string;
  type: string;
  weights: { variation: string; points: number }[];
  [k: string]: unknown;
};
export type Snapshot = { version: number; config: Flag };
export type Run = (
  path: string,
  body?: object,
  done?: (data: any) => void,
) => Promise<void>;
function empty(): Flag {
  return {
    name: "",
    type: "BOOLEAN",
    enabled: false,
    killed: false,
    salt: crypto.randomUUID(),
    variations: { off: false, on: true },
    off: "off",
    fallback: "off",
    requires: {},
    individuals: {},
    rules: [],
    weights: [{ variation: "on", points: 0 }],
    experiment: false,
  };
}
export function FlagPanel({
  env,
  run,
  selection,
  snapshots,
  production,
}: {
  env: string;
  run: Run;
  selection?: { key: string; item?: Snapshot };
  production?: boolean;
  snapshots?: Record<string, Snapshot>;
}) {
  const base = "environments/" + env + "/flags";
  const [flags, list] = useState<Record<string, Snapshot>>({});
  const [key, choose] = useState("");
  const [version, setVersion] = useState(0);
  const [source, write] = useState(() => JSON.stringify(empty(), null, 2));
  const [parent, selectParent] = useState("");
  const [variation, selectVariation] = useState("");
  const [population, sample] = useState("");
  const [visitor, identify] = useState("visitor-42");
  const [attrs, attributes] = useState('{"country":"IN","version":"1.10.0"}');
  const [output, display] = useState("");
  const [query, search] = useState("");
  const [history, revisions] = useState<Snapshot[]>([]);
  useEffect(() => {
    if (snapshots) list(snapshots);
  }, [snapshots]);
  useEffect(() => {
    if (selection) edit(selection.key, selection.item);
  }, [selection]);
  let config: Flag | undefined;
  try {
    config = JSON.parse(source);
  } catch {
    config = undefined;
  }
  function edit(k: string, s?: Snapshot) {
    choose(k);
    setVersion(s?.version ?? 0);
    write(JSON.stringify(s?.config ?? empty(), null, 2));
    display("");
    revisions([]);
  }
  function update(patch: Partial<Flag>) {
    write(JSON.stringify({ ...config, ...patch }, null, 2));
  }
  function preview(simulate: boolean) {
    try {
      const subject = { id: visitor, attributes: JSON.parse(attrs) };
      void run(
        base + "/" + key + (simulate ? "/simulate" : "/evaluate"),
        simulate
          ? {
              proposed: config,
              sample: population.trim() ? JSON.parse(population) : [subject],
            }
          : subject,
        (result) => display(JSON.stringify(result, null, 2)),
      );
    } catch {
      display("Enter valid JSON for visitor attributes.");
    }
  }
  const impact = version ? [...relatives(flags, key, true).keys()] : [];
  const valid = /^[a-z][a-z0-9-]{0,79}$/.test(key);
  return (
    <article className="flags">
      <div className="bar">
        <h2>Feature flags</h2>
        <button onClick={() => run(base, undefined, list)}>Load flags</button>
      </div>
      <label>
        Search
        <input value={query} onChange={(e) => search(e.target.value)} />
      </label>
      <div className="bar">
        <button onClick={() => edit("")}>New flag</button>
        {Object.entries(flags)
          .filter(([k, s]) =>
            (k + " " + s.config.name)
              .toLowerCase()
              .includes(query.toLowerCase()),
          )
          .map(([k, s]) => (
            <button key={k} onClick={() => edit(k, s)}>
              {k} · v{s.version}
            </button>
          ))}
      </div>
      <label>
        Flag key
        <input
          disabled={version > 0}
          value={key}
          placeholder="quick-checkout"
          onChange={(e) => choose(e.target.value)}
        />
      </label>
      {config && typeof config === "object" && (
        <>
          <label>
            Display name
            <input
              value={String(config.name ?? "")}
              onChange={(e) => update({ name: e.target.value })}
            />
          </label>
          <div className="bar">
            <label>
              <input
                type="checkbox"
                checked={config.enabled === true}
                onChange={(e) => update({ enabled: e.target.checked })}
              />{" "}
              Enabled
            </label>
            <label>
              <input
                type="checkbox"
                disabled={!config.killed}
                checked={config.killed === true}
                onChange={(e) => update({ killed: e.target.checked })}
              />{" "}
              Emergency override (use review queue to activate)
            </label>
          </div>
          <details>
            <summary>Variations and prerequisites</summary>
            <label>
              Flag type
              <select
                value={String(config.type ?? "")}
                disabled={version > 0}
                onChange={(e) => {
                  const type = e.target.value;
                  const values: Record<string, unknown[]> = {
                    BOOLEAN: [false, true],
                    STRING: ["control", "treatment"],
                    NUMBER: [0, 1],
                    JSON: [{ active: false }, { active: true }],
                  };
                  update({
                    type,
                    variations: { off: values[type][0], on: values[type][1] },
                    fallback: "off",
                    off: "off",
                  });
                }}
              >
                {["BOOLEAN", "STRING", "NUMBER", "JSON"].map((t) => (
                  <option key={t}>{t}</option>
                ))}
              </select>
            </label>
            <p>
              Use Advanced configuration to rename or extend variations and
              customize values.
            </p>
            <pre>{JSON.stringify(config.variations, null, 2)}</pre>
            <label>
              Required flag
              <select
                value={parent}
                onChange={(e) => {
                  selectParent(e.target.value);
                  selectVariation("");
                }}
              >
                <option value="">Choose a prerequisite</option>
                {Object.keys(flags)
                  .filter((k) => k !== key && !impact.includes(k))
                  .map((k) => (
                    <option key={k}>{k}</option>
                  ))}
              </select>
            </label>
            <label>
              Required variation
              <select
                value={variation}
                onChange={(e) => selectVariation(e.target.value)}
              >
                <option value="">Choose variation</option>
                {Object.keys(flags[parent]?.config?.variations ?? {}).map(
                  (v) => (
                    <option key={v}>{v}</option>
                  ),
                )}
              </select>
            </label>
            <button
              disabled={
                !variation || !parent || parent === key || !flags[parent]
              }
              onClick={() => {
                update({
                  requires: {
                    ...(config.requires as object),
                    [parent]: variation,
                  },
                });
                selectParent("");
                selectVariation("");
              }}
            >
              Add prerequisite
            </button>
            {Object.entries(config.requires ?? {}).map(([k, v]) => (
              <p key={k}>
                {k} = {String(v)}{" "}
                <button
                  onClick={() => {
                    const next = {
                      ...(config.requires as Record<string, string>),
                    };
                    delete next[k];
                    update({ requires: next });
                  }}
                >
                  Remove prerequisite
                </button>
              </p>
            ))}
          </details>
          <Targeting
            key={key}
            env={env}
            run={run}
            config={config}
            update={update}
          />
          {config.type === "BOOLEAN" &&
            Array.isArray(config.weights) &&
            config.weights.length === 1 &&
            config.weights[0]?.variation === "on" && (
              <label>
                On allocation · {config.weights[0].points / 100}%
                <input
                  type="range"
                  max={10000}
                  value={config.weights[0].points}
                  onChange={(e) =>
                    update({
                      weights: [{ variation: "on", points: +e.target.value }],
                    })
                  }
                />
              </label>
            )}
        </>
      )}
      <div className="bar">
        <button
          disabled={
            !config ||
            config.type !== "BOOLEAN" ||
            config.off !== "off" ||
            config.fallback !== "off"
          }
          onClick={() =>
            update({
              experiment: true,
              enabled: true,
              weights: [
                { variation: "off", points: 5000 },
                { variation: "on", points: 5000 },
              ],
            })
          }
        >
          Draft 50/50 experiment
        </button>
      </div>
      <details>
        <summary>Advanced configuration</summary>
        <label>
          Configuration JSON
          <textarea
            value={source}
            onChange={(e) => write(e.target.value)}
            rows={14}
          />
        </label>
      </details>
      {!!impact.length && (
        <p className="impact" role="status">
          Changes could affect {impact.length} dependent flags ·{" "}
          {impact.join(", ")}
        </p>
      )}
      <div className="bar">
        <button
          disabled={!valid || !config?.name}
          onClick={() =>
            (!production ||
              confirm("Publish this configuration to production?")) &&
            run(base + "/" + key, { version, config }, (s) => {
              list({ ...flags, [key]: s });
              edit(key, s);
              display("Saved version " + s.version);
            })
          }
        >
          Save version {version + 1}
        </button>
        {version > 0 && (
          <>
            <button
              onClick={() =>
                run(base + "/" + key + "/history", undefined, revisions)
              }
            >
              History
            </button>
            <button
              onClick={() => {
                choose("");
                setVersion(0);
                revisions([]);
              }}
            >
              Duplicate
            </button>
          </>
        )}
      </div>
      {history.map((h) => (
        <details key={h.version}>
          <summary>Version {h.version} · compare to draft</summary>
          <section>
            <pre>{JSON.stringify(h.config, null, 2)}</pre>
            <pre>{source}</pre>
          </section>
          <button
            key={h.version}
            onClick={() => write(JSON.stringify(h.config, null, 2))}
          >
            Load v{h.version} as draft
          </button>
        </details>
      ))}
      <h2 className="simulate">Evaluation playground</h2>
      <label>
        Visitor ID
        <input value={visitor} onChange={(e) => identify(e.target.value)} />
      </label>
      <label>
        Attributes JSON
        <textarea value={attrs} onChange={(e) => attributes(e.target.value)} />
      </label>
      <details>
        <summary>Sample population</summary>
        <label>
          Optional array of up to 500 synthetic contexts
          <textarea
            value={population}
            onChange={(e) => sample(e.target.value)}
            placeholder='[{"id":"sample-1","attributes":{"country":"IN"}}]'
          />
        </label>
        <p>
          Simulations estimate changes within this sample only. Leave blank to
          simulate the single visitor above.
        </p>
      </details>
      <div className="bar">
        <button disabled={!valid || !config} onClick={() => preview(true)}>
          Simulate draft
        </button>
        <button disabled={!version} onClick={() => preview(false)}>
          Evaluate saved
        </button>
      </div>
      {output && <pre aria-live="polite">{output}</pre>}
      <Copy
        env={env}
        flag={key}
        visitor={visitor}
        attributes={attrs}
        output={output}
      />
      <Reviews
        env={env}
        flag={key}
        version={version}
        config={config}
        run={run}
      />
      <Developer env={env} flag={key} version={version} run={run} />
      <Releases env={env} flag={key} version={version} run={run} />
    </article>
  );
}
