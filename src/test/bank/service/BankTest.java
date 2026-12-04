package test.bank.service;

import bank.account.Account;
import bank.account.CheckingAccount;
import bank.exception.AccountFrozenException;
import bank.exception.AccountNotFoundException;
import bank.exception.BankException;
import bank.exception.CustomerNotFoundException;
import bank.exception.InsufficientFundsException;
import bank.exception.WithdrawalLimitExceededException;
import bank.factory.AccountFactory;
import bank.model.AccountStatus;
import bank.model.AccountType;
import bank.model.Customer;
import bank.model.Transaction;
import bank.model.TransactionType;
import bank.service.Bank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import bank.exception.InvalidAmountException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    private Bank bank;
    private String checkingA;
    private String checkingB;
    private String savings;

    @BeforeEach
    void setUp() {
        bank = new Bank(new AccountFactory());
        bank.registerCustomer("C1", "Test Customer");
        checkingA = bank.openAccount("C1", AccountType.CHECKING).getAccountNumber();
        checkingB = bank.openAccount("C1", AccountType.CHECKING).getAccountNumber();
        savings = bank.openAccount("C1", AccountType.SAVINGS).getAccountNumber();
    }

    private void assertBalance(String expected, String accountNumber) {
        BigDecimal actual = bank.findAccount(accountNumber).getBalance();
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }

    // ---- registerCustomer / findCustomer ----

    @Test
    void registerCustomer_newId_returnsCustomerWithGivenName() {
        Customer customer = bank.registerCustomer("C2", "Second Customer");
        assertEquals("Second Customer", customer.getName());
    }

    @Test
    void registerCustomer_duplicateId_throwsBankException() {
        assertThrows(BankException.class,
                () -> bank.registerCustomer("C1", "Another Name"));
    }

    @Test
    void findCustomer_registeredId_returnsCustomer() {
        assertEquals("Test Customer", bank.findCustomer("C1").getName());
    }

    @Test
    void findCustomer_unknownId_throwsCustomerNotFoundException() {
        assertThrows(CustomerNotFoundException.class,
                () -> bank.findCustomer("UNKNOWN"));
    }

    // ---- openAccount / findAccount ----

    @Test
    void openAccount_checkingType_returnsCheckingAccountOwnedByCustomer() {
        Account account = bank.openAccount("C1", AccountType.CHECKING);
        assertInstanceOf(CheckingAccount.class, account);
        assertEquals("C1", account.getOwner().getId());
    }

    @Test
    void openAccount_twice_givesDifferentAccountNumbers() {
        Account first = bank.openAccount("C1", AccountType.SAVINGS);
        Account second = bank.openAccount("C1", AccountType.SAVINGS);
        assertEquals(false, first.getAccountNumber().equals(second.getAccountNumber()));
    }

    @Test
    void openAccount_unknownCustomer_throwsCustomerNotFoundException() {
        assertThrows(CustomerNotFoundException.class,
                () -> bank.openAccount("UNKNOWN", AccountType.CHECKING));
    }

    @Test
    void findAccount_openedAccount_returnsSameAccount() {
        Account opened = bank.openAccount("C1", AccountType.CHECKING);
        assertSame(opened, bank.findAccount(opened.getAccountNumber()));
    }

    @Test
    void findAccount_unknownNumber_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.findAccount("NO-SUCH-ACCOUNT"));
    }

    // ---- deposit / withdraw ----

    @Test
    void deposit_existingAccount_increasesBalance() {
        bank.deposit(checkingA, new BigDecimal("100.00"), DATE);
        assertBalance("100.00", checkingA);
    }

    @Test
    void deposit_unknownAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.deposit("NO-SUCH-ACCOUNT", new BigDecimal("10"), DATE));
    }

    @Test
    void withdraw_existingAccount_decreasesBalance() {
        bank.deposit(checkingA, new BigDecimal("100.00"), DATE);
        bank.withdraw(checkingA, new BigDecimal("30.00"), DATE);
        assertBalance("70.00", checkingA);
    }

    @Test
    void withdraw_unknownAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.withdraw("NO-SUCH-ACCOUNT", new BigDecimal("10"), DATE));
    }

    // ---- transfer ----

    @Test
    void transfer_validAccounts_movesMoneyBetweenAccounts() {
        bank.deposit(checkingA, new BigDecimal("200.00"), DATE);
        bank.transfer(checkingA, checkingB, new BigDecimal("50.00"), DATE);
        assertBalance("150.00", checkingA);
        assertBalance("50.00", checkingB);
    }

    @Test
    void transfer_validAccounts_recordsTransferTransactionsOnBothSides() {
        bank.deposit(checkingA, new BigDecimal("200.00"), DATE);
        bank.transfer(checkingA, checkingB, new BigDecimal("50.00"), DATE);
        List<Transaction> senderHistory = bank.getTransactionHistory(checkingA);
        List<Transaction> receiverHistory = bank.getTransactionHistory(checkingB);
        assertEquals(TransactionType.TRANSFER_OUT, senderHistory.get(1).getType());
        assertEquals(TransactionType.TRANSFER_IN, receiverHistory.get(0).getType());
    }

    @Test
    void transfer_sameAccount_throwsBankException() {
        bank.deposit(checkingA, new BigDecimal("100.00"), DATE);
        assertThrows(BankException.class,
                () -> bank.transfer(checkingA, checkingA, new BigDecimal("10.00"), DATE));
    }

    @Test
    void transfer_unknownSourceAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.transfer("NO-SUCH-ACCOUNT", checkingB, new BigDecimal("10.00"), DATE));
    }

    @Test
    void transfer_unknownTargetAccount_throwsAccountNotFoundException() {
        bank.deposit(checkingA, new BigDecimal("100.00"), DATE);
        assertThrows(AccountNotFoundException.class,
                () -> bank.transfer(checkingA, "NO-SUCH-ACCOUNT", new BigDecimal("10.00"), DATE));
    }

    @Test
    void transfer_moreThanAllowed_throwsInsufficientFundsException() {
        bank.deposit(checkingA, new BigDecimal("100.00"), DATE);
        assertThrows(InsufficientFundsException.class,
                () -> bank.transfer(checkingA, checkingB, new BigDecimal("1000.00"), DATE));
    }

    @Test
    void transfer_toFrozenAccount_throwsAccountFrozenException() {
        bank.deposit(checkingA, new BigDecimal("100.00"), DATE);
        bank.freezeAccount(checkingB);
        assertThrows(AccountFrozenException.class,
                () -> bank.transfer(checkingA, checkingB, new BigDecimal("10.00"), DATE));
    }

    @Test
    void transfer_toFrozenAccount_keepsSourceBalanceUnchanged() {
        bank.deposit(checkingA, new BigDecimal("100.00"), DATE);
        bank.freezeAccount(checkingB);
        assertThrows(AccountFrozenException.class,
                () -> bank.transfer(checkingA, checkingB, new BigDecimal("10.00"), DATE));
        assertBalance("100.00", checkingA);
    }

    @Test
    void transfer_fromFrozenAccount_throwsAccountFrozenException() {
        bank.deposit(checkingA, new BigDecimal("100.00"), DATE);
        bank.freezeAccount(checkingA);
        assertThrows(AccountFrozenException.class,
                () -> bank.transfer(checkingA, checkingB, new BigDecimal("10.00"), DATE));
    }

    @Test
    void transfer_fourthTransferFromSavingsInSameMonth_throwsWithdrawalLimitExceededException() {
        bank.deposit(savings, new BigDecimal("1000.00"), DATE);
        for (int i = 0; i < 3; i++) {
            bank.transfer(savings, checkingB, new BigDecimal("10.00"), DATE);
        }
        assertThrows(WithdrawalLimitExceededException.class,
                () -> bank.transfer(savings, checkingB, new BigDecimal("10.00"), DATE));
    }

    // ---- getTransactionHistory ----

    @Test
    void getTransactionHistory_afterOperations_listsTransactionsInOrder() {
        bank.deposit(checkingA, new BigDecimal("100.00"), DATE);
        bank.withdraw(checkingA, new BigDecimal("20.00"), DATE);
        List<Transaction> history = bank.getTransactionHistory(checkingA);
        assertEquals(2, history.size());
        assertEquals(TransactionType.DEPOSIT, history.get(0).getType());
        assertEquals(TransactionType.WITHDRAWAL, history.get(1).getType());
    }

    @Test
    void getTransactionHistory_unknownAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.getTransactionHistory("NO-SUCH-ACCOUNT"));
    }

    // ---- freeze / unfreeze ----

    @Test
    void freezeAccount_existingAccount_changesStatusToFrozen() {
        bank.freezeAccount(checkingA);
        assertEquals(AccountStatus.FROZEN, bank.findAccount(checkingA).getStatus());
    }

    @Test
    void freezeAccount_unknownAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.freezeAccount("NO-SUCH-ACCOUNT"));
    }

    @Test
    void unfreezeAccount_frozenAccount_changesStatusToActive() {
        bank.freezeAccount(checkingA);
        bank.unfreezeAccount(checkingA);
        assertEquals(AccountStatus.ACTIVE, bank.findAccount(checkingA).getStatus());
    }

    // ---- applyMonthlyInterest ----

    @Test
    void applyMonthlyInterest_activeSavingsAccount_addsInterest() {
        bank.deposit(savings, new BigDecimal("1000.00"), DATE);
        bank.applyMonthlyInterest(DATE);
        assertBalance("1005.00", savings);
    }

    @Test
    void applyMonthlyInterest_frozenAccount_isSkippedWithoutError() {
        bank.deposit(savings, new BigDecimal("1000.00"), DATE);
        bank.freezeAccount(savings);
        bank.applyMonthlyInterest(DATE);
        assertBalance("1000.00", savings);
    }

        @Test
    void unfreezeAccount_unknownAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.unfreezeAccount("NO-SUCH-ACCOUNT"));
    }

    @Test
    void transfer_zeroAmount_throwsInvalidAmountException() {
        bank.deposit(checkingA, new BigDecimal("100.00"), DATE);
        assertThrows(InvalidAmountException.class,
                () -> bank.transfer(checkingA, checkingB, BigDecimal.ZERO, DATE));
    }

    @Test
    void transfer_nullSourceAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class,
                () -> bank.transfer(null, checkingB, new BigDecimal("10.00"), DATE));
    }

    @Test
    void openAccount_nullType_throwsBankException() {
        assertThrows(BankException.class, () -> bank.openAccount("C1", null));
    }
}