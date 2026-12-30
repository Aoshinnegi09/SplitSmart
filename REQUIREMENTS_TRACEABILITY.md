# Original requirements and verification map

The specification starts with the supplied master prompt. Source line numbers identify the original statements. Every nonblank statement is indexed, including examples and constraints. Fenced diagrams and sample trees are represented by their enclosing section. Example values are illustrative. A section-level test is a pointer to related evidence, not a claim that every statement has an automated assertion. Only checks explicitly listed in FINAL_VERIFICATION.md are verified.

Java names refer to backend/src/main/java/smart and backend/src/test/java/smart. V1–V6 refer to backend/src/main/resources/db/migration. Client modules live in frontend/src. smoke and reliability refer to the corresponding .mjs scripts under frontend.

## 1. Project identity and objective

Source files · README.md, PROJECT_SPEC.md

Coverage · End-to-end demonstration

Limitations · Local implementation, no production certification

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|5|Build a complete, professional, production-oriented, portfolio-ready full-stack application named:|Scope|See related rows|
|7|**SplitSmart — Intelligent Expense Sharing & Debt Optimization Platform**|Documented|Reviewed at section level|
|9|**Tagline:** Share expenses. Simplify debts. Settle smarter.|Documented|Reviewed at section level|
|11|Act as a senior full-stack software engineer, Java backend architect, database engineer, security engineer, UI/UX designer, DevOps engineer and QA engineer.|Documented|Reviewed at section level|
|13|Build this project from scratch as a high-quality software engineering project suitable for a fourth-year B.Tech Computer Science student's resume targeting:|Scope|See related rows|
|15|Software Development Engineer|Documented|Reviewed at section level|
|16|Java Developer|Documented|Reviewed at section level|
|17|Backend Developer|Documented|Reviewed at section level|
|18|Full-Stack Developer|Documented|Reviewed at section level|
|19|Graduate Software Engineer|Documented|Reviewed at section level|
|20|Fintech Software Engineer|Documented|Reviewed at section level|
|21|Product-based and service-based companies|Documented|Reviewed at section level|
|23|The application must demonstrate genuine engineering depth while remaining understandable enough for a student to explain confidently during technical interviews.|Documented|Reviewed at section level|
|25|Do not create a basic CRUD application or a superficial Splitwise clone.|Documented|Reviewed at section level|
|27|The primary differentiators must be intelligent debt optimization, financial correctness, reliable transaction processing, transparent settlement recommendations, secure backend architecture and a premium professional dashboard.|Documented|Reviewed at section level|
|29|Implement every feature properly. Do not leave placeholder buttons, fake functionality, incomplete APIs, hardcoded dashboard statistics, unfinished TODOs or simulated features presented as real functionality.|Documented|Reviewed at section level|

## 2. Development environment and constraints

Source files · verify.ps1, verify-compose.ps1

Coverage · Windows 11 execution

Limitations · Windows 10 not tested

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|35|The application must be compatible with Windows 10/11.|Documented|Reviewed at section level|
|37|Development machine constraints:|Scope|See related rows|
|39|Approximately 8 GB RAM.|Documented|Reviewed at section level|
|40|Limited available memory during development.|Documented|Reviewed at section level|
|41|Docker Desktop available.|Documented|Reviewed at section level|
|42|Git available.|Documented|Reviewed at section level|
|43|Node.js and npm available.|Documented|Reviewed at section level|
|44|Java must be the primary backend language.|Documented|Reviewed at section level|
|45|No Python dependency for the core application.|Documented|Reviewed at section level|
|46|No paid external APIs.|Documented|Reviewed at section level|
|47|No mandatory paid cloud services.|Documented|Reviewed at section level|
|48|Prefer lightweight, resource-efficient development.|Documented|Reviewed at section level|
|50|Before starting:|Scope|See related rows|
|52|1. Inspect the existing project directory.|Documented|Reviewed at section level|
|53|2. Check Java, Maven, Node.js, npm, Git and Docker versions.|Documented|Reviewed at section level|
|54|3. Check available RAM and disk space.|Documented|Reviewed at section level|
|55|4. Verify required ports are available.|Documented|Reviewed at section level|
|56|5. Select mutually compatible stable dependency versions.|Documented|Reviewed at section level|
|57|6. Create a development plan.|Documented|Reviewed at section level|
|58|7. Create `PROJECT_SPEC.md` containing the complete specification.|Documented|Reviewed at section level|
|59|8. Create `AGENTS.md` containing development rules.|Documented|Reviewed at section level|
|60|9. Create `IMPLEMENTATION_STATUS.md` to track completed and pending work.|Documented|Reviewed at section level|
|62|Do not install large dependencies, start unnecessary containers, delete existing files, incur charges or publish code without appropriate permission.|Documented|Reviewed at section level|
|64|Use lightweight local development profiles and start only the services required.|Documented|Reviewed at section level|

## 3. Mandatory technology stack

Source files · backend/pom.xml, frontend/package.json, compose.yaml

Coverage · Maven, Vite and Compose

Limitations · Equivalent native controls, no shadcn package

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|70|Backend|Scope|See related rows|
|72|Java 21 LTS.|Documented|Reviewed at section level|
|73|Spring Boot.|Documented|Reviewed at section level|
|74|Spring Web.|Documented|Reviewed at section level|
|75|Spring Data JPA.|Documented|Reviewed at section level|
|76|Spring Security.|Documented|Reviewed at section level|
|77|Spring Validation.|Documented|Reviewed at section level|
|78|Spring Cache.|Documented|Reviewed at section level|
|79|Spring Boot Actuator.|Documented|Reviewed at section level|
|80|Hibernate.|Documented|Reviewed at section level|
|81|Maven and Maven Wrapper.|Documented|Reviewed at section level|
|82|Flyway database migrations.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|83|OpenAPI and Swagger UI.|Code present|Not independently exercised|
|84|JWT-based authentication.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|85|JUnit 5.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|86|Mockito.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|87|Testcontainers.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|89|Frontend|Scope|See related rows|
|91|React.|Documented|Reviewed at section level|
|92|TypeScript.|Documented|Reviewed at section level|
|93|Vite.|Documented|Reviewed at section level|
|94|Tailwind CSS.|Documented|Reviewed at section level|
|95|shadcn/ui or equivalent accessible UI components.|Documented|Reviewed at section level|
|96|React Router.|Documented|Reviewed at section level|
|97|TanStack Query.|Documented|Reviewed at section level|
|98|React Hook Form.|Documented|Reviewed at section level|
|99|Zod.|Documented|Reviewed at section level|
|100|Recharts.|Documented|Reviewed at section level|
|101|Lucide React icons.|Documented|Reviewed at section level|
|102|Lightweight animation library where appropriate.|Documented|Reviewed at section level|
|104|Database and caching|Scope|See related rows|
|106|PostgreSQL as the primary database.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|107|Redis for selected caching and rate-limiting use cases.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|108|PostgreSQL transactions for all financial operations.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|110|DevOps|Scope|See related rows|
|112|Docker.|Documented|Reviewed at section level|
|113|Docker Compose.|Documented|Reviewed at section level|
|114|GitHub Actions.|Documented|Local equivalents only|
|115|Multi-stage Docker builds.|Documented|Local equivalents only|
|116|Environment-based configuration.|Documented|Reviewed at section level|
|117|Automated testing.|Documented|Reviewed at section level|
|118|Health checks.|Documented|Reviewed at section level|
|119|Dependency and secret scanning.|Documented|Reviewed at section level|
|121|Use a modular monolith rather than unnecessary microservices. Maintain clear module boundaries so that services can be extracted in the future if required.|Documented|Reviewed at section level|
|123|Do not introduce Kafka, Kubernetes, Elasticsearch or other heavy infrastructure unless a genuine requirement exists.|Documented|Reviewed at section level|

## 4. System architecture

Source files · App, Ledger, Groups, Reports, docs/ARCHITECTURE.md

Coverage · Application startup and code review

Limitations · Some handlers still mix services and persistence

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|129|Use a clean, modular, layered architecture.|Documented|Reviewed at section level|
|131|Application flow:|Scope|See related rows|
|158|Create independent backend modules or feature packages for:|Scope|See related rows|
|160|Authentication.|Documented|Reviewed at section level|
|161|Users.|Documented|Reviewed at section level|
|162|Groups.|Documented|Reviewed at section level|
|163|Memberships.|Documented|Reviewed at section level|
|164|Expenses.|Documented|Reviewed at section level|
|165|Expense splitting.|Documented|Reviewed at section level|
|166|Financial ledger.|Documented|Reviewed at section level|
|167|Balance calculations.|Documented|Reviewed at section level|
|168|Debt optimization.|Documented|Reviewed at section level|
|169|Settlements.|Documented|Reviewed at section level|
|170|Analytics.|Documented|Reviewed at section level|
|171|Notifications.|Documented|Reviewed at section level|
|172|Audit logs.|Documented|Reviewed at section level|
|173|Common utilities.|Documented|Reviewed at section level|
|174|Security.|Documented|Reviewed at section level|
|175|Configuration.|Documented|Reviewed at section level|
|176|Exception handling.|Documented|Reviewed at section level|
|178|Maintain separation of concerns.|Documented|Reviewed at section level|
|180|Use:|Scope|See related rows|
|182|Controllers for HTTP requests.|Documented|Reviewed at section level|
|183|Services for business logic.|Documented|Reviewed at section level|
|184|Repositories for database operations.|Documented|Reviewed at section level|
|185|DTOs for API communication.|Documented|Reviewed at section level|
|186|Entities for persistence.|Documented|Reviewed at section level|
|187|Mappers for entity-to-DTO conversion.|Gap|No dedicated implementation or verification|
|188|Interfaces where they provide meaningful abstraction.|Documented|Reviewed at section level|
|189|Constructor dependency injection.|Documented|Reviewed at section level|
|191|Avoid oversized controllers, God classes, duplicated business logic and unnecessary design patterns.|Documented|Reviewed at section level|

## 5. Premium light-theme UI/UX design

Source files · main.tsx, style.css

Coverage · Edge screenshots

Limitations · Manual review, no exhaustive visual regression

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|197|Create a modern, premium, professional fintech SaaS dashboard.|Documented|Reviewed at section level|
|199|The visual quality should resemble a polished financial management product rather than a college project.|Documented|Reviewed at section level|
|201|Take general design inspiration from modern products such as Linear, Stripe, Notion and contemporary fintech dashboards without copying their branding or layouts directly.|Documented|Reviewed at section level|
|203|Visual design system|Scope|See related rows|
|205|Use a soft, sophisticated light theme.|Documented|Reviewed at section level|
|207|Primary palette:|Scope|See related rows|
|209|Main background: `#F7F8FC`|Documented|Reviewed at section level|
|210|Card background: `#FFFFFF`|Documented|Reviewed at section level|
|211|Primary indigo: `#6366F1`|Documented|Reviewed at section level|
|212|Deep indigo: `#4338CA`|Documented|Reviewed at section level|
|213|Soft lavender: `#EEF2FF`|Documented|Reviewed at section level|
|214|Primary text: `#172033`|Documented|Reviewed at section level|
|215|Secondary text: `#64748B`|Documented|Reviewed at section level|
|216|Border: `#E5E7EB`|Documented|Reviewed at section level|
|217|Positive balance: `#059669`|Documented|Reviewed at section level|
|218|Positive background: `#ECFDF5`|Documented|Reviewed at section level|
|219|Negative balance: `#DC2626`|Documented|Reviewed at section level|
|220|Negative background: `#FEF2F2`|Documented|Reviewed at section level|
|221|Warning: `#D97706`|Documented|Reviewed at section level|
|223|Use:|Scope|See related rows|
|225|Inter or another professional sans-serif font.|Documented|Reviewed at section level|
|226|Consistent typography hierarchy.|Documented|Reviewed at section level|
|227|Generous but controlled whitespace.|Documented|Reviewed at section level|
|228|Rounded cards.|Documented|Reviewed at section level|
|229|Subtle shadows.|Documented|Reviewed at section level|
|230|Clean borders.|Documented|Reviewed at section level|
|231|Soft accent backgrounds.|Documented|Reviewed at section level|
|232|Professional charts.|Documented|Reviewed at section level|
|233|Smooth transitions.|Documented|Reviewed at section level|
|234|Consistent iconography.|Documented|Reviewed at section level|
|235|Accessible contrast.|Documented|Reviewed at section level|
|236|Responsive layouts.|Documented|Reviewed at section level|
|237|Skeleton loading states.|Documented|Reviewed at section level|
|238|Meaningful empty states.|Documented|Reviewed at section level|
|240|Avoid:|Scope|See related rows|
|242|Excessive gradients.|Documented|Reviewed at section level|
|243|Neon colors.|Documented|Reviewed at section level|
|244|Heavy glassmorphism.|Documented|Reviewed at section level|
|245|Oversized headings.|Documented|Reviewed at section level|
|246|Unnecessary animations.|Documented|Reviewed at section level|
|247|Cluttered layouts.|Documented|Reviewed at section level|
|248|Excessive decorative elements.|Documented|Reviewed at section level|
|249|Generic AI-generated dashboard appearance.|Documented|Reviewed at section level|
|250|Emojis as primary interface icons.|Documented|Reviewed at section level|
|252|Use an original SplitSmart logo representing connected users, split expenses or simplified transactions.|Documented|Reviewed at section level|
|254|Include a favicon and appropriate application metadata.|Documented|Reviewed at section level|
|256|Application layout|Scope|See related rows|
|258|Create a collapsible left sidebar containing:|Scope|See related rows|
|260|SplitSmart logo.|Documented|Reviewed at section level|
|261|Overview.|Documented|Reviewed at section level|
|262|Groups.|Documented|Reviewed at section level|
|263|Expenses.|Documented|Reviewed at section level|
|264|Balances.|Documented|Reviewed at section level|
|265|Smart Settlement.|Documented|Reviewed at section level|
|266|Analytics.|Documented|Reviewed at section level|
|267|Activity.|Documented|Reviewed at section level|
|268|Notifications.|Documented|Reviewed at section level|
|269|Settings.|Documented|Reviewed at section level|
|270|Help.|Documented|Reviewed at section level|
|272|At the bottom of the sidebar:|Scope|See related rows|
|274|User avatar.|Documented|Reviewed at section level|
|275|User name.|Documented|Reviewed at section level|
|276|Account menu.|Documented|Reviewed at section level|
|277|Logout.|Documented|Reviewed at section level|
|279|Create a top navigation bar containing:|Scope|See related rows|
|281|Page title.|Documented|Reviewed at section level|
|282|Breadcrumbs where appropriate.|Documented|Reviewed at section level|
|283|Global search.|Documented|Reviewed at section level|
|284|Notification icon.|Documented|Reviewed at section level|
|285|User profile.|Documented|Reviewed at section level|
|286|Primary Add Expense button.|Documented|Reviewed at section level|
|288|On mobile devices, provide a responsive navigation drawer or compact navigation system.|Documented|Reviewed at section level|
|290|All screens must work properly on desktop, tablet and mobile.|Documented|Reviewed at section level|

