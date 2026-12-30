import { it, expect } from "vitest";
import { range, csv, analyze } from "./report";
it("quotes multiline data and blocks leading formula characters", () => {
  expect(csv([[" =3", "+4", "@foo", "-4", 'a"b,c', "\t=HYPERLINK", -4]])).toBe(
    '"\' =3","\'+4","\'@foo","\'-4","a""b,c","\'\t=HYPERLINK","-4"',
  );
});
it("includes leap day and crosses year correctly", () => {
  expect(range("Previous month", "2024-03-01")).toEqual([
    "2024-02-01",
    "2024-02-29",
  ]);
  expect(range("Last 7 days", "2025-01-02")).toEqual([
    "2024-12-27",
    "2025-01-02",
  ]);
});
it("separates payer, individual share and group volume", () => {
  const r = analyze(
    [
      {
        date: "2026-02-01",
        amount: 999,
        category: "Travel",
        paid: 999,
        share: 333,
      },
      {
        date: "2026-02-02",
        amount: 501,
        category: "Food",
        paid: 0,
        share: 167,
      },
    ],
    "2026-02-01",
    "2026-02-03",
  );
  expect(r).toMatchObject({
    paid: 999,
    share: 500,
    total: 1500,
    daily: 500,
    top: "Travel",
    months: [["2026-02", 1500]],
  });
});
