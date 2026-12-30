# Idempotency

Each financial command reserves (actor, UUID) in requests. The stored payload digest covers group and serialized command for the ledger. A matching replay returns the committed event ID. A conflicting command cannot reuse that result. If the transaction rolls back, its reservation disappears too.

A client retry must preserve the key and the serialized map order. Browser ledger keys survive retries in the current page only. Refreshing the page or resubmitting a personal expense creates a fresh key. The smoke test sends the same expense twice concurrently and checks the ID and resulting balance.