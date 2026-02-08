package Person;

import Account.BankAccount;

import java.io.Serializable;
import java.time.Year;
import java.util.Scanner;

public class Employee extends Person implements Serializable {
    final int employeeId;
    public static int lastEmployeeId = 0;

    public Employee(String name, String password, String birthDate, int employeeId) {
        super(name, password, birthDate);
        this.employeeId = employeeId;
        // Actualizar el último ID
        if (employeeId > lastEmployeeId) {
            lastEmployeeId = employeeId;
        }

    }

    public User registerUser() {
        Scanner sc = new Scanner(System.in);
        String name, birthdate, password;

        System.out.println("\n--- REGISTER NEW USER ---");
        System.out.print("Enter user's name and surnames: ");
        name = sc.nextLine();

        // Validar contraseña
        while (true) {
            System.out.print("Enter password: ");
            password = sc.nextLine();
            if (checkPassword(password)) {
                break;
            }
            System.out.println("Password must contain:");
            System.out.println("* At least 8 characters");
            System.out.println("* 1 uppercase letter");
            System.out.println("* 1 lowercase letter");
            System.out.println("* 1 number");
            System.out.println("* 1 special character (@#$%^&+=)");
        }

        // Validar fecha
        while (true) {
            System.out.print("Enter birthdate (dd/mm/yyyy): ");
            birthdate = sc.nextLine();
            if (checkDate(birthdate)) {
                break;
            }
            System.out.println("Invalid date format. Use dd/mm/yyyy");
        }

        // Generar ID único
        String userId = "U" + String.format("%07d", System.currentTimeMillis() % 10000000);
        User newUser = new User(name, password, birthdate, userId);

        System.out.println("\nUser registered successfully!");
        System.out.println("User ID: " + userId);
        return newUser;
    }

    @Override
    public boolean checkPassword(String password) {
        String pattern = "(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}";
        return password.matches(pattern);
    }

    @Override
    public boolean checkDate(String date) {
        try {
            String[] parts = date.split("/");
            if (parts.length != 3) return false;

            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int year = Integer.parseInt(parts[2]);
            int currentYear = Year.now().getValue();

            if (year < 1900 || year > currentYear) return false;
            if (month < 1 || month > 12) return false;

            int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
            if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) {
                daysInMonth[1] = 29;
            }

            return day >= 1 && day <= daysInMonth[month - 1];
        } catch (Exception e) {
            return false;
        }
    }
}

