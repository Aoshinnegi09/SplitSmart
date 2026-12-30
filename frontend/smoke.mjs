import { chromium } from "playwright-core";
import assert from "node:assert/strict";
import { randomUUID } from "node:crypto";
const quick = process.argv.includes("--dashboard");
const origin = "http://127.0.0.1:5175";
const base = "http://127.0.0.1:8181/api";
async function api(path, token, body, key = randomUUID(), status = 200) {
  const r = await fetch(base + path, {
    method: body ? "POST" : "GET",
    headers: {
      "Content-Type": "application/json",
      "Idempotency-Key": key,
      ...(token ? { Authorization: "Bearer " + token } : {}),
    },
    body: JSON.stringify(body),
  });
  assert.equal(r.status, status, path + " HTTP " + r.status);
  const t = await r.text();
  if (t && status === 200) return JSON.parse(t);
}
const password = randomUUID() + "T5a";
const register = (name) =>
  api("/auth/register", null, {
    name,
    email: name + "@example.test",
    password,
    confirm: password,
  });
const a = await register("Mira"),
  b = await register("Ravi"),
  c = await register("Isha");
const group = await api("/groups", a.token, { name: "Goa getaway" });
const path = "/groups/" + group;
if (!quick) await api(path, c.token, undefined, undefined, 404);
for (const [person, name] of [
  [b, "ravi"],
  [c, "isha"],
]) {
  await api(path + "/invite?value=" + name + "%40example.test", a.token, {});
  await api(path + "/accept", person.token, {});
}
const entries = path + "/entries";
const spend = {
  title: "Beach lunch",
  date: "2026-10-02",
  category: "Food and dining",
  kind: "EXPENSE",
  amount: 30000,
  payer: a.id,
  mode: "EQUAL",
  weights: { [a.id]: 1, [b.id]: 1, [c.id]: 1 },
};
const key = randomUUID();
const read = () => api(path, a.token);
if (quick) await api(entries, a.token, spend, key);
else {
  const ids = await Promise.all([
    api(entries, a.token, spend, key),
    api(entries, a.token, spend, key),
  ]);
  assert.equal(ids[0], ids[1]);
  assert.equal((await read()).balances[a.id], 20000);
}
const source = await api(entries, b.token, {
  kind: "REQUEST",
  payer: b.id,
  receiver: a.id,
  title: "UPI",
  amount: 10000,
});
if (!quick) {
  assert.equal((await read()).balances[b.id], -10000);
  await api(entries, b.token, { kind: "CONFIRM", source }, undefined, 400);
}
await api(entries, a.token, { kind: "CONFIRM", source });
if (!quick) {
  assert.equal((await read()).balances[b.id], 0);
  await api(entries, a.token, { kind: "CONFIRM", source }, undefined, 404);
}
for (const [title, category, date, amount] of [
  ["Rail tickets", "Travel", "2026-09-03", 180000],
  ["Villa", "Rent", "2026-11-04", 752001],
  ["Kayaks", "Entertainment", "2026-12-06", 149000],
]) {
  await api(entries, a.token, {
    ...spend,
    title,
    category,
    date,
    amount,
    payer: c.id,
  });
}
await api("/personal", a.token, {
  kind: "SPEND",
  category: "Food",
  title: "Coffee",
  date: "2026-12-01",
  amount: 1000,
});
if (!quick) {
  assert.equal((await api("/personal", b.token)).length, 0);
  assert.equal((await api("/personal", a.token)).length, 1);
  console.log(
    "Ledger, access, duplicate submission, confirmation and privacy passed",
  );
}
await api(entries, b.token, {
  ...spend,
  title: "Cab fare",
  date: "2026-12-11",
  category: "Transportation",
  payer: b.id,
  mode: "SHARES",
  weights: { [a.id]: 2, [b.id]: 1 },
  amount: 45000,
});
if (!quick) assert.equal((await api("/spending", a.token))[0].total, 1156001);
await api(entries, a.token, {
  kind: "REQUEST",
  payer: a.id,
  receiver: c.id,
  title: "Cash",
  amount: 10000,
});
await api("/personal", a.token, {
  kind: "BUDGET",
  title: "December",
  category: "Other",
  date: "2026-12-01",
  amount: 500000,
});
if (!quick) {
  const initial = (await read()).balances;
  const draft = await api(entries, a.token, { ...spend, amount: 30001 });
  const corrected = await api(entries, a.token, {
    ...spend,
    source: draft,
    amount: 40001,
  });
  const updated = await api(entries, a.token, {
    ...spend,
    source: corrected,
    amount: 50001,
  });
  await api(entries, a.token, { kind: "VOID", source: updated });
  assert.deepEqual((await read()).balances, initial);
}
const demo = quick || process.argv.includes("--demo");
const browser = await chromium.launch({
  channel: process.platform === "win32" ? "msedge" : undefined,
  headless: !demo,
});
try {
  const page = await browser.newPage({
    viewport: { width: 1440, height: 1000 },
  });
  page.setDefaultTimeout(15000);
  if (!demo)
    await page.addInitScript({
      path: "frontend/node_modules/axe-core/axe.min.js",
    });
  async function inspect(name) {
    const report = await page.evaluate(async () => {
      const result = await window.axe.run(document, {
        runOnly: {
          type: "tag",
          values: ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa"],
        },
      });
      return {
        rules: result.passes.length,
        incomplete: result.incomplete.length,
        violations: result.violations.map((v) => [
          v.id,
          v.nodes.slice(0, 3).map((n) => n.target.join(" ")),
        ]),
      };
    });
    console.log("AXE", name, JSON.stringify(report));
    assert.deepEqual(report.violations, [], name + " accessibility");
  }
  const landing = await page.goto(origin);
  if (process.env.COMPOSE_PROJECT_NAME) {
    const headers = landing.headers();
    assert.equal(headers["x-frame-options"], "DENY");
    assert.equal(headers["x-content-type-options"], "nosniff");
    assert.match(headers["content-security-policy"], /frame-ancestors 'none'/);
  }
  if (!demo) {
    await page.getByLabel("Email", { exact: true }).waitFor();
    await inspect("Login");
    await page.keyboard.press("Tab");
    assert(
      await page.evaluate(
        () =>
          document.activeElement.matches("input:focus-visible") &&
          getComputedStyle(document.activeElement).outlineStyle !== "none",
      ),
    );
    await page.getByText("Create account", { exact: true }).click();
    await inspect("Register");
    await page.getByRole("button", { name: "Sign in", exact: true }).click();
  }
  const signIn = page.getByRole("button", { name: "Sign in", exact: true });
  const form = page.locator("form").filter({ has: signIn });
  const email = form.getByLabel("Email", { exact: true });
  const secret = form.getByLabel("Password", { exact: true });
  await email.fill("mira@example.test");
  await secret.fill(password);
  if (
    (await email.inputValue()) !== "mira@example.test" ||
    (await secret.inputValue()) !== password
  )
    throw Error("Sign-in fields changed before submission.");
  const responseFor = (path) =>
    page.waitForResponse((r) => new URL(r.url()).pathname === path);
  const [login, history] = await Promise.all([
    responseFor("/api/auth/login").then((r) => {
      if (!r.ok()) throw Error("Login HTTP " + r.status());
      return r;
    }),
    responseFor("/api/history/expenses"),
    demo
      ? form.evaluate((f) => {
          if (!f.checkValidity()) throw Error("Sign-in form is invalid.");
          f.requestSubmit();
        })
      : signIn.click(),
  ]);
  if (!history.ok()) throw Error("Expense history HTTP " + history.status());
  const { rows } = await history.json();
  if (!rows.some((row) => row.title === "Beach lunch"))
    throw Error("Seeded lunch missing from expense history.");
  await page
    .locator("details > summary")
    .filter({ hasText: "Beach lunch" })
    .waitFor();
  console.log(
    "Dashboard ready. Login HTTP",
    login.status(),
    "history HTTP",
    history.status(),
    "expenses",
    rows.length,
  );
  if (demo) {
    console.log("Demo active. Close the Edge window to stop.");
    await page.waitForEvent("close", { timeout: 0 });
  } else {
    await page.waitForTimeout(1500);
    await page.getByText("₹11,560.01", { exact: true }).first().waitFor();
    await inspect("Dashboard");
    await page.screenshot({ path: "docs/dashboard.png", fullPage: true });
    await page.getByText("View optimization", { exact: false }).click();
    await page.getByText("Debt map").waitFor();
    await inspect("Settlement");
    await page.screenshot({ path: "docs/settlement.png", fullPage: true });
    await page.getByText("Show original", { exact: true }).click();
    await page.getByText("Show recommendations", { exact: true }).click();
    await page.getByLabel("Zoom in", { exact: true }).click();
    await page.getByText("Fit", { exact: true }).click();
    await page.getByText("Table", { exact: true }).click();
    await page.getByText("Graph", { exact: true }).click();
    await page.getByText("Try exact search").click();
    await page.getByText("Use fast mode").waitFor();
    for (const screen of [
      "Groups",
      "Expenses",
      "Analytics",
      "Personal",
      "Notifications",
      "Settings",
    ]) {
      await page.locator("nav").getByText(screen, { exact: true }).click();
      await page.waitForTimeout(400);
      await inspect(screen);
      await page.screenshot({
        path: "docs/" + screen.toLowerCase() + ".png",
        fullPage: true,
      });
      if (screen === "Analytics") {
        await page
          .getByLabel("Category", { exact: true })
          .selectOption("Travel");
        await page.getByText("₹1,800.00", { exact: true }).first().waitFor();
        for (const label of [
          "Monthly CSV",
          "Settlements CSV",
          "Balances CSV",
        ]) {
          const file = page.waitForEvent("download");
          await page.getByText(label, { exact: true }).click();
          assert.equal(await (await file).failure(), null);
        }
        await page.getByLabel("Category", { exact: true }).selectOption("");
      }
      if (screen === "Expenses") {
        const file = page.waitForEvent("download");
        await page.getByText("Export CSV").click();
        assert.equal(await (await file).failure(), null);
      }
    }
    console.log(
      "PASS desktop navigation, graph, reporting filter and four downloads",
    );
    await page.setViewportSize({ width: 390, height: 844 });
    await page.getByText("Dashboard", { exact: true }).first().click();
    await page.getByText("Monthly spending").waitFor();
    await page.waitForTimeout(1200);
    await inspect("mobile-Dashboard");
    await page.screenshot({ path: "docs/mobile.png", fullPage: true });
    assert(
      await page.evaluate(
        () => document.documentElement.scrollWidth <= innerWidth,
      ),
    );
    await page.getByText("Add expense", { exact: true }).click();
    await page.getByRole("dialog", { name: "Add expense" }).waitFor();
    await inspect("mobile-ExpenseDialog");
    await page.keyboard.press("Tab");
    assert(
      await page.evaluate(
        () => document.activeElement.closest("dialog") !== null,
      ),
    );
    await page.keyboard.press("Escape");
    await page.getByRole("dialog").waitFor({ state: "hidden" });
    await page.getByText("Add expense", { exact: true }).click();
    await page.getByLabel("Title", { exact: true }).fill("Snacks");
    await page.getByLabel("Amount (₹)").fill("10.01");
    await page.getByText("Preview split").click();
    await page
      .locator("dialog")
      .getByText("₹3.34", { exact: true })
      .first()
      .waitFor();
    await page.getByText("Save", { exact: true }).click();
    await page.getByText("Snacks", { exact: false }).waitFor();
    await page.getByText("Snacks", { exact: false }).click();
    const file = await page.screenshot({ type: "jpeg" });
    await page.locator("details[open] input[type=file]").setInputFiles({
      name: "test.jpg",
      mimeType: "image/jpeg",
      buffer: file,
    });
    await page.getByText("View receipt").waitFor();
    for (const screen of [
      "Groups",
      "Expenses",
      "Settlement",
      "Analytics",
      "Personal",
      "Notifications",
      "Settings",
    ]) {
      await page.locator("nav").getByText(screen, { exact: true }).click();
      await page.waitForTimeout(400);
      await inspect("mobile-" + screen);
      await page.screenshot({
        path: "docs/mobile-" + screen.toLowerCase() + ".png",
        fullPage: true,
      });
      assert(
        await page.evaluate(
          () => document.documentElement.scrollWidth <= innerWidth,
        ),
        screen + " overflow",
      );
    }
    await page.locator("nav").getByText("Notifications").click();
    await page.getByText("Mark read", { exact: true }).first().click();
    await page.getByText("Mark all read", { exact: true }).click();
    await page.getByText("0 unread", { exact: true }).waitFor();
    await page.locator("nav").getByText("Dashboard").click();
    await page.getByText("Create group", { exact: true }).click();
    await page.getByLabel("Group name").fill("Berlin");
    await page.locator("dialog select[name=currency]").selectOption("EUR");
    await page.getByText("Save", { exact: true }).click();
    await page.getByText("€0.00", { exact: true }).first().waitFor();
    await page.getByLabel("Currency", { exact: true }).selectOption("INR");
    await page.getByText("₹11,570.02", { exact: true }).first().waitFor();
    await page.locator("nav").getByText("Analytics").click();
    await page.locator(".filters input[type=date]").first().fill("2026-12-01");
    await page.getByText("₹1,950.01", { exact: true }).first().waitFor();
    await page.locator("nav").getByText("Personal").click();
    await page.getByText("Manage private categories").click();
    await page.getByLabel("New category").fill("Classes");
    await page.getByText("Add category", { exact: true }).click();
    await page.getByLabel("Category name", { exact: true }).fill("Lessons");
    await page.getByRole("button", { name: "Rename", exact: true }).click();
    await page.getByText("Archive", { exact: true }).click();
    await page.getByText("Restore", { exact: true }).click();
    await page.getByText("Archive", { exact: true }).waitFor();
    console.log("PASS category lifecycle and keyboard checks");
    await page.getByText("Sign out", { exact: true }).click();
    await page.getByText("Sign in", { exact: true }).waitFor();
    console.log(
      "PASS notification reads, group creation, currency isolation, date totals and logout",
    );
    console.log("Edge desktop, mobile, expense entry and receipt passed");
  }
} finally {
  await browser.close();
}
