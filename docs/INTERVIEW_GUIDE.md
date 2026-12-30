# Interview guide

## 30 seconds

I built SplitSmart to answer two different questions after a group trip. How much did everyone spend, and who should pay whom now? I track every share in integer paise, compute each member's balance, and offer two ways to simplify repayments. The receiver confirms an external payment before it affects the ledger.

## One minute

Start with the 30-second introduction. Add this example. If A owes B ₹500 and B owes C ₹500, B can drop out and A can pay C directly. My application keeps the original expenses and shows this simpler plan separately. Both plans must produce identical net positions. I tested that property with seeded examples and also tested what happens when two requests for the same bill arrive together.

## Two minutes

Use the one-minute explanation. Continue with the write path. The React form sends integer paise and a unique operation key. Spring checks the user's membership under a PostgreSQL row lock. It reserves the key, calculates shares, then saves an event, transfers, postings and alerts in one transaction. A deferred database trigger checks the sum. On reads I independently aggregate the postings and transfers. For recommendations I choose between two priority queues and a bounded backtracking solver. If the exact solver reaches its limit I report the heuristic result honestly. The system only records payments made elsewhere.

## Five-minute architecture walkthrough

Spend the first two minutes on the explanation above. For minute three, trace the authentication sequence in SECURITY.md. Explain the session lookup cost and show why a signed token alone cannot enforce immediate logout. For minute four, use the four-versus-three counterexample in DEBT_OPTIMIZATION.md, draw the heaps, then trace the 6-to-6 branch. For minute five, use CONCURRENCY.md to walk through simultaneous retries and discuss the cost of serializing a busy group. Close with the measured benchmark and the limitations in FINAL_VERIFICATION.md.

## HR explanation

A trip organizer can check a receipt, see exactly how a shared expense was divided and review a shorter repayment plan. A second person confirms receipt before a payment changes what anyone owes.

## Technical explanation

The system uses an append-only event history with balanced postings, a versioned reporting cache and deterministic debt matching. Discuss the transaction boundary first. Then demonstrate these excerpts from Optimizer.java.

```java
var order = Comparator.comparingLong(Node::amount).reversed().thenComparing(Node::id);
var creditors = new PriorityQueue<>(order);
var debtors = new PriorityQueue<>(order);
```

```java
long amount = Math.min(d.amount, c.amount);
result.add(new Edge(d.id, c.id, amount));
```

For a live script use [the demo guide](DEMO_GUIDE.md). Use [verification evidence](../FINAL_VERIFICATION.md) to separate measured behavior from future work.

## Questions and follow-ups
1. **What does SplitSmart reconcile?** Amounts each member paid and amounts assigned to them, adjusted by confirmed payments.

2. **Why separate spending and settlement?** Paying a friend back does not create a second purchase.

3. **What is the unit of account?** One paise in an INR group.

4. **Why show original obligations?** They explain how direct debts arose before simplification.

5. **Can a suggested payee differ from the original payer?** Yes. Clearing an intermediary can redirect a transfer within the group.

6. **Does SplitSmart send money?** No. The debtor records an external payment.

7. **Who can confirm?** The named receiver of a pending request.

8. **What can the sender do instead?** Cancel the request while pending.

9. **What does a positive net position mean?** The group owes that member money.

10. **Can a person owe and be owed at once?** In raw edges yes. Netting leaves at most one sign per group.

11. **Why a monolith?** One database transaction can commit all parts of an expense.

12. **What is encapsulated in Money?** Split arithmetic, edge validation, pair netting and balance construction.

13. **How do Java records help?** An Edge has explicit components and constructor validation.

14. **Are records deeply immutable?** No. Mutable maps held by records still require care.

15. **Where is abstraction used?** Items declares repository queries without implementing database access.

16. **Where is polymorphism used?** A Spring Data proxy implements the repository interface injected into Personal.

17. **Why inject collaborators?** The membership dependency can be replaced with a mock in authorization tests.

18. **Where does exception handling matter?** An invalid write must roll back the event and key reservation together.

19. **Why use an enum for mode?** Deserialization rejects unsupported split names.

20. **Why not use BigDecimal for every operation?** The API accepts whole paise. BigDecimal would be useful at a decimal input boundary.

21. **Why use BigInteger in a split?** The intermediate product of amount and weight can exceed long.

22. **What happens on a sum overflow?** Math.addExact throws and aborts the calculation.

23. **How does equal splitting work?** Give every selected person one unit of weight.

24. **How are percentages represented?** One percent equals 100 basis points.

25. **What if they total 99.99 percent?** The backend requires exactly 10,000 basis points.

26. **Can an exact split differ by a paise?** No. Entered portions must sum exactly to the total.

