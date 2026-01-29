package Account;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public abstract class BankAccount implements Accounting, Serializable {
    private static final long serialVersionUID = 1L;
    public String entity;
    public String office;
    public String dc;
    public String accNumber;
    public String IBAN;
    public String accountAlias;
    public double balance;
    protected transient Scanner sc;
    public List<Movement> movements;

    public BankAccount(String entity, String office, String accNumber, String dc, String IBAN, String accountAlias) {
        this.entity = "9999";
        this.office = "8888";
        this.dc = "";
        this.accNumber = "";
        this.IBAN = "";
        this.accountAlias = "";
        this.balance = (double)0.0F;
        this.sc = new Scanner(System.in);
        this.movements = new ArrayList();
        this.entity = entity;
        this.office = office;
        this.accNumber = accNumber;
        this.dc = dc;
        this.IBAN = IBAN;
        this.accountAlias = accountAlias;
        this.balance = (double)0.0F;
    }

    public BankAccount(String entity, String office, String accNumber, String dc, String IBAN) {
        this(entity, office, accNumber, dc, IBAN, "Account " + accNumber);
    }

    public static String calcDC(String entidad, String oficina, String cuenta) {
        String e = String.format("%04d", Integer.parseInt(entidad));
        String o = String.format("%04d", Integer.parseInt(oficina));
        String c = String.format("%010d", Long.parseLong(cuenta));
        int[] w1 = new int[]{4, 8, 5, 10, 9, 7, 3, 6};
        int[] w2 = new int[]{1, 2, 4, 8, 5, 10, 9, 7, 3, 6};
        String bloque1 = "00" + e + o;
        int suma1 = 0;

        for(int i = 0; i < 8; ++i) {
            suma1 += (bloque1.charAt(i) - 48) * w1[i];
        }

        int d1 = 11 - suma1 % 11;
        if (d1 == 11) {
            d1 = 0;
        } else if (d1 == 10) {
            d1 = 1;
        }

        int suma2 = 0;

        for(int i = 0; i < 10; ++i) {
            suma2 += (c.charAt(i) - 48) * w2[i];
        }

        int d2 = 11 - suma2 % 11;
        if (d2 == 11) {
            d2 = 0;
        } else if (d2 == 10) {
            d2 = 1;
        }

        return "" + d1 + d2;
    }

    public static String calcIBAN(String entity, String office, String accNumber) {
        String dc = calcDC(entity, office, accNumber);
        String bban = entity + office + dc + accNumber;
        String numeric = bban + "142800";
        BigInteger num = new BigInteger(numeric);
        int resto = num.mod(BigInteger.valueOf(97L)).intValue();
        int cd = 98 - resto;
        String var10000 = String.format("%02d", cd);
        return "ES" + var10000 + bban;
    }

    public String changeAccountAlias() {
        if (this.sc == null) {
            this.sc = new Scanner(System.in);
        }

        System.out.println("Do you want to give an alias to your account? (yes/no)");
        String check = this.sc.nextLine();
        if (check.equalsIgnoreCase("yes") || check.equalsIgnoreCase("si")) {
            System.out.print("Introduce the new alias: ");
            this.accountAlias = this.sc.nextLine();
        }

        return this.accountAlias;
    }

    public abstract void deposit(double var1);

    public abstract void withdraw(double var1);

    public abstract void transfer(double var1, BankAccount var3);

    public abstract void rechargeSIM(double var1);

    public void addMovement(String type, double monto, String description, String targetAccount) {
        Movement movement = new Movement(type, monto, this.balance, description, targetAccount);
        this.movements.add(movement);
    }

    public void showMovementHistory() {
        if (this.movements.isEmpty()) {
            System.out.println("No movement history.");
        } else {
            System.out.println("\n**** Movements History: " + this.accountAlias + " (" + this.IBAN + ") ****");

            for(int i = this.movements.size() - 1; i >= 0; --i) {
                System.out.println(this.movements.get(i));
            }

        }
    }

    public String getIBAN() {
        return this.IBAN;
    }

    public double getBalance() {
        return this.balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}