## 6. Professional overview dashboard

Source files · main.tsx, Reports, report.ts

Coverage · smoke, report.test

Limitations · Totals scoped to selected team. Previous-period comparison available. No activity ranking

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|296|Build a fully functional dashboard using real backend data.|Partial|See section evidence and limits|
|298|Welcome section|Scope|See related rows|
|300|Display:|Scope|See related rows|
|302|Personalized greeting.|Partial|See section evidence and limits|
|303|Short financial summary.|Partial|See section evidence and limits|
|304|Current date or selected reporting period.|Partial|See section evidence and limits|
|305|Add Expense button.|Partial|See section evidence and limits|
|306|Create Group button.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|308|Financial summary cards|Scope|See related rows|
|310|Create four primary cards:|Scope|See related rows|
|312|1. Total Expenses.|Partial|See section evidence and limits|
|313|2. You Are Owed.|Partial|See section evidence and limits|
|314|3. You Owe.|Partial|See section evidence and limits|
|315|4. Net Balance.|Partial|See section evidence and limits|
|317|Each card must include:|Scope|See related rows|
|319|Relevant icon.|Partial|See section evidence and limits|
|320|Correct formatted amount.|Partial|See section evidence and limits|
|321|Meaningful secondary information.|Partial|See section evidence and limits|
|322|Comparison with the previous period where applicable.|Partial|See section evidence and limits|
|323|Appropriate positive or negative colors.|Partial|See section evidence and limits|
|325|Define each metric precisely and avoid double-counting expenses or settlements.|Partial|See section evidence and limits|
|327|Dashboard visualizations|Scope|See related rows|
|329|Include:|Scope|See related rows|
|331|Monthly expense trend line or area chart.|Partial|See section evidence and limits|
|332|Spending by category donut chart.|Partial|See section evidence and limits|
|333|Group-wise spending bar chart.|Partial|See section evidence and limits|
|334|Outstanding balance summary.|Partial|See section evidence and limits|
|335|Recent expense activity.|Partial|See section evidence and limits|
|336|Upcoming or pending settlement requests.|Partial|See section evidence and limits|
|337|Most active groups.|Gap|No dedicated implementation or verification|
|338|Smart Settlement recommendations.|Partial|See section evidence and limits|
|340|Debt optimization insight card|Scope|See related rows|
|342|Display:|Scope|See related rows|
|344|Number of transactions before optimization.|Partial|See section evidence and limits|
|345|Number of transactions after optimization.|Partial|See section evidence and limits|
|346|Transactions saved.|Partial|See section evidence and limits|
|347|Percentage reduction.|Partial|See section evidence and limits|
|348|Total amount recommended for settlement.|Partial|See section evidence and limits|
|349|View Optimization button.|Partial|See section evidence and limits|
|351|Calculate these values using actual financial data.|Partial|See section evidence and limits|
|353|Additional dashboard requirements|Scope|See related rows|
|355|Date range filtering.|Partial|See section evidence and limits|
|356|Group filtering.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|357|Category filtering.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|358|Interactive chart tooltips.|Partial|See section evidence and limits|
|359|Responsive charts.|Partial|See section evidence and limits|
|360|Loading skeletons.|Partial|See section evidence and limits|
|361|Empty dashboard state for new users.|Partial|See section evidence and limits|
|362|Retry functionality when requests fail.|Partial|See section evidence and limits|
|363|Currency-aware formatting.|Partial|See section evidence and limits|
|365|Do not display fabricated financial statistics.|Partial|See section evidence and limits|

## 7. Authentication and user management

Source files · Auth, Account, App, Throttle

Coverage · SessionTest, reliability, smoke

Limitations · Mailpit only. No external mail relay

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|371|Implement secure authentication.|Partial|See section evidence and limits|
|373|Features:|Scope|See related rows|
|375|User registration.|Partial|See section evidence and limits|
|376|Login.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|377|Logout.|Partial|See section evidence and limits|
|378|Access token renewal.|Partial|See section evidence and limits|
|379|Refresh token rotation.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|380|User profile.|Partial|See section evidence and limits|
|381|Change password.|Scoped pass|ApplicationTest|
|382|Forgot password.|Scoped pass|ApplicationTest|
|383|Reset password.|Scoped pass|ApplicationTest|
|384|Session revocation.|Partial|See section evidence and limits|
|385|Account preferences.|Code present|Not independently exercised|
|387|Registration fields:|Scope|See related rows|
|389|Full name.|Partial|See section evidence and limits|
|390|Email.|Partial|See section evidence and limits|
|391|Password.|Partial|See section evidence and limits|
|392|Confirm password.|Partial|See section evidence and limits|
|394|Security requirements:|Scope|See related rows|
|396|Password hashing using BCrypt or Argon2.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|397|Strong password validation.|Partial|See section evidence and limits|
|398|Unique normalized email addresses.|Partial|See section evidence and limits|
|399|Expiring access tokens.|Partial|See section evidence and limits|
|400|Secure refresh-token handling.|Partial|See section evidence and limits|
|401|Store refresh-token hashes instead of raw tokens.|Partial|See section evidence and limits|
|402|Revoke refresh tokens on logout.|Partial|See section evidence and limits|
|403|Detect refresh-token reuse where appropriate.|Partial|See section evidence and limits|
|404|Rate-limit authentication endpoints.|Partial|See section evidence and limits|
|405|Avoid revealing whether an account exists in password reset responses.|Partial|See section evidence and limits|
|406|Prevent user enumeration.|Partial|See section evidence and limits|
|408|Prefer short-lived access tokens held in memory and refresh tokens stored in secure HttpOnly cookies.|Partial|See section evidence and limits|
|410|Configure CSRF protection appropriately for cookie-authenticated operations.|Partial|See section evidence and limits|
|412|Use Secure cookies in production and suitable development-only settings locally.|Partial|See section evidence and limits|
|414|Never store raw passwords or authentication secrets in the database or source code.|Partial|See section evidence and limits|
|416|For local email testing, use a lightweight development mail adapter or optional local mail service. Do not pretend that real emails were delivered.|Partial|See section evidence and limits|

## 8. Group management

Source files · Groups, main.tsx

Coverage · smoke, reliability

Limitations · Type text instead of uploaded avatar. Some administrative flows untested

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|422|Allow users to create and manage expense-sharing groups.|Partial|See section evidence and limits|
|424|Group categories:|Scope|See related rows|
|426|Friends.|Gap|No dedicated implementation or verification|
|427|Travel.|Partial|See section evidence and limits|
|428|Roommates.|Gap|No dedicated implementation or verification|
|429|Family.|Gap|No dedicated implementation or verification|
|430|Office.|Gap|No dedicated implementation or verification|
|431|Events.|Gap|No dedicated implementation or verification|
|432|Other.|Partial|See section evidence and limits|
|434|Features:|Scope|See related rows|
|436|Create group.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|437|Edit group.|Partial|See section evidence and limits|
|438|Group description.|Partial|See section evidence and limits|
|439|Group avatar or icon.|Code present|Not independently exercised|
|440|Invite members.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|441|Accept or reject invitations.|Partial|See section evidence and limits|
|442|Add existing users through an authorized invitation flow.|Partial|See section evidence and limits|
|443|View group members.|Partial|See section evidence and limits|
|444|View individual balances.|Partial|See section evidence and limits|
|445|Leave group.|Code present|Not independently exercised|
|446|Remove members.|Scoped pass|ApplicationTest and History|
|447|Archive group.|Scoped pass|ApplicationTest|
|448|Group expense history.|Partial|See section evidence and limits|
|449|Group analytics.|Partial|See section evidence and limits|
|450|Group settlement history.|Partial|See section evidence and limits|
|452|Roles:|Scope|See related rows|
|454|Group owner.|Partial|See section evidence and limits|
|455|Group admin.|Scoped pass|ApplicationTest and History|
|456|Group member.|Partial|See section evidence and limits|
|458|Enforce permissions on the backend.|Partial|See section evidence and limits|
|460|Prevent unauthorized group access.|Partial|See section evidence and limits|
|462|Prevent removing or leaving members with unresolved financial obligations unless an explicitly supported resolution process exists.|Partial|See section evidence and limits|
|464|Do not allow group deletion to destroy financial history.|Partial|See section evidence and limits|
|466|Use archival rather than destructive deletion for groups with financial records.|Partial|See section evidence and limits|

## 9. Expense management

Source files · Ledger, main.tsx

Coverage · smoke, reliability

Limitations · JPEG only. Description via notes. Server-paged expense history

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|472|Implement complete expense management.|Partial|See section evidence and limits|
|474|Expense fields:|Scope|See related rows|
|476|Expense title.|Partial|See section evidence and limits|
|477|Description.|Partial|See section evidence and limits|
|478|Total amount.|Partial|See section evidence and limits|
|479|Currency.|Partial|See section evidence and limits|
|480|Category.|Partial|See section evidence and limits|
|481|Expense date.|Partial|See section evidence and limits|
|482|Group.|Partial|See section evidence and limits|
|483|Paid by.|Partial|See section evidence and limits|
|484|Participants.|Partial|See section evidence and limits|
|485|Split method.|Partial|See section evidence and limits|
|486|Individual split amounts.|Partial|See section evidence and limits|
|487|Optional notes.|Partial|See section evidence and limits|
|488|Optional receipt attachment.|Partial|See section evidence and limits|
|490|Expense categories:|Scope|See related rows|
|492|Food and dining.|Partial|See section evidence and limits|
|493|Groceries.|Partial|See section evidence and limits|
|494|Travel.|Partial|See section evidence and limits|
|495|Transportation.|Partial|See section evidence and limits|
|496|Rent.|Partial|See section evidence and limits|
|497|Utilities.|Partial|See section evidence and limits|
|498|Shopping.|Partial|See section evidence and limits|
|499|Entertainment.|Partial|See section evidence and limits|
|500|Healthcare.|Partial|See section evidence and limits|
|501|Education.|Partial|See section evidence and limits|
|502|Other.|Partial|See section evidence and limits|
|504|Features:|Scope|See related rows|
|506|Add expense.|Partial|See section evidence and limits|
|507|Edit expense.|Partial|See section evidence and limits|
|508|Reverse or delete expense safely.|Partial|See section evidence and limits|
|509|View expense details.|Partial|See section evidence and limits|
|510|Search expenses.|Scoped pass|ApplicationTest filters rail, Travel and date bounds|
|511|Filter expenses.|Partial|See section evidence and limits|
|512|Sort expenses.|Partial|Largest accepted. Single match does not prove ordering|
|513|Pagination.|Scoped pass|ApplicationTest and History|
|514|Receipt preview.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|515|Expense history.|Partial|See section evidence and limits|
|516|Expense modification history.|Partial|See section evidence and limits|
|518|Support expenses paid by one member and, where practical, multiple payers.|Partial|See section evidence and limits|
|520|Validate that the total paid amount equals the total expense amount.|Partial|See section evidence and limits|
|522|Ensure only authorized group members can participate in expenses.|Partial|See section evidence and limits|
|524|Provide a live split preview before submission.|Partial|See section evidence and limits|

## 10. Expense splitting engine

Source files · Money, Ledger

Coverage · MoneyTest, InvariantsTest, reliability

Limitations · Two-decimal currencies only

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|530|Implement a dedicated, reusable Java expense splitting engine.|Implemented|Related cases exercised, see coverage above|
|532|Support the following methods:|Scope|See related rows|
|534|Equal split|Scope|See related rows|
|536|Divide an expense equally among selected participants.|Implemented|Related cases exercised, see coverage above|
|538|Example:|Scope|See related rows|
|540|₹1,200 shared by three people.|Implemented|Related cases exercised, see coverage above|
|542|Each person owes ₹400.|Implemented|Related cases exercised, see coverage above|
|544|Exact amount split|Scope|See related rows|
|546|Allow the user to specify the amount owed by each participant.|Implemented|Related cases exercised, see coverage above|
|548|Example:|Scope|See related rows|
|550|Person A: ₹500.|Implemented|Related cases exercised, see coverage above|
|551|Person B: ₹400.|Implemented|Related cases exercised, see coverage above|
|552|Person C: ₹300.|Implemented|Related cases exercised, see coverage above|
|554|Total: ₹1,200.|Implemented|Related cases exercised, see coverage above|
|556|Percentage split|Scope|See related rows|
|558|Allow percentages to determine individual contributions.|Implemented|Related cases exercised, see coverage above|
|560|Example:|Scope|See related rows|
|562|Person A: 50%.|Implemented|Related cases exercised, see coverage above|
|563|Person B: 30%.|Implemented|Related cases exercised, see coverage above|
|564|Person C: 20%.|Implemented|Related cases exercised, see coverage above|
|566|Validate that percentages sum to 100%.|Implemented|Related cases exercised, see coverage above|
|568|Shares-based split|Scope|See related rows|
|570|Allow participants to have different weights.|Implemented|Related cases exercised, see coverage above|
|572|Example:|Scope|See related rows|
|574|Person A: 2 shares.|Implemented|Related cases exercised, see coverage above|
|575|Person B: 1 share.|Implemented|Related cases exercised, see coverage above|
|576|Person C: 1 share.|Implemented|Related cases exercised, see coverage above|
|578|Financial rounding|Scope|See related rows|
|580|Never use `float` or `double` for financial calculations.|Implemented|Related cases exercised, see coverage above|
|582|Use Java `BigDecimal` and integer minor units where appropriate.|Implemented|Related cases exercised, see coverage above|
|584|Use currency-aware precision.|Implemented|Related cases exercised, see coverage above|
|586|Implement a deterministic remainder allocation algorithm so that the sum of all participant shares always equals the original expense amount.|Implemented|Related cases exercised, see coverage above|
|588|Example:|Scope|See related rows|
|590|₹100 divided among three people:|Scope|See related rows|
|592|₹33.34.|Implemented|Related cases exercised, see coverage above|
|593|₹33.33.|Implemented|Related cases exercised, see coverage above|
|594|₹33.33.|Implemented|Related cases exercised, see coverage above|
|596|Total must remain exactly ₹100.|Implemented|Related cases exercised, see coverage above|
|598|Document the rounding policy and deterministic tie-breaking rules.|Implemented|Related cases exercised, see coverage above|
|600|Validate:|Scope|See related rows|
|602|Positive expense amounts.|Implemented|Related cases exercised, see coverage above|
|603|Valid currency.|Implemented|Related cases exercised, see coverage above|
|604|Valid participants.|Implemented|Related cases exercised, see coverage above|
|605|No duplicate participants.|Implemented|Related cases exercised, see coverage above|
|606|Correct split totals.|Implemented|Related cases exercised, see coverage above|
|607|Correct percentages.|Implemented|Related cases exercised, see coverage above|
|608|Valid share weights.|Implemented|Related cases exercised, see coverage above|
|609|Maximum supported amount.|Implemented|Related cases exercised, see coverage above|
|610|Appropriate decimal precision.|Implemented|Related cases exercised, see coverage above|
|612|Use the Strategy design pattern for split methods where appropriate.|Implemented|Related cases exercised, see coverage above|
|614|Write comprehensive unit tests for every split method.|Implemented|Related cases exercised, see coverage above|

