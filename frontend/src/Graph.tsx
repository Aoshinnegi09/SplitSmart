import { useRef, useState } from "react";
import { money, type Plan, type Member } from "./format";
export function Graph({
  plan,
  currency,
  members,
  me,
  request,
}: {
  plan: Plan;
  currency: string;
  members: Member[];
  me: string;
  request: (id: string, value: number) => void;
}) {
  const [before, set] = useState(false),
    [zoom, scale] = useState(1),
    [focus, select] = useState(""),
    [table, toggle] = useState(false);
  const ref = useRef<HTMLDivElement>(null);
  const edges = before ? plan.before : plan.after;
  const ids = [...new Set(edges.flatMap((e) => [e.from, e.to]))];
  const pos = (id: string) => {
    const a = (2 * Math.PI * ids.indexOf(id)) / ids.length;
    return [320 + 220 * Math.cos(a), 175 + 125 * Math.sin(a)];
  };
  const name = (id: string) =>
    members.find((m) => m.id === id)?.name || "Former member";
  return (
    <div ref={ref} className="panel">
      <div className="row">
        <h2>Debt map</h2>
        <button
          onClick={() => {
            set(!before);
            select("");
          }}
        >
          {before ? "Show recommendations" : "Show original"}
        </button>
        <button onClick={() => toggle(!table)}>
          {table ? "Graph" : "Table"}
        </button>
        <button
          aria-label="Zoom out"
          onClick={() => scale(Math.max(1, zoom - 0.5))}
        >
          −
        </button>
        <button
          aria-label="Zoom in"
          onClick={() => scale(Math.min(4, zoom + 0.5))}
        >
          +
        </button>
        <button onClick={() => scale(1)}>Fit</button>
        <button
          onClick={() =>
            document.fullscreenElement
              ? document.exitFullscreen()
              : ref.current?.requestFullscreen()
          }
        >
          Fullscreen
        </button>
      </div>
      <p>
        {before ? "Pairwise obligations" : "Recommended transfers"} ·{" "}
        {plan.method} · {plan.micros} μs
      </p>
      {!table && ids.length > 0 && (
        <div
          tabIndex={0}
          aria-label="Pan debt map with arrow keys"
          style={{
            overflow: "auto",
            maxHeight: 460,
            maxWidth: 840,
            marginInline: "auto",
          }}
        >
          <svg
            viewBox="0 0 640 350"
            width={zoom * 100 + "%"}
            style={{ display: "block", maxWidth: "none" }}
            role="group"
            aria-label="Amber debtors pay green creditors"
          >
            <defs>
              <marker
                id="tip"
                markerWidth="8"
                markerHeight="8"
                refX="7"
                refY="4"
                orient="auto"
              >
                <path d="M0 0L8 4L0 8" fill="#5062bd" />
              </marker>
            </defs>
            {edges.map((e, i) => {
              const [x, y] = pos(e.from),
                [a, b] = pos(e.to),
                k = 24 / Math.hypot(a - x, b - y);
              return (
                <g key={i}>
                  <line
                    x1={x}
                    y1={y}
                    x2={a - (a - x) * k}
                    y2={b - (b - y) * k}
                    stroke="#5062bd"
                    strokeWidth="2"
                    markerEnd="url(#tip)"
                  />
                  <text
                    style={{
                      paintOrder: "stroke",
                      stroke: "white",
                      strokeWidth: 5,
                      fontWeight: 600,
                    }}
                    x={(x + a) / 2}
                    y={(y + b) / 2 - 5}
                    textAnchor="middle"
                  >
                    {money(e.amount, currency)}
                  </text>
                </g>
              );
            })}
            {ids.map((id) => {
              const [x, y] = pos(id);
              return (
                <g
                  key={id}
                  role="button"
                  tabIndex={0}
                  aria-label={name(id).slice(0, 2) + " — Filter " + name(id)}
                  aria-pressed={focus === id}
                  onKeyDown={(e) => {
                    if (["Enter", " "].includes(e.key)) {
                      e.preventDefault();
                      select(id === focus ? "" : id);
                    }
                  }}
                  onClick={() => select(id === focus ? "" : id)}
                  style={{ cursor: "pointer" }}
                >
                  <circle
                    cx={x}
                    cy={y}
                    r="22"
                    fill={
                      edges.some((e) => e.from === id) ? "#ffe5b6" : "#a8ebd8"
                    }
                  />
                  <text x={x} y={y + 5} textAnchor="middle">
                    {name(id).slice(0, 2)}
                  </text>
                </g>
              );
            })}
          </svg>
        </div>
      )}
      <p>Amber sends · Green receives · Select a node to filter</p>
      {focus && <button onClick={() => select("")}>Clear filter</button>}
      {edges
        .filter((e) => !focus || [e.from, e.to].includes(focus))
        .map((e, i) => (
          <div className="item" key={i}>
            {name(e.from)} → {name(e.to)}{" "}
            <strong>{money(e.amount, currency)}</strong>
            {!before && e.from === me && (
              <button onClick={() => request(e.to, e.amount)}>
                Record payment
              </button>
            )}
          </div>
        ))}
      {!edges.length && <p>No outstanding transfers.</p>}
    </div>
  );
}
