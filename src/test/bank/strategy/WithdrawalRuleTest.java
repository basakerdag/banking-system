package test.bank.strategy;

import bank.account.CheckingAccount;
import bank.account.SavingsAccount;
import bank.exception.InsufficientFundsException;
import bank.exception.WithdrawalLimitExceededException;
import bank.model.Customer;
import bank.strategy.MonthlyLimitWithdrawalRule;
import bank.strategy.OverdraftWithdrawalRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WithdrawalRuleTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 2);

    private CheckingAccount checking;
    private SavingsAccount savings;
    private OverdraftWithdrawalRule overdraftRule;
    private MonthlyLimitWithdrawalRule monthlyRule;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("C8", "Rule Customer");
        checking = new CheckingAccount("CHK-5", customer);
        savings = new SavingsAccount("SAV-4", customer);
        savings.deposit(new BigDecimal("100.00"), DATE);
        overdraftRule = new OverdraftWithdrawalRule(new BigDecimal("500.00"));
        monthlyRule = new MonthlyLimitWithdrawalRule(2);
    }

    @Test
    void overdraftRule_amountEqualToLimit_doesNotThrow() {
        assertDoesNotThrow(
                () -> overdraftRule.validate(checking, new BigDecimal("500.00"), DATE));
    }

    @Test
    void overdraftRule_amountAboveLimit_throwsInsufficientFundsException() {
        assertThrows(InsufficientFundsException.class,
                () -> overdraftRule.validate(checking, new BigDecimal("500.01"), DATE));
    }

    @Test
    void monthlyRule_amountEqualToBalance_doesNotThrow() {
        assertDoesNotThrow(
                () -> monthlyRule.validate(savings, new BigDecimal("100.00"), DATE));
    }

    @Test
    void monthlyRule_amountAboveBalance_throwsInsufficientFundsException() {
        assertThrows(InsufficientFundsException.class,
                () -> monthlyRule.validate(savings, new BigDecimal("100.01"), DATE));
    }

    @Test
    void monthlyRule_belowMonthlyLimit_doesNotThrow() {
        savings.withdraw(new BigDecimal("10.00"), DATE);
        assertDoesNotThrow(
                () -> monthlyRule.validate(savings, new BigDecimal("10.00"), DATE));
    }

    @Test
    void monthlyRule_atMonthlyLimit_throwsWithdrawalLimitExceededException() {
        savings.withdraw(new BigDecimal("10.00"), DATE);
        savings.withdraw(new BigDecimal("10.00"), DATE);
        assertThrows(WithdrawalLimitExceededException.class,
                () -> monthlyRule.validate(savings, new BigDecimal("10.00"), DATE));
    }
}