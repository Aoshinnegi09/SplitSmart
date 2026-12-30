# Three-minute walkthrough

1. Run the Windows setup in README with -Demo. The script creates synthetic accounts in a fresh PostgreSQL cluster and signs in as Mira. The normal verification mode runs headlessly.
2. Show the Goa getaway dashboard. Explain why spending changes under a category filter while net balance stays fixed.
3. Expand Beach lunch and inspect the amounts. Add a ₹10.01 expense across all three members, then inspect the leftover paise.
4. Open Settlement. Toggle the original graph and recommendations. Compare fast mode and exact mode. Show the pending Cash record and a confirmed UPI record. Payment recording never moves funds.
5. Open Personal to show the synthetic budget and private expense. Close the demo browser to stop services. Re-run for a fresh dataset.

The seeded walkthrough uses the same HTTP API as normal users. It requires no fixed credentials. The visible-browser option has not been exercised here.