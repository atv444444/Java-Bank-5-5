package Person;

import java.io.Serializable;
import java.util.Scanner;

public class Gerente extends Employee implements Serializable {

    public Gerente(String name, String password, String birthDate, int employeeId) {
        super(name, password, birthDate, employeeId);
    }

    public Person registerStaff() {
        Scanner sc = new Scanner(System.in);
        // Calculamos el próximo ID de empleado
        int nextEmpId = Employee.lastEmployeeId + 1;

        System.out.println("\n--- REGISTER NEW STAFF ---");
        System.out.print("Enter staff's name and surnames: ");
        String name = sc.nextLine();

        String password;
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

        String birthdate;
        while (true) {
            System.out.print("Enter birthdate (dd/mm/yyyy): ");
            birthdate = sc.nextLine();
            if (checkDate(birthdate)) {
                break;
            }
            System.out.println("Invalid date format. Use dd/mm/yyyy");
        }

        System.out.print("Enter staff type (1. Employee, 2. Manager): ");
        int type = sc.nextInt();
        sc.nextLine();

        Employee.lastEmployeeId = nextEmpId;

        if (type == 2) {
            System.out.println("New Manager registered successfully! Employee ID: " + nextEmpId);
            // Actualizar el último ID de empleado
            Employee.lastEmployeeId = nextEmpId;
            return new Gerente(name, password, birthdate, nextEmpId);
        } else {
            System.out.println("New Employee registered successfully! Employee ID: " + nextEmpId);
            Employee.lastEmployeeId = nextEmpId;
            return new Employee(name, password, birthdate, nextEmpId);
        }
    }
}