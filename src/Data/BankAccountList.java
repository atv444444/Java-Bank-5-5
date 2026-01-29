package Data;

import Account.BankAccount;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class BankAccountList implements Serializable {
    private List<BankAccount> accounts;

    public BankAccountList() {
        this.accounts = new ArrayList();
    }

    public BankAccountList(List<BankAccount> accounts) {
        this.accounts = (List<BankAccount>)(accounts != null ? accounts : new ArrayList());
    }

    public List<BankAccount> getAccounts() {
        return this.accounts;
    }

    public void setAccounts(List<BankAccount> accounts) {
        this.accounts = (List<BankAccount>)(accounts != null ? accounts : new ArrayList());
    }

    public void addAccount(BankAccount account) {
        this.accounts.add(account);
    }
}
