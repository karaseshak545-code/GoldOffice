# GoldOffice

A Java 17 Maven **console application** for a gold office that tracks **customers** and **suppliers**, their **gold (grams)** and **making (money)** ledgers, and the running totals for each side.

The project is built as an OOP showcase: inheritance, polymorphism, abstraction, composition, the Strategy and Factory patterns, custom exceptions, collections, UTF-8 CSV persistence, and JUnit 5 tests.

---

## Features

- Manage two kinds of parties: **Customers** and **Suppliers** (name, phone, address).
- Record transactions per party with:
  - **Type:** `GOLD` (3 decimals, grams) or `MAKING` (2 decimals, money)
  - **Direction:** `DEBIT` or `CREDIT`
  - **Amount** and an optional note
- **Add, edit, and delete** transactions. Edits keep the original ID and date.
- Balances are always **calculated live** from the transactions (never stored), so they cannot go stale.
  - Customer balance = `DEBIT - CREDIT`
  - Supplier balance = `CREDIT - DEBIT`
  - Negative balances are shown as `(overpaid)` on a person's page.
- **Totals screen** with signed totals for customers and suppliers.
- Data is saved automatically to UTF-8 CSV files after every change (Arabic text is supported).
- Type `0` to cancel at any prompt; closed input (EOF) exits cleanly.

### Business rules

| Rule | Detail |
|---|---|
| Precision | `GOLD` = 3 decimals, `MAKING` = 2 decimals |
| Rounding | `RoundingMode.HALF_UP`, applied only in `MoneyUtil` |
| Invalid amounts | An amount that is `<= 0` **after** rounding is rejected (e.g. `0.0004` GOLD) |
| Transaction IDs | Per-account counter, **never reused** after deletion, and saved across restarts |
| Money type | `BigDecimal` only: no `double` or `float` anywhere |

---

## Requirements

- **Java 17** (JDK)
- **Apache Maven 3.8+**
- Optional: Apache NetBeans (the project opens directly via *File → Open Project...*)

---

## Build, Run, and Test

```bash
# Run all tests (19 JUnit 5 tests)
mvn clean test

# Compile and run the console app
mvn compile exec:java

# Build a jar
mvn clean package
```

In NetBeans: **Run** with `F6`, **Test** with `Alt+F6`.

> **Windows tip:** if Arabic text shows as `???`, use a UTF-8 capable terminal (e.g. `chcp 65001`). The app already forces UTF-8 for output, input, and the CSV files.

---

## Quick Start

```bash
git clone <YOUR_GITHUB_REPO_URL>
cd GoldOffice
mvn clean test          # optional: 19 tests should pass
mvn compile exec:java   # start the console app
```

There is **no login or user account**: GoldOffice is a single-user console app, so it opens straight on the main menu.

---

## Sample Data (try it without typing anything)

The `sample-data/` folder contains ready-made CSV files. Copy them into `data/` **before** starting the app:

```bash
mkdir -p data
cp sample-data/*.csv data/
mvn compile exec:java
```

On Windows (PowerShell): `mkdir data; copy sample-data\*.csv data\`

> `data/` is ignored by Git (it is your live data), while `sample-data/` is committed. To reset, delete `data/` and copy the samples again, or delete it for a blank office.

### What the sample contains

| # | Name | Role | GOLD (g) | MAKING |
|---|---|---|---|---|
| 1 | Khaled | Customer | 750.000 | 3000.00 |
| 2 | Sami | Customer | -100.000 (overpaid) | 0.00 |
| 3 | Omar | Customer | 0.000 | 150.00 |
| 4 | Mahmoud | Supplier | -50.000 (overpaid) | 0.00 |
| 5 | Hassan | Supplier | 500.000 | 0.00 |

Open **Totals** and you should see:

- `CUSTOMERS TOTAL` = **`650.000 / 3150.00`**
- `SUPPLIERS TOTAL` = **`450.000 / 0.00`**

Things to try:

1. Open **Customers → Khaled** and add a transaction. It gets **ID `6`**, because his counter was saved at `6` (IDs `4` and `5` were used and deleted earlier).
2. Edit a transaction: press Enter to keep a value; the ID and date stay the same.
3. Add `0.0004` GOLD: it is rejected (rounds to zero).
4. Type `0` at any prompt to cancel.
5. Quit, start again, and confirm your changes were saved.

---

## Project Structure

```
GoldOffice/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    ├── main/java/goldoffice/
    │   ├── Main.java
    │   ├── exception/     GoldOfficeException, InvalidAmountException,
    │   │                  TransactionNotFoundException, PartyNotFoundException,
    │   │                  PersistenceException, EndOfInputException
    │   ├── model/         BalanceType, Direction, MoneyAmount, Transaction,
    │   │                  Account, BalanceStrategy, CustomerBalanceStrategy,
    │   │                  SupplierBalanceStrategy, Party, Customer, Supplier,
    │   │                  PartyType, PartyFactory
    │   ├── repository/    PartyRepository, CsvPartyRepository
    │   ├── service/       GoldOfficeService
    │   ├── ui/            ConsoleInput, CancelledException, MainMenuScreen,
    │   │                  PartyListScreen, PersonPageScreen, TransactionFlows,
    │   │                  TotalsScreen, ConsoleView
    │   └── util/          MoneyUtil, CsvUtil
    └── test/java/goldoffice/
        MoneyTest, DomainTest, CsvPartyRepositoryTest,
        GoldOfficeServiceTest, ConsoleInputTest
