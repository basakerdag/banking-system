package test.bank.account;

import bank.account.SavingsAccount;
import bank.exception.InvalidAmountException;
import bank.model.Customer;
import bank.model.Transaction;
import bank.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountEdgeCaseTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 2);

    private SavingsAccount account;

    @BeforeEach
    void setUp() {
        account = new SavingsAccount("SAV-3", new Customer("C7", "Edge Customer"));
    }

    @Test
    void deposit_nullAmount_throwsInvalidAmountException() {
        assertThrows(InvalidAmountException.class, () -> account.deposit(null, DATE));
    }

    @Test
    void withdraw_nullAmount_throwsInvalidAmountException() {
        account.deposit(new BigDecimal("100.00"), DATE);
        assertThrows(InvalidAmountException.class, () -> account.withdraw(null, DATE));
    }

    @Test
    void getTransactions_newAccount_isEmpty() {
        assertTrue(account.getTransactions().isEmpty());
    }

    @Test
    void getTransactions_returnedList_cannotBeModified() {
        Transaction extra = new Transaction(
                TransactionType.DEPOSIT, new BigDecimal("1.00"), DATE, "Fake");
        assertThrows(UnsupportedOperationException.class,
                () -> account.getTransactions().add(extra));
    }
}