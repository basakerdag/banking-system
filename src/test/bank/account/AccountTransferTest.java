package test.bank.account;

import bank.account.CheckingAccount;
import bank.exception.AccountFrozenException;
import bank.exception.InsufficientFundsException;
import bank.exception.InvalidAmountException;
import bank.model.Customer;
import bank.model.Transaction;
import bank.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountTransferTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 2);

    private CheckingAccount account;

    @BeforeEach
    void setUp() {
        account = new CheckingAccount("CHK-4", new Customer("C6", "Transfer Customer"));
        account.deposit(new BigDecimal("200.00"), DATE);
    }

    private void assertBalance(String expected) {
        assertEquals(0, new BigDecimal(expected).compareTo(account.getBalance()));
    }

    @Test
    void transferOut_enoughBalance_decreasesBalance() {
        account.transferOut(new BigDecimal("50.00"), DATE, "ACC-9");
        assertBalance("150.00");
    }

    @Test
    void transferOut_validAmount_recordsTransferOutTransaction() {
        account.transferOut(new BigDecimal("50.00"), DATE, "ACC-9");
        Transaction last = account.getTransactions().get(1);
        assertEquals(TransactionType.TRANSFER_OUT, last.getType());
        assertEquals("Transfer to ACC-9", last.getDescription());
    }

    @Test
    void transferOut_beyondOverdraftLimit_throwsInsufficientFundsException() {
        assertThrows(InsufficientFundsException.class,
                () -> account.transferOut(new BigDecimal("800.00"), DATE, "ACC-9"));
    }

    @Test
    void transferOut_zeroAmount_throwsInvalidAmountException() {
        assertThrows(InvalidAmountException.class,
                () -> account.transferOut(BigDecimal.ZERO, DATE, "ACC-9"));
    }

    @Test
    void transferOut_onFrozenAccount_throwsAccountFrozenException() {
        account.freeze();
        assertThrows(AccountFrozenException.class,
                () -> account.transferOut(new BigDecimal("10.00"), DATE, "ACC-9"));
    }

    @Test
    void transferIn_validAmount_increasesBalance() {
        account.transferIn(new BigDecimal("75.00"), DATE, "ACC-8");
        assertBalance("275.00");
    }

    @Test
    void transferIn_validAmount_recordsTransferInTransaction() {
        account.transferIn(new BigDecimal("75.00"), DATE, "ACC-8");
        Transaction last = account.getTransactions().get(1);
        assertEquals(TransactionType.TRANSFER_IN, last.getType());
        assertEquals("Transfer from ACC-8", last.getDescription());
    }

    @Test
    void transferIn_negativeAmount_throwsInvalidAmountException() {
        assertThrows(InvalidAmountException.class,
                () -> account.transferIn(new BigDecimal("-5.00"), DATE, "ACC-8"));
    }

    @Test
    void transferIn_onFrozenAccount_throwsAccountFrozenException() {
        account.freeze();
        assertThrows(AccountFrozenException.class,
                () -> account.transferIn(new BigDecimal("10.00"), DATE, "ACC-8"));
    }
}