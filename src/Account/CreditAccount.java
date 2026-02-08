package Account;

import Person.User;

import java.io.Serializable;
import java.util.InputMismatchException;
import java.util.Scanner;

public abstract class CreditAccount extends BankAccount implements Serializable {
    protected double creditLimit = 0.0;
    protected double creditPercentage = 0.0;

    public CreditAccount(String entity, String office, String accNumber, String dc, String IBAN,
                         String accountAlias, double creditLimit, double creditPercentage) {
        super(entity, office, accNumber, dc, IBAN, accountAlias);
        this.creditLimit = creditLimit;
        this.creditPercentage = creditPercentage;
    }

    // Getter para creditLimit
    public double getCreditLimit() {
        return creditLimit;
    }

    @Override
    public void deposit(double amount) {
        double saldoAnterior = this.balance;
        this.balance += amount;
        this.addMovement("Deposit", amount, "Déposito de efectivo en ", "cuenta bancaria");
        System.out.println("Deposited " + amount + "€");
        System.out.println("Balance before: " + saldoAnterior + "€");
        System.out.println("New Balance: " + this.balance + "€");
    }

    @Override
    public void withdraw(double amount) {
        double available = this.balance + this.creditLimit;
        if (amount <= available) {
            this.balance -= amount;
            System.out.println("Successfully withdrew " + amount + "€. Remaining balance: " + this.balance + "€");
            System.out.println("Límite restante: " + (creditLimit + this.balance));
        } else {
            System.out.println("Transaction failed: Insufficient funds or invalid amount.");
        }
    }

    @Override
    public void transfer(double amount, BankAccount destination) {
        if (amount <= (this.balance + this.creditLimit)) {
            this.balance -= amount;
            destination.setBalance(destination.getBalance() + amount);
            System.out.println("Transfer of " + amount + "€ sent. New balance: " + this.balance + "€");
        } else {
            System.out.println("Transfer failed: Insufficient funds.");
        }
    }

    @Override
    public void rechargeSIM(double amount) {
        if (amount <= (this.balance + this.creditLimit)) {
            this.balance -= amount;
            System.out.println("Mobile top-up successful for " + amount + "€. Balance: " + this.balance + "€");
        } else {
            System.out.println("Recharge failed: Minimum is 5€ and you must have enough balance.");
        }
    }

    public void selectAccount(User user) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Select the account you want to use by typing the number of the option");
        for (int i = 0; i < user.bankAccounts.size(); i++) {
            String aliasBA = user.bankAccounts.get(i).accountAlias;
            System.out.println("Option " + (i + 1) + ": " + aliasBA);
        }
        try {
            int option = sc.nextInt();
            sc.nextLine();
            BankAccount foundBankAccount = user.bankAccounts.get(option - 1);
            System.out.println("Selected account: " + foundBankAccount.accNumber + " Balance: " + foundBankAccount.balance);
        } catch (InputMismatchException e) {
            System.out.println(e.getMessage());
        }
    }
}