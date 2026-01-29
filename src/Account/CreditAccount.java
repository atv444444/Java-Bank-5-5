package Account;

import Person.User;
import java.util.InputMismatchException;
import java.util.Scanner;

public abstract class CreditAccount extends BankAccount {
    double creditLimit = (double)0.0F;
    double creditPercentage = (double)0.0F;

    public CreditAccount(String entity, String office, String accNumber, String dc, String IBAN, String accountAlias, double creditLimit, double creditPercentage) {
        super(entity, office, accNumber, dc, IBAN, accountAlias);
        this.creditLimit = creditLimit;
        this.creditPercentage = creditPercentage;
    }

    public void deposit(int amount) {
        double saldoAnterior = this.balance;
        this.balance += (double)amount;
        this.addMovement("Deposit", (double)amount, "Déposito de efectivo en ", "cuenta bancaria");
        System.out.println("Deposited " + amount + "€");
        System.out.println("Balance before: " + saldoAnterior + "€");
        System.out.println("New Balance: " + this.balance + "€");
    }

    public void withdraw(int amount) {
        double available = this.balance + this.creditLimit;
        if ((double)amount <= available) {
            this.balance -= (double)amount;
            System.out.println("Successfully withdrew " + amount + "€. Remaining balance: " + this.balance + "€");
            double var10001 = this.creditLimit + this.balance;
            System.out.println("Límite restante: " + var10001);
        } else {
            System.out.println("Transaction failed: Insufficient funds or invalid amount.");
        }

    }

    public void transfer(double amount, BankAccount destination) {
        if (amount <= this.balance + this.creditLimit) {
            this.balance -= amount;
            destination.balance += amount;
            System.out.println("Transfer of " + amount + "€ sent. New balance: " + this.balance + "€");
        } else {
            System.out.println("Transfer failed: Insufficient funds.");
        }

    }

    public void rechargeSIM(int amount) {
        if ((double)amount <= this.balance + this.creditLimit) {
            this.balance -= (double)amount;
            System.out.println("Mobile top-up successful for " + amount + "€. Balance: " + this.balance + "€");
        } else {
            System.out.println("Recharge failed: Minimum is 5€ and you must have enough balance.");
        }

    }

    public void selectAccount(User user) {
        Scanner sc = new Scanner(System.in);
        BankAccount foundBankAccount = null;
        System.out.println("Select the account you want to use by typing the number of the option");

        for(int i = 0; i < user.bankAccounts.size(); ++i) {
            String aliasBA = ((BankAccount)user.bankAccounts.get(i)).accountAlias;
            System.out.println("Option " + (i + 1) + ": " + aliasBA);
        }

        try {
            int option = sc.nextInt();
            sc.nextLine();
            foundBankAccount = (BankAccount)user.bankAccounts.get(option - 1);
            System.out.println("Selected account: " + foundBankAccount.accNumber + " Balance: " + foundBankAccount.balance);
        } catch (InputMismatchException e) {
            System.out.println(e.getMessage());
        }

    }
}

