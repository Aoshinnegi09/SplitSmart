import { expect, test } from "vitest";
import { bucket, included } from "./allocate";

test("rollout boundaries", () => {
  expect(included(0, 0)).toBe(false);
  expect(included(9999, 10000)).toBe(true);
  expect(included(1000, 1000)).toBe(false);
  expect(() => included(5, -1)).toThrow();
});
test("stable UTF-8 allocation", async () => {
  const sample = () => bucket("shop", "dev", "checkout", "v1", "उदय");
  expect(await sample()).toBe(8668);
  await expect(bucket("shop", "dev", "checkout", "v1", " ")).rejects.toThrow();
});
