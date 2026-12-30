import { expect, test } from "vitest";
import { compare, ratioStatus, twoSided } from "./statistics";
const pair = [
  { exposed: 1000, converted: 100, points: 5000 },
  { exposed: 1000, converted: 150, points: 5000 },
];
test("normal reference values", () => {
  expect(twoSided(1.96)).toBeCloseTo(0.05, 5);
  expect(twoSided(-1.96)).toBe(twoSided(1.96));
  expect(twoSided(0)).toBeCloseTo(1);
});
test("defer inference until end and check minimum", () => {
  expect(compare(pair, 1, 100, false)?.adjustedP).toBeNull();
  expect(compare(pair, 1, 1001, true)?.adjustedP).toBeNull();
  const result = compare(pair, 1, 100, true)!;
  expect(result.diff).toBeCloseTo(0.05);
  expect(result.relative).toBeCloseTo(0.5);
  expect(result.adjustedP).toBeCloseTo(0.00072, 5);
});
test("unequal allocation, mismatch and missing denominator", () => {
  const arms = [
    { ...pair[0], points: 2500 },
    { ...pair[1], points: 7500, exposed: 3000 },
  ];
  expect(ratioStatus(arms)).toEqual("No mismatch detected");
  arms[0].exposed = 2000;
  expect(ratioStatus(arms)).toEqual("Mismatch");
  expect(compare(arms, 1, 100, true)?.adjustedP).toBeNull();
  arms[0].exposed = 0;
  expect(compare(arms, 1, 100, true)).toBeNull();
});