27. **How is ₹100 divided three ways?** One person gets 3,334 paise and two get 3,333.

28. **Who receives the extra paise?** The largest remainder wins, then UUID order resolves ties.

29. **Why use TreeMap?** It supplies a reproducible key order before stable sorting.

30. **Can the payer be excluded from participants?** Yes. In that case other members cover the whole amount.

31. **Why skip a payer's own share?** It would create a meaningless self-transfer.

32. **How is a graph stored?** Directed edges contain debtor, creditor and positive amount.

33. **What is pairwise netting?** Offset opposite edges between the same two accounts.

34. **What if the group has only a balanced cycle?** All net balances are zero and the proposed plan is empty.

35. **Why two priority queues?** One exposes the largest debt and the other the largest credit.

36. **Why reverse the comparator?** Java PriorityQueue normally presents the smallest key first.

37. **How do equal heap priorities resolve?** Node UUID is the second comparison key.

38. **Why take the smaller magnitude?** Neither endpoint can be settled past zero.

39. **How does the algorithm terminate?** Each payment exhausts at least one outstanding endpoint.

40. **Why at most n−1 transfers?** The final payment clears two remaining accounts.

41. **What is the heap cost?** O(n log n) time and O(n) space for n nonzero balances.

42. **Does that include database work?** No. Reading and aggregating history is a separate cost.

43. **Is greedy always optimal?** No. Debts 6,4,3 against credits 7,6 give a counterexample.

44. **Which greedy step causes trouble?** Matching 6 with 7 leaves a credit of 1.

45. **What would an exact solution do?** Match 6 with 6 and pay 7 using 4 and 3.

46. **How does backtracking branch?** Try every opposite-sign pair, saturate one side and recurse.

47. **Why is that complete?** An optimal forest has a leaf that can settle in one edge.

48. **What is the pruning bound?** At least the larger of the debtor and creditor counts.

49. **What does memoization cache?** A best remaining plan for a previously explored balance map.

50. **Why avoid changing a memo key?** Its hash and equality could change, invalidating lookup.

51. **When does exact mode fall back?** Above the configured size limit or after its search budget.

52. **Is 50 ms a hard HTTP deadline?** No. Search checks elapsed time cooperatively and excludes I/O.

53. **How do you validate a plan?** Recompute balances from proposed edges and compare with input balances.

54. **How are disconnected components handled?** Net matching may connect them if everyone belongs to the same group.

55. **What is a primary key example?** An event UUID uniquely identifies one historical change.

56. **Why a composite posting key?** Only one net delta per person per event is needed.

57. **What does a foreign key protect?** A posting cannot refer to a nonexistent event.

58. **Why normalize memberships?** The same account can hold different roles in different groups.

59. **Why use JSONB at all?** It retains the submitted mode, weights and calculated shares together.

60. **What is a downside?** Fields inside the payload lack many relational constraints.

61. **Which query uses the timeline index?** Fetching one team's events in creation order.

62. **How is atomicity exercised?** The ledger writes the reservation, event, transfers and postings together.

63. **Where is consistency checked?** Split validation, foreign keys, the deferred trigger and read reconciliation.

64. **Which isolation level serves the dashboard ledger?** REPEATABLE READ gives the ledger queries a shared snapshot.

65. **What provides durability?** PostgreSQL commits through its transaction log under normal durable settings.

66. **What happens after a crash before commit?** PostgreSQL rolls back incomplete work. Retry with the original key.

67. **What if the reply was lost after commit?** The stored request returns the original event ID.

68. **Why lock the team row?** Membership changes and financial writes must agree on the same current state.

69. **What is the cost?** Unrelated expenses in one busy team wait for each other.

70. **Could optimistic locking replace it?** A version check plus retry could work if every relevant mutation updates that version.

71. **How could deadlocks occur?** Future operations could acquire multiple team locks in different orders.

72. **How would you prevent that?** Use a consistent UUID order and bounded whole-transaction retries.

73. **Why a deferred constraint trigger?** Intermediate individual postings need not balance until all rows exist.

74. **How is a reversal different from deletion?** It adds offsetting entries and leaves the source visible.

75. **How do multiple edits work?** Each replaces only the current active shares and resolves its predecessor.

76. **What if a paid bill is edited?** The payment remains. The correction can create a debt in reverse.

77. **What prevents duplicate confirmation?** The team lock and unique resolution source.

78. **Can a pending payment become invalid?** Yes. Confirmation checks current positions again.

79. **How is a stale request handled?** Reject or cancel it, then submit a valid amount.

80. **How would you investigate a discrepancy?** Compare raw transfers and postings by event in a restored snapshot.