## 11. Financial ledger and balance engine

Source files · Ledger, Money, V2, V5

Coverage · smoke, reliability, InfrastructureTest

Limitations · Full-history reconciliation at read time

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|620|Build a reliable financial ledger as a core differentiator.|Implemented|Related cases exercised, see coverage above|
|622|The ledger must be the authoritative source of financial obligations.|Implemented|Related cases exercised, see coverage above|
|624|Use immutable financial entries where practical.|Implemented|Related cases exercised, see coverage above|
|626|Every expense must create balanced ledger entries.|Implemented|Related cases exercised, see coverage above|
|628|Every confirmed settlement must create corresponding balanced ledger entries.|Implemented|Related cases exercised, see coverage above|
|630|Corrections must be represented using reversal and replacement entries rather than silently rewriting historical financial records.|Implemented|Related cases exercised, see coverage above|
|632|Calculate each user's net balance using:|Scope|See related rows|
|634|Net balance = Amount paid − Amount owed + Settlement payments sent − Settlement payments received.|Implemented|Related cases exercised, see coverage above|
|636|Interpretation:|Scope|See related rows|
|638|Positive balance: User is owed money.|Implemented|Related cases exercised, see coverage above|
|639|Negative balance: User owes money.|Implemented|Related cases exercised, see coverage above|
|640|Zero balance: User is settled.|Implemented|Related cases exercised, see coverage above|
|642|For each group and currency, enforce the invariant that the sum of all net balances is zero.|Implemented|Related cases exercised, see coverage above|
|644|Prevent:|Scope|See related rows|
|646|Incorrect balance updates.|Implemented|Related cases exercised, see coverage above|
|647|Duplicate financial entries.|Implemented|Related cases exercised, see coverage above|
|648|Partial financial writes.|Implemented|Related cases exercised, see coverage above|
|649|Unauthorized settlement.|Implemented|Related cases exercised, see coverage above|
|650|Double settlement.|Implemented|Related cases exercised, see coverage above|
|651|Floating-point precision errors.|Implemented|Related cases exercised, see coverage above|
|652|Inconsistent financial history.|Implemented|Related cases exercised, see coverage above|
|654|Use database transactions for financial operations.|Implemented|Related cases exercised, see coverage above|
|656|Any failure during expense creation must roll back all related writes.|Implemented|Related cases exercised, see coverage above|
|658|If cached or materialized balances are used, they must be derived from the authoritative ledger and support reconciliation.|Implemented|Related cases exercised, see coverage above|
|660|Implement a reconciliation service that can detect discrepancies between ledger-derived balances and stored balance projections.|Implemented|Related cases exercised, see coverage above|

## 12. Intelligent debt optimization engine

Source files · Optimizer, Money

Coverage · InvariantsTest, MoneyTest

Limitations · Cooperative deadline. No hard wall-time guarantee

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|666|This must be the main technical highlight of SplitSmart.|Implemented|Related cases exercised, see coverage above|
|668|Build a dedicated Java debt optimization engine using:|Scope|See related rows|
|670|Net balance calculation.|Implemented|Related cases exercised, see coverage above|
|671|Greedy algorithms.|Implemented|Related cases exercised, see coverage above|
|672|Priority queues.|Implemented|Related cases exercised, see coverage above|
|673|Graph concepts.|Implemented|Related cases exercised, see coverage above|
|674|Deterministic settlement ordering.|Implemented|Related cases exercised, see coverage above|
|676|Basic algorithm|Scope|See related rows|
|678|1. Calculate the net balance of every group member.|Implemented|Related cases exercised, see coverage above|
|679|2. Separate members into creditors and debtors.|Implemented|Related cases exercised, see coverage above|
|680|3. Store creditors in a max heap based on the amount they should receive.|Implemented|Related cases exercised, see coverage above|
|681|4. Store debtors in a max heap based on the amount they owe.|Implemented|Related cases exercised, see coverage above|
|682|5. Match the largest debtor with the largest creditor.|Implemented|Related cases exercised, see coverage above|
|683|6. Transfer the smaller of the two outstanding amounts.|Implemented|Related cases exercised, see coverage above|
|684|7. Update their remaining balances.|Implemented|Related cases exercised, see coverage above|
|685|8. Reinsert members with remaining nonzero balances.|Implemented|Related cases exercised, see coverage above|
|686|9. Continue until all balances are settled.|Implemented|Related cases exercised, see coverage above|
|688|Example:|Scope|See related rows|
|690|A owes B ₹500.|Implemented|Related cases exercised, see coverage above|
|691|B owes C ₹500.|Implemented|Related cases exercised, see coverage above|
|692|A owes C ₹200.|Implemented|Related cases exercised, see coverage above|
|694|Before optimization: Three transactions.|Implemented|Related cases exercised, see coverage above|
|696|After optimization: A pays C ₹700.|Implemented|Related cases exercised, see coverage above|
|698|B does not need to make or receive any payment.|Implemented|Related cases exercised, see coverage above|
|700|Algorithm requirements|Scope|See related rows|
|702|Preserve every participant's net financial position.|Implemented|Related cases exercised, see coverage above|
|703|Never create or destroy money.|Implemented|Related cases exercised, see coverage above|
|704|Never generate negative or zero-value settlement recommendations.|Implemented|Related cases exercised, see coverage above|
|705|Support disconnected debt relationships within the permitted group scope.|Implemented|Related cases exercised, see coverage above|
|706|Handle users with zero balances.|Implemented|Related cases exercised, see coverage above|
|707|Handle large groups.|Implemented|Related cases exercised, see coverage above|
|708|Use deterministic ordering when amounts are equal.|Implemented|Related cases exercised, see coverage above|
|709|Avoid self-transactions.|Implemented|Related cases exercised, see coverage above|
|710|Avoid cross-currency settlements.|Implemented|Related cases exercised, see coverage above|
|711|Return an empty result for fully settled groups.|Implemented|Related cases exercised, see coverage above|
|713|Complexity|Scope|See related rows|
|715|Document:|Scope|See related rows|
|717|Time complexity of the greedy priority-queue implementation.|Implemented|Related cases exercised, see coverage above|
|718|Space complexity.|Implemented|Related cases exercised, see coverage above|
|719|Maximum number of generated transactions.|Implemented|Related cases exercised, see coverage above|
|720|Comparison with naive pairwise settlement.|Implemented|Related cases exercised, see coverage above|
|721|Limitations of greedy debt simplification.|Implemented|Related cases exercised, see coverage above|
|723|Do not incorrectly claim that greedy always produces the mathematically minimum possible number of transactions.|Implemented|Related cases exercised, see coverage above|
|725|Explain that the general minimum-transaction settlement problem is computationally difficult.|Implemented|Related cases exercised, see coverage above|
|727|Advanced exact optimization|Scope|See related rows|
|729|For small groups, implement an optional bounded exact optimization mode using backtracking, pruning and memoization where appropriate.|Implemented|Related cases exercised, see coverage above|
|731|Requirements:|Scope|See related rows|
|733|Use a configurable participant threshold.|Implemented|Related cases exercised, see coverage above|
|734|Apply a strict execution-time budget.|Implemented|Related cases exercised, see coverage above|
|735|Fall back to greedy when the exact solver exceeds its limits.|Implemented|Related cases exercised, see coverage above|
|736|Clearly identify whether the result is exact or heuristic.|Implemented|Related cases exercised, see coverage above|
|737|Do not label a result globally optimal unless the solver has actually established optimality.|Implemented|Related cases exercised, see coverage above|
|739|Provide two modes:|Scope|See related rows|
|741|Fast Settlement — greedy priority queue.|Implemented|Related cases exercised, see coverage above|
|742|Exact Settlement — bounded exact solver for small groups.|Implemented|Related cases exercised, see coverage above|
|744|Keep the exact solver isolated from the normal request path when necessary.|Implemented|Related cases exercised, see coverage above|
|746|Optimization metrics|Scope|See related rows|
|748|Return:|Scope|See related rows|
|750|Baseline transaction count.|Implemented|Related cases exercised, see coverage above|
|751|Optimized transaction count.|Implemented|Related cases exercised, see coverage above|
|752|Transactions saved.|Implemented|Related cases exercised, see coverage above|
|753|Percentage reduction.|Implemented|Related cases exercised, see coverage above|
|754|Baseline transfer volume.|Implemented|Related cases exercised, see coverage above|
|755|Optimized transfer volume.|Implemented|Related cases exercised, see coverage above|
|756|Algorithm used.|Implemented|Related cases exercised, see coverage above|
|757|Execution time.|Implemented|Related cases exercised, see coverage above|
|758|Whether optimality was established.|Implemented|Related cases exercised, see coverage above|
|759|Ledger revision used to generate the plan.|Implemented|Related cases exercised, see coverage above|
|761|Define the baseline clearly as a valid unoptimized settlement representation derived from outstanding obligations.|Implemented|Related cases exercised, see coverage above|
|763|Prevent stale recommendations from being accepted after relevant financial data changes.|Implemented|Related cases exercised, see coverage above|

## 13. Interactive debt visualization

Source files · Graph.tsx, main.tsx

Coverage · Graph.test, smoke

Limitations · Scrollable map. No dedicated graph layout engine or full keyboard audit

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|769|Create a dedicated Smart Settlement page.|Partial|See section evidence and limits|
|771|Display two views:|Scope|See related rows|
|773|Before optimization|Scope|See related rows|
|775|Show original outstanding obligations using a directed graph.|Partial|See section evidence and limits|
|777|Each node represents a group member.|Partial|See section evidence and limits|
|779|Each edge represents an amount owed.|Partial|See section evidence and limits|
|781|After optimization|Scope|See related rows|
|783|Show simplified recommended transactions.|Partial|See section evidence and limits|
|785|Use React Flow or another suitable lightweight graph visualization library.|Partial|See section evidence and limits|
|787|Features:|Scope|See related rows|
|789|Directional arrows.|Partial|See section evidence and limits|
|790|Amount labels.|Partial|See section evidence and limits|
|791|Member avatars or initials.|Partial|See section evidence and limits|
|792|Creditor and debtor colors.|Partial|See section evidence and limits|
|793|Zoom.|Partial|See section evidence and limits|
|794|Pan.|Partial|See section evidence and limits|
|795|Fit-to-screen.|Partial|See section evidence and limits|
|796|Fullscreen.|Partial|See section evidence and limits|
|797|Clickable nodes.|Partial|See section evidence and limits|
|798|Transaction details.|Partial|See section evidence and limits|
|799|Graph legend.|Partial|See section evidence and limits|
|800|Graph and table view toggle.|Partial|See section evidence and limits|
|801|Accessible text alternative.|Partial|See section evidence and limits|
|803|Include a comparison panel showing:|Scope|See related rows|
|805|Before transaction count.|Partial|See section evidence and limits|
|806|After transaction count.|Partial|See section evidence and limits|
|807|Percentage reduction.|Partial|See section evidence and limits|
|808|Amount saved from unnecessary transfer volume, if applicable.|Partial|See section evidence and limits|
|809|Algorithm execution time.|Partial|See section evidence and limits|
|810|Algorithm type.|Partial|See section evidence and limits|
|812|Clearly distinguish transaction reduction from actual monetary savings.|Partial|See section evidence and limits|
|814|Do not suggest that reducing transaction volume automatically saves users money.|Partial|See section evidence and limits|
|816|Provide an explanation of how each recommendation was calculated.|Partial|See section evidence and limits|
|818|Allow users to initiate a settlement request directly from a recommendation.|Partial|See section evidence and limits|
|820|Do not automatically mark recommendations as completed payments.|Partial|See section evidence and limits|

## 14. Settlement management

Source files · Ledger, V2, main.tsx

Coverage · reliability, smoke

