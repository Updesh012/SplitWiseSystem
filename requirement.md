# LLD Problem #5: Splitwise (Expense Sharing)

> This is asked at Amazon, Flipkart, Razorpay — 85% frequency. It tests multiple split strategies, balance calculation, and graph-based debt simplification.
---

## Step 1: Clarify Requirements (3–5 min)

| Your Question | Typical Answer |
|---|---|
| Types of splits? | Equal, Exact Amount, Percentage |
| Can one person pay for many? | Yes |
| Group expenses? | Yes, multiple members |
| Balance calculation? | Who owes whom and how much |
| Simplify debts? | Yes — minimize number of transactions |
| Multiple currencies? | No, single currency (mention as extension) |
| Expense history? | Yes, per user and per group |

### Final Requirements

- Users can add expenses paid by one person.
- Split among participants by: Equal / Exact / Percentage.
- Track balances — who owes whom.
- Settle up — mark debts as paid.
- Simplify debts — reduce the number of transactions needed.

---

## Step 2: Noun Extraction → Classes

> "A user adds an expense paid by a payer and split among participants by a split strategy. The group tracks all expenses and balances."

| Category | Classes |
|---|---|
| People | `User` |
| Money | `Expense`, `Split`, `Balance` |
| Strategies | `SplitStrategy` (interface), `EqualSplit`, `ExactSplit`, `PercentageSplit` |
| Orchestrator | `SplitwiseService`, `Group` |
| Enums | `SplitType` (`EQUAL`, `EXACT`, `PERCENTAGE`) |

---

## Step 3: Verb Extraction → Methods

| Verb | Who Has the Data? | Method |
|---|---|---|
| Add expense | `SplitwiseService` | `addExpense(paidBy, amount, participants, strategy)` |
| Calculate split amounts | `SplitStrategy` | `calculateSplits(amount, participants)` |
| Update balances | `SplitwiseService` (has balance map) | `updateBalances(expense)` |
| Show balances | `SplitwiseService` | `getBalance(userId)` |
| Settle up | `SplitwiseService` | `settleUp(from, to, amount)` |
| Simplify debts | `SplitwiseService` | `simplifyDebts()` |

---

## Step 4: Class Diagram

![Class Diagram](img.png)

---

## Step 5: Pattern Identification

| Requirement | Trigger | Pattern |
|---|---|---|
| "Split equally / exactly / by percentage" | Multiple algorithms for the same action | Strategy — `SplitStrategy` |
| "Notify when someone adds expense" | React to expense event | Observer — `BalanceObserver` |
| "One service manages all expenses" | Single orchestrator | Singleton — `SplitwiseService` |

---

## Step 6: Actual Code

---

## Step 7: Follow-up Questions

| Follow-up | Answer |
|---|---|
| How to add group expenses? | Add `Group` class with `List<User> members` and `List<Expense> expenses`. Group-level balance view. |
| Multiple currencies? | Add currency field to `Expense`. Use `CurrencyConverter` strategy to normalize to base currency. |
| Expense history? | Already stored in `List<Expense>`. Add `getExpensesByUser(userId)` filtering by `paidBy` or splits. |
| Why does `simplifyDebts` reduce transactions? | 3 users, 3 debts normally = 3 transactions. Net balance approach = 2 transactions. For N users, reduces from O(N²) to O(N). |
| Real-time notification? | Observer — when an expense is added, notify all participants via push/email. |
| Recurring expenses? | Add `isRecurring` flag + frequency (`WEEKLY`, `MONTHLY`) to `Expense`. Scheduler auto-adds. |

---

## SOLID + Patterns Scorecard

| Principle | Applied |
|---|---|
| SRP | Split calculates amounts, Expense stores data, Service manages balances — one job each |
| OCP | New split type (e.g. `ShareSplit`) = new strategy class, zero changes to service |
| Strategy | `SplitStrategy` — Equal, Exact, Percentage all interchangeable |
| Singleton | `SplitwiseService` — one central balance tracker |
| Key Algorithm | Debt simplification via net balance + greedy matching |