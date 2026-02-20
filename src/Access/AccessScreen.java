package Access;

import Account.*;
import Data.DataPersistence;
import Person.*;
import Service.*;


import java.io.Serializable;
import java.util.Scanner;
import java.util.ArrayList;

/**
 * Clase principal de gestión del JavaBank.
 * Controla el acceso, las operaciones de morosidad (Sueños) y la persistencia.
 * Implementa el patrón MVC como controlador principal.
 * @author Scrum5
 * @version 4.0
 */
public class AccessScreen implements Serializable {
    // Colecciones principales del sistema
    private ArrayList<Person> people = new ArrayList<>();        // Lista de todas las personas (clientes y staff)
    private ArrayList<BankAccount> accounts = new ArrayList<>(); // Lista de todas las cuentas bancarias
    private transient Scanner sc = new Scanner(System.in);       // Scanner para entrada de usuario
    // Servicios (se inicializan después de cargar datos)
    private transient AccountService accountService;
    private transient CardService cardService;
    private transient DebtManager debtManager;
    private transient StatisticsService statisticsService;
    private transient BankManager bankManager;
    private transient InsuranceManager insuranceManager; // NUEVO: Gestor de seguros


    /**
     * Constructor principal. Inicializa el sistema cargando datos persistentes.
     * Si no hay datos, crea un usuario administrador por defecto.
     */
    public AccessScreen() {
        // Carga datos desde archivos persistentes
        DataPersistence.DataContainer data = DataPersistence.loadAllData();
        if (data.people != null) people.addAll(data.people);
        if (data.accounts != null) accounts.addAll(data.accounts);

        // Si no hay personas registradas, crea el administrador por defecto
        if (people.isEmpty()) {
            people.add(new Gerente("admin", "Admin123@", "01/01/1980", 1));
            Employee.lastEmployeeId = 1;  // Inicializa el contador de IDs de empleados
        }

        // Inicializar servicios con las listas y el scanner
        accountService = new AccountService(people, accounts, sc);
        cardService = new CardService(people, accounts, sc);
        debtManager = new DebtManager(people, accounts, sc);
        statisticsService = new StatisticsService(people, accounts);
        bankManager = new BankManager(people, accounts, sc);
        insuranceManager = new InsuranceManager();
        insuranceManager.loadFromFile("insurances.dat");
    }

    /**
     * Menú principal del sistema. Muestra opciones de acceso y cierre.
     */
    public void menu() {
        int option = 0;
        while (option != 2) {  // 2 = Close Application
            System.out.println("\n--- JAVABANK ACCESS ---");
            System.out.println("1. Log In");
            System.out.println("2. Close Application");
            System.out.print("Your choice: ");

            if (sc.hasNextInt()) {
                option = sc.nextInt();
                sc.nextLine();
                if (option == 1) login();
            } else {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
            }
        }
    }

    /**
     * Proceso de login para usuarios existentes.
     * Verifica credenciales, estado de cuenta y redirige al menú correspondiente.
     */
    public void login() {
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        Person currentUser = people.stream()
                .filter(p -> p.name.equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);

        // Verifica si el usuario existe
        if (currentUser == null) {
            System.out.println("User not found.");
            return;
        }

        // Verifica si la cuenta está activa
        if (!currentUser.active) {
            System.out.println("Cuenta bloqueada. Contacte con su banco.");
            return;
        }

        // Proceso de autenticación con 3 intentos
        int intentos = 0;
        while (intentos < 3) {
            System.out.print("Enter password: ");
            String pass = sc.nextLine();
            if (pass.equals(currentUser.password)) {
                System.out.println("Login successful!");

                // Redirige al menú correspondiente según el tipo de usuario
                if (currentUser instanceof User user) {
                    debtManager.executeMonthlyClosing(user); // Verificar deudas al entrar
                    accountMenu(user);      // Menú de cliente
                } else if (currentUser instanceof Gerente gerente) {
                    menuGerente(gerente);  // Menú de gerente
                } else if (currentUser instanceof Employee emp) {
                    menuEmpleado(emp); // Menú de empleado
                }
                return;
            }
            intentos++;
            System.out.println("Incorrect password. Attempts left: " + (3 - intentos));
        }

        // Bloquea la cuenta después de 3 intentos fallidos
        currentUser.active = false;
        System.out.println("Cuenta bloqueada por seguridad.");
        DataPersistence.savePerson(people);  // Guarda el cambio de estado
    }


