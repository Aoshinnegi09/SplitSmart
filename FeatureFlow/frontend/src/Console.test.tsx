// @vitest-environment jsdom
import { relatives } from "./relatives";
import { csvField } from "./Audit";
import React from "react";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import {
  cleanup,
  fireEvent,
  render,
  screen,
  waitFor,
  within,
} from "@testing-library/react";
import axe from "axe-core";
import { Console, downstream } from "./Console";
import { WorkspacePanel } from "./Workspace";
import { FlagPanel, type Run } from "./Flags";

const change = (label: string, value: string) =>
  fireEvent.change(screen.getByLabelText(label), { target: { value } });
const click = (name: string) =>
  fireEvent.click(screen.getByRole("button", { name }));
const flag = (name: string, requires: Record<string, string> = {}) => ({
  version: 1,
  config: {
    name,
    enabled: true,
    killed: false,
    type: "BOOLEAN",
    requires,
    salt: "v1",
    variations: { off: false, on: true },
    weights: [{ variation: "on", points: 1000 }],
    off: "off",
    fallback: "off",
    individuals: {},
    rules: [],
  },
});
const flags = {
  base: flag("Base"),
  billing: flag("Billing", { base: "on" }),
  invoice: flag("Invoice", { billing: "on" }),
};
const data = {
  flags,
  summary: { studies: 1, pending: 2, queued: 0, dead: 0, active: 0 },
  hours: Array.from({ length: 24 }, (_, i) => ({
    bucket: new Date(3600000 * i).toISOString(),
    playground: 1,
    sdk: 2,
  })),
  activity: [],
  windows: [],
  releases: [],
  traffic: [],
};
const run: Run = async (path, _body, done) => {
  done?.(path.endsWith("overview") ? data : flags);
};
beforeEach(() => {
  vi.stubGlobal("React", React);
  vi.stubGlobal(
    "fetch",
    vi.fn(async () => new Response(null, { status: 403 })),
  );
  HTMLElement.prototype.scrollIntoView = vi.fn();
});
afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});
test("spreadsheet export quotes separators and neutralizes formula prefixes", () => {
  expect(csvField("  =SUM(5,7)")).toBe('"\'  =SUM(5,7)"');
  expect(csvField('say "hello"')).toBe('"say ""hello"""');
});
test("traverse direct and indirect dependencies without duplicates", () => {
  expect(downstream(flags, "base")).toEqual(["billing", "invoice"]);
  expect(downstream(flags, "invoice")).toEqual([]);
  expect([...relatives(flags, "invoice", false, 1).keys()]).toEqual([
    "billing",
  ]);
  expect(relatives(flags, "invoice", false).get("base")).toBe(2);
});
test("switch sources, filter inventory, navigate graph and open the selected flag", async () => {
  render(
    <Console
      run={run}
      env="dev"
      access="test"
      context="Shop"
      production={false}
    />,
  );
  await screen.findByText("48 decisions", { exact: false });
  change("Traffic source", "playground");
  expect(screen.getByText(/24 decisions/)).toBeTruthy();
  change("Filter by status", "Archived");
  expect(screen.getByText("No flags match this filter.")).toBeTruthy();
  change("Search workspace", "Dependencies");
  const results = document.querySelector(".matches")!;
  fireEvent.click(results.querySelector("button")!);
  expect(screen.getByText("invoice · indirect")).toBeTruthy();
  click("billing · direct");
  click("billing ↗");
  expect(
    (screen.getByLabelText("Display name") as HTMLInputElement).value,
  ).toBe("Billing");
});
test("production has no synthetic controls and unknown is not healthy", async () => {
  render(
    <Console run={run} env="prod" access="test" context="Store" production />,
  );
  await screen.findByText(/Health is unknown/);
  click("Safety");
  expect(screen.getByText(/No health observations/)).toBeTruthy();
  expect(screen.queryByText("Generate synthetic failures")).toBeNull();
  click("Activity");
  expect(screen.getByText(/No evaluations recorded/)).toBeTruthy();
});
test("authentication rejection is visible and does not echo credentials", async () => {
  const { container } = render(<WorkspacePanel />);
  click("Create an account");
  change("Email", "tester@example.test");
  change("Password", crypto.randomUUID());
  fireEvent.submit(container.querySelector("form")!);
  await screen.findByText("Your role cannot perform this action.");
  expect(screen.queryByText("Sign out")).toBeNull();
  click("Use an existing account");
  expect(screen.getByText("Workspace sign in")).toBeTruthy();
});
test("sign-in form has accessible labels, names and no duplicate IDs", async () => {
  const { container } = render(<WorkspacePanel />);
  const result = await axe.run(container, {
    runOnly: {
      type: "rule",
      values: ["label", "button-name", "duplicate-id-aria", "aria-valid-attr"],
    },
  });
  expect(result.violations.map((v) => v.id)).toEqual([]);
});
test("reject malformed attributes locally and preserve unsaved settings", async () => {
  const submit = vi.fn(run);
  render(<FlagPanel env="staging" run={submit} />);
  change("Flag key", "checkout");
  change("Display name", "Checkout");
  change("Attributes JSON", "{");
  click("Simulate draft");
  expect(screen.getByText(/valid JSON/)).toBeTruthy();
  expect(submit).not.toHaveBeenCalled();
  expect(
    (screen.getByLabelText("Display name") as HTMLInputElement).value,
  ).toBe("Checkout");
});
test("a saved rule keeps its condition and variation when sent", async () => {
  let body: any;
  const save: Run = async (_path, input, done) => {
    body = input;
    done?.({ ...input, version: 1 });
  };
  render(<FlagPanel env="dev" run={save} />);
  change("Flag key", "cart");
  change("Display name", "Store cart");
  fireEvent.click(screen.getByText("Targets and reusable segments"));
  change("Serve variation", "on");
  change("Rule or segment name", "trial");
  change("Attribute", "plan");
  change("Value or comma list", "premium");
  click("Add condition");
  click("Append rule");
  click("Save version 1");
  expect(body.config.rules[0]).toMatchObject({
    id: "trial",
    variation: "on",
    conditions: [{ field: "plan", op: "EQ", values: ["premium"] }],
  });
  await waitFor(() => expect(screen.getByText("Saved version 1")).toBeTruthy());
});

