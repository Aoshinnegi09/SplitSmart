import { today } from "./format";
export type Row = (string | number)[];
export function csv(rows: Row[]) {
  return rows
    .map((row) =>
      row
        .map((value) => {
          const s = String(value);
          const safe =
            typeof value === "string" &&
            /^[\s\u0000-\u001f\uFEFF]*[=+@\-\t\r\n]/u.test(s)
              ? "'" + s
              : s;
          return '"' + safe.replaceAll('"', '""') + '"';
        })
        .join(","),
    )
    .join("\r\n");
}
export function download(name: string, rows: Row[]) {
  const a = document.createElement("a");
  a.href = URL.createObjectURL(
    new Blob(["\ufeff" + csv(rows)], { type: "text/csv;charset=utf-8" }),
  );
  a.download = name + ".csv";
  a.click();
  setTimeout(() => URL.revokeObjectURL(a.href), 1000);
}
export function range(period: string, now = today()) {
  const [year, month, day] = now.split("-").map(Number);
  const iso = (m: number, d: number) =>
    new Date(Date.UTC(year, m - 1, d)).toISOString().slice(0, 10);
  switch (period) {
    case "Last 7 days":
      return [iso(month, day - 6), now];
    case "Last 30 days":
      return [iso(month, day - 29), now];
    case "Current month":
      return [iso(month, 1), now];
    case "Previous month":
      return [iso(month - 1, 1), iso(month, 0)];
    case "Current year":
      return [iso(1, 1), now];
    default:
      return ["", ""];
  }
}
export const periods = [
  "All dates",
  "Last 7 days",
  "Last 30 days",
  "Current month",
  "Previous month",
  "Current year",
];
export function analyze(
  rows: {
    date: string;
    amount: number;
    category: string;
    paid: number;
    share: number;
  }[],
  start: string,
  end: string,
) {
  const months = new Map<string, number>(),
    groups = new Map<string, number>();
  let total = 0,
    paid = 0,
    share = 0;
  for (const r of rows) {
    const m = r.date.slice(0, 7);
    months.set(m, (months.get(m) || 0) + r.amount);
    groups.set(r.category, (groups.get(r.category) || 0) + r.amount);
    total += r.amount;
    paid += r.paid;
    share += r.share;
  }
  const dates = rows.map((r) => r.date).sort();
  const days = dates.length
    ? Math.max(
        1,
        (Date.parse(end || dates.at(-1)!) - Date.parse(start || dates[0])) /
          86400000 +
          1,
      )
    : 1;
  return {
    total,
    paid,
    share,
    daily: Math.round(total / days),
    top: [...groups].sort((a, b) => b[1] - a[1])[0]?.[0] || "—",
    months: [...months].sort(([a], [b]) => a.localeCompare(b)),
  };
}
