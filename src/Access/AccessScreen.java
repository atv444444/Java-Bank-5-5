//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package Access;

import Account.BankAccount;
import Data.DataPersistence;
import Person.Employee;
import Person.Gerente;
import Person.Person;
import Person.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AccessScreen {
    ArrayList<Person> people = new ArrayList();
    ArrayList<BankAccount> accounts = new ArrayList();
    Scanner sc;

    public AccessScreen() {
        this.sc = new Scanner(System.in);
        DataPersistence.DataContainer data = DataPersistence.loadAllData();
        if (data.people != null) {
            this.people.addAll(data.people);
        }

        if (data.accounts != null) {
            this.accounts.addAll(data.accounts);
        }

        if (this.people.isEmpty()) {
            this.people.add(new Gerente("admin", "Admin123@", "01/01/1980", 1));
        }

    }

    public void menu() {
        int option = 0;

        while(option != 3) {
            System.out.println("\n--- JAVABANK ACCESS ---");
            System.out.println("1. Log In");
            System.out.println("2. Create Account (Staff only)");
            System.out.println("3. Close Application");
            if (this.sc.hasNextInt()) {
                option = this.sc.nextInt();
                this.sc.nextLine();
                if (option == 1) {
                    this.login();
                }

                if (option == 2) {
                    System.out.println("Please Log In as Employee/Manager to create accounts.");
                }
            }
        }

    }

    public void login() {
        System.out.println("Enter name: ");
        String name = this.sc.nextLine();
        Person currentUser = null;

        for(Person p : this.people) {
            if (p.name.equalsIgnoreCase(name)) {
                currentUser = p;
                break;
            }
        }

        if (currentUser == null) {
            System.out.println("User not found.");
        } else if (!currentUser.active) {
            System.out.println("Cuenta bloqueada. Contacte con su banco.");
        } else {
            int intentos = 0;

            while(intentos < 3) {
                System.out.println("Enter password: ");
                String pass = this.sc.nextLine();
                if (pass.equals(currentUser.password)) {
                    System.out.println("Login successful!");
                    if (currentUser instanceof Gerente) {
                        this.menuGerente((Gerente)currentUser);
                    } else if (currentUser instanceof Employee) {
                        this.menuEmpleado((Employee)currentUser);
                    } else if (currentUser instanceof User) {
                        this.accountMenu((User)currentUser);
                    }

                    return;
                }

                ++intentos;
                System.out.println("Incorrect password. Attempts left: " + (3 - intentos));
            }

            if (intentos >= 3) {
                currentUser.active = false;
                System.out.println("Cuenta bloqueada por seguridad.");
                DataPersistence.savePerson(this.people);
            }

        }
    }

    private BankAccount selectUserAccount(User user) {
        // $FF: Couldn't be decompiled
    }

    private long getNextAccountNumber() {
        // $FF: Couldn't be decompiled
    }

    public void accountMenu(User currentUser) {
        // $FF: Couldn't be decompiled
    }

    public void viewBalance(User user) {
        // $FF: Couldn't be decompiled
    }

    public void deposit(User currentUser) {
        // $FF: Couldn't be decompiled
    }

    public void withdraw(User currentUser) {
        // $FF: Couldn't be decompiled
    }

    public void rechargeSIM(User currentUser) {
        // $FF: Couldn't be decompiled
    }

    public void transfer(User user) {
        // $FF: Couldn't be decompiled
    }

    public void showMovementHistory(User user) {
        // $FF: Couldn't be decompiled
    }

    public void menuEmpleado(Employee currentEmp) {
        // $FF: Couldn't be decompiled
    }

    public void menuGerente(Gerente currentGer) {
        // $FF: Couldn't be decompiled
    }

    public void createAccountForUser() {
        // $FF: Couldn't be decompiled
    }
}