81. **How are migrations applied?** Flyway runs versioned SQL before Hibernate schema validation.

82. **Where does Hibernate participate?** The Items repository reads the current user's private spending history.

83. **Why JDBC for financial commands?** Explicit SQL shows locks, conflict handling and returning clauses.

84. **How does Spring MVC create an entry?** It binds JSON to an Entry record and dispatches to Ledger.post.

85. **Which HTTP method reads a group?** GET on the group resource with optional exact mode.

86. **What does the access token carry?** The account subject, session identifier and timestamps.

87. **Why check a session row for each token?** It permits revocation before JWT expiration.

88. **How does rotation work?** Consume the refresh digest and insert a new session in one transaction.

89. **Where is the access token stored?** In JavaScript memory for the current page.

90. **What does HttpOnly achieve?** The refresh cookie is unavailable through document.cookie.

91. **Does that solve XSS?** No. A script in the origin could still make authenticated requests.

92. **How is group access enforced?** A server query requires an active membership before history is loaded.

93. **What does the Mockito test verify?** Denied access prevents any history query through the ledger database dependency.

94. **How are private expenses protected?** Repository queries use the authenticated subject, independent of request input.

95. **What is cached?** An all-date team spending aggregate keyed by team and event count.

96. **What invalidates the value?** A new event changes the version and old keys expire.

97. **What happens during a Redis outage?** Throttle.overLimit keeps an in-memory counter and Reports reads from PostgreSQL when cache access fails.

98. **Why avoid caching settlement authority?** A stale credit could allow an excessive payment.

99. **How does the React UI refresh after writes?** TanStack Query invalidates active data and fetches updated results.

100. **Why use a native dialog?** It supplies browser focus handling and modal behavior.

101. **How does a date filter affect balances?** It changes displayed spending only, leaving all-time balances intact.

102. **How was mobile behavior checked?** Headless Edge measured page width at 390 pixels and captured a screenshot.

103. **What did the benchmark measure?** In-memory greedy planning with chain inputs after warmup.

104. **How would you scale to a million users?** Measure hot queries, paginate history, partition by team and verify snapshot reconciliation.

105. **How would you add currencies?** Define currency and precision per ledger and aggregate only matching currencies.

106. **How could real payments be added?** Use a regulated provider, separately track provider events and reconcile signed callbacks before posting.

107. **What is still missing?** Review FINAL_VERIFICATION.md, especially operational hardening, richer analytics and broader tests.

## Follow-up questions for the reliability release

108. **What does the Redis outage test prove?** frontend/reliability.mjs stops only the isolated cache. The group sum still doubles from 1,001 to 2,002 after a second purchase. That shows the ledger can accept a write without Redis.

109. **What about a cache hit after recovery?** Reports.report reads the event count in a consistent snapshot. Reports.report uses the team and that count as its key. A new count cannot select the old total.

110. **Can a valid signature outlive a session?** Yes. App.accessDecoder rejects expired tokens. The security chain separately checks the live session ID, so logout takes effect immediately.

111. **Why remember a consumed token?** Auth.rotate stores only a digest and session family. Seeing the digest again identifies which successor to revoke. Two tabs refreshing together can cause an unintended logout.

112. **What if someone edits a past payment directly?** V5 rejects row updates on protected tables. A correction must be another event. A privileged database administrator can still change schema protections.

113. **What if two people confirm the same request?** Only the receiver can confirm. Two simultaneous submissions by that receiver produced one success and one missing-open-request response.

114. **Why check stale requests twice?** A bill can change between a request and confirmation. Ledger.allowed checks the current debt and credit each time.

115. **How do you test a timeout without a flaky clock?** InvariantsTest passes zero search nanoseconds to the planner and checks both the label and the returned greedy plan.

116. **Why does the group selector change with currency?** Each team has one immutable unit. The client selects a matching team so euros never enter a rupee total.

117. **How do you avoid a duplicate budget warning?** Personal.save locks the account and inserts a budget ID and threshold pair. A duplicate hits the primary key and creates no new notice.

118. **Why escape spreadsheet values twice?** report.csv doubles quotes to preserve a cell and adds a literal prefix to formula-like text. Quoting alone does not stop a spreadsheet from evaluating a formula.

119. **Why is the daily figure sometimes different from this month's total divided by 30?** analyze counts the inclusive date range. When endpoints are absent it uses the earliest and latest matching purchases.

120. **How do you inspect a failure without collecting passwords?** RequestContext sends X-Request-ID. Match the request identifier and sanitized error code. Never paste auth headers or credential fields into a ticket.

