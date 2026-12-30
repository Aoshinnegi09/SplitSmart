# Financial integrity

Amounts use positive integer paise or cents, limited to 100 billion minor units per entry. INR examples follow. Each participant owes a nonnegative portion. Exact portions sum to the total. Percentages sum to 10,000 basis points. Share weights must be positive. Equal splits use unit weights. BigInteger multiplication prevents overflow. Leftover paise go to the largest fractional remainders, breaking ties by Java UUID order.

```mermaid
flowchart LR
 Input --> Validate --> Weights --> Quotients --> Remainders --> Shares
```

For each non-payer share, debit the participant and credit the payer. A ₹90 bill split three ways gives the payer +₹60 and each other participant −₹30. Positive means receivable. All postings for an event sum to zero. A deferred trigger checks at commit.

```mermaid
flowchart LR
 Shares --> Transfers --> Postings --> Constraint --> Commit
 Commit --> Recompute --> Compare --> Dashboard
```

An edit offsets the immediately preceding active expense shares and applies new shares. A reversal offsets the current shares. Neither changes prior postings. Confirmed payments survive later corrections, which may create a debt in the opposite direction. Reads compare aggregated postings with reconstructed transfers and fail on a discrepancy.

```mermaid
stateDiagram-v2
 [*] --> Pending
 Pending --> Cancelled: payer cancels
 Pending --> Rejected: receiver rejects
 Pending --> Confirmed: receiver confirms within current balances
 Confirmed --> Posted
```

Only confirmed external payments alter balances. One pending request per payer and group is supported. Cancel stale requests before resubmission.

A grouped read compares the two sources and increments smart.reconciliation tagged ok or mismatch. V5 prevents mutation of events, transfers, postings, resolutions and personal history. Budget thresholds are unique per budget record and threshold.