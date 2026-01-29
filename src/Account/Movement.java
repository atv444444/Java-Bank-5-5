package Account;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Movement implements Serializable {
    private String type = "";
    private double monto = (double)0.0F;
    private double balanceAfter = (double)0.0F;
    private LocalDateTime timestamp;
    private String description = "";
    private String targetAccount = "";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");

    public Movement(String type, double monto, double balanceAfter, String description, String targetAccount) {
        this.type = type;
        this.monto = monto;
        this.balanceAfter = balanceAfter;
        this.timestamp = LocalDateTime.now();
        this.description = description;
        this.targetAccount = targetAccount;
    }

    public String getType() {
        return this.type;
    }

    public double getMonto() {
        return this.monto;
    }

    public double getBalanceAfter() {
        return this.balanceAfter;
    }

    public LocalDateTime getTimestamp() {
        return this.timestamp;
    }

    public String getDescription() {
        return this.description;
    }

    public String getTargetAccount() {
        return this.targetAccount;
    }

    public String toString() {
        String formattedTime = this.timestamp.format(FORMATTER);
        String sign = !this.type.equals("Deposit") && !this.type.equals("Transfer") ? "-" : "+";
        StringBuilder sb = new StringBuilder();
        sb.append(formattedTime).append(" | ").append(String.format("%-12s", this.type)).append(" | ").append(sign).append(String.format("%10.2f€", Math.abs(this.monto))).append(" | ").append(String.format("Saldo: %10.2f€", this.balanceAfter));
        if (this.description != null && !this.description.isEmpty()) {
            sb.append(" | ").append(this.description);
        }

        if (this.targetAccount != null && !this.targetAccount.isEmpty()) {
            sb.append(" | A: ").append(this.targetAccount);
        }

        return sb.toString();
    }

    public String getTypeTranslated() {
        switch (this.type) {
            case "Deposit" -> {
                return "Déposito";
            }
            case "Withdraw" -> {
                return "Retiro";
            }
            case "Transfer out" -> {
                return "Transferencia enviada";
            }
            case "Transfer in" -> {
                return "Transferencia recibida";
            }
            case "Recharge" -> {
                return "Recarga SIM";
            }
            case "Account creation" -> {
                return "Creación de cuenta";
            }
            default -> {
                return this.type;
            }
        }
    }
}

