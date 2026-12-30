# Settlement algorithms

```mermaid
flowchart LR
 History --> PairwiseNet --> Balances --> Heaps
 Heaps --> Greedy
 Balances --> Limits
 Limits -->|small group| Backtracking --> Exact
 Limits -->|too large| Greedy
 Backtracking -->|timeout| Greedy
```

Offset opposite directed transfers per unordered pair before counting baseline transfers. A chain A→B ₹500, B→C ₹500, A→C ₹200 reduces to A→C ₹700. B has a zero balance. The ₹500 reduction in transfer volume is not financial income.

For n active balances, greedy builds two largest-first queues and pays the smaller magnitude at each step. At least one account reaches zero each step and the last step clears two, so at most n−1 transfers result. Heap work takes O(n log n) time and O(n) space, plus pairwise aggregation and balance construction from history. UUID tie breaks make results reproducible.

Greedy can take four transfers for debts 6, 4, 3 and credits 6, 7. Matching 6 to 6 first gives three. Exact search tries every debtor-creditor pair and saturates one endpoint. An optimal flow can be made acyclic by adjusting alternating amounts around a cycle until an edge vanishes. A forest contains a leaf, whose entire balance is on its only edge. One branch covers that edge, then induction covers the remaining forest. The larger sign count bounds the required transfers from below. Memoization reuses balance states. Worst-case search grows exponentially or worse. The default participant limit is nine, capped at twelve via JVM property smart.limit, with a cooperative 50 ms search deadline. A fallback retains the greedy label.