package Account;

import java.util.InputMismatchException;
import java.util.Scanner;

public abstract class DebitAccount extends BankAccount {
    Scanner sc;

    public DebitAccount(String entity, String office, String accNumber, String dc, String IBAN, String accountAlias) {
        super(entity, office, accNumber, dc, IBAN, accountAlias);
        this.sc = new Scanner(System.in);
    }

    public DebitAccount(String entity, String office, String accNumber, String dc, String IBAN) {
        super(entity, office, accNumber, dc, IBAN);
        this.sc = new Scanner(System.in);
    }

    public void deposit(double amount) {
        double saldoAnterior = this.balance;
        this.balance += (double)amount;
        this.addMovement("Deposit", (double)amount, "Déposito de efectivo en ", "cuenta bancaria");
        System.out.println("Deposited " + amount + "€");
        System.out.println("Balance before: " + saldoAnterior + "€");
        System.out.println("New Balance: " + this.balance + "€");
    }

    public void withdraw(double amount) {
        if (this.balance < (double)amount) {
            System.out.println("Insufficient funds");
        } else {
            double saldoAnterior = this.balance;
            this.balance -= (double)amount;
            this.addMovement("Withdraw", (double)amount, "Retiro en cajero de: ", "€");
            System.out.println("Operation successful");
            System.out.println("Balance after: " + saldoAnterior + "€");
            System.out.println("New balance is: " + this.balance);
        }

    }

    public void transfer(double amount, BankAccount destination) {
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
        }

    }

    public void rechargeSIM(double amount) {
        try {
            System.out.println("Input the destination phone number\n");

            String number;
            for(number = this.sc.nextLine(); number.length() != 9 || !number.matches("\\d+"); number = this.sc.nextLine()) {
                System.out.println("Please enter a valid phone number (9 digits)\n");
            }

            if (this.balance >= (double)amount) {
                this.balance -= (double)amount;
                this.addMovement("Recharge", (double)amount, "Recarga SIM al número ", " " + number);
                System.out.println("Recharge succesful for number: " + number);
                System.out.println("Amount: " + amount);
                System.out.println("New balance: " + this.balance);
            } else {
                System.out.println("Insufficient funds.");
            }
        } catch (InputMismatchException e) {
            System.out.println(e.getMessage());
        }

    }
}

