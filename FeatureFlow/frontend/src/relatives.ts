import type { Snapshot } from "./Flags";
export function relatives(
  flags: Record<string, Snapshot>,
  id: string,
  reverse: boolean,
  limit = 32,
) {
  const edges = new Map<string, string[]>();
  for (const [child, s] of Object.entries(flags)) {
    for (const parent of Object.keys(s.config.requires ?? {})) {
      const key = reverse ? parent : child;
      if (!edges.has(key)) edges.set(key, []);
      edges.get(key)!.push(reverse ? child : parent);
    }
  }
  const levels = new Map<string, number>([[id, 0]]);
  for (const [key, level] of levels) {
    if (level >= limit) continue;
    for (const next of edges.get(key) ?? [])
      if (!levels.has(next)) levels.set(next, level + 1);
  }
  levels.delete(id);
  return levels;
}