121. **How do you know the visual controls work?** Playwright clicked original and simplified views, zoom, fit and table mode, then tested four downloads. Vitest separately checked the debtor's action and the zero-balance state.

122. **How did you improve coverage from 22 percent?** ApplicationTest starts Spring in the JVM measured by JaCoCo. Real HTTP requests exercise protected routes and real PostgreSQL transactions. The separate Compose browser tests remain outside that percentage.

123. **What happens when the application restarts?** Compose keeps the database volume. The test restarted PostgreSQL and the backend and rechecked both the balance and the total.

124. **What remains before public use?** Monitor dependency updates, restrict the deployment role, validate certificates and SMTP in the target environment, and test assistive technologies.

## Hardening interview follow-ups

125. **Why upgrade Boot as a family?** Spring Framework, Security and Reactor have dependencies on each other. The parent in backend/pom.xml chooses tested versions together. This release also needed new Flyway and web starters, Jackson 3 imports and compatible Springdoc.

126. **Why was a loader JAR missing from the scan?** The packaging plugin embeds it. audit.ps1 now identifies spring-boot-jarmode-tools in the archive even without a matching local Maven repository file.

127. **How do you test email without contacting real users?** ApplicationTest.localResetAndAudit connects Spring Mail to Mailpit on an isolated port, reads the test message in memory, redeems its code once and checks that a second attempt fails. The database stores a digest.

128. **What happens when an invalid expense reserves a key first?** writesRollbackAndReplay submits incorrect exact amounts, checks that no reservation survived and reuses the key for a valid concurrent submission.

129. **Why make the settlement amount nullable?** A confirmation references a payment that already exists. Ledger.Entry allows an absent amount on decisions. The server uses the original payment amount and rechecks both positions.

130. **What is the N+1 problem in your own code?** The report used to run one aggregate per group. Reports.report collects misses from multiGet, groups them in one query and sends cache writes in a pipeline. Ledger also validates reversal members in one query.

131. **How do you page safely?** History.page first checks the signed-in account and team. It binds filter values as data and chooses ordering from a switch. The final UUID ordering resolves ties. A new write can move rows between separate offset requests.

132. **Why archive a private category?** Existing rows keep their category reference. Personal.save refuses an archived ID for a new transaction. V6 checks owner and category together.

133. **What does the audit log contain?** RequestContext stores a request UUID, known account ID, action, timestamp and response status. It excludes credentials and bodies. A database outage can still prevent that event from being saved.

134. **What is the difference between planner speed and API speed?** The planner benchmark starts with a list already in memory. A user request also pays for authentication, SQL, serialization, network traffic and rendering. The original 10,000-member median was 25.578 ms. The five-person example gave four greedy transfers and three exact transfers. Neither number predicts end-to-end latency.

135. **Why run the web server without root?** Nginx can serve on 8080 without elevated privileges. Its PID file is under /tmp. The proxy limits body size, overwrites forwarded headers and keeps the backend private in compose.prod.yaml.

136. **What does the comparison card measure?** main.tsx compares the selected closed date range with the immediately preceding range of equal length. If both endpoints are not supplied it uses the current month to date. A zero baseline is described in words to avoid dividing by zero.

137. **How do you verify accessibility?** smoke.mjs runs axe-core and uses Tab and Escape. React Testing Library queries visible controls by role and name. Actual users of assistive technology may still find issues.

138. **Why use two types of frontend tests?** Vitest measures component and utility code in isolation. Playwright uses compiled assets and the real HTTP application. A browser pass cannot be added to the Vitest line percentage.
139. **Can you work through a case where greedy needs an extra payment?** Let A, B and C owe 6, 4 and 3 units. D and E should receive 7 and 6. Greedy pays A → D 6, B → E 4, C → E 2 and C → D 1. Exact search can pay A → E 6, B → D 4 and C → D 3. Each debtor must pay someone, so three is the minimum here. The latest run measured medians of 4 µs for greedy and 13 µs for exact. The greedy median at 10,000 people was 33.957 ms. See BENCHMARKS.md for both runs and the two different input shapes.

140. **How do I read a query plan?** Imagine you want the newest 15 notifications for Mira. An index can locate Mira's rows. A sort puts them in order, and a limit caps the page. In reliability.mjs the inbox plan used alerts_paging. A small test does not tell us how long the millionth row will take.

141. **Why use repeatable read in History.java?** Suppose the database counts 15 expenses and someone adds one before it returns the rows. One snapshot keeps the count and page consistent for that request. A later request can still see the new row.

142. **How do the two Docker builds differ?** The default Dockerfiles compile source inside build stages. Only the JAR or built web files go into the final runtime. Dockerfile.local copies files you already compiled. This saves memory but can serve stale code if you forget to rebuild.
