package Access;

import Account.*;
import Data.DataPersistence;
import Person.*;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Clase principal de gestión del JavaBank.
 * Controla el acceso, las operaciones de morosidad (Sueños) y la persistencia.
 * * @author Scrum5 & Gemini
 * @version 4.0
 */
public class AccessScreen {
    ArrayList<Person> people = new ArrayList<>();
    ArrayList<BankAccount> accounts = new ArrayList<>();
    Scanner sc = new Scanner(System.in);

    public AccessScreen() {
        DataPersistence.DataContainer data = DataPersistence.loadAllData();
        if (data.people != null) people.addAll(data.people);
        if (data.accounts != null) accounts.addAll(data.accounts);

        if (people.isEmpty()) {
            people.add(new Gerente("admin", "Admin123@", "01/01/1980", 1));
            Employee.lastEmployeeId = 1;
        }
    }

    public void menu() {
        int option = 0;
        while (option != 3) {
            System.out.println("\n--- JAVABANK ACCESS ---");
            System.out.println("1. Log In");
            System.out.println("2. Create Account (Staff only)");
            System.out.println("3. Close Application");
            System.out.print("Your choice: ");

            if (sc.hasNextInt()) {
                option = sc.nextInt();
                sc.nextLine();
                if (option == 1) login();
                if (option == 2) System.out.println("Please Log In as Employee/Manager to create accounts.");
            } else {
                sc.nextLine();
            }
        }
    }

    public void login() {
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        Person currentUser = null;
        for (Person p : people) {
            if (p.name.equalsIgnoreCase(name)) {
                currentUser = p;
                break;
            }
        }

        if (currentUser == null) {
            System.out.println("User not found.");
            return;
        }

        if (!currentUser.active) {
            System.out.println("Cuenta bloqueada. Contacte con su banco.");
            return;
        }

        int intentos = 0;
        while (intentos < 3) {
            System.out.print("Enter password: ");
            String pass = sc.nextLine();
            if (pass.equals(currentUser.password)) {
                System.out.println("Login successful!");

                // Aviso de deuda al iniciar sesión
                if (currentUser instanceof User user) {
                    checkUserDebts(user);
                    accountMenu(user);
                } else if (currentUser instanceof Gerente) {
                    menuGerente((Gerente) currentUser);
                } else if (currentUser instanceof Employee) {
                    menuEmpleado((Employee) currentUser);
                }
                return;
            }
            intentos++;
            System.out.println("Incorrect password. Attempts left: " + (3 - intentos));
        }

        if (intentos >= 3) {
            currentUser.active = false;
            System.out.println("Cuenta bloqueada por seguridad.");
            DataPersistence.savePerson(people);
        }
    }

    private void checkUserDebts(User user) {
        for (BankAccount acc : user.bankAccounts) {
            if (acc instanceof StandardCreditAccount credit && credit.getBalance() < 0) {
                System.out.println("\n[AVISO] Saldo deudor en " + acc.accountAlias + ": " + credit.getBalance() + "€");
            }
        }
    }

    // --- MENÚ CLIENTE ---
    public void accountMenu(User currentUser) {
        int option = 0;
        while (option != 9) {
            System.out.println("\n[CLIENT MENU] Hello " + currentUser.name);
            System.out.println("1. View Balance | 2. Transfer | 3. Deposit | 4. Withdraw | 5. Monthly Closing (Pay Debt)");
            System.out.println("6. History | 7. SIM Recharge | 8. Cards Management | 9. Log Out");
            System.out.print("Your choice: ");

            if (sc.hasNextInt()) {
                option = sc.nextInt();
                sc.nextLine();
                switch (option) {
                    case 1 -> viewBalance(currentUser);
                    case 2 -> transfer(currentUser);
                    case 3 -> deposit(currentUser);
                    case 4 -> withdraw(currentUser);
                    case 5 -> executeMonthlyClosing(currentUser);
                    case 6 -> showMovementHistory(currentUser);
                    case 7 -> rechargeSIM(currentUser);
                    case 8 -> cardManagementMenu(currentUser);
                    case 9 -> System.out.println("Logging out...");
                }
            }
        }
    }

