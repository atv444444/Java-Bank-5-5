package Account;

import java.io.Serializable;
/**
 * Representa una cuenta de crédito con límites basados en niveles (Sueños).
 * Permite disponer de capital hasta un límite mensual.
 * * @author Gemini
 * @version 2.0
 */
public class StandardCreditAccount extends CreditAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    private int creditLevel;
    private int monthsInDebt;
    /**
     * Constructor para crear una cuenta de crédito basada en niveles.
     * * @param entity Entidad bancaria (9999)
     * @param office Oficina (8888)
     * @param accNumber Número de cuenta correlativo
     * @param dc Dígito de control
     * @param IBAN Código IBAN completo
     * @param alias Alias de la cuenta
     * @param level Nivel de crédito (1: 500, 2: 1000, 3: 5000)
     */
    public StandardCreditAccount(String entity, String office, String accNumber, String dc, String IBAN, String alias, int level) {
        // Llamamos al constructor de CreditAccount con el límite correspondiente al nivel
        super(entity, office, accNumber, dc, IBAN, alias, getLimitByLevel(level), 0.0);
        this.creditLevel = level;
        this.monthsInDebt = 0;
    }
    private static double getLimitByLevel(int level) {
        return switch (level) {
            case 1 -> 500.0;
            case 2 -> 1000.0;
            case 3 -> 5000.0;
            default -> 500.0;
        };
    }
    /**
     * @return El número de meses que la cuenta ha permanecido con saldo negativo.
     */
    public int getMonthsInDebt() { return monthsInDebt; }

    /**
     * Incrementa o resetea el contador de meses de deuda.
     * @param months Meses a establecer
     */
    public void setMonthsInDebt(int months) { this.monthsInDebt = months; }

    @Override
    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            addMovement("CREDIT_DEPOSIT", amount, "Abono a cuenta de crédito", "");
            if (this.balance >= 0) monthsInDebt = 0; // Si salda la deuda, reseteamos
        }
    }

    @Override
    public void withdraw(double amount) {
        // Si tiene deuda de meses anteriores, no puede usar el crédito
        if (monthsInDebt >= 1) {
            System.out.println("CRÉDITO BLOQUEADO: Debe saldar la deuda del mes anterior.");
            return;
        }
        // El balance en crédito puede bajar hasta el -creditLimit
        if (this.balance - amount >= -this.creditLimit) {
            this.balance -= amount;
            addMovement("CREDIT_WITHDRAW", -amount, "Disposición de crédito", "");
        } else {
            System.out.println("Límite de crédito nivel " + creditLevel + " excedido.");
        }
    }
    @Override
    public void transfer(double amount, BankAccount target) {
        if (monthsInDebt >= 1) {
            System.out.println("TRANSFERENCIA BLOQUEADA: Cuenta en mora.");
            return;
        }
        if (this.balance - amount >= -this.creditLimit) {
            this.balance -= amount;
            target.setBalance(target.getBalance() + amount);
            addMovement("TRANSFER_OUT", -amount, "Transferencia de crédito enviada", target.getIBAN());
            target.addMovement("TRANSFER_IN", amount, "Transferencia de crédito recibida", this.getIBAN());
        }
    }

    @Override
    public void rechargeSIM(double amount) {
        if (this.balance - amount >= -this.creditLimit) {
            this.balance -= amount;
            addMovement("SIM_RECHARGE", -amount, "Recarga móvil con crédito", "");
        }
    }
}