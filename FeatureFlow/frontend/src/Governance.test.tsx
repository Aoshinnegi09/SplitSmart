// @vitest-environment jsdom
import React from "react";
import { afterEach, test, expect, vi } from "vitest";
import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { Reviews } from "./Reviews";
import { Developer } from "./Developer";
afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});
function click(label: string) {
  fireEvent.click(screen.getByText(label));
}
function enter(label: RegExp, value: string) {
  fireEvent.change(screen.getByLabelText(label), { target: { value } });
}
const props = { env: "prod", flag: "shop", version: 3 };
test("review comments, decisions and emergency confirmation", () => {
  const path = "environments/prod/reviews";
  const run = vi.fn(
    async (_url: string, body?: object, done?: (d: any) => void) => {
      done?.(
        body
          ? {}
          : {
              role: "OWNER",
              required: true,
              production: true,
              emergencies: [],
              entries: [
                {
                  id: "r",
                  flag_key: "shop",
                  base: 2,
                  proposed: "{}",
                  previous: "{}",
                  state: "PENDING",
                  requester: "other",
                },
              ],
            },
      );
    },
  );
  render(<Reviews {...props} config={{ enabled: true }} run={run} />);
  click("Submit draft for review");
  expect(run).not.toHaveBeenCalled();
  enter(/Reason or review/, "Release checkout");
  click("Submit draft for review");
  expect(run).toHaveBeenCalledWith(
    path,
    {
      key: "shop",
      version: 3,
      config: { enabled: true },
      rationale: "Release checkout",
    },
    expect.any(Function),
  );
  click("Refresh reviews");
  enter(/Reason or review/, "Checked");
  click("Approve and publish");
  expect(run).toHaveBeenLastCalledWith(
    path + "/r/decision",
    { approve: true, comment: "Checked" },
    expect.any(Function),
  );
  click("Refresh reviews");
  const confirm = vi
    .spyOn(window, "confirm")
    .mockReturnValueOnce(false)
    .mockReturnValue(true);
  enter(/Reason or review/, "Emergency");
  enter(/Emergency flag/, "shop, cart");
  click("Force selected flags off");
  expect(confirm).toHaveBeenCalledTimes(1);
  expect(run).toHaveBeenLastCalledWith(path, undefined, expect.any(Function));
  click("Force selected flags off");
  expect(run).toHaveBeenLastCalledWith(
    path + "/emergency",
    { reason: "Emergency", keys: ["shop", "cart"] },
    expect.any(Function),
  );
  click("Refresh reviews");
  click("Make review optional");
  expect(run).toHaveBeenLastCalledWith(
    path + "/policy",
    { required: false },
    expect.any(Function),
  );
});
test("key issue, dismissal, rotation and revocation", () => {
  const run = vi.fn(
    async (_url: string, body?: object, done?: (d: any) => void) =>
      done?.(
        body ? { key: "one-time display" } : [{ kind: "SERVER", id: "a" }],
      ),
  );
  render(<Developer {...props} run={run} />);
  click("Issue server key");
  expect(screen.getByText("one-time display")).toBeTruthy();
  click("Dismiss key");
  expect(screen.queryByText("one-time display")).toBeNull();
  click("List keys");
  vi.spyOn(window, "confirm").mockReturnValue(true);
  click("Rotate");
  expect(run).toHaveBeenLastCalledWith(
    "environments/prod/keys",
    { kind: "SERVER", replace: "a" },
    expect.any(Function),
  );
  click("List keys");
  click("Revoke");
  expect(run).toHaveBeenLastCalledWith(
    "environments/prod/keys/a/revoke",
    {},
    expect.any(Function),
  );
  expect(screen.queryByText("Rotate")).toBeNull();
  expect(screen.queryByText("one-time display")).toBeNull();
});
test("active study cancellation and empty list", () => {
  let active = true;
  const run = vi.fn(
    async (_url: string, body?: object, done?: (d: any) => void) =>
      done?.(
        !body && active
          ? [
              {
                id: "x",
                name: "Cart",
                flag_key: "shop",
                status: "ACTIVE",
                version: 3,
              },
            ]
          : [],
      ),
  );
  render(<Developer {...props} run={run} />);
  click("Load experiments");
  vi.spyOn(window, "confirm").mockReturnValue(true);
  click("Cancel study");
  expect(screen.getByText(/Cart .* CANCELLED/)).toBeTruthy();
  active = false;
  click("Load experiments");
  expect(screen.getByText(/No studies yet/)).toBeTruthy();
});