Limitations · Reference shares notes. Payment recorded externally

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|826|Implement a reliable settlement workflow.|Implemented|Related cases exercised, see coverage above|
|828|Features:|Scope|See related rows|
|830|Create settlement request.|Implemented|Related cases exercised, see coverage above|
|831|Record payment method.|Implemented|Related cases exercised, see coverage above|
|832|Add optional transaction reference.|Implemented|Related cases exercised, see coverage above|
|833|Add settlement notes.|Implemented|Related cases exercised, see coverage above|
|834|Confirm receipt.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|835|Reject settlement.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|836|Cancel pending settlement.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|837|View settlement history.|Implemented|Related cases exercised, see coverage above|
|838|Filter by status.|Implemented|Related cases exercised, see coverage above|
|839|View outstanding balances.|Implemented|Related cases exercised, see coverage above|
|841|Settlement statuses:|Scope|See related rows|
|843|Pending.|Implemented|Related cases exercised, see coverage above|
|844|Confirmed.|Implemented|Related cases exercised, see coverage above|
|845|Rejected.|Implemented|Related cases exercised, see coverage above|
|846|Cancelled.|Implemented|Related cases exercised, see coverage above|
|848|Define valid state transitions.|Implemented|Related cases exercised, see coverage above|
|850|Only confirmed settlements should affect the financial ledger.|Implemented|Related cases exercised, see coverage above|
|852|Require authorization for both initiating and confirming settlements.|Implemented|Related cases exercised, see coverage above|
|854|Validate that the settlement is consistent with the current outstanding financial position and permitted settlement policy.|Implemented|Related cases exercised, see coverage above|
|856|Prevent accidental duplicate submissions.|Implemented|Related cases exercised, see coverage above|
|858|Use idempotency keys for financial write operations.|Implemented|Related cases exercised, see coverage above|
|860|Use optimistic or pessimistic locking where justified to prevent concurrent settlement conflicts.|Implemented|Related cases exercised, see coverage above|
|862|Payment methods may include:|Scope|See related rows|
|864|Cash.|Implemented|Related cases exercised, see coverage above|
|865|UPI.|Implemented|Related cases exercised, see coverage above|
|866|Bank transfer.|Implemented|Related cases exercised, see coverage above|
|867|Other.|Implemented|Related cases exercised, see coverage above|
|869|This application records externally completed payments.|Implemented|Related cases exercised, see coverage above|
|871|Do not claim that real money has been transferred through SplitSmart.|Implemented|Related cases exercised, see coverage above|
|873|Do not integrate a live payment gateway or store banking credentials.|Implemented|Related cases exercised, see coverage above|

## 15. Personal expense tracking

Source files · Personal, V3, V5, main.tsx

Coverage · smoke, reliability

Limitations · INR only. Owner-managed categories. Paged private history

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|879|Allow users to record private personal expenses separately from shared group expenses.|Partial|See section evidence and limits|
|881|Features:|Scope|See related rows|
|883|Personal expense creation.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|884|Category management.|Scoped pass|ApplicationTest|
|885|Monthly spending summary.|Partial|See section evidence and limits|
|886|Expense search.|Code present|Not independently exercised|
|887|Date filters.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|888|Category breakdown.|Partial|See section evidence and limits|
|889|Monthly budget.|Partial|See section evidence and limits|
|890|Budget progress.|Partial|See section evidence and limits|
|891|Budget threshold alerts.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|893|Personal expenses must not affect shared group balances.|Partial|See section evidence and limits|
|895|Clearly separate personal spending from shared financial obligations.|Partial|See section evidence and limits|
|897|Avoid double-counting when calculating combined spending summaries.|Partial|See section evidence and limits|

## 16. Analytics and reporting

Source files · Reports, report.ts, main.tsx

Coverage · report.test, smoke

Limitations · Several aggregates computed in browser. Printing not exercised

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|903|Create a professional Analytics page.|Partial|See section evidence and limits|
|905|Include:|Scope|See related rows|
|907|Monthly spending trends.|Partial|See section evidence and limits|
|908|Category-wise spending.|Partial|See section evidence and limits|
|909|Group-wise spending.|Partial|See section evidence and limits|
|910|Personal versus shared spending.|Partial|See section evidence and limits|
|911|Amount paid versus amount owed.|Partial|See section evidence and limits|
|912|Settlement history trends.|Partial|See section evidence and limits|
|913|Budget utilization.|Partial|See section evidence and limits|
|914|Highest spending category.|Partial|See section evidence and limits|
|915|Average daily spending.|Partial|See section evidence and limits|
|916|Month-over-month comparisons.|Partial|See section evidence and limits|
|918|Support:|Scope|See related rows|
|920|Custom date range.|Partial|See section evidence and limits|
|921|Last 7 days.|Partial|See section evidence and limits|
|922|Last 30 days.|Partial|See section evidence and limits|
|923|Current month.|Partial|See section evidence and limits|
|924|Previous month.|Partial|See section evidence and limits|
|925|Current year.|Partial|See section evidence and limits|
|926|Group filter.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|927|Category filter.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|928|Currency filter.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|930|Provide CSV export for:|Scope|See related rows|
|932|Expenses.|Partial|See section evidence and limits|
|933|Settlement history.|Partial|See section evidence and limits|
|934|Group balances.|Partial|See section evidence and limits|
|935|Monthly reports.|Partial|See section evidence and limits|
|937|Provide a printable financial summary.|Code present|Not independently exercised|
|939|Prevent spreadsheet formula injection in exported CSV values.|Partial|See section evidence and limits|
|941|Use actual database aggregations and efficient queries.|Partial|See section evidence and limits|
|943|Never aggregate different currencies as though they were the same currency.|Partial|See section evidence and limits|
|945|Use INR as the default currency while supporting a properly defined currency-aware data model.|Partial|See section evidence and limits|
|947|Do not introduce fake currency conversion rates.|Partial|See section evidence and limits|

## 17. Notifications and activity feed

Source files · Groups, Personal, main.tsx

Coverage · reliability

Limitations · No individual destination links. Server-paged inbox

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|953|Implement an in-app notification system.|Partial|See section evidence and limits|
|955|Notify users when:|Scope|See related rows|
|957|They receive a group invitation.|Partial|See section evidence and limits|
|958|An expense involving them is created.|Partial|See section evidence and limits|
|959|A relevant expense is modified or reversed.|Partial|See section evidence and limits|
|960|A settlement request is received.|Partial|See section evidence and limits|
|961|A settlement is confirmed or rejected.|Partial|See section evidence and limits|
|962|A budget threshold is reached.|Partial|See section evidence and limits|
|964|Features:|Scope|See related rows|
|966|Notification center.|Partial|See section evidence and limits|
|967|Unread notification count.|Partial|See section evidence and limits|
|968|Mark as read.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|969|Mark all as read.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|970|Notification preferences.|Code present|Not independently exercised|
|971|Pagination.|Scoped pass|ApplicationTest and History|
|972|Relevant navigation links.|Gap|No dedicated implementation or verification|
|974|Create a separate chronological activity feed for important group events.|Partial|See section evidence and limits|
|976|Generate notifications reliably after successful financial transactions.|Partial|See section evidence and limits|
|978|Consider a lightweight transactional outbox for durable notification creation and retry handling.|Partial|See section evidence and limits|
|980|Do not introduce a message broker unnecessarily.|Partial|See section evidence and limits|

## 18. Database design

Source files · V1–V6, Personal

Coverage · Flyway startup, InfrastructureTest

Limitations · Several entities represented as JSONB or shared tables

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|986|Design a normalized PostgreSQL relational database.|Partial|See section evidence and limits|
|988|Include appropriate tables for:|Scope|See related rows|
|990|Users.|Partial|See section evidence and limits|
|991|User preferences.|Partial|See section evidence and limits|
|992|Refresh tokens.|Partial|See section evidence and limits|
|993|Password reset tokens.|Partial|See section evidence and limits|
|994|Groups.|Partial|See section evidence and limits|
|995|Group members.|Partial|See section evidence and limits|
|996|Group invitations.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|997|Expenses.|Partial|See section evidence and limits|
|998|Expense payers.|Partial|See section evidence and limits|
|999|Expense splits.|Partial|See section evidence and limits|
|1000|Expense categories.|Partial|See section evidence and limits|
|1001|Expense revisions.|Partial|See section evidence and limits|
|1002|Financial ledger transactions.|Partial|See section evidence and limits|
|1003|Financial ledger entries.|Partial|See section evidence and limits|
|1004|Settlements.|Partial|See section evidence and limits|
|1005|Personal expenses.|Partial|See section evidence and limits|
|1006|Budgets.|Partial|See section evidence and limits|
|1007|Notifications.|Partial|See section evidence and limits|
|1008|Activity records.|Partial|See section evidence and limits|
|1009|Audit logs.|Partial|See section evidence and limits|
|1010|Idempotency records.|Partial|See section evidence and limits|
|1011|Receipt metadata.|Partial|See section evidence and limits|
|1012|Notification outbox, if implemented.|Gap|No dedicated implementation or verification|
|1014|Use:|Scope|See related rows|
|1016|Primary keys.|Partial|See section evidence and limits|
|1017|Foreign keys.|Partial|See section evidence and limits|
|1018|Unique constraints.|Partial|See section evidence and limits|
|1019|Check constraints.|Partial|See section evidence and limits|
|1020|Not-null constraints.|Partial|See section evidence and limits|
|1021|Appropriate decimal precision.|Partial|See section evidence and limits|
|1022|UTC timestamps.|Partial|See section evidence and limits|
|1023|Version columns for concurrent updates.|Partial|See section evidence and limits|
|1024|Composite indexes.|Partial|See section evidence and limits|
|1025|Carefully selected query indexes.|Partial|See section evidence and limits|
|1027|Create indexes based on actual query patterns.|Partial|See section evidence and limits|
|1029|Avoid unnecessary indexing.|Partial|See section evidence and limits|
|1031|Use Flyway migrations for all schema changes.|Partial|See section evidence and limits|
|1033|Do not rely on Hibernate automatic schema updates in production.|Partial|See section evidence and limits|
|1035|Create an ER diagram explaining all relationships.|Partial|See section evidence and limits|
|1037|Document:|Scope|See related rows|
|1039|One-to-one relationships.|Partial|See section evidence and limits|
|1040|One-to-many relationships.|Partial|See section evidence and limits|
|1041|Many-to-many relationships.|Partial|See section evidence and limits|
|1042|Normalization decisions.|Partial|See section evidence and limits|
|1043|Financial consistency constraints.|Partial|See section evidence and limits|
|1044|Indexing strategy.|Partial|See section evidence and limits|
|1045|Transaction isolation choices.|Partial|See section evidence and limits|
|1046|Deletion and archival policies.|Partial|See section evidence and limits|

## 19. REST API design

Source files · Auth, Groups, Ledger, Personal, Reports, docs/API.md

Coverage · smoke, reliability

Limitations · Composite routes. Entity returned for personal history. Partial DTOs and error schema

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1052|Create versioned REST APIs under `/api/v1`.|Partial|See section evidence and limits|
|1054|Include APIs for:|Scope|See related rows|
|1056|Authentication|Scope|See related rows|
|1058|Register.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1059|Login.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1060|Refresh token.|Partial|See section evidence and limits|
|1061|Logout.|Partial|See section evidence and limits|
|1062|Forgot password.|Scoped pass|ApplicationTest|
|1063|Reset password.|Scoped pass|ApplicationTest|
|1065|Users|Scope|See related rows|
|1067|Get current user.|Partial|See section evidence and limits|
|1068|Update profile.|Partial|See section evidence and limits|
|1069|Update preferences.|Partial|See section evidence and limits|
|1070|Change password.|Scoped pass|ApplicationTest|
|1072|Groups|Scope|See related rows|
|1074|Create group.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1075|List groups.|Partial|See section evidence and limits|
|1076|Get group details.|Partial|See section evidence and limits|
|1077|Update group.|Partial|See section evidence and limits|
|1078|Invite members.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1079|Accept invitations.|Partial|See section evidence and limits|
|1080|Manage members.|Partial|See section evidence and limits|
|1081|Archive group.|Scoped pass|ApplicationTest|
|1083|Expenses|Scope|See related rows|
|1085|Create expense.|Partial|See section evidence and limits|
|1086|List expenses.|Partial|See section evidence and limits|
|1087|Get expense details.|Partial|See section evidence and limits|
|1088|Update expense.|Partial|See section evidence and limits|
|1089|Reverse expense.|Partial|See section evidence and limits|
|1090|Preview expense split.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1092|Balances|Scope|See related rows|
|1094|Get personal balances.|Partial|See section evidence and limits|
|1095|Get group balances.|Partial|See section evidence and limits|
|1096|Get balance breakdown.|Partial|See section evidence and limits|
|1097|Get ledger history.|Partial|See section evidence and limits|
|1099|Optimization|Scope|See related rows|
|1101|Generate settlement plan.|Partial|See section evidence and limits|
|1102|Compare optimization modes.|Partial|See section evidence and limits|
|1103|Retrieve optimization explanation.|Partial|See section evidence and limits|
|1105|Settlements|Scope|See related rows|
|1107|Create settlement request.|Partial|See section evidence and limits|
|1108|Confirm settlement.|Partial|See section evidence and limits|
|1109|Reject settlement.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1110|Cancel settlement.|Partial|See section evidence and limits|
|1111|List settlements.|Partial|See section evidence and limits|
|1113|Analytics|Scope|See related rows|
|1115|Dashboard summary.|Partial|See section evidence and limits|
|1116|Spending trends.|Partial|See section evidence and limits|
|1117|Category breakdown.|Partial|See section evidence and limits|
|1118|Group spending.|Partial|See section evidence and limits|
|1119|Budget summary.|Partial|See section evidence and limits|
|1120|Export reports.|Partial|See section evidence and limits|
|1122|Notifications|Scope|See related rows|
|1124|List notifications.|Partial|See section evidence and limits|
|1125|Mark as read.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1126|Mark all as read.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1127|Update preferences.|Partial|See section evidence and limits|
|1129|Use correct HTTP methods and status codes.|Partial|See section evidence and limits|
|1131|Implement:|Scope|See related rows|
|1133|Request validation.|Partial|See section evidence and limits|
|1134|Response DTOs.|Code present|Not independently exercised|
|1135|Consistent error responses.|Partial|See section evidence and limits|
|1136|Pagination.|Partial|See section evidence and limits|
|1137|Sorting.|Partial|See section evidence and limits|
|1138|Filtering.|Partial|See section evidence and limits|
|1139|Request correlation IDs.|Partial|See section evidence and limits|
|1140|OpenAPI documentation.|Code present|Not independently exercised|
|1141|Example request and response payloads.|Partial|See section evidence and limits|
|1143|Do not expose database entities directly through REST APIs.|Partial|See section evidence and limits|

## 20. Idempotency and concurrency

