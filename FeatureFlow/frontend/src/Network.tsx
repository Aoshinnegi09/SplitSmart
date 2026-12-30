import { useMemo, useRef, useState } from "react";
import {
  Background,
  Controls,
  MarkerType,
  Position,
  ReactFlow,
  type Edge,
  type Node,
} from "@xyflow/react";
import "@xyflow/react/dist/style.css";
import type { Snapshot } from "./Flags";

import { relatives } from "./relatives";
export default function Network({
  flags,
  selected,
  choose,
}: {
  flags: Record<string, Snapshot>;
  selected: string;
  choose: (k: string) => void;
}) {
  const [depth, set] = useState(3);
  const [visible, show] = useState(true);
  const host = useRef<HTMLDivElement>(null);
  const [failure, say] = useState("");
  const graph = useMemo(() => {
    const parents = relatives(flags, selected, false, depth);
    const children = relatives(flags, selected, true, depth);
    const columns = new Map<number, number>();
    const coordinates = new Map<string, number>([[selected, 0]]);
    parents.forEach((level, k) => coordinates.set(k, -level));
    children.forEach((level, k) => coordinates.set(k, level));
    const nodes: Node[] = [],
      edges: Edge[] = [];
    for (const [key, x] of coordinates) {
      const y = columns.get(x) ?? 0;
      columns.set(x, y + 1);
      const s = flags[key],
        c = s.config;
      const state = (c.metadata as { archived?: boolean } | null)?.archived
        ? "Archived"
        : c.killed
          ? "Override"
          : c.enabled
            ? "Enabled"
            : "Disabled";
      nodes.push({
        id: key,
        position: { x: x * 290, y: y * 132 },
        sourcePosition: Position.Right,
        targetPosition: Position.Left,
        data: {
          label: (
            <>
              <strong>{key}</strong>
              <br />
              {state} · v{s.version}
            </>
          ),
        },
        style: {
          background: x < 0 ? "#c9ddf2" : x > 0 ? "#cdede0" : "#ddd6fe",
          color: "#334155",
          border: x === 0 ? "2px solid #8b79c6" : "1px solid #b1c3d5",
          borderRadius: 14,
          width: 204,
          padding: 14,
          fontSize: 14,
        },
      });
      for (const [parent, value] of Object.entries(c.requires ?? {})) {
        if (coordinates.has(parent))
          edges.push({
            id: parent + ":" + key,
            source: parent,
            target: key,
            label: String(value),
            markerEnd: { type: MarkerType.ArrowClosed },
            style: { strokeWidth: 2, stroke: "#7262a8" },
          });
      }
    }
    return { nodes, edges };
  }, [flags, selected, depth]);
  return (
    <div className="graph" ref={host}>
      <div className="row">
        <label>
          Depth · {depth}
          <input
            type="range"
            min="1"
            max="32"
            value={depth}
            onChange={(e) => set(+e.target.value)}
          />
        </label>
        <button aria-expanded={visible} onClick={() => show(!visible)}>
          {visible ? "List only" : "Show graph"}
        </button>
        {document.fullscreenEnabled && visible && (
          <button
            onClick={async () => {
              try {
                if (document.fullscreenElement) await document.exitFullscreen();
                else await host.current?.requestFullscreen();
              } catch {
                say("Fullscreen unavailable.");
              }
            }}
          >
            Toggle fullscreen
          </button>
        )}
      </div>
      {failure && <p role="status">{failure}</p>}
      {visible && (
        <div className="diagram" aria-label="Dependency graph">
          <ReactFlow
            key={selected + ":" + depth}
            nodes={graph.nodes}
            edges={graph.edges}
            nodesConnectable={false}
            nodesDraggable={false}
            onNodeClick={(_, node) => choose(node.id)}
            onNodeDoubleClick={(_, node) => choose(node.id)}
            fitView
            fitViewOptions={{ padding: 0.25, maxZoom: 1.1 }}
            minZoom={0.08}
            maxZoom={2}
          >
            <Background color="#c9ddf2" gap={20} />
            <Controls showInteractive={false} />
          </ReactFlow>
        </div>
      )}
      <p>
        Arrows point from a prerequisite to its dependents. Green cards show
        affected flags. The list below includes all downstream levels.
      </p>
    </div>
  );
}
