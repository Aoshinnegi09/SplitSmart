import { useState } from "react";
import type { Run } from "./Flags";
type Condition = { field: string; op: string; values: string[] };
type Group = { name: string; conditions: Condition[]; any: boolean };
type Rule = {
  id: string;
  variation: string;
  conditions: Condition[];
  any: boolean;
};
type Row = {
  flag_key: string;
  version: number;
  status: string;
  changed_at: string;
  owner_id: string;
  age_days: number;
  last_seen?: string;
  inactive: boolean;
  study_ended: boolean;
  long_allocation: boolean;
};
export function Targeting({
  run,
  env,
  config,
  update,
}: {
  run: Run;
  env: string;
  config: Record<string, any>;
  update: (p: Record<string, unknown>) => void;
}) {
  const [segments, show] = useState<Group[]>([]);
  const [rows, list] = useState<Row[]>([]);
  const [note, say] = useState("");
  const [variation, select] = useState("");
  const [visitor, identify] = useState("");
  const [name, title] = useState("");
  const [any, mode] = useState(false);
  const [conditions, set] = useState<Condition[]>([]);
  const choices = Object.keys(config.variations ?? {});
  const target = choices.includes(variation) ? variation : choices[0];
  const metadata = config.metadata ?? {};
  const root = "environments/" + env;
  const rules: Rule[] = Array.isArray(config.rules) ? config.rules : [];
  function change(values: object) {
    update({ metadata: { ...metadata, ...values } });
  }
  return (
    <>
      <details>
        <summary>Lifecycle and ownership</summary>
        <label>
          Description
          <textarea
            value={metadata.description ?? ""}
            onChange={(e) => change({ description: e.target.value })}
          />
        </label>
        <label>
          Tags, separated by commas
          <input
            value={Array.isArray(metadata.tags) ? metadata.tags.join(",") : ""}
            onChange={(e) => change({ tags: e.target.value.split(",") })}
          />
        </label>
        <label>
          Expiration date
          <input
            type="date"
            value={metadata.expires ?? ""}
            onChange={(e) => change({ expires: e.target.value || null })}
          />
        </label>
        <label>
          Removal ticket
          <input
            value={metadata.ticket ?? ""}
            onChange={(e) => change({ ticket: e.target.value })}
          />
        </label>
        <label>
          <input
            type="checkbox"
            checked={metadata.archived === true}
            onChange={(e) => change({ archived: e.target.checked })}
          />{" "}
          Archive on save and serve the off variation
        </label>
        <button onClick={() => run(root + "/lifecycle", undefined, list)}>
          Check lifecycle
        </button>
        <p>
          Age review means no configuration edit in 90 days. Evaluation activity
          is unknown.
        </p>
        {rows.map((row) => (
          <p key={row.flag_key}>
            {row.flag_key} v{row.version} · {row.status} ·{" "}
            {new Date(row.changed_at).toLocaleDateString()} · Owner{" "}
            {row.owner_id ?? "Unassigned"} · {row.age_days} days old ·{" "}
            {row.last_seen
              ? "Last evaluated " + new Date(row.last_seen).toLocaleString()
              : "No recorded evaluation"}
            {row.inactive && " · Inactive 90 days"}
            {row.study_ended && " · Study ended"}
            {row.long_allocation && " · 100% allocation for 30+ days"}
          </p>
        ))}
      </details>
      <details>
        <summary>Targets and reusable segments</summary>
        <label>
          Serve variation
          <select value={target ?? ""} onChange={(e) => select(e.target.value)}>
            {choices.map((k) => (
              <option key={k}>{k}</option>
            ))}
          </select>
        </label>
        <label>
          Individual visitor
          <input value={visitor} onChange={(e) => identify(e.target.value)} />
        </label>
        <button
          disabled={!visitor.trim() || !target}
          onClick={() => {
            update({
              individuals: { ...config.individuals, [visitor]: target },
            });
            identify("");
          }}
        >
          Set visitor override
        </button>
        {Object.keys(config.individuals ?? {}).map((id) => (
          <p key={id}>
            {id} → {String(config.individuals[id])}{" "}
            <button
              onClick={() => {
                const next = { ...config.individuals };
                delete next[id];
                update({ individuals: next });
              }}
            >
              Remove override
            </button>
          </p>
        ))}
        <label>
          Rule or segment name
          <input value={name} onChange={(e) => title(e.target.value)} />
        </label>
        <label>
          Match
          <select
            value={any ? "any" : "all"}
            onChange={(e) => mode(e.target.value === "any")}
          >
            <option value="all">All conditions</option>
            <option value="any">Any condition</option>
          </select>
        </label>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            const data = new FormData(e.currentTarget);
            const op = String(data.get("op"));
            const value = String(data.get("value"));
            set([
              ...conditions,
              {
                field: String(data.get("field")),
                op,
                values:
                  op === "EXISTS"
                    ? []
                    : ["IN", "NOT_IN"].includes(op)
                      ? value.split(",").map((v) => v.trim())
                      : [value],
              },
            ]);
          }}
        >
          <label>
            Attribute
            <input name="field" required placeholder="country" />
          </label>
          <label>
            Operator
            <select name="op">
              {[
                "EQ",
                "NE",
                "IN",
                "NOT_IN",
                "CONTAINS",
                "STARTS",
                "ENDS",
                "GT",
                "LT",
                "GTE",
                "LTE",
                "VERSION_GT",
                "VERSION_GTE",
                "VERSION_LT",
                "VERSION_LTE",
                "EXISTS",
              ].map((o) => (
                <option key={o}>{o}</option>
              ))}
            </select>
          </label>
          <label>
            Value or comma list
            <input name="value" />
          </label>
          <button disabled={conditions.length >= 16}>Add condition</button>
        </form>
        {conditions.map((c, i) => (
          <p key={i}>
            {c.field} {c.op} {c.values.join(", ")}{" "}
            <button onClick={() => set(conditions.filter((_, n) => n !== i))}>
              Remove
            </button>
          </p>
        ))}
        <div className="bar">
          <button
            disabled={
              !name.trim() ||
              !conditions.length ||
              !target ||
              rules.some((r) => r?.id === name)
            }
            onClick={() => {
              update({
                rules: [
                  ...rules,
                  { id: name, conditions, any, variation: target },
                ],
              });
              set([]);
              title("");
            }}
          >
            Append rule
          </button>
          <button
            disabled={!name.trim() || !conditions.length}
            onClick={() =>
              run(root + "/segments", { name, conditions, any }, () =>
                say("Segment saved."),
              )
            }
          >
            Save segment
          </button>
          <button
            onClick={() =>
              run(root + "/segments", undefined, (items) => {
                show(items);
                say(
                  items.length
                    ? "Select a segment to copy its current conditions."
                    : "No segments yet.",
                );
              })
            }
          >
            Load segments
          </button>
        </div>
        <p role="status">{note}</p>
        {segments.map((s) => (
          <button
            key={s.name}
            onClick={() => {
              set(s.conditions);
              mode(s.any);
              title(s.name);
            }}
          >
            {s.name}
          </button>
        ))}
        {rules.map((r, i) => (
          <div className="bar" key={i}>
            {i + 1}. {String(r?.id)} → {String(r?.variation)}
            <button
              disabled={!i}
              onClick={() => {
                const next = rules.slice();
                [next[i - 1], next[i]] = [next[i], next[i - 1]];
                update({ rules: next });
              }}
            >
              Move up
            </button>
            <button
              onClick={() => update({ rules: rules.filter((_, n) => n !== i) })}
            >
              Remove rule
            </button>
          </div>
        ))}
      </details>
    </>
  );
}