Source files · Ledger, Personal, Groups

Coverage · smoke, reliability

Limitations · Keys retained for financial history. No expiry job

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1149|Demonstrate advanced backend engineering through reliable financial writes.|Implemented|Related cases exercised, see coverage above|
|1151|Idempotency|Scope|See related rows|
|1153|For expense creation and settlement operations:|Scope|See related rows|
|1155|Accept an idempotency key.|Implemented|Related cases exercised, see coverage above|
|1156|Scope the key to the authenticated user and operation.|Implemented|Related cases exercised, see coverage above|
|1157|Store the request fingerprint.|Implemented|Related cases exercised, see coverage above|
|1158|Store or reconstruct the successful response.|Implemented|Related cases exercised, see coverage above|
|1159|Return the original result for identical repeated requests.|Implemented|Related cases exercised, see coverage above|
|1160|Reject reuse of the same key with a different request body.|Implemented|Related cases exercised, see coverage above|
|1161|Handle concurrent requests using database-enforced uniqueness.|Implemented|Related cases exercised, see coverage above|
|1162|Define a safe expiration and cleanup policy.|Implemented|Related cases exercised, see coverage above|
|1164|Concurrency|Scope|See related rows|
|1166|Handle scenarios such as:|Scope|See related rows|
|1168|Two users editing the same expense.|Implemented|Related cases exercised, see coverage above|
|1169|Two simultaneous settlement confirmations.|Implemented|Related cases exercised, see coverage above|
|1170|Duplicate expense submissions.|Implemented|Related cases exercised, see coverage above|
|1171|Concurrent group membership changes.|Implemented|Related cases exercised, see coverage above|
|1172|Stale settlement recommendations.|Implemented|Related cases exercised, see coverage above|
|1173|Multiple financial operations on the same group.|Implemented|Related cases exercised, see coverage above|
|1175|Use:|Scope|See related rows|
|1177|Database transactions.|Implemented|Related cases exercised, see coverage above|
|1178|Optimistic locking with version fields.|Implemented|Related cases exercised, see coverage above|
|1179|Selective pessimistic locking where necessary.|Implemented|Related cases exercised, see coverage above|
|1180|Consistent lock ordering.|Implemented|Related cases exercised, see coverage above|
|1181|Appropriate transaction isolation.|Implemented|Related cases exercised, see coverage above|
|1182|Bounded retries for safe transient failures.|Implemented|Related cases exercised, see coverage above|
|1184|Return meaningful conflict responses rather than silently overwriting data.|Implemented|Related cases exercised, see coverage above|
|1186|Document why each concurrency control mechanism is used.|Implemented|Related cases exercised, see coverage above|

## 21. Redis caching and performance

Source files · Reports, Throttle

Coverage · reliability

Limitations · Group cache tested. Bulk report reads. Reconciliation still reads full ledger

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1192|Use Redis only where it provides measurable value.|Partial|See section evidence and limits|
|1194|Possible cache targets:|Scope|See related rows|
|1196|Dashboard summaries.|Partial|See section evidence and limits|
|1197|Group analytics.|Partial|See section evidence and limits|
|1198|Frequently accessed read-only summaries.|Partial|See section evidence and limits|
|1199|Rate-limiting counters.|Partial|See section evidence and limits|
|1201|Requirements:|Scope|See related rows|
|1203|Meaningful cache keys.|Partial|See section evidence and limits|
|1204|User and group isolation.|Partial|See section evidence and limits|
|1205|Configurable TTL.|Partial|See section evidence and limits|
|1206|Cache invalidation after committed writes.|Partial|See section evidence and limits|
|1207|Avoid stale financial information.|Partial|See section evidence and limits|
|1208|Cache-aside pattern where appropriate.|Partial|See section evidence and limits|
|1209|Graceful degradation when optional Redis caching is unavailable.|Partial|See section evidence and limits|
|1211|PostgreSQL must remain the authoritative financial source.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1213|Never rely on Redis alone for financial correctness.|Partial|See section evidence and limits|
|1215|Prevent unauthorized data exposure through incorrectly scoped cache keys.|Partial|See section evidence and limits|
|1217|Document cache hits, misses, invalidation and failure behavior.|Partial|See section evidence and limits|
|1219|Optimize database performance using:|Scope|See related rows|
|1221|Pagination.|Partial|See section evidence and limits|
|1222|DTO projections.|Partial|See section evidence and limits|
|1223|Appropriate fetch strategies.|Partial|See section evidence and limits|
|1224|Avoidance of N+1 queries.|Partial|See section evidence and limits|
|1225|Efficient aggregations.|Partial|See section evidence and limits|
|1226|Query execution-plan analysis.|Scoped pass|reliability.mjs, four plans|
|1227|Connection pooling.|Partial|See section evidence and limits|

## 22. Security requirements

Source files · App, RequestContext, Auth, Ledger, Throttle

Coverage · SessionTest, reliability, audit.ps1

Limitations · Dated scans only. No independent security assessment

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1233|Follow relevant OWASP security principles.|Partial|See section evidence and limits|
|1235|Protect against:|Scope|See related rows|
|1237|SQL injection.|Partial|See section evidence and limits|
|1238|Cross-site scripting.|Partial|See section evidence and limits|
|1239|CSRF.|Partial|See section evidence and limits|
|1240|Broken access control.|Partial|See section evidence and limits|
|1241|IDOR.|Partial|See section evidence and limits|
|1242|JWT misuse.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1243|Brute-force attacks.|Partial|See section evidence and limits|
|1244|Mass assignment.|Partial|See section evidence and limits|
|1245|Malicious file uploads.|Partial|See section evidence and limits|
|1246|Sensitive information exposure.|Partial|See section evidence and limits|
|1247|Excessive request sizes.|Partial|See section evidence and limits|
|1248|Unauthorized financial operations.|Partial|See section evidence and limits|
|1250|Implement:|Scope|See related rows|
|1252|Spring Security filter chain.|Partial|See section evidence and limits|
|1253|Endpoint-level authorization.|Partial|See section evidence and limits|
|1254|Resource-level authorization.|Partial|See section evidence and limits|
|1255|Group membership verification.|Partial|See section evidence and limits|
|1256|Role-based access control.|Partial|See section evidence and limits|
|1257|Rate limiting.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1258|Secure password storage.|Partial|See section evidence and limits|
|1259|Restricted CORS configuration.|Partial|See section evidence and limits|
|1260|Secure response headers.|Partial|See section evidence and limits|
|1261|Request size limits.|Partial|See section evidence and limits|
|1262|Input validation.|Partial|See section evidence and limits|
|1263|Sanitized logging.|Partial|See section evidence and limits|
|1264|Environment-based secrets.|Partial|See section evidence and limits|
|1266|Receipt upload requirements:|Scope|See related rows|
|1268|Allow only supported image or PDF types.|Partial|See section evidence and limits|
|1269|Validate actual file content where practical.|Partial|See section evidence and limits|
|1270|Restrict file size.|Partial|See section evidence and limits|
|1271|Generate safe storage filenames.|Partial|See section evidence and limits|
|1272|Prevent path traversal.|Partial|See section evidence and limits|
|1273|Require authorization for receipt access.|Partial|See section evidence and limits|
|1274|Store files outside public executable paths.|Partial|See section evidence and limits|
|1275|Provide an optional object-storage abstraction for future deployment.|Partial|See section evidence and limits|
|1277|Do not expose passwords, JWTs, refresh tokens, database credentials or sensitive financial data in logs.|Partial|See section evidence and limits|
|1279|Create a lightweight threat model documenting important security risks and mitigations.|Partial|See section evidence and limits|

## 23. Audit logs and financial transparency

Source files · Groups, Ledger, RequestContext, V5

Coverage · smoke, reliability

Limitations · Best-effort security events with request UUID

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1285|Create append-only audit records for important operations.|Partial|See section evidence and limits|
|1287|Track:|Scope|See related rows|
|1289|Actor user ID.|Partial|See section evidence and limits|
|1290|Action.|Partial|See section evidence and limits|
|1291|Resource type.|Partial|See section evidence and limits|
|1292|Resource ID.|Partial|See section evidence and limits|
|1293|Timestamp.|Partial|See section evidence and limits|
|1294|Correlation ID.|Scoped pass|ApplicationTest|
|1295|Relevant previous and updated values.|Partial|See section evidence and limits|
|1296|Financial revision identifier.|Partial|See section evidence and limits|
|1298|Audit:|Scope|See related rows|
|1300|Expense creation.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1301|Expense modification.|Partial|See section evidence and limits|
|1302|Expense reversal.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1303|Settlement confirmation.|Partial|See section evidence and limits|
|1304|Settlement rejection.|Partial|See section evidence and limits|
|1305|Group role changes.|Partial|See section evidence and limits|
|1306|Membership changes.|Partial|See section evidence and limits|
|1307|Important account security events.|Partial|See section evidence and limits|
|1309|Redact sensitive values.|Partial|See section evidence and limits|
|1311|Provide authorized users with meaningful financial history.|Partial|See section evidence and limits|
|1313|Do not allow normal users to edit audit records.|Partial|See section evidence and limits|
|1315|Clearly distinguish the financial ledger, activity feed and security audit log.|Partial|See section evidence and limits|

## 24. Error handling and reliability

Source files · App, RequestContext, main.tsx

Coverage · Negative cases in reliability

Limitations · Not every error has structured details. No application-wide error boundary

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1321|Implement centralized exception handling using Spring `@RestControllerAdvice`.|Partial|See section evidence and limits|
|1323|Handle:|Scope|See related rows|
|1325|Invalid input.|Partial|See section evidence and limits|
|1326|Authentication failure.|Partial|See section evidence and limits|
|1327|Authorization failure.|Partial|See section evidence and limits|
|1328|Missing resources.|Partial|See section evidence and limits|
|1329|Duplicate records.|Partial|See section evidence and limits|
|1330|Invalid split totals.|Partial|See section evidence and limits|
|1331|Concurrent modification.|Partial|See section evidence and limits|
|1332|Invalid settlement transitions.|Partial|See section evidence and limits|
|1333|Database connection failures.|Partial|See section evidence and limits|
|1334|Cache connection failures.|Partial|See section evidence and limits|
|1335|File upload failures.|Partial|See section evidence and limits|
|1336|Unexpected server errors.|Partial|See section evidence and limits|
|1338|Return structured error responses containing:|Scope|See related rows|
|1340|Error code.|Partial|See section evidence and limits|
|1341|User-friendly message.|Partial|See section evidence and limits|
|1342|HTTP status.|Partial|See section evidence and limits|
|1343|Timestamp.|Partial|See section evidence and limits|
|1344|Request correlation ID.|Partial|See section evidence and limits|
|1345|Field validation errors where appropriate.|Gap|No dedicated implementation or verification|
|1347|Do not expose internal stack traces to users.|Partial|See section evidence and limits|
|1349|Frontend error handling must include:|Scope|See related rows|
|1351|Toast notifications.|Gap|No dedicated implementation or verification|
|1352|Inline validation messages.|Partial|See section evidence and limits|
|1353|Retry buttons.|Partial|See section evidence and limits|
|1354|Error boundaries.|Gap|No dedicated implementation or verification|
|1355|Friendly 404 page.|Gap|No dedicated implementation or verification|
|1356|Session expiration handling.|Partial|See section evidence and limits|
|1357|Network failure handling.|Partial|See section evidence and limits|
|1358|Duplicate submission prevention.|Partial|See section evidence and limits|
|1359|Disabled submit buttons during processing.|Partial|See section evidence and limits|

## 25. Accessibility and responsive design

Source files · style.css, Graph.tsx, main.tsx

Coverage · Edge viewport checks

Limitations · No screen reader or full keyboard and contrast review

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1365|Ensure the entire application supports:|Scope|See related rows|
|1367|Keyboard navigation.|Partial|See section evidence and limits|
|1368|Visible focus indicators.|Partial|See section evidence and limits|
|1369|Semantic HTML.|Partial|See section evidence and limits|
|1370|Accessible forms.|Partial|See section evidence and limits|
|1371|Screen-reader labels.|Partial|See section evidence and limits|
|1372|Sufficient color contrast.|Partial|No exhaustive signoff|
|1373|Accessible dialogs.|Partial|See section evidence and limits|
|1374|Accessible dropdowns.|Partial|See section evidence and limits|
|1375|Reduced-motion preferences.|Partial|See section evidence and limits|
|1376|Responsive charts.|Partial|See section evidence and limits|
|1377|Mobile-friendly tables.|Partial|See section evidence and limits|
|1378|Touch-friendly controls.|Partial|See section evidence and limits|
|1380|Do not rely on color alone to communicate financial status.|Partial|See section evidence and limits|
|1382|Include text labels and icons.|Partial|See section evidence and limits|
|1384|Test layouts at common mobile, tablet and desktop viewport sizes.|Partial|See section evidence and limits|

## 26. Testing strategy

