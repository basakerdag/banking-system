package bank.factory;

import bank.account.Account;
import bank.account.CheckingAccount;
import bank.account.SavingsAccount;
import bank.exception.BankException;
import bank.model.AccountType;
import bank.model.Customer;

public class AccountFactory {

    public Account create(AccountType type, String accountNumber, Customer owner) {
        if (type == null) {
            throw new BankException("Account type must be given.");
        }
        switch (type) {
            case CHECKING:
                return new CheckingAccount(accountNumber, owner);
            case SAVINGS:
                return new SavingsAccount(accountNumber, owner);
            default:
                throw new BankException("Unsupported account type: " + type);
        }
    }
}