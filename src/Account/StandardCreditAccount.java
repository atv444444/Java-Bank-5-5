package Account;

import java.io.Serializable;

public class StandartCreditAccount extends CreditAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    public StandartCreditAccount(String entity, String office, String accNumber, String dc, String IBAN, String alias, double limit, double percentage) {
        super(entity, office, accNumber, dc, IBAN, alias, limit, percentage);
    }

    public void deposit(double amount) {
        this.balance += amount;
        this.addMovement("CREDIT_PAYMENT", amount, "Abono a cuenta crédito", "");
    }

    public void withdraw(double amount) {
        if (this.balance + this.creditLimit >= amount) {
            this.balance -= amount;
            this.addMovement("CREDIT_WITHDRAW", amount, "Cargo de crédito", "");
        }

    }

    public void transfer(double amount, BankAccount target) {
        if (this.balance + this.creditLimit >= amount) {
            this.balance -= amount;
            target.setBalance(target.getBalance() + amount);
            this.addMovement("TRANSFER_OUT", amount, "Transf. Crédito", target.getIBAN());
        }

    }

    public void rechargeSIM(double amount) {
        if (this.balance + this.creditLimit >= amount) {
            this.balance -= amount;
            this.addMovement("SIM_RECHARGE", amount, "Recarga móvil crédito", "");
        }

    }
}