    /**
     * Menú principal para clientes (usuarios normales).
     *
     * @param user Usuario actualmente logueado
     */
    public void accountMenu(User user) {
        int option = 0;
        while (option != 11) {
            System.out.println("\n[CLIENT MENU] Hello " + user.name);
            System.out.println("1. View Balance | 2. Transfer | 3. Deposit | 4. Withdraw | 5. Monthly Closing (Pay Debt)");
            System.out.println("6. History | 7. SIM Recharge | 8. Cards Management | 9. Insurance Management | 10. Menú de la Tienda | 10. Log Out");
            System.out.print("Your choice: ");

            if (sc.hasNextInt()) {
                option = sc.nextInt();
                sc.nextLine();
                switch (option) {
                    case 1 -> accountService.viewBalance(user);
                    case 2 -> accountService.transfer(user);
                    case 3 -> accountService.deposit(user);
                    case 4 -> accountService.withdraw(user);
                    case 5 -> debtManager.executeMonthlyClosing(user);
                    case 6 -> accountService.showMovementHistory(user);
                    case 7 -> accountService.rechargeSIM(user);
                    case 8 -> cardService.cardManagementMenu(user);
                    case 9 -> { // Opcion de seguros
                        InsuranceMenu insuranceMenu = new InsuranceMenu(user);
                        insuranceMenu.showMainMenu();
                    }
                    case 10 -> {
                        TiendaService tiendaService = new TiendaService(sc);
                        tiendaService.menuTienda(user);
                        }
                    case 11 -> System.out.println("Logging out...");
                }
                DataPersistence.saveAllData(people, accounts);
                insuranceManager.saveToFile("insurances.dat");
            } else {
                System.out.println("Invalid input");
                sc.nextLine();
            }
        }
    }

    /**
     * Menú para empleados del banco.
     *
     * @param emp Empleado actualmente logueado
     */
    // --- MENÚS STAFF ---
    private void menuEmpleado(Employee emp) {
        int choice = 0;
        while (choice != 4) {  // 4 = Log Out
            System.out.println("\n[EMPLOYEE MENU]");
            System.out.println("1. Register User | 2. Create Account | 3. Unlock Login | 4. Log Out");
            System.out.print("Your choice: ");

            if (sc.hasNextInt()) {
                choice = sc.nextInt();
                sc.nextLine();
                switch (choice) {
                    case 1 -> {
                        // Registra nuevo cliente
                        User u = emp.registerUser();
                        if (u != null) {
                            people.add(u);
                            System.out.println("Cliente registrado");
                        }
                    }
                    case 2 -> bankManager.createAccountForUser(emp);  // Crea cuenta para cliente existente
                    case 3 -> emp.unlockUserAccount(people, sc);  // Desbloquea cuenta de cliente
                    case 4 -> System.out.println("Logging out...");
                    default -> System.out.println("Invalid option.");
                }
                DataPersistence.saveAllData(people, accounts);
                insuranceManager.saveToFile("insurances.dat"); // Guarda seguros
            } else {
                System.out.println("Please enter a number.");
                sc.nextLine();
            }
        }
    }

    /**
     * Menú para gerentes del banco (hereda de Employee).
     *
     * @param gerente Gerente actualmente logueado
     */
    public void menuGerente(Gerente gerente) {
        int choice = 0;
        while (choice != 8) {  // 8 = Log Out
            System.out.println("\n[MANAGER MENU]");
            System.out.println("1. Register User | 2. Create Account | 3. Unlock User Account | 4. Register Staff | 5. Manage Debtors (Forgive) | 6. Unlock Any Account (Todos) | 7. Statistics | 8. Log Out");
            System.out.print("Your choice: ");

            if (sc.hasNextInt()) {
                choice = sc.nextInt();
                sc.nextLine();
                switch (choice) {
                    case 1 -> {
                        User u = gerente.registerUser();  // Gerente hereda de Employee, por lo que puede registrar usuarios
                        if (u != null) {
                            people.add(u);
                        }
                    }
                    case 2 -> bankManager.createAccountForUser(gerente);  // Crear cuenta para cliente
                    case 3 -> gerente.unlockUserAccount(people, sc);  // Desbloquear cuenta de cliente (igual que empleado)
                    case 4 -> {
                        // Registrar staff (empleado o gerente)
                        Person p = gerente.registerStaff();
                        if (p != null) {
                            people.add(p);
                        }
                    }
                    case 5 -> debtManager.manageDebtors();  // Perdonar deudas
                    case 6 -> gerente.unlockAnyAccount(people, sc);  // Desbloquear cualquier cuenta
                    case 7 -> statisticsService.showSystemStatistics(people, accounts);
                    case 8 -> System.out.println("Logging out...");
                }
                DataPersistence.saveAllData(people, accounts);
                insuranceManager.saveToFile("insurances.dat"); // Guarda seguros
            } else {
                System.out.println("Please enter a number.");
                sc.nextLine();
            }
        }
    }
}