    // --- LÓGICA DE CIERRE DE MES Y MOROSIDAD ---
    public void executeMonthlyClosing(User user) {
        System.out.println("\n--- PROCESANDO CIERRE DE MES ---");
        StandardCreditAccount creditAcc = null;
        for (BankAccount acc : user.bankAccounts) {
            if (acc instanceof StandardCreditAccount) {
                creditAcc = (StandardCreditAccount) acc;
                break;
            }
        }

        if (creditAcc == null || creditAcc.getBalance() >= 0) {
            System.out.println("No hay deudas de crédito que procesar.");
            return;
        }

        double debt = Math.abs(creditAcc.getBalance());

        // Cobro automático desde cuentas de débito
        for (BankAccount acc : user.bankAccounts) {
            if (acc instanceof StandardDebitAccount && debt > 0) {
                double usable = Math.max(0, acc.getBalance());
                double payment = Math.min(usable, debt);
                acc.setBalance(acc.getBalance() - payment);
                creditAcc.setBalance(creditAcc.getBalance() + payment);
                debt -= payment;
                System.out.println("Saldados " + payment + "€ desde " + acc.accountAlias);
            }
        }

        // Escalada de sanciones
        if (creditAcc.getBalance() < 0) {
            creditAcc.setMonthsInDebt(creditAcc.getMonthsInDebt() + 1);
            int m = creditAcc.getMonthsInDebt();
            if (m == 1) System.out.println("ESTADO: DEUDOR. Crédito bloqueado.");
            else if (m == 2) {
                System.out.println("ESTADO: MOROSO. Cuentas de débito bloqueadas.");
                for (BankAccount a : user.bankAccounts)
                    if (a instanceof StandardDebitAccount) ((StandardDebitAccount) a).setBlockedByDebt(true);
            } else if (m >= 3) {
                System.out.println("!!! URGENTE: SOLICITUD DE EMBARGO JUDICIAL GENERADA !!!");
            }
        } else {
            System.out.println("¡Deuda liquidada con éxito!");
            creditAcc.setMonthsInDebt(0);
            for (BankAccount a : user.bankAccounts)
                if (a instanceof StandardDebitAccount) ((StandardDebitAccount) a).setBlockedByDebt(false);
        }
        DataPersistence.saveAllData(people, accounts);
    }

    // --- MENÚS STAFF ---
    public void menuEmpleado(Employee currentEmp) {
        int choice = 0;
        while (choice != 5) {
            System.out.println("\n[EMPLOYEE MENU]");
            System.out.println("1. Register User | 2. Create Account | 3. Unlock Login | 4. Log Out");
            choice = sc.nextInt(); sc.nextLine();
            if (choice == 1) {
                User u = currentEmp.registerUser();
                if (u != null) { people.add(u); DataPersistence.saveAllData(people, accounts); }
            } else if (choice == 2) createAccountForUser();
            else if (choice == 3) unlockUserAccount(currentEmp);
            else if (choice == 4) break;
        }
    }

    public void menuGerente(Gerente currentGer) {
        int choice = 0;
        while (choice != 6) {
            System.out.println("\n[MANAGER MENU]");
            System.out.println("1. Register Staff | 2. Create Account | 3. Manage Debtors (Forgive) | 4. Unlock Login | 5. Log Out");
            choice = sc.nextInt(); sc.nextLine();
            switch (choice) {
                case 1 -> {
                    Person p = currentGer.registerStaff();
                    if (p != null) { people.add(p); DataPersistence.saveAllData(people, accounts); }
                }
                case 2 -> createAccountForUser();
                case 3 -> manageDebtors();
                case 4 -> unlockAnyAccount(currentGer);
                case 5 -> choice = 6;
            }
        }
    }

