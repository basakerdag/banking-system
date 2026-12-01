package bank.service;

import bank.account.Account;
import bank.exception.AccountFrozenException;
import bank.exception.AccountNotFoundException;
import bank.exception.BankException;
import bank.exception.CustomerNotFoundException;
import bank.factory.AccountFactory;
import bank.model.AccountStatus;
import bank.model.AccountType;
import bank.model.Customer;
import bank.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class Bank {

    private final AccountFactory accountFactory;
    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private int nextAccountNumber = 1;

    public Bank(AccountFactory accountFactory) {
        this.accountFactory = accountFactory;
    }

    public Customer registerCustomer(String id, String name) {
        if (customers.containsKey(id)) {
            throw new BankException("Customer with id " + id + " is already registered.");
        }
        Customer customer = new Customer(id, name);
        customers.put(id, customer);
        return customer;
    }

    public Customer findCustomer(String id) {
        Customer customer = customers.get(id);
        if (customer == null) {
            throw new CustomerNotFoundException("No customer found with id " + id + ".");
        }
        return customer;
    }

    public Account openAccount(String customerId, AccountType type) {
        Customer owner = findCustomer(customerId);
        String accountNumber = "ACC-" + nextAccountNumber++;
        Account account = accountFactory.create(type, accountNumber, owner);
        accounts.put(accountNumber, account);
        return account;
    }

    public Account findAccount(String accountNumber) {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("No account found with number " + accountNumber + ".");
        }
        return account;
    }

    public void deposit(String accountNumber, BigDecimal amount, LocalDate date) {
        findAccount(accountNumber).deposit(amount, date);
    }

    public void withdraw(String accountNumber, BigDecimal amount, LocalDate date) {
        findAccount(accountNumber).withdraw(amount, date);
    }

        public void transfer(String fromNumber, String toNumber, BigDecimal amount, LocalDate date) {
        if (fromNumber.equals(toNumber)) {
            throw new BankException("Cannot transfer money to the same account.");
        }
        Account from = findAccount(fromNumber);
        Account to = findAccount(toNumber);
        if (to.getStatus() == AccountStatus.FROZEN) {
            throw new AccountFrozenException(
                    "Account " + toNumber + " is frozen and cannot receive transfers.");
        }
        from.transferOut(amount, date, toNumber);
        to.transferIn(amount, date, fromNumber);
    }

    public List<Transaction> getTransactionHistory(String accountNumber) {
        return findAccount(accountNumber).getTransactions();
    }

    public void freezeAccount(String accountNumber) {
        findAccount(accountNumber).freeze();
    }

    public void unfreezeAccount(String accountNumber) {
        findAccount(accountNumber).unfreeze();
    }

    public void applyMonthlyInterest(LocalDate date) {
        for (Account account : accounts.values()) {
            if (account.getStatus() == AccountStatus.ACTIVE) {
                account.applyMonthlyInterest(date);
            }
        }
    }
}