import { it, expect } from "vitest";
import { cents, money } from "./format";
it("parses decimal strings without binary rounding", () => {
  expect(cents("1.15")).toBe(115);
  expect(cents("0.1")).toBe(10);
});
it("rejects invalid amounts", () => {
  for (const value of ["1.111", "-1", "1e2", ""])
    expect(() => cents(value)).toThrow();
});
it("formats INR", () => expect(money(12345)).toContain("123.45"));