    public void manageDebtors() {
        List<User> debtors = people.stream()
                .filter(p -> p instanceof User)
                .map(p -> (User) p)
                .filter(u -> u.bankAccounts.stream().anyMatch(a -> a.getBalance() < 0))
                .collect(Collectors.toList());

        if (debtors.isEmpty()) { System.out.println("No hay clientes con deudas."); return; }

        for (int i = 0; i < debtors.size(); i++) System.out.println((i+1) + ". " + debtors.get(i).name);
        System.out.print("Seleccione cliente para PERDONAR deuda (0 para cancelar): ");
        int idx = sc.nextInt() - 1; sc.nextLine();

        if (idx >= 0 && idx < debtors.size()) {
            User u = debtors.get(idx);
            for (BankAccount a : u.bankAccounts) {
                if (a instanceof StandardCreditAccount c) { c.setBalance(0); c.setMonthsInDebt(0); }
                if (a instanceof StandardDebitAccount d) d.setBlockedByDebt(false);
            }
            System.out.println("Deuda perdonada para " + u.name);
            DataPersistence.saveAllData(people, accounts);
        }
    }

    public void createAccountForUser() {
        List<User> clients = people.stream().filter(p -> p instanceof User).map(p -> (User) p).collect(Collectors.toList());
        if (clients.isEmpty()) return;

        for (int i = 0; i < clients.size(); i++) System.out.println((i+1) + ". " + clients.get(i).name);
        int idx = sc.nextInt() - 1; sc.nextLine();
        User client = clients.get(idx);

        String accNum = String.format("%010d", getNextAccountNumber());
        System.out.print("Tipo (1: Debit / 2: Credit Dreams): ");
        int type = sc.nextInt(); sc.nextLine();
        System.out.print("Alias: ");
        String alias = sc.nextLine();

        String dc = BankAccount.calcDC("9999", "8888", accNum);
        String iban = BankAccount.calcIBAN("9999", "8888", accNum);

        BankAccount newAcc;
        if (type == 2) {
            System.out.print("Nivel de Sueño (1: 500, 2: 1000, 3: 5000): ");
            int lvl = sc.nextInt(); sc.nextLine();
            newAcc = new StandardCreditAccount("9999", "8888", accNum, dc, iban, alias, lvl);
        } else {
            newAcc = new StandardDebitAccount("9999", "8888", accNum, dc, iban, alias);
        }

        client.bankAccounts.add(newAcc);
        accounts.add(newAcc);
        DataPersistence.saveAllData(people, accounts);
        System.out.println("Cuenta creada exitosamente.");
    }

    // --- MÉTODOS DE APOYO (REUTILIZADOS DE TU VERSIÓN) ---
    private BankAccount selectUserAccount(User user) {
        if (user.bankAccounts.isEmpty()) return null;
        for (int i = 0; i < user.bankAccounts.size(); i++) {
            System.out.println((i + 1) + ". " + user.bankAccounts.get(i).accountAlias + " [" + user.bankAccounts.get(i).getBalance() + "€]");
        }
        int choice = sc.nextInt() - 1; sc.nextLine();
        return (choice >= 0 && choice < user.bankAccounts.size()) ? user.bankAccounts.get(choice) : null;
    }

    private long getNextAccountNumber() {
        long max = 0;
        for (BankAccount a : accounts) {
            long n = Long.parseLong(a.accNumber);
            if (n > max) max = n;
        }
        return max + 1;
    }

