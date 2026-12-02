package test.bank.strategy;

import bank.strategy.FixedRateInterest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FixedRateInterestTest {

    private FixedRateInterest interest;

    @BeforeEach
    void setUp() {
        interest = new FixedRateInterest(new BigDecimal("0.01"));
    }

    @Test
    void calculateMonthlyInterest_positiveBalance_multipliesByRate() {
        BigDecimal result = interest.calculateMonthlyInterest(new BigDecimal("1000.00"));
        assertEquals(new BigDecimal("10.00"), result);
    }

    @Test
    void calculateMonthlyInterest_halfCent_roundsUp() {
        BigDecimal result = interest.calculateMonthlyInterest(new BigDecimal("100.50"));
        assertEquals(new BigDecimal("1.01"), result);
    }

    @Test
    void calculateMonthlyInterest_zeroBalance_returnsZero() {
        BigDecimal result = interest.calculateMonthlyInterest(BigDecimal.ZERO);
        assertEquals(0, BigDecimal.ZERO.compareTo(result));
    }

    @Test
    void calculateMonthlyInterest_negativeBalance_returnsZero() {
        BigDecimal result = interest.calculateMonthlyInterest(new BigDecimal("-300.00"));
        assertEquals(0, BigDecimal.ZERO.compareTo(result));
    }
}