// @vitest-environment jsdom
import React from "react";
import { afterEach, test, expect, vi } from "vitest";
import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { Releases } from "./Releases";
afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});
test("schedule rejects past dates and converts local input to UTC", () => {
  const run = vi.fn(async () => {});
  render(<Releases flag="store" version={3} env="dev" run={run} />);
  const time = screen.getByLabelText(/Start time/);
  const launch = screen.getByText(/Launch store/);
  fireEvent.change(time, { target: { value: "2020-01-01T12:00" } });
  fireEvent.click(launch);
  expect(run).not.toHaveBeenCalled();
  expect(screen.getByText(/Choose a future/)).toBeTruthy();
  const future = "2099-08-10T13:45";
  fireEvent.change(time, { target: { value: future } });
  fireEvent.click(launch);
  expect(run).toHaveBeenCalledWith(
    "environments/dev/releases",
    expect.objectContaining({
      key: "store",
      version: 3,
      startAt: new Date(future).toISOString(),
    }),
    expect.any(Function),
  );
});
test("pending launches only allow confirmed cancellation", () => {
  const run = vi.fn(
    async (_path: string, body?: object, done?: (data: any) => void) => {
      if (!body)
        done?.([
          {
            id: "r",
            flag_key: "store",
            version: 3,
            stage: 0,
            state: "SCHEDULED",
            due: "2099-01-01T00:00:00Z",
            plan: "{}",
          },
        ]);
    },
  );
  render(<Releases flag="store" version={3} env="dev" run={run} />);
  fireEvent.click(screen.getByText("Refresh release status"));
  expect(screen.queryByText("ADVANCE")).toBeNull();
  expect(
    screen.queryByRole("button", { name: "ROLLBACK", hidden: true }),
  ).toBeNull();
  vi.spyOn(window, "confirm")
    .mockReturnValueOnce(false)
    .mockReturnValueOnce(true);
  fireEvent.click(screen.getByText("CANCEL"));
  expect(run).toHaveBeenCalledTimes(1);
  fireEvent.click(screen.getByText("CANCEL"));
  expect(run).toHaveBeenLastCalledWith(
    "environments/dev/releases/r/CANCEL",
    {},
    expect.any(Function),
  );
});

test("plan review sends the displayed revision and requires comment and confirmation", () => {
  const run = vi.fn(
    async (_url: string, body?: object, done?: (data: any) => void) => {
      if (!body)
        done?.([
          {
            id: "p",
            flag_key: "store",
            stage: 0,
            state: "PENDING",
            version: 2,
            actor: "author",
            mine: false,
            review_token: "r1",
            due: "2099-01-01T00:00:00Z",
            plan: "{}",
          },
        ]);
    },
  );
  render(<Releases flag="store" version={2} env="prod" run={run} />);
  fireEvent.click(screen.getByText("Refresh release status"));
  const approve = screen.getByText("APPROVE plan");
  fireEvent.click(approve);
  expect(run).toHaveBeenCalledTimes(1);
  fireEvent.change(screen.getByLabelText(/Review comment/), {
    target: { value: "Checked window" },
  });
  vi.spyOn(window, "confirm")
    .mockReturnValueOnce(false)
    .mockReturnValueOnce(true);
  fireEvent.click(approve);
  expect(run).toHaveBeenCalledTimes(1);
  fireEvent.click(approve);
  expect(run).toHaveBeenLastCalledWith(
    "environments/prod/releases/p/review/APPROVE",
    { token: "r1", comment: "Checked window" },
    expect.any(Function),
  );
});
