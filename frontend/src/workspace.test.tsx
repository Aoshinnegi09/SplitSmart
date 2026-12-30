// @vitest-environment jsdom
import { it, expect, vi, afterEach } from "vitest";
import {
  cleanup,
  render,
  screen,
  fireEvent,
  waitFor,
} from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { App } from "./main";

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});
function start(path: string, response: (url: string) => unknown) {
  vi.stubGlobal(
    "fetch",
    vi.fn(async (input: string) => {
      const value = response(input);
      return value instanceof Response
        ? value
        : new Response(JSON.stringify(value), {
            headers: { "Content-Type": "application/json" },
          });
    }),
  );
  vi.stubGlobal(
    "ResizeObserver",
    class {
      observe() {}
      disconnect() {}
      unobserve() {}
    },
  );
  const client = new QueryClient({
    defaultOptions: { queries: { retry: false, gcTime: 0 } },
  });
  render(
    <QueryClientProvider client={client}>
      <MemoryRouter initialEntries={[path]}>
        <App />
      </MemoryRouter>
    </QueryClientProvider>,
  );
}
const home = {
  teams: [],
  profile: { name: "Asha", email: "fixture@example.test", notifications: true },
  alerts: [],
};
function ready(url: string) {
  if (url === "/api/auth/refresh") return { id: "local", token: "" };
  if (url === "/api/auth/recovery") return false;
  if (url === "/api/groups?compact=true") return home;
  if (url.startsWith("/api/history")) return { total: 0, rows: [] };
  return [];
}
it("offers registration after expiry and blocks mismatched passwords", async () => {
  start("/", (url) =>
    url.endsWith("refresh") ? new Response(null, { status: 401 }) : false,
  );
  fireEvent.click(
    await screen.findByRole("button", { name: "Create account" }),
  );
  fireEvent.change(screen.getByLabelText("Full name"), {
    target: { value: "Asha" },
  });
  fireEvent.change(screen.getByLabelText("Email"), {
    target: { value: "fixture@example.test" },
  });
  fireEvent.change(screen.getByLabelText("Password"), {
    target: { value: crypto.randomUUID() },
  });
  fireEvent.change(screen.getByLabelText("Confirm password"), {
    target: { value: crypto.randomUUID() },
  });
  fireEvent.click(screen.getByRole("button", { name: "Register" }));
  expect(await screen.findByText("Passwords must match.")).toBeTruthy();
  expect(fetch).toHaveBeenCalledTimes(2);
});
it("recovers from a failed membership request and shows an empty workspace", async () => {
  let unavailable = true;
  start("/", (url) =>
    url === "/api/groups?compact=true" && unavailable
      ? new Response(null, { status: 503 })
      : ready(url),
  );
  const retry = await screen.findByRole("button", {
    name: "Retry loading workspace",
  });
  unavailable = false;
  fireEvent.click(retry);
  expect(await screen.findByText(/Create a group to share/)).toBeTruthy();
  expect(screen.queryByText("Add expense")).toBeNull();
});
it("separates private spending from the group balance and filters by month", async () => {
  const day = new Date().toLocaleDateString("sv-SE");
  start("/Personal", (url) =>
    url === "/api/personal"
      ? [
          {
            day,
            id: "item",
            kind: "SPEND",
            title: "Bus",
            amount: 815,
            category: "Travel",
          },
        ]
      : ready(url),
  );
  expect(await screen.findByText("₹8.15", { selector: "h3" })).toBeTruthy();
  fireEvent.change(screen.getByLabelText("Month"), {
    target: { value: "2020-01" },
  });
  await waitFor(() =>
    expect(screen.getByText("₹0.00", { selector: "h3" })).toBeTruthy(),
  );
});
it("shows only confirmed changes in the comparison summary and exposes the export controls", async () => {
  const team = { id: "team", role: "OWNER", name: "Trip", currency: "USD" };
  const purchase = {
    id: "purchase",
    kind: "EXPENSE",
    body: JSON.stringify({
      entry: {
        amount: 1200,
        title: "Ticket",
        payer: "local",
        category: "Travel",
        date: "2026-06-08",
      },
      shares: { local: 600 },
    }),
  };
  start("/Analytics", (url) => {
    if (url === "/api/groups?compact=true") return { ...home, teams: [team] };
    if (url.startsWith("/api/groups/team"))
      return {
        members: [{ id: "local", name: "Asha" }],
        events: [purchase, { ...purchase, id: "old", outcome: "purchase" }],
        balances: { local: 600 },
      };
    return ready(url);
  });
  expect(await screen.findByText("$12.00", { selector: "h3" })).toBeTruthy();
  expect(screen.getByRole("button", { name: "Monthly CSV" })).toBeTruthy();
  fireEvent.change(screen.getByRole("combobox", { name: "Category" }), {
    target: { value: "Rent" },
  });
  expect(screen.queryByText("$12.00", { selector: "h3" })).toBeNull();
});
it("renders an empty inbox and profile preferences on their own routes", async () => {
  start("/Notifications", ready);
  expect(await screen.findByText("Your inbox is empty.")).toBeTruthy();
  fireEvent.click(screen.getByRole("link", { name: "Settings" }));
  expect(await screen.findByLabelText("Display name")).toBeTruthy();
});
