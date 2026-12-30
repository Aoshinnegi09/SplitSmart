# Design decisions

Use one application and a four-connection database pool to limit development memory. JDBC gives explicit control of locks, constraints and aggregate queries. JPA provides a small repository for private records. Integer paise keep equality exact. Single-currency teams prevent accidental conversion. Team creation supports INR, EUR and USD, each with two decimal places. A group cannot change currency. Private records remain INR.

Group-level locking simplifies settlement races but restricts throughput in a busy team. A full history replay simplifies verification but requires pagination and snapshot design before large-scale deployment. The notification inbox shares the write transaction. No external message broker is needed for in-app delivery.

Balances are independent of expense filters. The comparison baseline nets reciprocal transfers. A greedy solution can exceed an already efficient pairwise plan. Inspect both views before recording a payment.