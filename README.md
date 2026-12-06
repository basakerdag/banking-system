# Banking System

A Java model of the account operations of a small bank, built for the Advanced OOP final project. There is no `main` method and no user interface: the code is executed only through its JUnit tests.

## Features

- Register customers and open checking or savings accounts
- Deposit, withdraw and transfer money between accounts
- Transaction history for every account
- Monthly interest for all active accounts
- Freeze and unfreeze accounts

## Account rules

| | Checking account | Savings account |
|---|---|---|
| Negative balance | Allowed down to -500.00 (overdraft) | Not allowed |
| Withdrawals | No monthly limit | At most 3 withdrawals or outgoing transfers per calendar month |
| Monthly interest | 0.1% | 0.5% |

Zero or negative balances earn no interest. A frozen account refuses deposits, withdrawals, transfers and interest, and cannot receive transfers.

## Project structure

```
src/
├── bank/
│   ├── account/     Account (abstract), CheckingAccount, SavingsAccount
│   ├── exception/   BankException and six specific exceptions
│   ├── factory/     AccountFactory
│   ├── model/       Customer, Transaction, TransactionType, AccountStatus, AccountType
│   ├── service/     Bank
│   └── strategy/    WithdrawalRule, InterestStrategy and their implementations
└── test/bank/       JUnit tests (account, factory, service, strategy)
lib/                 JUnit console launcher (junit-platform-console-standalone)
```

## Design

- **Strategy:** withdrawal and interest rules are separate classes behind the `WithdrawalRule` and `InterestStrategy` interfaces. `Account` delegates to the rule objects it receives, so the two account types differ only in the rules they use.
- **Factory:** `AccountFactory` is the only place that chooses the concrete account class. `Bank` only passes an `AccountType`.
- **Exceptions:** all exceptions extend the unchecked `BankException`. Operations that cannot be done throw an exception with a clear message; no method returns `null`.
- **Money and dates:** amounts use `BigDecimal` and every date-dependent method takes a `LocalDate` parameter. The system clock is never read.

## Running the tests

Requires JDK 17 or newer (developed with JDK 21).

**VS Code:** open the repository folder with the Extension Pack for Java installed, then open the Testing panel and run all tests.

**Command line (Linux or macOS):**

```
javac -d bin -cp lib/junit-platform-console-standalone-6.1.3.jar $(find src -name "*.java")
java -jar lib/junit-platform-console-standalone-6.1.3.jar execute -cp bin --scan-classpath
```

**Command line (Windows PowerShell):**

```
javac -d bin -cp lib/junit-platform-console-standalone-6.1.3.jar (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName)
java -jar lib/junit-platform-console-standalone-6.1.3.jar execute -cp bin --scan-classpath
```

All 87 tests should pass.

## Author

Başak Erdağ, Advanced OOP Final Project.