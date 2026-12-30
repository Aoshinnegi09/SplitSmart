import { chromium } from "playwright-core";
import assert from "node:assert/strict";
import { FeatureFlow } from "../sdk/javascript/client.mjs";
const base = process.argv[2];
assert.match(base, /^http:\/\/127\.0\.0\.1:\d+$/);
const browser = await chromium.launch({
  channel: process.env.BROWSER_CHANNEL || "msedge",
  headless: true,
  args: ["--disable-gpu"],
});
let step = "registration";
try {
  const page = await browser.newPage({
    viewport: { width: 1366, height: 900 },
  });
  page.setDefaultTimeout(12000);
  const errors = [];
  page.on("response", (r) => {
    if (r.status() >= 400) console.log("Live workflow HTTP", step, r.status());
  });
  page.on("pageerror", (e) =>
    console.log("Live workflow page error", step, e.name),
  );
  page.on("pageerror", () => errors.push(step));
  page.on("console", (msg) => {
    if (msg.type() === "error") errors.push(step);
  });
  page.on("response", (r) => {
    if (r.status() >= 400 && r.url().includes("/api/")) errors.push(step);
  });
  await page.route(base + "/", (route) =>
    route.fulfill({ path: "dist/index.html" }),
  );
  await page.route(base + "/assets/*", (route) => {
    const file = new URL(route.request().url()).pathname.split("/").pop();
    if (!/^[a-zA-Z0-9_-]+\.(js|css)$/.test(file)) return route.abort();
    return route.fulfill({ path: "dist/assets/" + file });
  });
  await page.goto(base + "/");
  const click = (name) =>
    page.getByRole("button", { name, exact: true }).click();
  await click("Create an account");
  await page.getByLabel("Email").fill(crypto.randomUUID() + "@example.test");
  await page.getByLabel("Password").fill(crypto.randomUUID());
  const ownerReply = page.waitForResponse(
    (r) => r.url().endsWith("/auth/register") && r.ok(),
  );
  await click("Register");
  const owner = (await (await ownerReply).json()).access;
  step = "organization";
  await page.getByLabel("Organization", { exact: true }).fill("Orchid");
  await click("Create organization");
  step = "project";
  await page
    .locator(".workspace")
    .getByLabel("Project", { exact: true })
    .fill("Store");
  await click("Create project");
  await page
    .getByLabel("Project and environment")
    .selectOption({ label: "Store · Development" });
  step = "flag";
  await click("Feature flags");
  const panel = page.locator(".flags");
  await panel.getByLabel("Flag key").fill("quick-checkout");
  await panel.getByLabel("Display name").fill("Quick checkout");
  await click("Draft 50/50 experiment");
  await click("Save version 1");
  await page.getByText("Saved version 1").waitFor();
  await click("Evaluate saved");
  await page.getByText(/EXPERIMENT_ASSIGNMENT/).waitFor();
  step = "screenshots";
  for (const [name, width] of [
    ["desktop", 1366],
    ["mobile", 390],
  ]) {
    await page.setViewportSize({ width, height: 880 });
    assert.ok(
      await page.evaluate(
        () => document.documentElement.scrollWidth <= innerWidth,
      ),
    );
    await panel.screenshot({
      path: "../docs/screenshots/flags-" + name + ".png",
    });
  }
  step = "experiment";
  await page.setViewportSize({ width: 1366, height: 900 });
  await page.locator("summary").filter({ hasText: "Experiments" }).click();
  await page.getByLabel("Study name").fill("Checkout");
  await page
    .getByLabel("Hypothesis")
    .fill("Shorter checkout increases purchases");
  await page.getByLabel("Conversion metric").fill("purchase");
  await click("Start study for quick-checkout v1");
  await page.getByText(/Study started/).waitFor();
  step = "key";
  await page.locator("summary").filter({ hasText: "SDK access" }).click();
  await click("Issue server key");
  const key = await panel.locator("output pre").textContent();
  await click("Dismiss key");
  step = "sdk";
  const sdk = new FeatureFlow(base, key);
  step = "batch";
  const result = await sdk.batch(
    ["quick-checkout"],
    { id: "shopper", attributes: {} },
    true,
  );
  assert.equal(result["quick-checkout"].version, 1);
  step = "conversion";
  assert.ok(await sdk.convert("quick-checkout", 1, "shopper", "purchase"));
  sdk.close();
  step = "listing";
  await click("Load experiments");
  step = "finding study";
  await click("Results");
  step = "results";
  await page.getByText(/1 \/ 1/).waitFor();
  step = "targeting";
  await click("New flag");
  await panel.getByLabel("Flag key").fill("checkout-gate");
  await panel.getByLabel("Display name").fill("Checkout gate");
  await page
    .locator("summary")
    .filter({ hasText: "Targets and reusable" })
    .click();
  await panel.getByLabel("Serve variation").selectOption("on");
  await panel.getByLabel("Rule or segment name").fill("India");
  await panel.getByLabel("Attribute", { exact: true }).fill("country");
  await panel.getByLabel("Value or comma list").fill("IN");
  await click("Add condition");
  await click("Append rule");
  await click("Save version 1");
  await page.getByText("Saved version 1").waitFor();
  step = "launch";
  await page
    .locator("summary")
    .filter({ hasText: "Progressive rollout" })
    .click();
  for (const [field, value] of Object.entries({
    stages: "10, 100",
    seconds: "30",
    minimum: "10",
    count: "1",
  }))
    await panel.locator('.releases [name="' + field + '"]').fill(value);
  await panel.locator("[name=action]").selectOption("ROLLBACK");
  step = "schedule";
  const time = panel.locator('[name="startAt"]');
  const future = new Date(Date.now() + 3600000);
  await time.fill(
    new Date(+future - future.getTimezoneOffset() * 60000)
      .toISOString()
      .slice(0, 16),
  );
  step = "review draft";
  await click("Save rollout draft");
  await page.getByText(/Change saved/).waitFor();
  await click("Refresh release status");
  await panel.getByText(/checkout-gate .* DRAFT/).waitFor();
  page.once("dialog", (d) => d.accept());
  await click("SUBMIT plan");
  await page.getByText(/Change saved/).waitFor();
  const request = async (path, token, data) => {
    const response = await fetch(base + "/api/" + path, {
      method: data ? "POST" : "GET",
      headers: {
        "Content-Type": "application/json",
        ...(token ? { Authorization: "Bearer " + token } : {}),
      },
      body: data ? JSON.stringify(data) : undefined,
    });
    assert.ok(response.ok);
    const text = await response.text();
    return text ? JSON.parse(text) : null;
  };
  step = "independent review";
  const org = (await request("workspace", owner)).organizations.find(
    (o) => o.project === "Store" && o.environment === "Development",
  );
  assert.equal(
    (await request("environments/" + org.environment_id + "/overview", owner))
      .summary.pending,
    1,
  );
  await click("Rollouts");
  await click("Open plan for checkout-gate");
  await panel.locator("details.releases[open]").waitFor();
  const reviewer = (
    await request("auth/register", null, {
      email: crypto.randomUUID() + "@example.test",
      password: crypto.randomUUID(),
    })
  ).access;
  const member = (await request("workspace", reviewer)).account;
  await request("organizations/" + org.id + "/invite", owner, {
    account: member,
    role: "RELEASE_MANAGER",
  });
  await request("organizations/" + org.id + "/accept", reviewer, {});
  const plans = "environments/" + org.environment_id + "/releases";
  const pending = (await request(plans, reviewer)).find(
    (r) => r.state === "PENDING",
  );
  await request(plans + "/" + pending.id + "/review/APPROVE", reviewer, {
    token: pending.review_token,
    comment: "Reviewed sample window",
  });
  await click("Refresh release status");
  await panel.getByText(/checkout-gate .* APPROVED/).waitFor();
  page.once("dialog", (d) => d.accept());
  await click("SCHEDULE plan");
  await page.getByText(/Change saved/).waitFor();
  await click("Refresh release status");
  await panel.getByText(/checkout-gate .* SCHEDULED/).waitFor();
  await panel
    .locator(".releases")
    .screenshot({ path: "../docs/screenshots/scheduled.png" });
  page.once("dialog", (d) => d.accept());
  await click("CANCEL");
  await page.getByText(/Change saved/).waitFor();
  await click("Refresh release status");
  await panel.getByText(/checkout-gate .* CANCELLED/).waitFor();
  await time.fill("");
  step = "launch submit";
  await click("Launch checkout-gate from v1");
  await page.getByText(/Change saved/).waitFor();
  await click("Evaluate saved");
  step = "targeting check";
  await panel.getByText(/RULE_MATCH/).waitFor();
  const probe = new FeatureFlow(base, key);
  assert.equal(
    await probe.get(
      "checkout-gate",
      { id: "d", attributes: { country: "IN" } },
      false,
    ),
    true,
  );
  if (process.env.FLOW_STORE_TEST === "1") {
    step = "store";
    const { storeCheck } = await import("./store-check.mjs");
    await storeCheck(browser, base, key);
  }
  step = "safety";
  await click("Safety");
  page.once("dialog", (d) => d.accept());
  await Promise.all([
    page.waitForResponse((r) => r.url().endsWith("/demo-failures") && r.ok()),
    click("Generate synthetic failures"),
  ]);
  step = "impact";
  await click("Feature flags");
  await click("New flag");
  await panel.getByLabel("Flag key").fill("receipt");
  await panel.getByLabel("Display name").fill("Digital receipt");
  await page
    .locator("summary")
    .filter({ hasText: "Advanced configuration" })
    .click();
  const editor = panel.getByLabel("Configuration JSON");
  const draft = JSON.parse(await editor.inputValue());
  draft.requires = { "checkout-gate": "on" };
  await editor.fill(JSON.stringify(draft));
  await click("Save version 1");
  await page.getByText("Saved version 1").waitFor();
  await click("Simulate draft");
  await panel.getByText(/"risk"/).waitFor();
  await click("Dependencies");
  await page
    .locator(".network")
    .getByText(/receipt/)
    .first()
    .waitFor();
  await page.locator(".react-flow__node").first().waitFor();
  await page.getByRole("button", { name: "List only" }).click();
  await click("Show graph");
  await page
    .locator(".react-flow__edge")
    .first()
    .waitFor({ state: "attached" });
  await page.screenshot({
    path: "../docs/screenshots/dependencies.png",
    fullPage: true,
  });
  step = "rollback";
  await click("Safety");
  for (
    let i = 0;
    i < 10 && !(await page.getByText(/ROLLED_BACK/).count());
    i++
  ) {
    await page.waitForTimeout(4000);
    await page.getByLabel("Refresh overview data").click();
  }
  await page.getByText(/ROLLED_BACK/).waitFor();
  await page
    .getByText(/SYNTHETIC/)
    .first()
    .waitFor();
  assert.equal(
    await probe.get(
      "checkout-gate",
      { id: "d", attributes: { country: "IN" } },
      true,
    ),
    false,
  );
  probe.close();
  await page.screenshot({
    path: "../docs/screenshots/safety.png",
    fullPage: true,
  });
  await click("Activity");
  await page
    .getByText(/RELEASE ROLLED BACK/i)
    .first()
    .waitFor();
  step = "overview";
  await click("Overview");
  await page
    .locator(".inventory")
    .getByText("Quick checkout", { exact: true })
    .waitFor();
  for (const [name, width] of [
    ["desktop", 1440],
    ["laptop", 1024],
    ["tablet", 768],
    ["mobile", 390],
  ]) {
    await page.setViewportSize({ width, height: 900 });
    await page.evaluate(() => window.scrollTo(0, 0));
    assert.ok(
      await page.evaluate(
        () => document.documentElement.scrollWidth <= innerWidth,
      ),
    );
    await page.screenshot({
      path: "../docs/screenshots/overview-" + name + ".png",
      fullPage: true,
    });
  }
  step = "lifecycle";
  await page.setViewportSize({ width: 1366, height: 900 });
  await click("Lifecycle");
  await click("Check lifecycle");
  await panel
    .getByText(/Last evaluated/)
    .first()
    .waitFor();
  step = "signout";
  await click("Sign out");
  await page.getByText("Workspace sign in").waitFor();
  step = "uncaught page errors";
  assert.equal(errors.length, 0);
  console.log("Live workflow passed");
} catch {
  console.error("Live workflow failed at " + step);
  process.exitCode = 1;
} finally {
  await browser.close();
}