import { Audit } from "./Audit";
import { Updates } from "./Updates";
import Network from "./Network";
test("audit pagination, filters and CSV download", () => {
  const events = Array.from({ length: 11 }, (_, id) => ({
    id,
    subject: "flag-" + id,
    actor: "member",
    event: id === 10 ? "KILL" : "CREATE",
    at_time: "2026-12-30T11:11:00Z",
  }));
  const { container } = render(<Audit events={events} />);
  click("Next");
  expect(screen.getByText("flag-10")).toBeTruthy();
  click("Previous");
  expect(screen.queryByText("flag-10")).toBeNull();
  change("Actor or resource", "flag-1");
  change("Action", "KILL");
  expect(screen.getByText(/1 records/)).toBeTruthy();
  const date = container.querySelector("input[type=date]")!;
  fireEvent.change(date, { target: { value: "2026-10-01" } });
  expect(screen.getByText("No matching activity.")).toBeTruthy();
  fireEvent.change(date, { target: { value: "2026-12-30" } });
  const create = vi.fn(() => "blob:activity");
  vi.stubGlobal("URL", { createObjectURL: create, revokeObjectURL: vi.fn() });
  const download = vi
    .spyOn(HTMLAnchorElement.prototype, "click")
    .mockImplementation(() => {});
  vi.useFakeTimers();
  try {
    click("Export CSV");
    expect(download).toHaveBeenCalledOnce();
    expect(create).toHaveBeenCalledOnce();
    vi.advanceTimersByTime(550);
  } finally {
    download.mockRestore();
    vi.useRealTimers();
  }
});
test("team settings renew expired access and change role, invite, archive and sign out", async () => {
  let expired = true;
  const calls: string[] = [];
  const org = {
    id: "team",
    role: "OWNER",
    name: "Team",
    project_id: "p",
    project: "Store",
    environment: "dev",
    environment_id: "env",
  };
  vi.stubGlobal("fetch", async (path: string, init: RequestInit) => {
    calls.push(init.method + " " + path);
    if (path.endsWith("workspace")) {
      if (expired) {
        expired = false;
        return new Response(null, { status: 401 });
      }
      return Response.json({
        account: "me",
        organizations: [org, { ...org, id: "second", name: "Second" }],
        invitations: [],
      });
    }
    if (path.includes("/auth/"))
      return Response.json({
        access: crypto.randomUUID(),
        refresh: crypto.randomUUID(),
      });
    if (path.endsWith("members") && init.method === "GET")
      return Response.json([{ account_id: "member", role: "VIEWER" }]);
    return Response.json({ id: "team" });
  });
  render(<WorkspacePanel />);
  change("Email", "local@example.test");
  change("Password", crypto.randomUUID());
  click("Sign in");
  await screen.findByText("Sign out");
  expect(calls).toContain("POST /api/auth/refresh");
  change("Active organization", "second");
  change("Active organization", "team");
  click("List organization roles");
  await screen.findByText("Update role");
  change("member", "DEVELOPER");
  click("Update role");
  await screen.findByText("Role updated.");
  expect(calls).toContain("PUT /api/organizations/team/members");
  change("Account ID", "someone");
  click("Invite");
  await screen.findByText("Invitation sent.");
  vi.stubGlobal("confirm", () => true);
  fireEvent.click(screen.getByText("Archive project"));
  await screen.findByText("Project archived.");
  expect(calls).toContain("DELETE /api/organizations/team/projects/p");
  click("Sign out");
  await screen.findByText("Workspace sign in");
});
test("stream reassembles partial events and deduplicates replay before pause", async () => {
  const line =
    'data: {"event_id":3,"flag_key":"sample","version":5}\\n'.replace(
      "\\n",
      "\n",
    );
  const stream = new ReadableStream({
    start(c) {
      for (const chunk of [line.slice(0, 7), line.slice(7), line])
        c.enqueue(new TextEncoder().encode(chunk));
      c.close();
    },
  });
  vi.stubGlobal(
    "fetch",
    vi
      .fn()
      .mockResolvedValueOnce(new Response(stream))
      .mockResolvedValue(new Response(null, { status: 401 })),
  );
  render(<Updates env="dev" access={crypto.randomUUID()} />);
  await screen.findByText(/sample .* v5/);
  expect(screen.getAllByText(/sample .* v5/)).toHaveLength(1);
  fireEvent.click(screen.getByText("Pause updates"));
  expect(screen.getByText(/Recent flag changes .* Paused/)).toBeTruthy();
  fireEvent.click(screen.getByText("Resume updates"));
  await screen.findByText(/Stream unavailable/);
});
test("graph depth changes and list toggle work without leaving the page", () => {
  vi.stubGlobal(
    "ResizeObserver",
    class {
      observe() {}
      unobserve() {}
      disconnect() {}
    },
  );
  render(<Network flags={flags} selected="billing" choose={vi.fn()} />);
  fireEvent.change(screen.getByRole("slider"), { target: { value: "1" } });
  expect(screen.getByText(/Depth .* 1/)).toBeTruthy();
  click("List only");
  expect(screen.queryByLabelText("Dependency graph")).toBeNull();
  click("Show graph");
  expect(screen.getByLabelText("Dependency graph")).toBeTruthy();
});