Source files · backend/src/test, frontend/src/*.test.*, smoke, reliability

Coverage · Maven, Vitest and Edge

Limitations · React Testing Library with jsdom. JaCoCo excludes external processes

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1390|Implement comprehensive automated testing.|Partial|See section evidence and limits|
|1392|Unit tests|Scope|See related rows|
|1394|Cover:|Scope|See related rows|
|1396|Equal splitting.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1397|Exact amount splitting.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1398|Percentage splitting.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1399|Shares-based splitting.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1400|Financial rounding.|Partial|See section evidence and limits|
|1401|Net balance calculations.|Partial|See section evidence and limits|
|1402|Greedy debt optimization.|Partial|See section evidence and limits|
|1403|Exact debt optimization.|Partial|See section evidence and limits|
|1404|Settlement state transitions.|Partial|See section evidence and limits|
|1405|Validation logic.|Partial|See section evidence and limits|
|1406|Permission checks.|Partial|See section evidence and limits|
|1407|Idempotency behavior.|Partial|See section evidence and limits|
|1409|Algorithm edge cases|Scope|See related rows|
|1411|Test:|Scope|See related rows|
|1413|Empty group.|Partial|See section evidence and limits|
|1414|One member.|Partial|See section evidence and limits|
|1415|Two members.|Partial|See section evidence and limits|
|1416|All balances zero.|Partial|See section evidence and limits|
|1417|One creditor and multiple debtors.|Partial|See section evidence and limits|
|1418|Multiple creditors and one debtor.|Partial|See section evidence and limits|
|1419|Multiple creditors and debtors.|Partial|See section evidence and limits|
|1420|Circular debt.|Partial|See section evidence and limits|
|1421|Equal balances.|Partial|See section evidence and limits|
|1422|Fractional currency amounts.|Partial|See section evidence and limits|
|1423|Large supported amounts.|Partial|See section evidence and limits|
|1424|Large groups.|Partial|See section evidence and limits|
|1425|Invalid nonzero balance sum.|Partial|See section evidence and limits|
|1426|Multiple currencies.|Partial|See section evidence and limits|
|1427|Exact solver timeout.|Partial|See section evidence and limits|
|1428|Deterministic output.|Partial|See section evidence and limits|
|1430|Property-based testing|Scope|See related rows|
|1432|Use a suitable Java property-based testing library where practical.|Partial|See section evidence and limits|
|1434|Verify:|Scope|See related rows|
|1436|Total split amounts equal expense amount.|Partial|See section evidence and limits|
|1437|Ledger entries always balance.|Partial|See section evidence and limits|
|1438|Optimization preserves all net positions.|Partial|See section evidence and limits|
|1439|Generated transactions are positive.|Partial|See section evidence and limits|
|1440|No self-transactions exist.|Partial|See section evidence and limits|
|1441|Greedy settlement terminates.|Partial|See section evidence and limits|
|1442|Exact solver results match independently verified small cases.|Partial|See section evidence and limits|
|1444|Integration tests|Scope|See related rows|
|1446|Use Testcontainers with real PostgreSQL.|Partial|See section evidence and limits|
|1448|Test:|Scope|See related rows|
|1450|Database migrations.|Partial|See section evidence and limits|
|1451|Repository behavior.|Partial|See section evidence and limits|
|1452|Financial transaction rollback.|Partial|See section evidence and limits|
|1453|Unique constraints.|Partial|See section evidence and limits|
|1454|Concurrent financial writes.|Partial|See section evidence and limits|
|1455|Authentication.|Partial|See section evidence and limits|
|1456|Authorization.|Partial|See section evidence and limits|
|1457|Idempotency.|Partial|See section evidence and limits|
|1458|Expense creation.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1459|Expense reversal.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1460|Settlement confirmation.|Partial|See section evidence and limits|
|1461|Ledger reconciliation.|Partial|See section evidence and limits|
|1462|Redis caching where enabled.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1464|Frontend tests|Scope|See related rows|
|1466|Use:|Scope|See related rows|
|1468|Vitest.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1469|React Testing Library.|Scoped pass|Vitest component suite|
|1470|Playwright for important end-to-end workflows.|Partial|See section evidence and limits|
|1472|Test:|Scope|See related rows|
|1474|Registration and login.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1475|Group creation.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1476|Group invitations.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1477|Expense creation.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1478|Split preview.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1479|Expense editing.|Partial|See section evidence and limits|
|1480|Balance updates.|Partial|See section evidence and limits|
|1481|Debt optimization.|Partial|See section evidence and limits|
|1482|Settlement confirmation.|Partial|See section evidence and limits|
|1483|Analytics filters.|Partial|See section evidence and limits|
|1484|Mobile responsiveness.|Partial|See section evidence and limits|
|1485|Unauthorized access.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1486|Network failure handling.|Partial|See section evidence and limits|
|1488|Coverage|Scope|See related rows|
|1490|Aim for meaningful coverage of critical business logic.|Partial|See section evidence and limits|
|1492|Prioritize financial correctness and security over artificially increasing coverage percentages.|Partial|See section evidence and limits|
|1494|Report actual test counts and actual coverage.|Partial|See section evidence and limits|
|1496|Never claim tests passed unless they were executed successfully.|Partial|See section evidence and limits|

## 27. Performance benchmarking

Source files · MoneyTest, docs/BENCHMARKS.md

Coverage · Planner timing and volume measurements

Limitations · No production load test

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1502|Create a lightweight, reproducible benchmark for the debt optimization engine.|Implemented|Related cases exercised, see coverage above|
|1504|Evaluate different group sizes such as:|Scope|See related rows|
|1506|10 members.|Implemented|Related cases exercised, see coverage above|
|1507|50 members.|Implemented|Related cases exercised, see coverage above|
|1508|100 members.|Implemented|Related cases exercised, see coverage above|
|1509|500 members.|Implemented|Related cases exercised, see coverage above|
|1510|1,000 members.|Implemented|Related cases exercised, see coverage above|
|1512|Use deterministic synthetic financial data.|Implemented|Related cases exercised, see coverage above|
|1514|Measure:|Scope|See related rows|
|1516|Execution time.|Implemented|Related cases exercised, see coverage above|
|1517|Transaction count before optimization.|Implemented|Related cases exercised, see coverage above|
|1518|Transaction count after optimization.|Implemented|Related cases exercised, see coverage above|
|1519|Percentage reduction.|Implemented|Related cases exercised, see coverage above|
|1520|Transfer volume.|Implemented|Related cases exercised, see coverage above|
|1521|Exact versus greedy results for supported small groups.|Implemented|Related cases exercised, see coverage above|
|1523|Use JMH or an appropriate reproducible benchmark method.|Implemented|Related cases exercised, see coverage above|
|1525|Clearly document:|Scope|See related rows|
|1527|Hardware environment.|Implemented|Related cases exercised, see coverage above|
|1528|Dataset generation method.|Implemented|Related cases exercised, see coverage above|
|1529|Warm-up conditions.|Implemented|Related cases exercised, see coverage above|
|1530|Number of runs.|Implemented|Related cases exercised, see coverage above|
|1531|Median and percentile latency where appropriate.|Implemented|Related cases exercised, see coverage above|
|1532|Limitations.|Implemented|Related cases exercised, see coverage above|
|1534|Also benchmark selected backend endpoints using a lightweight load-testing approach.|Implemented|Related cases exercised, see coverage above|
|1536|Avoid overloading the development machine.|Implemented|Related cases exercised, see coverage above|
|1538|Do not invent benchmark results or resume metrics.|Implemented|Related cases exercised, see coverage above|

## 28. Observability

Source files · App, Ledger, application.properties

Coverage · Health polling, reconciliation

Limitations · No alerting system or complete metrics dashboard

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1544|Implement lightweight production-oriented observability.|Partial|See section evidence and limits|
|1546|Use Spring Boot Actuator and Micrometer where appropriate.|Partial|See section evidence and limits|
|1548|Expose authorized or appropriately restricted:|Scope|See related rows|
|1550|Application health.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1551|Database health.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1552|Redis health.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1553|Readiness.|Code present|Not independently exercised|
|1554|Liveness.|Code present|Not independently exercised|
|1555|HTTP request latency.|Partial|See section evidence and limits|
|1556|Request counts.|Partial|See section evidence and limits|
|1557|Error rates.|Partial|See section evidence and limits|
|1558|Debt optimization execution time.|Partial|See section evidence and limits|
|1559|Cache metrics.|Partial|See section evidence and limits|
|1560|Ledger reconciliation metrics.|Partial|See section evidence and limits|
|1562|Implement structured logging and request correlation IDs.|Partial|See section evidence and limits|
|1564|Do not expose sensitive Actuator endpoints publicly.|Partial|See section evidence and limits|
|1566|Make optional monitoring infrastructure disabled by default to conserve memory.|Partial|See section evidence and limits|
|1568|Document how an engineer would investigate:|Scope|See related rows|
|1570|Slow API responses.|Partial|See section evidence and limits|
|1571|Database connection failures.|Partial|See section evidence and limits|
|1572|Redis failures.|Partial|See section evidence and limits|
|1573|Unexpected balance discrepancies.|Partial|See section evidence and limits|
|1574|Increased error rates.|Partial|See section evidence and limits|

## 29. Docker and local deployment

Source files · compose*.yaml, Dockerfile.local, verify-compose.ps1

Coverage · Compose build and restart

Limitations · See release verification for both build paths

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1580|Create:|Scope|See related rows|
|1582|Backend Dockerfile.|Partial|See section evidence and limits|
|1583|Frontend Dockerfile.|Partial|See section evidence and limits|
|1584|Docker Compose configuration.|Partial|See section evidence and limits|
|1585|`.dockerignore`.|Partial|See section evidence and limits|
|1586|`.env.example`.|Partial|See section evidence and limits|
|1587|Health checks.|Partial|See section evidence and limits|
|1588|Persistent database volume.|Partial|See section evidence and limits|
|1589|Appropriate container networks.|Partial|See section evidence and limits|
|1590|Configurable ports.|Partial|See section evidence and limits|
|1592|Use multi-stage builds.|Partial|Local equivalents only|
|1594|Run containers as non-root users where practical.|Partial|See section evidence and limits|
|1596|Do not embed credentials in images.|Partial|See section evidence and limits|
|1598|Support development modes:|Scope|See related rows|
|1600|1. Native frontend and backend with PostgreSQL.|Partial|See section evidence and limits|
|1601|2. Native application with PostgreSQL and optional Redis containers.|Partial|See section evidence and limits|
|1602|3. Fully containerized application.|Partial|See section evidence and limits|
|1604|Ensure Docker Compose service dependencies and readiness are handled correctly.|Partial|See section evidence and limits|
|1606|Provide Windows PowerShell setup instructions.|Partial|See section evidence and limits|
|1608|Include:|Scope|See related rows|
|1610|Prerequisites.|Partial|See section evidence and limits|
|1611|Environment setup.|Partial|See section evidence and limits|
|1612|Database initialization.|Partial|See section evidence and limits|
|1613|Backend startup.|Partial|See section evidence and limits|
|1614|Frontend startup.|Partial|See section evidence and limits|
|1615|Test execution.|Partial|See section evidence and limits|
|1616|Demo data loading.|Partial|See section evidence and limits|
|1617|Shutdown.|Partial|See section evidence and limits|
|1618|Troubleshooting.|Partial|See section evidence and limits|
|1620|Avoid unnecessary services running continuously.|Partial|See section evidence and limits|

## 30. CI/CD pipeline

Source files · .github/workflows/check.yml

Coverage · Local equivalents

Limitations · Hosted workflow unexecuted

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1626|Create GitHub Actions workflows.|Configured|Local equivalents only|
|1628|Backend pipeline:|Scope|See related rows|
|1630|Checkout.|Configured|Hosted workflow not run|
|1631|Configure Java.|Configured|Hosted workflow not run|
|1632|Cache Maven dependencies.|Configured|Hosted workflow not run|
|1633|Compile.|Configured|Hosted workflow not run|
|1634|Run unit tests.|Configured|Hosted workflow not run|
|1635|Run integration tests.|Configured|Hosted workflow not run|
|1636|Generate coverage report.|Configured|Hosted workflow not run|
|1637|Build application.|Configured|Hosted workflow not run|
|1639|Frontend pipeline:|Scope|See related rows|
|1641|Configure Node.js.|Configured|Hosted workflow not run|
|1642|Install locked dependencies.|Configured|Hosted workflow not run|
|1643|Run linting.|Partial|Prettier, tsc and actionlint. No comprehensive lint job|
|1644|Run type checking.|Configured|Hosted workflow not run|
|1645|Run frontend tests.|Configured|Hosted workflow not run|
|1646|Build production assets.|Configured|Hosted workflow not run|
|1648|Additional verification:|Scope|See related rows|
|1650|Docker image builds.|Configured|Local equivalents only|
|1651|Secret scanning.|Configured|Hosted workflow not run|
|1652|Dependency vulnerability checks.|Configured|Hosted workflow not run|
|1653|Database migration verification.|Configured|Hosted workflow not run|
|1654|End-to-end smoke tests where practical.|Configured|Hosted workflow not run|
|1656|Include Linux CI and appropriate Windows compatibility verification.|Configured|Hosted workflow not run|
|1658|Use least-privilege workflow permissions.|Configured|Hosted workflow not run|
|1660|Do not automatically deploy or publish artifacts without authorization.|Configured|Hosted workflow not run|
|1662|Do not push to GitHub without explicit permission.|Configured|Hosted workflow not run|

## 31. Demo mode and sample data

Source files · verify.ps1, smoke, reliability

Coverage · Synthetic seed

Limitations · Headed demo untested

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1668|Provide a professional demonstration environment.|Partial|See section evidence and limits|
|1670|Create realistic synthetic demo users and groups.|Partial|See section evidence and limits|
|1672|Example groups:|Scope|See related rows|
|1674|Goa Trip.|Partial|See section evidence and limits|
|1675|Apartment Expenses.|Partial|See section evidence and limits|
|1676|Weekend Friends.|Partial|See section evidence and limits|
|1677|College Project Team.|Partial|See section evidence and limits|
|1679|Include realistic sample expenses:|Scope|See related rows|
|1681|Hotel booking.|Partial|See section evidence and limits|
|1682|Restaurant bill.|Partial|See section evidence and limits|
|1683|Groceries.|Partial|See section evidence and limits|
|1684|Cab fare.|Partial|See section evidence and limits|
|1685|Electricity bill.|Partial|See section evidence and limits|
|1686|Movie tickets.|Partial|See section evidence and limits|
|1688|Include:|Scope|See related rows|
|1690|Different expense categories.|Partial|See section evidence and limits|
|1691|Different split methods.|Partial|See section evidence and limits|
|1692|Multiple group members.|Partial|See section evidence and limits|
|1693|Outstanding balances.|Partial|See section evidence and limits|
|1694|Circular debt relationships.|Partial|See section evidence and limits|
|1695|Completed settlements.|Partial|See section evidence and limits|
|1696|Pending settlements.|Partial|See section evidence and limits|
|1697|Monthly spending history.|Partial|See section evidence and limits|
|1698|Budget examples.|Partial|See section evidence and limits|
|1700|Ensure all demo financial records are mathematically consistent.|Partial|See section evidence and limits|
|1702|Demo data must be generated through valid application logic or a carefully verified seed process.|Partial|See section evidence and limits|
|1704|Use a development-only demo profile.|Partial|See section evidence and limits|
|1706|Do not create publicly usable default credentials in production.|Partial|See section evidence and limits|
|1708|Make the demo easy to reset locally.|Partial|See section evidence and limits|

## 32. Documentation

Source files · README.md, docs

Coverage · Source review

Limitations · Runbook and screenshots for local configuration

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1714|Create a professional `README.md` containing:|Scope|See related rows|
|1716|Project name.|Documented|Reviewed at section level|
|1717|Project description.|Documented|Reviewed at section level|
|1718|Problem statement.|Documented|Reviewed at section level|
|1719|Solution overview.|Documented|Reviewed at section level|
|1720|Key differentiators.|Documented|Reviewed at section level|
|1721|Technology stack.|Documented|Reviewed at section level|
|1722|Features.|Documented|Reviewed at section level|
|1723|Architecture.|Documented|Reviewed at section level|
|1724|Dashboard screenshots.|Documented|Reviewed at section level|
|1725|Database diagram.|Documented|Reviewed at section level|
|1726|Debt optimization explanation.|Documented|Reviewed at section level|
|1727|API documentation.|Code present|Not independently exercised|
|1728|Local setup.|Documented|Reviewed at section level|
|1729|Docker setup.|Documented|Reviewed at section level|
|1730|Testing instructions.|Documented|Reviewed at section level|
|1731|Benchmark results.|Documented|Reviewed at section level|
|1732|Security considerations.|Documented|Reviewed at section level|
|1733|Known limitations.|Documented|Reviewed at section level|
|1734|Future improvements.|Documented|Reviewed at section level|
|1736|Create a `docs` directory containing:|Scope|See related rows|
|1738|`ARCHITECTURE.md`|Documented|Reviewed at section level|
|1739|`DATABASE.md`|Documented|Reviewed at section level|
|1740|`API.md`|Documented|Reviewed at section level|
|1741|`DEBT_OPTIMIZATION.md`|Documented|Reviewed at section level|
|1742|`FINANCIAL_LEDGER.md`|Documented|Reviewed at section level|
|1743|`SECURITY.md`|Documented|Reviewed at section level|
|1744|`CONCURRENCY.md`|Documented|Reviewed at section level|
|1745|`IDEMPOTENCY.md`|Documented|Reviewed at section level|
|1746|`CACHING.md`|Documented|Reviewed at section level|
|1747|`TESTING.md`|Documented|Reviewed at section level|
|1748|`BENCHMARKS.md`|Documented|Reviewed at section level|
|1749|`DEPLOYMENT.md`|Documented|Reviewed at section level|
|1750|`TROUBLESHOOTING.md`|Documented|Reviewed at section level|
|1751|`INTERVIEW_GUIDE.md`|Documented|Reviewed at section level|
|1752|`DESIGN_DECISIONS.md`|Documented|Reviewed at section level|
|1753|`DEMO_GUIDE.md`|Documented|Reviewed at section level|
|1755|Include Mermaid diagrams for:|Scope|See related rows|
|1757|System architecture.|Documented|Reviewed at section level|
|1758|Entity relationship diagram.|Documented|Reviewed at section level|
|1759|Expense creation sequence.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1760|Authentication flow.|Documented|Reviewed at section level|
|1761|Expense splitting workflow.|Documented|Reviewed at section level|
|1762|Ledger update workflow.|Documented|Reviewed at section level|
|1763|Debt optimization workflow.|Documented|Reviewed at section level|
|1764|Settlement confirmation workflow.|Documented|Reviewed at section level|
|1765|Cache invalidation workflow.|Documented|Reviewed at section level|
|1766|CI/CD pipeline.|Documented|Reviewed at section level|
|1768|Create screenshots from the actual running application.|Documented|Reviewed at section level|
|1770|Do not use fabricated screenshots.|Documented|Reviewed at section level|

## 33. Interview preparation documentation

Source files · docs/INTERVIEW_GUIDE.md

Coverage · Question inventory

Limitations · No external interview evaluation

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1776|Create a comprehensive `INTERVIEW_GUIDE.md` explaining the project from basic to advanced level in very easy language.|Documented|Reviewed at section level|
|1778|Assume the student knows basic Java, DSA and DBMS but needs to understand every internal implementation.|Documented|Reviewed at section level|
|1780|Cover:|Scope|See related rows|
|1782|Project fundamentals|Scope|See related rows|
|1784|What is SplitSmart?|Documented|Reviewed at section level|
|1785|What problem does it solve?|Documented|Reviewed at section level|
|1786|Why did you build it?|Documented|Reviewed at section level|
|1787|How is it different from a basic Splitwise clone?|Documented|Reviewed at section level|
|1788|How does the entire application work?|Documented|Reviewed at section level|
|1789|What are the most important technical features?|Documented|Reviewed at section level|
|1791|Java and OOPs|Scope|See related rows|
|1793|Encapsulation.|Documented|Reviewed at section level|
|1794|Abstraction.|Documented|Reviewed at section level|
|1795|Polymorphism.|Documented|Reviewed at section level|
|1796|Interfaces.|Documented|Reviewed at section level|
|1797|Collections.|Documented|Reviewed at section level|
|1798|Priority queues.|Documented|Reviewed at section level|
|1799|BigDecimal.|Documented|Reviewed at section level|
|1800|Exception handling.|Documented|Reviewed at section level|
|1801|Dependency injection.|Documented|Reviewed at section level|
|1802|Design patterns used in the actual project.|Documented|Reviewed at section level|
|1804|DSA|Scope|See related rows|
|1806|Greedy algorithms.|Documented|Reviewed at section level|
|1807|Graph representation.|Documented|Reviewed at section level|
|1808|Heaps.|Documented|Reviewed at section level|
|1809|Priority queues.|Documented|Reviewed at section level|
|1810|HashMaps.|Documented|Reviewed at section level|
|1811|Backtracking.|Documented|Reviewed at section level|
|1812|Memoization.|Documented|Reviewed at section level|
|1813|Time complexity.|Documented|Reviewed at section level|
|1814|Space complexity.|Documented|Reviewed at section level|
|1815|Greedy limitations.|Documented|Reviewed at section level|
|1816|Exact versus heuristic optimization.|Documented|Reviewed at section level|
|1818|DBMS|Scope|See related rows|
|1820|Normalization.|Documented|Reviewed at section level|
|1821|Primary and foreign keys.|Documented|Reviewed at section level|
|1822|Indexes.|Documented|Reviewed at section level|
|1823|ACID properties.|Documented|Reviewed at section level|
|1824|Transactions.|Documented|Reviewed at section level|
|1825|Isolation levels.|Documented|Reviewed at section level|
|1826|Deadlocks.|Documented|Reviewed at section level|
|1827|Optimistic locking.|Documented|Reviewed at section level|
|1828|Pessimistic locking.|Documented|Reviewed at section level|
|1829|Database constraints.|Documented|Reviewed at section level|
|1830|Financial ledger.|Documented|Reviewed at section level|
|1831|Database migrations.|Documented|Reviewed at section level|
|1833|Backend development|Scope|See related rows|
|1835|REST APIs.|Documented|Reviewed at section level|
|1836|HTTP methods.|Documented|Reviewed at section level|
|1837|Spring Boot.|Documented|Reviewed at section level|
|1838|Spring MVC.|Documented|Reviewed at section level|
|1839|Spring Security.|Documented|Reviewed at section level|
|1840|JWT.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1841|DTOs.|Documented|Reviewed at section level|
|1842|JPA.|Documented|Reviewed at section level|
|1843|Hibernate.|Documented|Reviewed at section level|
|1844|Exception handling.|Documented|Reviewed at section level|
|1845|Idempotency.|Documented|Reviewed at section level|
|1846|Validation.|Documented|Reviewed at section level|
|1847|Pagination.|Documented|Reviewed at section level|
|1849|System design|Scope|See related rows|
|1851|Modular monolith versus microservices.|Documented|Reviewed at section level|
|1852|Redis.|Documented|Reviewed at section level|
|1853|Cache invalidation.|Documented|Reviewed at section level|
|1854|Horizontal scaling.|Documented|Reviewed at section level|
|1855|Stateless authentication.|Documented|Reviewed at section level|
|1856|Connection pooling.|Documented|Reviewed at section level|
|1857|Financial consistency.|Documented|Reviewed at section level|
|1858|Rate limiting.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1859|Failure recovery.|Documented|Reviewed at section level|
|1860|Observability.|Documented|Reviewed at section level|
|1861|Transactional outbox if implemented.|Documented|Reviewed at section level|
|1863|Frontend|Scope|See related rows|
|1865|React components.|Documented|Reviewed at section level|
|1866|State management.|Documented|Reviewed at section level|
|1867|Server state.|Documented|Reviewed at section level|
|1868|API integration.|Documented|Reviewed at section level|
|1869|Form validation.|Documented|Reviewed at section level|
|1870|Responsive design.|Documented|Reviewed at section level|
|1871|Charts.|Documented|Reviewed at section level|
|1872|Interactive graph visualization.|Documented|Reviewed at section level|
|1873|Loading and error states.|Documented|Reviewed at section level|
|1875|DevOps|Scope|See related rows|
|1877|Docker.|Documented|Reviewed at section level|
|1878|Docker Compose.|Documented|Reviewed at section level|
|1879|GitHub Actions.|Documented|Local equivalents only|
|1880|CI/CD.|Documented|Reviewed at section level|
|1881|Testcontainers.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|1882|Environment variables.|Documented|Reviewed at section level|
|1883|Health checks.|Documented|Reviewed at section level|
|1884|Automated testing.|Documented|Reviewed at section level|
|1886|Scenario-based questions|Scope|See related rows|
|1888|Include detailed answers for scenarios such as:|Scope|See related rows|
|1890|What happens when two users settle the same debt simultaneously?|Documented|Reviewed at section level|
|1891|What happens if the database crashes during expense creation?|Documented|Reviewed at section level|
|1892|What happens if Redis becomes unavailable?|Documented|Reviewed at section level|
|1893|What happens when the user clicks Add Expense twice?|Documented|Reviewed at section level|
|1894|What happens if an expense is divided into recurring decimals?|Documented|Reviewed at section level|
|1895|What happens if a user edits an already settled expense?|Documented|Reviewed at section level|
|1896|How do you prevent unauthorized group access?|Documented|Reviewed at section level|
|1897|How do you guarantee financial correctness?|Documented|Reviewed at section level|
|1898|Does the greedy algorithm always produce the minimum transactions?|Documented|Reviewed at section level|
|1899|How would you support one million users?|Documented|Reviewed at section level|
|1900|How would you introduce actual payment processing in the future?|Documented|Reviewed at section level|
|1901|How would you support multiple currencies?|Documented|Reviewed at section level|
|1902|How would you detect and repair balance inconsistencies?|Documented|Reviewed at section level|
|1904|Provide at least 100 meaningful project-specific interview questions and answers, including follow-up cross-questions.|Documented|Reviewed at section level|
|1906|Explain actual implementation decisions rather than generic textbook definitions.|Documented|Reviewed at section level|
|1908|Include relevant code snippets from the completed project.|Documented|Reviewed at section level|
|1910|Create:|Scope|See related rows|
|1912|30-second project introduction.|Documented|Reviewed at section level|
|1913|1-minute project explanation.|Documented|Reviewed at section level|
|1914|2-minute technical explanation.|Documented|Reviewed at section level|
|1915|5-minute architecture explanation.|Documented|Reviewed at section level|
|1916|HR-friendly explanation.|Documented|Reviewed at section level|
|1917|Technical interview explanation.|Documented|Reviewed at section level|
|1918|Project demonstration script.|Documented|Reviewed at section level|
|1920|Clearly identify any features that were not implemented.|Documented|Reviewed at section level|

## 34. Resume preparation

Source files · RESUME_GUIDE.md

Coverage · Evidence review

Limitations · No production scale claim

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1926|Create `RESUME_GUIDE.md`.|Documented|Reviewed at section level|
|1928|Provide concise, ATS-friendly resume bullets based only on verified implementation.|Documented|Reviewed at section level|
|1930|Suggested project positioning:|Scope|See related rows|
|1932|**SplitSmart — Intelligent Expense Sharing & Debt Optimization Platform**|Documented|Reviewed at section level|
|1934|Java, Spring Boot, React, TypeScript, PostgreSQL, Redis, Docker|Documented|Reviewed at section level|
|1936|Potential resume bullets:|Scope|See related rows|
|1938|Developed a full-stack expense-sharing platform with secure authentication, flexible expense splitting and interactive financial dashboards.|Documented|Reviewed at section level|
|1939|Implemented a priority-queue-based debt optimization engine and bounded exact solver to simplify group settlements while preserving financial balances.|Documented|Reviewed at section level|
|1940|Designed a transactional financial ledger with idempotent APIs, concurrency control, audit trails and automated reconciliation to maintain financial consistency.|Documented|Reviewed at section level|
|1941|Established automated testing and CI pipelines using JUnit, Mockito, Testcontainers, Docker and GitHub Actions.|Documented|Local equivalents only|
|1943|Replace general statements with measured metrics only when supported by actual benchmark or test results.|Documented|Reviewed at section level|
|1945|Never fabricate performance improvements, user counts, accuracy or transaction reduction percentages.|Partial|No exhaustive signoff|
|1947|Provide separate resume versions for:|Scope|See related rows|
|1949|SDE roles.|Documented|Reviewed at section level|
|1950|Java backend roles.|Documented|Reviewed at section level|
|1951|Full-stack roles.|Documented|Reviewed at section level|
|1952|Fintech engineering roles.|Documented|Reviewed at section level|

## 35. Professional repository structure

Source files · Git index, README.md

Coverage · Archive inventory

Limitations · Flat Java package and large client entry file

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|1958|Use a clean structure similar to:|Scope|See related rows|
|2001|Adjust the structure when justified by maintainability.|Documented|Reviewed at section level|
|2003|Use consistent naming conventions and formatting.|Documented|Reviewed at section level|

## 36. Development execution plan

Source files · IMPLEMENTATION_STATUS.md

Coverage · Phase review

Limitations · See individual phase limitations

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|2009|Implement the project in controlled phases.|Documented|Reviewed at section level|
|2011|Phase 1 — Foundation|Scope|See related rows|
|2013|Environment verification.|Documented|Reviewed at section level|
|2014|Project specification.|Documented|Reviewed at section level|
|2015|Architecture.|Documented|Reviewed at section level|
|2016|Repository setup.|Documented|Reviewed at section level|
|2017|Backend and frontend initialization.|Documented|Reviewed at section level|
|2018|Database migrations.|Documented|Reviewed at section level|
|2019|Base configuration.|Documented|Reviewed at section level|
|2021|Phase 2 — Authentication and groups|Scope|See related rows|
|2023|User management.|Documented|Reviewed at section level|
|2024|Authentication.|Documented|Reviewed at section level|
|2025|Authorization.|Documented|Reviewed at section level|
|2026|Group management.|Documented|Reviewed at section level|
|2027|Memberships.|Documented|Reviewed at section level|
|2028|Invitations.|Documented|Reviewed at section level|
|2030|Phase 3 — Financial core|Scope|See related rows|
|2032|Expense splitting engine.|Documented|Reviewed at section level|
|2033|Expense management.|Documented|Reviewed at section level|
|2034|Financial ledger.|Documented|Reviewed at section level|
|2035|Balance calculation.|Documented|Reviewed at section level|
|2036|Financial invariants.|Documented|Reviewed at section level|
|2037|Transaction management.|Documented|Reviewed at section level|
|2039|Phase 4 — Debt optimization|Scope|See related rows|
|2041|Greedy priority-queue algorithm.|Documented|Reviewed at section level|
|2042|Bounded exact solver.|Documented|Reviewed at section level|
|2043|Optimization comparison.|Documented|Reviewed at section level|
|2044|Settlement recommendations.|Documented|Reviewed at section level|
|2045|Algorithm testing.|Documented|Reviewed at section level|
|2047|Phase 5 — Reliability|Scope|See related rows|
|2049|Settlement workflow.|Documented|Reviewed at section level|
|2050|Idempotency.|Documented|Reviewed at section level|
|2051|Concurrency control.|Documented|Reviewed at section level|
|2052|Ledger reconciliation.|Documented|Reviewed at section level|
|2053|Audit logs.|Documented|Reviewed at section level|
|2054|Notification reliability.|Documented|Reviewed at section level|
|2056|Phase 6 — Professional frontend|Scope|See related rows|
|2058|Light-theme design system.|Documented|Reviewed at section level|
|2059|Dashboard.|Documented|Reviewed at section level|
|2060|Authentication screens.|Documented|Reviewed at section level|
|2061|Group pages.|Documented|Reviewed at section level|
|2062|Expense pages.|Documented|Reviewed at section level|
|2063|Smart Settlement page.|Documented|Reviewed at section level|
|2064|Interactive debt graph.|Documented|Reviewed at section level|
|2065|Analytics.|Documented|Reviewed at section level|
|2066|Settings.|Documented|Reviewed at section level|
|2067|Mobile responsiveness.|Documented|Reviewed at section level|
|2069|Phase 7 — Additional features|Scope|See related rows|
|2071|Personal expense tracking.|Documented|Reviewed at section level|
|2072|Budgets.|Documented|Reviewed at section level|
|2073|Notifications.|Documented|Reviewed at section level|
|2074|Receipt attachments.|Documented|Reviewed at section level|
|2075|CSV exports.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|2076|Activity feed.|Documented|Reviewed at section level|
|2078|Phase 8 — Performance and security|Scope|See related rows|
|2080|Redis caching.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|2081|Database optimization.|Documented|Reviewed at section level|
|2082|Security review.|Documented|Reviewed at section level|
|2083|Rate limiting.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|2084|Observability.|Documented|Reviewed at section level|
|2085|Benchmarks.|Documented|Reviewed at section level|
|2087|Phase 9 — Testing and deployment|Scope|See related rows|
|2089|Unit tests.|Documented|Reviewed at section level|
|2090|Integration tests.|Documented|Reviewed at section level|
|2091|Frontend tests.|Documented|Reviewed at section level|
|2092|End-to-end tests.|Documented|Reviewed at section level|
|2093|Docker builds.|Documented|Reviewed at section level|
|2094|CI workflows.|Documented|Reviewed at section level|
|2095|Windows compatibility verification.|Documented|Reviewed at section level|
|2097|Phase 10 — Final portfolio preparation|Scope|See related rows|
|2099|README.|Documented|Reviewed at section level|
|2100|Architecture diagrams.|Documented|Reviewed at section level|
|2101|ER diagrams.|Documented|Reviewed at section level|
|2102|Actual application screenshots.|Documented|Reviewed at section level|
|2103|Demo data.|Documented|Reviewed at section level|
|2104|Interview guide.|Documented|Reviewed at section level|
|2105|Resume guide.|Documented|Reviewed at section level|
|2106|Final verification.|Documented|Reviewed at section level|
|2107|Release packaging.|Documented|Reviewed at section level|
|2109|After each phase:|Scope|See related rows|
|2111|1. Run relevant tests.|Documented|Reviewed at section level|
|2112|2. Fix discovered issues.|Documented|Reviewed at section level|
|2113|3. Update implementation status.|Documented|Reviewed at section level|
|2114|4. Record architectural decisions.|Documented|Reviewed at section level|
|2115|5. Verify completed features.|Documented|Reviewed at section level|
|2116|6. Continue to the next phase unless blocked.|Documented|Reviewed at section level|
|2118|Do not stop after generating the plan.|Documented|Reviewed at section level|
|2120|Continue implementing the actual project files.|Documented|Reviewed at section level|
|2122|If execution limits prevent completion in one session, leave a precise checkpoint with completed work, remaining work, commands and the next implementation step.|Documented|Reviewed at section level|

## 37. Final quality verification

Source files · FINAL_VERIFICATION.md

Coverage · Release checks

Limitations · No exhaustive control-by-control signoff

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|2128|Before declaring the project complete, verify:|Scope|See related rows|
|2130|All implemented pages work.|Partial|No exhaustive signoff|
|2131|All buttons perform their intended actions.|Partial|No exhaustive signoff|
|2132|All forms validate correctly.|Partial|No exhaustive signoff|
|2133|All financial calculations are correct.|Partial|No exhaustive signoff|
|2134|Expense split totals always match original amounts.|Partial|No exhaustive signoff|
|2135|Ledger entries remain balanced.|Partial|See section evidence and limits|
|2136|Debt optimization preserves net balances.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|2137|Settlement recommendations are valid.|Partial|See section evidence and limits|
|2138|Confirmed settlements update balances correctly.|Partial|See section evidence and limits|
|2139|Concurrent writes are handled safely.|Partial|See section evidence and limits|
|2140|Duplicate requests do not duplicate financial records.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|2141|Unauthorized users cannot access protected data.|Partial|See section evidence and limits|
|2142|Dashboard metrics match actual database data.|Partial|See section evidence and limits|
|2143|Analytics filters work.|Partial|See section evidence and limits|
|2144|Notifications work.|Partial|See section evidence and limits|
|2145|CSV exports work.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|2146|Mobile layout works.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|2147|Loading and empty states work.|Partial|See section evidence and limits|
|2148|Error handling works.|Partial|See section evidence and limits|
|2149|Database migrations work.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|2150|Docker builds work.|Partial|Local equivalents only|
|2151|Automated tests pass.|Implemented|Scoped pass in FINAL_VERIFICATION.md|
|2152|No credentials are committed.|Partial|See section evidence and limits|
|2153|No unfinished TODOs exist in required features.|Partial|See section evidence and limits|
|2154|No fake functionality exists.|Partial|No exhaustive signoff|
|2155|Documentation matches implementation.|Partial|See section evidence and limits|
|2157|Create `FINAL_VERIFICATION.md` containing a verification table with:|Scope|See related rows|
|2159|Feature.|Partial|See section evidence and limits|
|2160|Implementation status.|Partial|See section evidence and limits|
|2161|Verification method.|Partial|See section evidence and limits|
|2162|Actual result.|Partial|See section evidence and limits|
|2163|Known limitations.|Partial|See section evidence and limits|
|2165|Clearly distinguish passed, failed, not executed and partially implemented checks.|Partial|See section evidence and limits|
|2167|Do not describe unverified functionality as verified.|Partial|See section evidence and limits|

## 38. Final deliverables

Source files · README.md, FINAL_VERIFICATION.md, SplitSmart.zip

Coverage · Package inventory

Limitations · Outstanding requirements remain

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|2173|Deliver the complete runnable SplitSmart project containing:|Scope|See related rows|
|2175|1. Java Spring Boot backend.|Documented|Reviewed at section level|
|2176|2. React TypeScript frontend.|Documented|Reviewed at section level|
|2177|3. Professional premium light-theme dashboard.|Documented|Reviewed at section level|
|2178|4. PostgreSQL database migrations.|Documented|Reviewed at section level|
|2179|5. Redis caching configuration.|Documented|Reviewed at section level|
|2180|6. Secure authentication.|Documented|Reviewed at section level|
|2181|7. Group management.|Documented|Reviewed at section level|
|2182|8. Expense splitting engine.|Documented|Reviewed at section level|
|2183|9. Financial ledger.|Documented|Reviewed at section level|
|2184|10. Greedy debt optimization engine.|Documented|Reviewed at section level|
|2185|11. Bounded exact optimization engine.|Documented|Reviewed at section level|
|2186|12. Interactive debt visualization.|Documented|Reviewed at section level|
|2187|13. Settlement workflow.|Documented|Reviewed at section level|
|2188|14. Analytics and reporting.|Documented|Reviewed at section level|
|2189|15. Personal expense tracking.|Documented|Reviewed at section level|
|2190|16. Budget management.|Documented|Reviewed at section level|
|2191|17. Notifications.|Documented|Reviewed at section level|
|2192|18. Audit logs.|Documented|Reviewed at section level|
|2193|19. Idempotency and concurrency controls.|Documented|Reviewed at section level|
|2194|20. Automated tests.|Documented|Reviewed at section level|
|2195|21. Docker configuration.|Documented|Reviewed at section level|
|2196|22. GitHub Actions workflows.|Documented|Local equivalents only|
|2197|23. Actual benchmark results.|Documented|Reviewed at section level|
|2198|24. Complete documentation.|Documented|Reviewed at section level|
|2199|25. Actual application screenshots.|Documented|Reviewed at section level|
|2200|26. Interview preparation guide.|Documented|Reviewed at section level|
|2201|27. Resume preparation guide.|Documented|Reviewed at section level|
|2202|28. Windows setup instructions.|Documented|Reviewed at section level|
|2203|29. Final verification report.|Documented|Reviewed at section level|
|2204|30. `SplitSmart.zip` release archive.|Documented|Reviewed at section level|
|2206|Exclude:|Scope|See related rows|
|2208|Secrets.|Documented|Reviewed at section level|
|2209|Real personal financial data.|Documented|Reviewed at section level|
|2210|`node_modules`.|Documented|Reviewed at section level|
|2211|Maven build output.|Documented|Reviewed at section level|
|2212|Temporary files.|Documented|Reviewed at section level|
|2213|Database volumes.|Documented|Reviewed at section level|
|2214|Unnecessary binary dependencies.|Documented|Reviewed at section level|
|2216|The final archive must contain everything required to rebuild and run the application using the documented prerequisites.|Documented|Reviewed at section level|

## 39. Non-negotiable engineering rules

Source files · AGENTS.md, HANDOFF.md

Coverage · Local scope and verification review

Limitations · No public push or paid service

|Spec line|Requirement or context|Implementation|Verification or gap|
|---:|---|---|---|
|2222|Financial correctness is more important than visual effects.|Documented|Reviewed at section level|
|2223|Security is more important than convenience.|Documented|Reviewed at section level|
|2224|Use Java as the core backend language.|Documented|Reviewed at section level|
|2225|Keep the architecture understandable.|Documented|Reviewed at section level|
|2226|Avoid unnecessary infrastructure.|Documented|Reviewed at section level|
|2227|Avoid overengineering simple features.|Documented|Reviewed at section level|
|2228|Implement real business logic.|Documented|Reviewed at section level|
|2229|Use meaningful automated tests.|Documented|Reviewed at section level|
|2230|Never fabricate metrics.|Documented|Reviewed at section level|
|2231|Never fabricate test results.|Documented|Reviewed at section level|
|2232|Never expose credentials.|Documented|Reviewed at section level|
|2233|Never silently discard financial history.|Documented|Reviewed at section level|
|2234|Never claim greedy optimization is always globally optimal.|Documented|Reviewed at section level|
|2235|Never claim external payments were processed when they were only recorded.|Documented|Reviewed at section level|
|2236|Never push code publicly without permission.|Documented|Reviewed at section level|
|2237|Never introduce paid services without permission.|Documented|Reviewed at section level|
|2238|Never declare incomplete work complete.|Documented|Reviewed at section level|
|2240|The finished project should demonstrate the engineering maturity of a strong graduate software engineer while remaining explainable by a fourth-year Computer Science student.|Documented|Reviewed at section level|
|2242|Start by inspecting the environment and creating the project specification. Then proceed with actual implementation, testing, debugging, documentation and final packaging.|Documented|Reviewed at section level|
|2244|Build SplitSmart as a complete, polished, reliable and technically defensible software engineering project — not merely a visual prototype.|Documented|Reviewed at section level|

## Release hardening evidence

|Request|Implementation and scope|
|---|---|
|Dependency review|docs/SECURITY_REVIEW.md and audit.ps1 cover all original IDs and loader mapping|
|Financial and security coverage|ApplicationTest, MoneyTest, SessionTest, InvariantsTest and FINAL_VERIFICATION.md|
|Mail and audit|Mailpit reset and replay, V6 and RequestContext. No external provider|
|History and query cost|History, Reports, Ledger, docs/DATABASE.md. Full snapshot limits still apply|
|Personal categories and comparisons|Personal, workspace tests, report helpers and browser category flow|
|Accessibility|smoke.mjs and 16 screenshots. Assistive technology review outstanding|
|Deployment and CI|verify-compose.ps1, compose.prod.yaml, check.yml and FINAL_VERIFICATION.md. Hosted run pending|
|Release|HANDOFF.md and source ZIP. Checksum reported separately|

Original section pointers describe partial coverage. Rows marked Gap or Code present remain open unless superseded by direct evidence. The index does not establish exhaustive feature acceptance.
