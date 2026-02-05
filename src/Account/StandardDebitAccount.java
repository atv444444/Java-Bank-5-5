package Account;

import java.io.Serializable;

/**
 * Cuenta de débito estándar que permite operaciones solo si hay saldo disponible.
 * Sujeta a bloqueos por morosidad en otras cuentas del titular.
 */
public class StandardDebitAccount extends DebitAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    private boolean blockedByDebt = false;

    public StandardDebitAccount(String entity, String office, String accNumber, String dc, String IBAN, String alias) {
        super(entity, office, accNumber, dc, IBAN, alias);
    }

    /**
     * Bloquea o desbloquea las salidas de capital de la cuenta.
     * @param blocked true para bloquear por deuda persistente.
     */
    public void setBlockedByDebt(boolean blocked) { this.blockedByDebt = blocked; }

    @Override
    public void withdraw(double amount) {
        if (blockedByDebt) {
            System.out.println("OPERACIÓN BLOQUEADA: Deuda persistente en su cuenta de crédito.");
            return;
        }
        if (amount > 0 && this.balance >= amount) {
            this.balance -= amount;
            addMovement("WITHDRAW", -amount, "Retirada de efectivo", "");
        } else {
            System.out.println("Saldo insuficiente.");
        }
    }

    @Override
    public void transfer(double amount, BankAccount target) {
        if (blockedByDebt) {
            System.out.println("TRANSFERENCIA BLOQUEADA por política de morosidad.");
            return;
        }
        if (amount > 0 && this.balance >= amount) {
            this.balance -= amount;
            target.setBalance(target.getBalance() + amount);
            addMovement("TRANSFER_OUT", -amount, "Transferencia enviada", target.getIBAN());
            target.addMovement("TRANSFER_IN", amount, "Transferencia recibida", this.getIBAN());
        }
    }

    @Override
    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            addMovement("DEPOSIT", amount, "Ingreso en efectivo", "");
        }
    }

    @Override
    public void rechargeSIM(double amount) {
        if (!blockedByDebt && this.balance >= amount) {
            this.balance -= amount;
            addMovement("SIM_RECHARGE", -amount, "Recarga de móvil", "");
        }
    }
}