package Person;

import java.util.Scanner;

public class Gerente extends Employee {
    public Gerente(String name, String password, String birthDate, int employeeId) {
        super(name, password, birthDate, employeeId);
    }

    public Person registerStaff() {
        Scanner sc = new Scanner(System.in);
        int nextEmpId = 0;
        nextEmpId = lastEmployeeId + 1;
        lastEmployeeId = nextEmpId;
        boolean checkP = false;
        boolean checkD = false;
        System.out.println("Please enter the staff's name and surnames");
        String name = sc.nextLine();
        System.out.println("Please enter the staff's password");
        String password = sc.nextLine();

        for(boolean var10 = this.checkPassword(password); !var10; var10 = this.checkPassword(password)) {
            System.out.println("The password you entered is incorrect");
            System.out.println("The password must contain:");
            System.out.println("* 1 uppercase letter");
            System.out.println("* 1 lowercase letter");
            System.out.println("* 1 number");
            System.out.println("* 1 special character");
            password = sc.nextLine();
        }

        System.out.println("Please enter the staff's birthdate (dd/mm/yyyy)");
        String birthdate = sc.nextLine();

        for(boolean var11 = this.checkDate(birthdate); !var11; var11 = this.checkDate(birthdate)) {
            System.out.println("The date you entered is incorrect, please try again");
            System.out.println("Remember to use the following format: dd/mm/yyyy");
            birthdate = sc.nextLine();
        }

        System.out.println("Enter staff type (1. Employee, 2. Manager):");
        int type = sc.nextInt();
        sc.nextLine();
        if (type == 1) {
            System.out.println("New Employee registered successfully! Employee ID: " + nextEmpId);
            return new Employee(name, password, birthdate, nextEmpId);
        } else {
            System.out.println("New Manager registered successfully! Employee ID: " + nextEmpId);
            return new Gerente(name, password, birthdate, nextEmpId);
        }
    }
}