```

Dependencies flow in one direction: `ui → service → repository / model → util / exception`. No class lives in the default package.

---

## Architecture

```mermaid
flowchart TD
    UI["ui (screens, ConsoleView, ConsoleInput)"]
    SVC["service (GoldOfficeService)"]
    REPO["repository (PartyRepository, CsvPartyRepository)"]
    MODEL["model (Party, Account, Transaction, strategies)"]
    UTIL["util (MoneyUtil, CsvUtil)"]

    UI --> SVC
    SVC --> REPO
    SVC --> MODEL
    REPO --> MODEL
    MODEL --> UTIL
    REPO --> UTIL
```

### Key design decisions

- **Inheritance and polymorphism:** `abstract Party` with `Customer` and `Supplier`. Callers hold `Party` references and never use `if/else` or `instanceof` on the party type.
- **Strategy pattern:** `BalanceStrategy` has two implementations with opposite formulas, so `Party.calculateBalance(...)` works for both.
- **Factory without `switch`:** `PartyType` holds a constructor reference (`Customer::new` / `Supplier::new`) and `PartyFactory` delegates to it.
- **Composition:** a `Party` *has an* `Account`; an `Account` has a `TreeMap<Integer, Transaction>` (sorted by ID, `O(log n)` lookup).
- **Immutability:** `MoneyAmount` and `Transaction` are immutable; `withEdits(...)` returns a new instance that keeps the ID and date.
- **Repository + dependency injection:** `GoldOfficeService` depends on the `PartyRepository` interface, so tests use an in-memory fake without touching disk.
- **Collections:** `TreeMap` (ledger order), `LinkedHashMap` (party registry in insertion order with `O(1)` lookup), `EnumMap` (totals per `BalanceType`).
- **Exceptions:** unchecked domain exceptions separate business validation (`InvalidAmountException`) from I/O errors (`PersistenceException`).

---

## Persistence

Data is stored in a `data/` folder (created on first save, ignored by Git):

**`data/parties.csv`**

```
id,type,name,phone,address,nextTransactionId
```

**`data/transactions.csv`**

```
partyId,txId,date,type,direction,amount,note
```

- Files are read and written as **UTF-8** inside `try-with-resources`.
- `nextTransactionId` is stored per party in `parties.csv`, so the counter survives even when all transactions are deleted.
- A missing `parties.csv` simply starts an empty office.
- A corrupt line is skipped with a `Warning: skipping corrupt ...` message instead of crashing the app.

---

## Console Screens

1. **Main menu:** Customers, Suppliers, Totals, Exit (`0`)
2. **Customers list** and 3. **Suppliers list:** numbered parties with `NAME`, `PHONE`, `GOLD`, `MAKING`; `A` to add a party
4. **Person page:** transaction table ordered by ID, live balances, and a menu to add, edit, or delete a transaction
5. **Totals:** `CUSTOMERS` and `SUPPLIERS` blocks, each with a signed `TOTAL` row

Input conventions: `0` cancels the current flow (`Cancelled.`), Enter keeps the existing value when editing, and invalid input prints a message with no stack trace.

---

## Testing

`mvn clean test` runs **19 JUnit 5 tests**:

| Test class | Tests | Covers |
|---|---|---|
| `MoneyTest` | 2 | `HALF_UP` rounding, rejection of amounts that round to zero or less |
| `DomainTest` | 5 | Customer/supplier balance formulas, overpaid balances, ID counter, edit keeps date |
| `CsvPartyRepositoryTest` | 1 | Arabic UTF-8 round trip, balances, and ID counter |
| `GoldOfficeServiceTest` | 10 | Party/transaction CRUD, totals, signed totals, per-party ID isolation |
| `ConsoleInputTest` | 1 | `EndOfInputException` on empty input |

### Manual acceptance scenario

Delete `data/`, then run the full 24-step scenario from `GoldOffice-Project-v5.md` (Section 4.1). Expected results:

- `CUSTOMERS TOTAL` = **`650.000 / 3150.00`**
- `SUPPLIERS TOTAL` = **`450.000 / 0.00`**
- After a restart, Khaled's next transaction gets **ID `6`** (IDs `4` and `5` are never reused).

---

## Team Workflow (Git)

The repository is developed by 4 members, each on their own feature branch, merged into `main` only through a reviewed Pull Request after `mvn clean test` passes.

| Member | Branch | Owns |
|---|---|---|
| Member 1: Foundations & Value | `feat/m1-foundations` | `pom.xml`, `exception`, enums, `MoneyUtil`, `MoneyAmount`, `Transaction`, `MoneyTest` |
| Member 2: Domain & Polymorphism | `feat/m2-domain` | `Account`, strategies, `Party`/`Customer`/`Supplier`, `PartyType`, `PartyFactory`, `DomainTest` |
| Member 3: Service & Persistence | `feat/m3-service-persistence` | `CsvUtil`, `PartyRepository`, `CsvPartyRepository`, `GoldOfficeService`, their tests |
| Member 4: UI, Integration & Docs | `feat/m4-ui-integration` | `ConsoleInput`, all screens, `ConsoleView`, `Main`, `ConsoleInputTest`, `README.md` |

Merge order: M1 → M2 → M3 → M4.

Commit message convention: `<type>(<scope>): <short imperative summary>`, for example:

```
feat(model): add immutable Transaction class
test(service): add GoldOfficeServiceTest
```

Before starting work on a branch:

```bash
git checkout main && git pull
git checkout -b feat/<your-branch>
```

If your PR has conflicts, merge `main` into your branch locally, resolve them without deleting anyone else's tests, run `mvn clean test`, and push again.

---

## License

Academic project. All rights reserved by the GoldOffice team.
