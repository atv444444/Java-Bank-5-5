package Account;

import java.io.Serializable;

public class StandartDebitAccount extends DebitAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    public StandartDebitAccount(String entity, String office, String accNumber, String dc, String IBAN, String alias) {
        super(entity, office, accNumber, dc, IBAN, alias);
    }

    public void deposit(double amount) {
        if (amount > (double)0.0F) {
            this.balance += amount;
            this.addMovement("DEPOSIT", amount, "Ingreso en efectivo", "");
        }

    }

    public void withdraw(double amount) {
        if (amount > (double)0.0F && this.balance >= amount) {
            this.balance -= amount;
            this.addMovement("WITHDRAW", amount, "Retirada de efectivo", "");
        } else {
            System.out.println("Saldo insuficiente.");
        }

    }

    public void transfer(double amount, BankAccount target) {
        if (amount > (double)0.0F && this.balance >= amount) {
            this.balance -= amount;
            target.setBalance(target.getBalance() + amount);
            this.addMovement("TRANSFER_OUT", amount, "Transferencia enviada", target.getIBAN());
            target.addMovement("TRANSFER_IN", amount, "Transferencia recibida", this.getIBAN());
        }

    }

    public void rechargeSIM(double amount) {
        if (this.balance >= amount) {
            this.balance -= amount;
            this.addMovement("SIM_RECHARGE", amount, "Recarga de móvil", "");
        }

    }
}

