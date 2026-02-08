

package Account;

import java.io.Serializable;

interface Accounting {
    void deposit(double amount);

    void withdraw(double amount);

    void transfer(double amount, BankAccount account);

    void rechargeSIM(double amount);
}