test("webhook category settings are persisted independently of delivery mode", async () => {
  let topics = "ALL";
  const hooks: Run = async (path, body, done) => {
    if (path.endsWith("/hooks")) {
      if (body) topics = (body as { topics: string[] }).topics.join(",");
      done?.(
        body
          ? {}
          : {
              mode: "LOCAL",
              configured: false,
              editable: true,
              deliveries: [],
              topics,
            },
      );
    } else done?.(data);
  };
  render(
    <Console
      run={hooks}
      env="dev"
      access="test"
      context="Shop"
      production={false}
    />,
  );
  await screen.findByText("48 decisions", { exact: false });
  click("Webhooks");
  const checkbox = await screen.findByLabelText("SAFETY");
  fireEvent.click(checkbox);
  click("Apply settings");
  await waitFor(() =>
    expect(topics).toBe("CONFIGURATION,REVIEWS,ROLLOUTS,EXPERIMENTS"),
  );
  expect((screen.getByLabelText("SAFETY") as HTMLInputElement).checked).toBe(
    false,
  );
});
test("unavailable streams poll scoped changes and stop on unmount", async () => {
  vi.useFakeTimers();
  try {
    const requests: string[] = [];
    vi.stubGlobal("fetch", async (url: string) => {
      requests.push(url);
      return url.endsWith("feed")
        ? Response.json([
            {
              event_id: -1,
              kind: "SAFETY_ALERT",
              flag_key: "gate",
              version: 0,
            },
          ])
        : new Response(null, { status: 503 });
    });
    const { act } = await import("@testing-library/react");
    const panel = render(<Updates env="north" access="test" />);
    await act(async () => {
      await vi.advanceTimersByTimeAsync(15500);
    });
    expect(requests).toContain("/api/environments/north/feed");
    expect(screen.getByText(/SAFETY ALERT .* gate/)).toBeTruthy();
    panel.unmount();
    const count = requests.length;
    await vi.advanceTimersByTimeAsync(20000);
    expect(requests).toHaveLength(count);
  } finally {
    vi.useRealTimers();
  }
});
