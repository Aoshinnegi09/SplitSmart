# Client guide

Issue an SDK key in Credentials for the intended environment. PUBLIC permits value evaluation only. SERVER additionally allows exposure and conversion recording. Neither response includes targeting rules. Keep both management bearer tokens and server keys out of browser applications. Issue a separate key per integration and test revocation using a disposable key.

## Java 21

Run the following in FeatureFlow with a local development Maven cache.

```powershell
Set-Location backend
.\mvnw.cmd -f ../sdk/java/pom.xml install
```

The artifact is flow:featureflow-client:0.1.0. The example assumes an externally supplied FEATUREFLOW_SDK_KEY and uses java.net.URI and java.util.Map.

```java
import featureflow.FeatureFlow;
import java.net.URI;
import java.util.Map;

class Example {
    static boolean checkout(String id) {
        try (var client = new FeatureFlow(URI.create("http://127.0.0.1:8080"),
                                          System.getenv("FEATUREFLOW_SDK_KEY"))) {
            var visitor = new FeatureFlow.Subject(id, Map.of("country","IN"));
            return client.getBoolean("quick-checkout",visitor,false);
        }
    }
}
```

For a service, reuse one client for the process lifetime and close at shutdown. Reads use Java HttpClient. A synchronized block protects bounded cache replacement, and health is volatile. Avoid mutating attribute maps during use. The cache is process-local. Stop new work before closing.

## JavaScript

Import sdk/javascript/client.mjs in a modern Node process. Never embed a server credential in a front-end environment variable.

```js
import {FeatureFlow} from "./sdk/javascript/client.mjs"
const client = new FeatureFlow("http://127.0.0.1:8080", process.env.FEATUREFLOW_SDK_KEY)
const visitor = {id:"sample-42",attributes:{country:"IN"}}
const decision = await client.batch(["quick-checkout"], visitor, true)
const version = decision["quick-checkout"]?.version
// Call only after the exposed user performs the purchase.
if (version && purchaseOccurred) {
  await client.convert("quick-checkout", version, visitor.id, "purchase")
}
client.close()
```

Here purchaseOccurred is an application event condition. An SDK batch with expose true records exposure only for weighted experiment assignments on an active study. Do not claim conversion before observing the outcome. The example store uses the Java SDK in a server process. A browser using the JS client should use a PUBLIC key, a same-origin proxy and expose false.

## Fallback and availability

Both clients use remote evaluation. They do not ship the rule engine or confidential snapshots. Each call pulls fresh values. A transient failure permits a previously successful response for the same request to be reused for 60 seconds, up to 128 cached entries. New subjects without a match get the supplied typed default. A 4xx response clears the cache. Revocation cannot erase data in a disconnected client. Default 1.5 second request budgets apply per attempt with up to three attempts, 100 and 200 millisecond delays. A failure can be visible to the end user for several seconds. Keep checkout fallback conservative. Health describes the last call only.

## Integration test

See frontend/store-check.mjs. A local forwarding server can return 503 for the isolated store test. It checks the same visitor with a cached evaluation, a fresh visitor with no entry, and a healthy request after service resumes. The proxy never changes host network settings. The server key stays in process memory. This test needs the optional store build and additional free RAM.

## Trusted offline mode

Use the separate Offline class in sdk/java/src/main/java/featureflow/Offline.java or sdk/javascript/offline.mjs on a trusted server. Node requires the Node crypto module. Never bundle the offline client into the dashboard. Issue a server key scoped to one environment. Call refresh once on startup. The next timer run occurs after the configured interval (minimum one second). Always close the client.

```java
try (var client = new featureflow.Offline(base, serverKey, Duration.ofSeconds(30))) {
    client.refresh();
    boolean enabled = client.get("checkout", visitorId, Map.of("country", "IN"), Boolean.class, false);
}
```

```js
import {Offline} from "./sdk/javascript/offline.mjs";
const client = new Offline(base, process.env.FEATUREFLOW_SDK_KEY, 30000);
try {
  await client.refresh();
  console.log(client.get("checkout", visitorId, false, {country:"IN"}));
} finally { client.close(); }
```

Keep a single long-lived instance per environment. POST /api/sdk/snapshot returns schema 1, project, environment, revision and a map of supported decisions. Each entry contains a salt, version, default value and ordered weighted values. Off, killed and archived flags return their off value. The offline clients send X-Flow-Context with value true. They receive compiled segment conditions, individual variation overrides, ordered rules, weights and prerequisites. Active experiments require online exposure tracking. Requests with Origin or Sec-Fetch-Site are refused. Unsupported keys use your supplied default. The default snapshot omits contextual flags. Treat contextual snapshots as confidential because they include rule definitions and targeted IDs. Use a dedicated key since all supported values for that environment are visible to its holder.

The revision sums latest flag versions including omitted flags. It assumes monotonic revisions with no physical deletes. Clients reject older revisions and scope changes. A failed connection preserves the last in-memory snapshot. Each refresh allows two attempts of up to 1.5 seconds each. A 401 or 403 clears the snapshot. Data is held in memory. The default maximum age is five minutes from the last successful refresh, including a valid unchanged response. Change the fourth constructor parameter using a Java Duration or Node milliseconds. A disconnected process may retain prior settings until expiry, including after emergency changes. Avoid offline mode for authorization or controls requiring immediate revocation. Java checks runtime types, so use Number.class for numeric values. Node checks top-level value types. Nested JSON schemas are the caller's responsibility.

Run node --test sdk/javascript/offline.test.mjs and the Java SDK tests against sdk/golden.json. Both expect bucket 8668 for the same Unicode visitor and test the strict threshold boundary.
