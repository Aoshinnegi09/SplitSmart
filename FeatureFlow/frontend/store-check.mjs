import { Offline } from "../sdk/javascript/offline.mjs";
import { createServer } from "node:http";
import { spawn } from "node:child_process";
import { once } from "node:events";
import { setTimeout as wait } from "node:timers/promises";
import assert from "node:assert/strict";
import { FeatureFlow } from "../sdk/javascript/client.mjs";

export async function storeCheck(browser, base, key) {
  let offline = false;
  const server = createServer(async (req, res) => {
    if (
      offline ||
      req.method !== "POST" ||
      !["/api/sdk/snapshot", "/api/sdk/batch", "/api/sdk/convert"].includes(
        req.url,
      )
    ) {
      res.writeHead(503);
      res.end();
      return;
    }
    const data = [];
    for await (const chunk of req) data.push(chunk);
    try {
      const upstream = await fetch(base + req.url, {
        method: "POST",
        body: Buffer.concat(data),
        headers: {
          "Content-Type": "application/json",
          "X-FeatureFlow-Key": req.headers["x-featureflow-key"],
          "X-Flow-Context": req.headers["x-flow-context"] ?? "false",
        },
      });
      res.writeHead(upstream.status, { "Content-Type": "application/json" });
      res.end(await upstream.text());
    } catch {
      res.writeHead(503);
      res.end();
    }
  });
  server.listen(0, "127.0.0.1");
  await once(server, "listening");
  const origin = "http://127.0.0.1:" + server.address().port;
  const app = spawn(
    "java",
    [
      "-Xmx96m",
      "-XX:ActiveProcessorCount=2",
      "-XX:+UseSerialGC",
      "-jar",
      "../examples/spring-boot-demo/target/store-demo-0.1.0.jar",
      "--server.port=0",
    ],
    {
      windowsHide: true,
      env: {
        ...process.env,
        FEATUREFLOW_SDK_KEY: key,
        FEATUREFLOW_ORIGIN: origin,
        FEATUREFLOW_STORE_FLAG: "checkout-gate",
      },
      stdio: ["ignore", "pipe", "ignore"],
    },
  );
  try {
    let port;
    app.stdout.on("data", (chunk) => {
      const m = /Tomcat started on port (\d+)/.exec(chunk.toString());
      if (m) port = m[1];
    });
    for (let i = 0; i < 150 && !port && app.exitCode === null; i++)
      await wait(200);
    assert.ok(port, "Store startup failed");
    const page = await browser.newPage({
      viewport: { width: 1080, height: 980 },
    });
    page.setDefaultTimeout(12000);
    const root = "http://127.0.0.1:" + port;
    await page.route(root + "/", (r) =>
      r.fulfill({ path: "../examples/react-demo/dist/index.html" }),
    );
    await page.route(root + "/assets/*", (r) => {
      const file = new URL(r.request().url()).pathname.split("/").pop();
      return /^[a-zA-Z0-9_-]+\.(css|js)$/.test(file)
        ? r.fulfill({ path: "../examples/react-demo/dist/assets/" + file })
        : r.abort();
    });
    await page.route(root + "/demo/*", (r) =>
      r.continue({ url: r.request().url().replace("/demo/", "/") }),
    );
    await page.goto(root);
    const checkout = () =>
      page.getByRole("button", { name: "View checkout" }).click();
    await page.getByRole("button", { name: "Add Mint bookmark" }).click();
    await checkout();
    await page.getByText("Express checkout").waitFor();
    await page.getByText("Live evaluation").waitFor();
    await page.screenshot({
      path: "../docs/screenshots/store.png",
      fullPage: true,
    });
    const js = new FeatureFlow(origin, key);
    const user = { id: "store-demo", attributes: { country: "IN" } };
    assert.equal(await js.get("checkout-gate", user, false), true);
    const local = new Offline(origin, key, 60000);
    assert.ok(await local.refresh());
    offline = true;
    assert.equal(
      local.get("checkout-gate", "local", false, { country: "IN" }),
      true,
    );
    assert.equal(await local.refresh(), false);
    assert.equal(
      local.get("checkout-gate", "new", "unsupported"),
      "unsupported",
    );
    await checkout();
    await page.getByText("SDK fallback").waitFor();
    await page.getByText("Express checkout").waitFor();
    assert.equal(await js.get("checkout-gate", user, false), true);
    assert.equal(js.healthy, false);
    assert.equal(
      await js.get("checkout-gate", { ...user, id: "new" }, false),
      false,
    );
    js.close();
    await page.getByLabel("Visitor ID").fill("uncached-demo");
    await checkout();
    await page.getByText("Standard checkout").waitFor();
    offline = false;
    assert.ok(await local.refresh());
    local.close();
    await checkout();
    await page.getByText("Live evaluation").waitFor();
    await page.getByText("Express checkout").waitFor();
    await page.close();
  } finally {
    if (app.exitCode === null) app.kill();
    server.closeAllConnections();
    server.close();
  }
}
