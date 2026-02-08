package Access;

import Account.*;
import Data.DataPersistence;
import Person.*;

import java.io.Serializable;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Clase principal de gestión del JavaBank.
 * Controla el acceso, las operaciones de morosidad (Sueños) y la persistencia.
 * Implementa el patrón MVC como controlador principal.
 * @author Scrum5
 * @version 4.0
 */
public class AccessScreen implements Serializable {
    // Colecciones principales del sistema
    ArrayList<Person> people = new ArrayList<>();      // Lista de todas las personas (clientes y staff)
    ArrayList<BankAccount> accounts = new ArrayList<>(); // Lista de todas las cuentas bancarias
    transient Scanner sc = new Scanner(System.in);               // Scanner para entrada de usuario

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
        Person currentUser = null;

        // Busca al usuario en la lista por nombre (case-insensitive)
        for (Person p : people) {
            if (p.name.equalsIgnoreCase(name)) {
                currentUser = p;
                break;
            }
        }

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
                    checkUserDebts(user);   // Verifica deudas antes de entrar
                    accountMenu(user);      // Menú de cliente
                } else if (currentUser instanceof Gerente) {
                    menuGerente((Gerente) currentUser);  // Menú de gerente
                } else if (currentUser instanceof Employee) {
                    menuEmpleado((Employee) currentUser); // Menú de empleado
                }
                return;
            }
            intentos++;
            System.out.println("Incorrect password. Attempts left: " + (3 - intentos));
        }

        // Bloquea la cuenta después de 3 intentos fallidos
        if (intentos >= 3) {
            currentUser.active = false;
            System.out.println("Cuenta bloqueada por seguridad.");
            DataPersistence.savePerson(people);  // Guarda el cambio de estado
        }
    }

    /**
     * Verifica y muestra deudas del usuario al iniciar sesión.
     *
     * @param user Usuario a verificar
     */
    private void checkUserDebts(User user) {
        for (BankAccount acc : user.bankAccounts) {
            // Solo las cuentas de crédito pueden tener saldo negativo
            if (acc instanceof StandardCreditAccount credit && credit.getBalance() < 0) {
                System.out.println("\n[AVISO] Saldo deudor en " + acc.accountAlias + ": " + credit.getBalance() + "€");
            }
        }
    }

    /**
     * Menú principal para clientes (usuarios normales).
     *
     * @param currentUser Usuario actualmente logueado
     */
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

    /**
     * Procesa el cierre mensual de deudas de un usuario.
     * Aplica pagos automáticos y escalada de sanciones por morosidad.
     *
     * @param user Usuario a procesar
     */
    // --- LÓGICA DE CIERRE DE MES Y MOROSIDAD ---
    public void executeMonthlyClosing(User user) {
        System.out.println("\n--- PROCESANDO CIERRE DE MES ---");
        StandardCreditAccount creditAcc = null;

        // Busca la cuenta de crédito del usuario
        for (BankAccount acc : user.bankAccounts) {
            if (acc instanceof StandardCreditAccount) {
                creditAcc = (StandardCreditAccount) acc;
                break;
            }
        }

        // Verifica si hay deudas que procesar
        if (creditAcc == null || creditAcc.getBalance() >= 0) {
            System.out.println("No hay deudas de crédito que procesar.");
            return;
        }

        double debt = Math.abs(creditAcc.getBalance());  // Convierte saldo negativo a positivo

        // Paso 1: Intenta pagar con cuentas de débito
        // Cobro automático desde cuentas de débito
        for (BankAccount acc : user.bankAccounts) {
            if (acc instanceof StandardDebitAccount && debt > 0) {
                double usable = Math.max(0, acc.getBalance());  // Solo saldo positivo
                double payment = Math.min(usable, debt);
                acc.setBalance(acc.getBalance() - payment);
                creditAcc.setBalance(creditAcc.getBalance() + payment);
                debt -= payment;
                System.out.println("Saldados " + payment + "€ desde " + acc.accountAlias);
            }
        }

        // Paso 2: Aplica sanciones si aún hay deuda
        // Escalada de sanciones
        if (creditAcc.getBalance() < 0) {
            creditAcc.setMonthsInDebt(creditAcc.getMonthsInDebt() + 1);
            int m = creditAcc.getMonthsInDebt();

            // Escalada de sanciones progresivas
            if (m == 1) {
                System.out.println("ESTADO: DEUDOR. Crédito bloqueado.");
            } else if (m == 2) {
                System.out.println("ESTADO: MOROSO. Cuentas de débito bloqueadas.");
                for (BankAccount a : user.bankAccounts) {
                    if (a instanceof StandardDebitAccount) {
                        ((StandardDebitAccount) a).setBlockedByDebt(true);
                    }
                }
            } else if (m >= 3) {
                System.out.println("!!! URGENTE: SOLICITUD DE EMBARGO JUDICIAL GENERADA !!!");
            }
        } else {
            // Deuda completamente pagada
            System.out.println("¡Deuda liquidada con éxito!");
            creditAcc.setMonthsInDebt(0);
            // Desbloquea cuentas de débito si estaban bloqueadas
            for (BankAccount a : user.bankAccounts) {
                if (a instanceof StandardDebitAccount) {
                    ((StandardDebitAccount) a).setBlockedByDebt(false);
                }
            }
        }
        DataPersistence.saveAllData(people, accounts);
    }

    /**
     * Menú para empleados del banco.
     *
     * @param currentEmp Empleado actualmente logueado
     */
    // --- MENÚS STAFF ---
    public void menuEmpleado(Employee currentEmp) {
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
                        User u = currentEmp.registerUser();
                        if (u != null) {
                            people.add(u);
                            DataPersistence.saveAllData(people, accounts);
                        }
                    }
                    case 2 -> createAccountForUser();  // Crea cuenta para cliente existente
                    case 3 -> unlockUserAccount(currentEmp);  // Desbloquea cuenta de cliente
                    case 4 -> System.out.println("Logging out...");
                    default -> System.out.println("Invalid option.");
                }
            } else {
                System.out.println("Please enter a number.");
                sc.nextLine();
            }
        }
    }

    /**
     * Menú para gerentes del banco (hereda de Employee).
     *
     * @param currentGer Gerente actualmente logueado
     */
    public void menuGerente(Gerente currentGer) {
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
                        User u = currentGer.registerUser();  // Gerente hereda de Employee, por lo que puede registrar usuarios
                        if (u != null) {
                            people.add(u);
                            DataPersistence.saveAllData(people, accounts);
                            System.out.println("Cliente registrado exitosamente.");
                        }
                    }
                    case 2 -> createAccountForUser();  // Crear cuenta para cliente
                    case 3 -> unlockUserAccount(currentGer);  // Desbloquear cuenta de cliente (igual que empleado)
                    case 4 -> {
                        // Registrar staff (empleado o gerente)
                        Person p = currentGer.registerStaff();
                        if (p != null) {
                            people.add(p);
                            DataPersistence.saveAllData(people, accounts);
                            System.out.println("Staff registrado exitosamente.");
                        }
                    }
                    case 5 -> manageDebtors();  // Perdonar deudas
                    case 6 -> unlockAnyAccount(currentGer);  // Desbloquear cualquier cuenta
                    case 7 -> showSystemStatistics();
                    case 8 -> System.out.println("Closing session... Goodbye!");
                    default -> System.out.println("Invalid option.");
                }
            } else {
                System.out.println("Please enter a number.");
                sc.nextLine();
            }
        }
    }

    /**
     * Permite al gerente perdonar deudas de clientes morosos.
     * Resetea saldos negativos y estados de bloqueo.
     */
    public void manageDebtors() {
        // Filtra solo usuarios con cuentas con saldo negativo
        List<User> debtors = people.stream()
                .filter(p -> p instanceof User)  // Solo clientes, no staff
                .map(p -> (User) p)  // Cast a User
                .filter(u -> u.bankAccounts.stream().anyMatch(a -> a.getBalance() < 0))
                .collect(Collectors.toList());

        if (debtors.isEmpty()) {
            System.out.println("No hay clientes con deudas.");
            return;
        }

        // Muestra lista de deudores
        System.out.println("\n--- CLIENTES CON DEUDAS ---");
        for (int i = 0; i < debtors.size(); i++) {
            System.out.println((i + 1) + ". " + debtors.get(i).name);
        }

        System.out.print("Seleccione cliente para PERDONAR deuda (0 para cancelar): ");
        int idx = sc.nextInt() - 1;
        sc.nextLine();

        if (idx >= 0 && idx < debtors.size()) {
            User u = debtors.get(idx);
            // Perdona todas las deudas del cliente seleccionado
            for (BankAccount a : u.bankAccounts) {
                if (a instanceof StandardCreditAccount c) {
                    c.setBalance(0);  // Elimina deuda
                    c.setMonthsInDebt(0);  // Reinicia contador de morosidad
                }
                if (a instanceof StandardDebitAccount d) {
                    d.setBlockedByDebt(false);  // Desbloquea cuenta
                }
            }
            System.out.println("Deuda perdonada para " + u.name);
            DataPersistence.saveAllData(people, accounts);
        }
    }

    /**
     * Crea una nueva cuenta bancaria para un cliente existente.
     * Permite elegir entre cuenta de débito o crédito.
     */
    public void createAccountForUser() {
        // Filtra solo usuarios (clientes) de la lista de personas
        List<User> clients = people.stream()
                .filter(p -> p instanceof User)  // Solo clientes
                .map(p -> (User) p)  // Cast a User
                .collect(Collectors.toList());

        // Verifica si hay clientes registrados
        if (clients.isEmpty()) {
            System.out.println("No hay clientes registrados.");
            System.out.println("Primero registre clientes desde el menú de empleado (Opción 1).");
            return;
        }

        // Muestra lista de clientes disponibles
        System.out.println("\n--- SELECCIONE CLIENTE ---");
        for (int i = 0; i < clients.size(); i++) {
            System.out.println((i + 1) + ". " + clients.get(i).name);
        }
        System.out.print("Seleccione cliente (1-" + clients.size() + "): ");

        // Validación de entrada
        if (!sc.hasNextInt()) {
            sc.nextLine();
            System.out.println("Entrada inválida. Debe ingresar un número.");
            return;
        }

        int idx = sc.nextInt() - 1;
        sc.nextLine();

        if (idx < 0 || idx >= clients.size()) {
            System.out.println("Cliente no encontrado.");
            return;
        }

        User client = clients.get(idx);

        // Datos de la nueva cuenta
        System.out.print("Alias para la cuenta: ");
        String alias = sc.nextLine();

        System.out.print("Tipo de cuenta (1: Débito / 2: Crédito Dreams): ");
        int type = sc.nextInt();
        sc.nextLine();

        // Genera número de cuenta único
        String accNum = String.format("%010d", getNextAccountNumber());
        String dc = BankAccount.calcDC("9999", "8888", accNum);  // Dígito de control
        String iban = BankAccount.calcIBAN("9999", "8888", accNum);  // IBAN completo

        BankAccount newAcc;
        if (type == 2) {
            // Cuenta de crédito con límite basado en nivel
            System.out.print("Nivel de Sueño (1: 500€, 2: 1000€, 3: 5000€): ");
            int lvl = sc.nextInt();
            sc.nextLine();
            newAcc = new StandardCreditAccount("9999", "8888", accNum, dc, iban, alias, lvl);
        } else {
            // Cuenta de débito normal
            newAcc = new StandardDebitAccount("9999", "8888", accNum, dc, iban, alias);
        }

        // Asocia la cuenta al cliente y al sistema
        client.bankAccounts.add(newAcc);
        accounts.add(newAcc);
        DataPersistence.saveAllData(people, accounts);
        System.out.println("Cuenta creada exitosamente para " + client.name + " - IBAN: " + iban);
    }

    // ===== MÉTODOS DE APOYO =====

    /**
     * Permite al usuario seleccionar una de sus cuentas.
     *
     * @param user Usuario que seleccionará la cuenta
     * @return Cuenta seleccionada o null si no hay cuentas
     */
    private BankAccount selectUserAccount(User user) {
        if (user.bankAccounts.isEmpty()) {
            System.out.println("No tiene cuentas disponibles.");
            return null;
        }

        System.out.println("\n--- SUS CUENTAS ---");
        for (int i = 0; i < user.bankAccounts.size(); i++) {
            BankAccount acc = user.bankAccounts.get(i);
            System.out.println((i + 1) + ". " + acc.accountAlias + " [" + acc.getBalance() + "€]");
        }
        System.out.print("Seleccione cuenta (1-" + user.bankAccounts.size() + "): ");

        int choice = sc.nextInt() - 1;
        sc.nextLine();

        return (choice >= 0 && choice < user.bankAccounts.size()) ?
                user.bankAccounts.get(choice) : null;
    }

    /**
     * Genera el próximo número de cuenta único.
     *
     * @return Siguiente número de cuenta disponible
     */
    private long getNextAccountNumber() {
        long max = 0;
        for (BankAccount a : accounts) {
            long n = Long.parseLong(a.accNumber);
            if (n > max) max = n;
        }
        return max + 1;
    }

    // ===== OPERACIONES BANCARIAS BÁSICAS =====

    /**
     * Muestra el saldo de todas las cuentas del usuario.
     *
     * @param u Usuario cuyos saldos se mostrarán
     */
    public void viewBalance(User u) {
        System.out.println("\n--- SUS SALDOS ---");
        for (BankAccount a : u.bankAccounts) {
            System.out.println(a.accountAlias + ": " + a.getBalance() + "€");
        }
    }

    /**
     * Deposita dinero en una cuenta seleccionada.
     *
     * @param u Usuario que realiza el depósito
     */
    public void deposit(User u) {
        BankAccount a = selectUserAccount(u);
        if (a != null) {
            System.out.print("Monto a depositar: ");
            double amount = sc.nextDouble();
            sc.nextLine();
            a.deposit(amount);
            DataPersistence.saveAllData(people, accounts);
            System.out.println("Depósito realizado exitosamente.");
        }
    }

    /**
     * Retira dinero de una cuenta seleccionada.
     *
     * @param u Usuario que realiza el retiro
     */
    public void withdraw(User u) {
        BankAccount a = selectUserAccount(u);
        if (a != null) {
            System.out.print("Monto a retirar: ");
            double amount = sc.nextDouble();
            sc.nextLine();
            a.withdraw(amount);
            DataPersistence.saveAllData(people, accounts);
            System.out.println("Retiro realizado exitosamente.");
        }
    }

    /**
     * Recarga saldo de teléfono móvil desde una cuenta.
     *
     * @param u Usuario que realiza la recarga
     */
    public void rechargeSIM(User u) {
        BankAccount a = selectUserAccount(u);
        if (a != null) {
            System.out.print("Monto a recargar: ");
            double amount = sc.nextDouble();
            sc.nextLine();
            a.rechargeSIM(amount);
            DataPersistence.saveAllData(people, accounts);
            System.out.println("Recarga SIM realizada exitosamente.");
        }
    }

    /**
     * Transfiere dinero entre cuentas.
     *
     * @param u Usuario que realiza la transferencia
     */
    public void transfer(User u) {
        BankAccount orig = selectUserAccount(u);
        if (orig == null) return;

        System.out.print("IBAN Destino: ");
        String iban = sc.nextLine();

        // Busca la cuenta destino por IBAN
        BankAccount dest = accounts.stream()
                .filter(a -> a.getIBAN().equals(iban))
                .findFirst()
                .orElse(null);

        if (dest != null) {
            System.out.print("Monto a transferir: ");
            double amount = sc.nextDouble();
            sc.nextLine();
            orig.transfer(amount, dest);
            DataPersistence.saveAllData(people, accounts);
            System.out.println("Transferencia realizada exitosamente.");
        } else {
            System.out.println("Cuenta destino no encontrada.");
        }
    }

    /**
     * Muestra el historial de movimientos de una cuenta con opciones de filtrado
     *
     * @param u Usuario cuyo historial se mostrará
     */
    public void showMovementHistory(User u) {
        BankAccount a = selectUserAccount(u);
        if (a != null) {
            System.out.println("\n--- HISTORIAL DE MOVIMIENTOS ---");
            System.out.println(" Cuenta: " + a.accountAlias);
            System.out.println(" IBAN: " + a.getIBAN());
            System.out.println(" Saldo actual: " + a.getBalance() + "€");
            System.out.println("*********************************************");
            // Opciones de visualización
            System.out.println("1. Ver todos los movimientos");
            System.out.println("2. Ver últimos 10 movimientos");
            System.out.println("3. Ver movimientos por tipo");
            System.out.print("Seleccione opción: ");

            if (sc.hasNextInt()) {
                int opcion = sc.nextInt();
                sc.nextLine();

                switch (opcion) {
                    case 1:
                        a.showMovementHistory();
                        break;
                    case 2:
                        showLast10Movements(a);
                        break;
                    case 3:
                        filterMovementsByType(a);
                        break;
                    default:
                        a.showMovementHistory();
                }
            } else {
                sc.nextLine();
                a.showMovementHistory();
            }
        }
    }

    /**
     * Muestra los últimos 10 movimientos
     */
    private void showLast10Movements(BankAccount account){
        List<Movement> movements = account.getMovements();
        if (movements.isEmpty()){
            System.out.println(" No hay movimientos registrados.");
            return;
        }

        System.out.println("\n ==== Últimos 10 Movimientos ====");
        int start = Math.max(0, movements.size() - 10);

        for (int i = movements.size() -1; i >= start; i--){
            System.out.println(movements.get(i));
        }
    }

    /**
     * Filtrar movimientos por tipo
     */
    private void filterMovementsByType(BankAccount account){
        System.out.println("\n Tipos de movimientos disponibles ");
        System.out.println(" 1.     DEPÓSITOS ");
        System.out.println(" 2.     RETIROS ");
        System.out.println(" 3.     TRANSFERENCIAS ");
        System.out.println(" 4.     PAGOS CON TARJETA ");
        System.out.println(" 5.     RECARGAS SIM");
        System.out.println(" Seleccione tipo: ");

        String tipo = "";
        if (sc.hasNextInt()){
            int option = sc.nextInt();
            sc.nextLine();
            switch (option){
                case 1: tipo = "DEPÓSITO"; break;
                case 2: tipo = "RETIRO"; break;
                case 3: tipo = "TRANSFERENCIA"; break;
                case 4: tipo = "PAGO CON TARJETA"; break;
                case 5: tipo = "RECARGA SIM"; break;
                default: tipo = "";
            }
        }
        if (!tipo.isEmpty()){
            List<Movement> movements = account.getMovements();
            System.out.println("\n=== MOVIMIENTOS: " + tipo + " ===");

            int count = 0;
            for (int i = movements.size() - 1; i >= 0; i--) {
                Movement m = movements.get(i);
                if (m.getType().contains(tipo)) {
                    System.out.println(m);
                    count++;
                }
            }

            if (count == 0) {
                System.out.println("No hay movimientos de tipo: " + tipo);
            } else {
                System.out.println("Total: " + count + " movimiento(s)");
            }
        }
    }


    // ===== GESTIÓN DE TARJETAS =====

    /**
     * Menú de gestión de tarjetas del usuario.
     *
     * @param user Usuario que gestionará sus tarjetas
     */
    public void cardManagementMenu(User user) {
        int op = 0;
        while (op != 6) {
            System.out.println("\n--- GESTIÓN DE TARJETAS ---");
            System.out.println("1. Solicitar nueva tarjeta");
            System.out.println("2. Ver mis tarjetas");
            System.out.println("3. Activar/Desactivar tarjeta");
            System.out.println("4. Realizar pago con tarjeta");
            System.out.println("5. Retiro en cajero automático");
            System.out.println("6. Volver al menú principal");
            System.out.print("Su elección: ");

            if (sc.hasNextInt()) {
                op = sc.nextInt();
                sc.nextLine();
                switch (op) {
                    case 1 -> requestCard(user);
                    case 2 -> viewUserCards(user);
                    case 3 -> toggleCardStatus(user);
                    case 4 -> makeCardPayment(user);
                    case 5 -> atmWithdrawal(user);
                    case 6 -> System.out.println("Volviendo al menú principal...");
                    default -> System.out.println("Opción inválida.");
                }
            } else {
                System.out.println("Por favor ingrese un número.");
                sc.nextLine();
            }
        }
    }

    /**
     * Solicita una nueva tarjeta para una cuenta.
     *
     * @param user Usuario que solicita la tarjeta
     */
    public void requestCard(User user) {
        BankAccount acc = selectUserAccount(user);
        if (acc == null) return;

        // Crea tarjeta según tipo de cuenta
        Card nc;
        if (acc instanceof CreditAccount) {
            // Tarjeta de crédito con límite del 50% del saldo
            nc = new CreditCard(acc, user.name, acc.getBalance() * 0.5);
        } else {
            // Tarjeta de débito normal
            nc = new DebitCard(acc, user.name);
        }

        acc.addCard(nc);
        DataPersistence.saveAllData(people, accounts);
        System.out.println("Tarjeta emitida: " + nc.getCardNumber());
    }

    /**
     * Muestra todas las tarjetas del usuario.
     *
     * @param u Usuario cuyas tarjetas se mostrarán
     */
    public void viewUserCards(User u) {
        System.out.println("\n--- SUS TARJETAS ---");
        for (BankAccount acc : u.bankAccounts) {
            acc.showCards();
        }
    }

    /**
     * Selecciona una tarjeta específica del usuario.
     *
     * @param user Usuario dueño de las tarjetas
     * @return Tarjeta seleccionada o null si no hay tarjetas
     */
    private Card selectUserCard(User user) {
        List<Card> cards = new ArrayList<>();

        // Recolecta todas las tarjetas del usuario
        user.bankAccounts.forEach(a -> cards.addAll(a.cards));

        if (cards.isEmpty()) {
            System.out.println("No tiene tarjetas disponibles.");
            return null;
        }

        System.out.println("\n--- SUS TARJETAS ---");
        for (int i = 0; i < cards.size(); i++) {
            System.out.println((i + 1) + ". " + cards.get(i).getMaskedCardNumber());
        }
        System.out.print("Seleccione tarjeta (1-" + cards.size() + "): ");

        int c = sc.nextInt() - 1;
        sc.nextLine();

        return (c >= 0 && c < cards.size()) ? cards.get(c) : null;
    }

    /**
     * Activa o desactiva una tarjeta.
     *
     * @param u Usuario dueño de la tarjeta
     */
    public void toggleCardStatus(User u) {
        Card c = selectUserCard(u);
        if (c != null) {
            c.setActive(!c.isActive());
            System.out.println("Tarjeta " + (c.isActive() ? "activada" : "desactivada") + ".");
            DataPersistence.saveAllData(people, accounts);
        }
    }

    /**
     * Realiza un pago con tarjeta.
     *
     * @param u Usuario que realiza el pago
     */
    public void makeCardPayment(User u) {
        Card c = selectUserCard(u);
        if (c != null && c.isActive()) {
            System.out.print("Monto del pago: ");
            double m = sc.nextDouble();
            sc.nextLine();
            System.out.print("Concepto del pago: ");
            String desc = sc.nextLine();

            if (c.makePayment(m, desc)) {
                DataPersistence.saveAllData(people, accounts);
                System.out.println("Pago realizado exitosamente.");
            }
        } else if (c != null && !c.isActive()) {
            System.out.println("La tarjeta está desactivada. Active primero la tarjeta.");
        }
    }

    /**
     * Retira dinero de un cajero automático.
     *
     * @param u Usuario que realiza el retiro
     */
    public void atmWithdrawal(User u) {
        Card c = selectUserCard(u);
        if (c != null && c.isActive()) {
            System.out.print("Monto a retirar del cajero: ");
            double m = sc.nextDouble();
            sc.nextLine();

            if (c.withdrawFromATM(m)) {
                DataPersistence.saveAllData(people, accounts);
                System.out.println("Retiro realizado exitosamente.");
            }
        }
    }

    // ===== MÉTODOS DE DESBLOQUEO =====

    /**
     * Permite a un empleado desbloquear cuentas de clientes.
     *
     * @param e Empleado que realiza el desbloqueo
     */
    public void unlockUserAccount(Employee e) {
        // Filtra clientes bloqueados
        List<User> blockedUsers = people.stream()
                .filter(p -> p instanceof User && !p.active)
                .map(p -> (User) p)
                .collect(Collectors.toList());

        if (blockedUsers.isEmpty()) {
            System.out.println("No hay cuentas de clientes bloqueadas.");
            return;
        }

        System.out.println("\n--- CLIENTES BLOQUEADOS ---");
        for (int i = 0; i < blockedUsers.size(); i++) {
            System.out.println((i + 1) + ". " + blockedUsers.get(i).name);
        }

        System.out.print("Seleccione cliente para desbloquear (0 para cancelar): ");
        int idx = sc.nextInt() - 1;
        sc.nextLine();

        if (idx >= 0 && idx < blockedUsers.size()) {
            blockedUsers.get(idx).active = true;
            DataPersistence.saveAllData(people, accounts);
            System.out.println("Cuenta desbloqueada exitosamente.");
        }
    }

    /**
     * Permite al gerente desbloquear cualquier cuenta del sistema.
     *
     * @param g Gerente que realiza el desbloqueo
     */
    public void unlockAnyAccount(Gerente g) {
        // Filtra todas las cuentas bloqueadas (clientes y staff)
        List<Person> blockedAccounts = people.stream()
                .filter(p -> !p.active)
                .collect(Collectors.toList());

        if (blockedAccounts.isEmpty()) {
            System.out.println("No hay cuentas bloqueadas en el sistema.");
            return;
        }

        System.out.println("\n--- CUENTAS BLOQUEADAS EN EL SISTEMA ---");
        for (int i = 0; i < blockedAccounts.size(); i++) {
            String tipo = blockedAccounts.get(i) instanceof User ? "Cliente" : "Staff";
            System.out.println((i + 1) + ". " + blockedAccounts.get(i).name + " (" + tipo + ")");
        }

        System.out.print("Seleccione cuenta para desbloquear (0 para cancelar): ");
        int idx = sc.nextInt() - 1;
        sc.nextLine();

        if (idx >= 0 && idx < blockedAccounts.size()) {
            blockedAccounts.get(idx).active = true;
            DataPersistence.saveAllData(people, accounts);
            System.out.println("Cuenta desbloqueada exitosamente.");
        }
    }

    /**
     * Muestra estadísticas del sistema (solo gerente)
     */
    public void showSystemStatistics() {
        long totalClientes = people.stream().filter(p -> p instanceof User).count();
        long totalEmpleados = people.stream().filter(p -> p instanceof Employee && !(p instanceof Gerente)).count();
        long totalGerentes = people.stream().filter(p -> p instanceof Gerente).count();
        long cuentasActivas = people.stream().filter(p -> p.active).count();
        long cuentasBloqueadas = people.stream().filter(p -> !p.active).count();
        double saldoTotal = accounts.stream()
                .mapToDouble(BankAccount::getBalance)
                .sum();
        System.out.println(" Estadísticas del sistema ");
        System.out.println(" Total clientes: " + totalClientes);
        System.out.println(" Total empleados: " + totalEmpleados);
        System.out.println(" Total gerentes: " + totalGerentes);
        System.out.println(" Cuentas activas: " + cuentasActivas);
        System.out.println(" Cuentas bloqueadas: " + cuentasBloqueadas);
        System.out.println(" Total cuentas bancarias: " + accounts.size());
        System.out.println(" Saldo total en el banco: " + String.format("%.2f", saldoTotal) + "€");

        // Clientes con deudas
        List<User> deudores = people.stream()
                .filter(p -> p instanceof User)
                .map(p -> (User) p)
                .filter(u -> u.bankAccounts.stream().anyMatch(account -> account.getBalance() < 0))
                .collect(Collectors.toList());
        System.out.println(" Clientes con deudas: " + deudores.size());
        if (!deudores.isEmpty()) {
            System.out.println(" Lista de deudores: ");
            deudores.forEach(u -> {
                double deudaTotal = u.bankAccounts.stream()
                        .mapToDouble(a -> Math.min(0, a.getBalance()))
                        .sum();
                System.out.println("  - " + u.name + ": " + String.format("%.2f", Math.abs(deudaTotal)) + "€");
            });
        }
    }
}