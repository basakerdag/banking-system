package test.bank.factory;

import bank.account.Account;
import bank.account.CheckingAccount;
import bank.account.SavingsAccount;
import bank.exception.BankException;
import bank.factory.AccountFactory;
import bank.model.AccountType;
import bank.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountFactoryTest {

    private AccountFactory factory;
    private Customer customer;

    @BeforeEach
    void setUp() {
        factory = new AccountFactory();
        customer = new Customer("C5", "Factory Customer");
    }

    @Test
    void create_checkingType_returnsCheckingAccount() {
        Account account = factory.create(AccountType.CHECKING, "ACC-10", customer);
        assertInstanceOf(CheckingAccount.class, account);
    }

    @Test
    void create_savingsType_returnsSavingsAccount() {
        Account account = factory.create(AccountType.SAVINGS, "ACC-11", customer);
        assertInstanceOf(SavingsAccount.class, account);
    }

    @Test
    void create_validInput_setsAccountNumberAndOwner() {
        Account account = factory.create(AccountType.CHECKING, "ACC-12", customer);
        assertEquals("ACC-12", account.getAccountNumber());
        assertEquals(customer, account.getOwner());
    }

    @Test
    void create_nullType_throwsBankException() {
        assertThrows(BankException.class,
                () -> factory.create(null, "ACC-13", customer));
    }
}