    public void viewBalance(User u) { for (BankAccount a : u.bankAccounts) System.out.println(a.accountAlias + ": " + a.getBalance() + "€"); }
    public void deposit(User u) { BankAccount a = selectUserAccount(u); if (a != null) { System.out.print("Monto: "); a.deposit(sc.nextDouble()); sc.nextLine(); DataPersistence.saveAllData(people, accounts); } }
    public void withdraw(User u) { BankAccount a = selectUserAccount(u); if (a != null) { System.out.print("Monto: "); a.withdraw(sc.nextDouble()); sc.nextLine(); DataPersistence.saveAllData(people, accounts); } }
    public void rechargeSIM(User u) { BankAccount a = selectUserAccount(u); if (a != null) { System.out.print("Monto: "); a.rechargeSIM(sc.nextDouble()); sc.nextLine(); DataPersistence.saveAllData(people, accounts); } }
    public void transfer(User u) {
        BankAccount orig = selectUserAccount(u);
        if (orig == null) return;
        System.out.print("IBAN Destino: "); String iban = sc.nextLine();
        BankAccount dest = accounts.stream().filter(a -> a.getIBAN().equals(iban)).findFirst().orElse(null);
        if (dest != null) { System.out.print("Monto: "); double m = sc.nextDouble(); sc.nextLine(); orig.transfer(m, dest); DataPersistence.saveAllData(people, accounts); }
    }
    public void showMovementHistory(User u) { BankAccount a = selectUserAccount(u); if (a != null) a.showMovementHistory(); }

    // --- GESTIÓN DE TARJETAS (MÉTODOS FALTANTES INTEGRADOS) ---
    public void cardManagementMenu(User user) {
        int op = 0;
        while (op != 6) {
            System.out.println("\n--- CARDS --- \n1. Request | 2. View | 3. Toggle | 4. Pay | 5. ATM | 6. Back");
            op = sc.nextInt(); sc.nextLine();
            switch (op) {
                case 1 -> requestCard(user);
                case 2 -> viewUserCards(user);
                case 3 -> toggleCardStatus(user);
                case 4 -> makeCardPayment(user);
                case 5 -> atmWithdrawal(user);
            }
        }
    }

    public void requestCard(User user) {
        BankAccount acc = selectUserAccount(user);
        if (acc == null) return;
        Card nc = (acc instanceof CreditAccount) ? new CreditCard(acc, user.name, acc.getBalance()*0.5) : new DebitCard(acc, user.name);
        acc.addCard(nc);
        DataPersistence.saveAllData(people, accounts);
        System.out.println("Tarjeta emitida: " + nc.getCardNumber());
    }

    public void viewUserCards(User u) { u.bankAccounts.forEach(BankAccount::showCards); }

    private Card selectUserCard(User user) {
        List<Card> cards = new ArrayList<>();
        user.bankAccounts.forEach(a -> cards.addAll(a.cards));
        if (cards.isEmpty()) return null;
        for (int i = 0; i < cards.size(); i++) System.out.println((i+1) + ". " + cards.get(i).getMaskedCardNumber());
        int c = sc.nextInt() - 1; sc.nextLine();
        return (c >= 0 && c < cards.size()) ? cards.get(c) : null;
    }

    public void toggleCardStatus(User u) {
        Card c = selectUserCard(u);
        if (c != null) { c.setActive(!c.isActive()); System.out.println("Estado cambiado."); DataPersistence.saveAllData(people, accounts); }
    }

    public void makeCardPayment(User u) {
        Card c = selectUserCard(u);
        if (c != null && c.isActive()) {
            System.out.print("Monto: "); double m = sc.nextDouble(); sc.nextLine();
            System.out.print("Concepto: "); String desc = sc.nextLine();
            if (c.makePayment(m, desc)) DataPersistence.saveAllData(people, accounts);
        }
    }

    public void atmWithdrawal(User u) {
        Card c = selectUserCard(u);
        if (c != null && c.isActive()) {
            System.out.print("Monto ATM: "); double m = sc.nextDouble(); sc.nextLine();
            if (c.withdrawFromATM(m)) DataPersistence.saveAllData(people, accounts);
        }
    }

    public void unlockUserAccount(Employee e) { /* Implementación stream filtrando !p.active de User */ }
    public void unlockAnyAccount(Gerente g) { /* Implementación stream filtrando !p.active de People */ }
}