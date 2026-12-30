# Local demonstration

Use a disposable development environment and synthetic visitors. Run setup from README.md first. Start the backend and frontend and wait for health. Avoid running additional services on a memory-constrained machine. The live browser test uses a separate isolated application and does not require the examples.

## Management UI

1. Open http://127.0.0.1:5173. Register a local account with a unique password. Browser state is memory-only.
2. Create an organization and project. Choose Development. Select New flag, key quick-checkout, name Quick checkout. Set Enabled and 10% allocation. Save v1.
3. Change the allocation to 25% in the draft. Try Simulate draft. The changed count refers only to the supplied sample. Evaluate saved still reads v1.
4. Add a country condition with EQ and IN as the value. Select the on variation, add the condition, give the rule a name and append it. Simulate with a visitor whose country is IN. Save and inspect history.
5. To demonstrate progressive rollout, start from a saved single-weight configuration. Launch with a minimum of ten requests and choose PAUSE. No measurements means insufficient evidence. See docs/API.md for the event contract. To inspect an automatic rollback with controlled measurements, run ApiTest.
6. For an experiment, use a separate environment with quick-checkout. Draft the 50/50 experiment and save it. Start a study with purchase as the conversion metric. No sample is a valid empty result. Only intentional SDK exposure and conversion calls change the counts.

## Optional local store

Requirements include Node 24, Java 21, an available API on port 8080, at least two additional free ports and enough RAM for another Spring JVM. Install the SDK in your local Maven repository from FeatureFlow.

```powershell
Set-Location backend
.\mvnw.cmd -f ../sdk/java/pom.xml install
```

In SDK access, issue a server key for the study environment. Supply FEATUREFLOW_SDK_KEY to the backend demo process from a secret manager. Never store this value in browser code, shell history or screenshots. From the same backend directory run

```powershell
.\mvnw.cmd -f ../examples/spring-boot-demo/pom.xml spring-boot:run
```

From another terminal in FeatureFlow run

```powershell
Set-Location examples/react-demo
..\..\frontend\node_modules\.bin\vite.cmd
```

Open http://127.0.0.1:5174 and use the sample order. The Vite proxy forwards /demo to the Spring example on loopback port 8090. Choose a visitor and view checkout. The store requests an evaluation with exposure enabled. A demo purchase submits a conversion. Inspect Results in the workspace. Repeat with the same ID and verify the counts stay unique. No payment occurs. Stop both example processes with Ctrl+C and revoke the test key.

## Troubleshooting

- A 401 after restart can result from the ephemeral signer. Sign in again.
- For a 403, inspect the current role and production review policy. A 409 after a concurrent update requires loading the current version before another save.
- If the dashboard reports API unavailable, run the health check and inspect the loopback ports. Do not point the application at an unrelated PostgreSQL instance.
- If starting a persistent database fails after credential changes, use the original database credential from your secret manager. Do not remove the volume to reset it.
- If Docker is down, the local rollout preview remains usable. Run EngineTest, AllocationTest, GuardrailTest, ExperimentTest and RiskTest without test containers.
- Use scripts/resource-check.ps1 before running builds. Stop only your own demo services when memory is tight.

## Interview walkthrough with synthetic data

After npm ci in frontend, return to FeatureFlow and run .\scripts\demo-verify.ps1 on a machine with Edge, Docker, Java 21 and Node 24. This uses an isolated database. Review frontend/live.mjs and frontend/store-check.mjs alongside the screenshots. The study and rollout use separate configurations.

1. Create quick-checkout and save a visitor rule. Show how an override changes the explanation.
2. Start a 10% rollout. Explain why a stable visitor keeps the same bucket. Compare the playground and SDK results with matching attributes.
3. Open the store and show the resulting checkout. Interrupt the demo proxy. Show the cached decision and a new visitor's default, then restore connectivity.
4. Submit synthetic unhealthy observations in the test environment. Wait for the scheduler. Inspect ROLLED_BACK, compare the restored settings with the baseline and show the incident and activity entry.
5. Follow prerequisite edges in the graph and simulate a change. Explain why a sample only estimates impact on those visitors.
6. Show a weighted experiment, one exposure and its conversion. Explain why a single conversion cannot establish a winner.

[Store](screenshots/store.png) · [Safety](screenshots/safety.png) · [Dependencies](screenshots/dependencies.png)

In the rollout editor, enter a future date in the displayed time zone, launch and refresh release status. Inspect the planned time, then cancel and confirm. No flag version should change. Clear the date before launching immediately. [Scheduled state](screenshots/scheduled.png).

## Reviewed rollout demonstration

Open a saved non-experiment flag with one weighted variation. Choose a future local start, validate the percentages and save a rollout draft. Refresh release status after each action. Submit the draft. A second account with release management permissions can read the plan, add a comment and approve or reject. After approval the requester schedules the exact draft. Replacing the plan clears the decision. Try submitting an old token against a test instance to confirm a conflict. No flag revision is published before activation.

The browser harness uses its own disposable organization. It drives submission and scheduling in the console and registers the reviewer through the HTTP API. The production policy and two competing reviewers' requests are checked in ApiTest with a separate production environment. Browser screenshots do not contain the server key.
