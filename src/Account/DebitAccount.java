package Account;

import java.io.Serializable;
import java.util.Scanner;

public abstract class DebitAccount extends BankAccount implements Serializable {

    public DebitAccount(String entity, String office, String accNumber, String dc, String IBAN, String accountAlias) {
        super(entity, office, accNumber, dc, IBAN, accountAlias);
    }

    public DebitAccount(String entity, String office, String accNumber, String dc, String IBAN) {
        super(entity, office, accNumber, dc, IBAN);
    }

    public void deposit(double amount) {
        this.balance += (double)amount;
        this.addMovement("Deposit", (double)amount, "Déposito de efectivo en ", "cuenta bancaria");
    }

    public void withdraw(double amount) {
        if (this.balance >= amount) {
            this.balance -= amount;
            this.addMovement("Withdraw", -amount, "Withdraw without scanner", "");
        } else {
            System.out.println("Insufficient funds");
        }
    }

    public void transfer(double amount, BankAccount destination) {
        if (this.balance >= amount) {
            this.balance -= amount;
            this.addMovement("Withdraw", -amount, "Withdraw without scanner", "");
        } else {
            System.out.println("Insufficient funds");
        }
    /**
        try {
            System.out.println("Please enter the destination account number\n");
            String destinationAcc = this.sc.nextLine();
            System.out.println("Please enter the amount to be transferred (With decimals)\n");
            amount = this.sc.nextDouble();
            if(amount > this.balance){
                System.out.println("Insufficient funds");
            } else {
                // Realizar transferencia
                this.balance -= amount;
                destinationAcc += amount;

                // Registrar movimiento en cuenta origen
                this.addMovement("Transfer out", 0.0, "Transferencia a cuenta ", "Esta cuenta" + destinationAcc);

                // Registrar movimiento en cuenta destino
                destination.addMovement("Transfer in", amount, "Transferencia de cuenta ", this.getIBAN());

                System.out.println("Operation successful");
                System.out.println("New balance in " + this.accNumber + " is: " + this.balance);
                System.out.println("New balance in " + destinationAcc + " is: " + destination.getIBAN());
            }
        } catch (InputMismatchException e) {
            System.out.println(e.getMessage());
        }*/

    }

    public void rechargeSIM(double amount) {

            if (this.balance >= (double)amount) {
                this.balance -= (double)amount;
                this.addMovement("Recharge", (double)amount, "Recarga SIM al número ", "");
            } else {
                System.out.println("Insufficient funds.");
            }

    }
}

