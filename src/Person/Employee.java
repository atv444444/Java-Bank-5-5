package Person;

import Account.BankAccount;
import java.time.Year;
import java.util.Scanner;

public class Employee extends Person {
    final int employeeId;
    public static int lastEmployeeId = 0;

    public Employee(String name, String password, String birthDate, int employeeId) {
        super(name, password, birthDate);
        this.employeeId = employeeId;
        if (employeeId > lastEmployeeId) {
            lastEmployeeId = employeeId;
        }

    }

    public User registerUser() {
        Scanner sc = new Scanner(System.in);
        int nextUserId = 0;
        boolean checkP = false;
        boolean checkD = false;
        System.out.println("Please enter your name and surnames");
        String name = sc.nextLine();
        System.out.println("Please enter your password");
        String password = sc.nextLine();

        for(boolean var11 = this.checkPassword(password); !var11; var11 = this.checkPassword(password)) {
            System.out.println("The password you entered is incorrect");
            System.out.println("The password must contain:");
            System.out.println("* 1 uppercase letter");
            System.out.println("* 1 lowercase letter");
            System.out.println("* 1 number");
            System.out.println("* 1 special character");
            password = sc.nextLine();
        }

        System.out.println("Please enter your birthdate (dd/mm/yyyy)");
        String birthdate = sc.nextLine();

        for(boolean var12 = this.checkDate(birthdate); !var12; var12 = this.checkDate(birthdate)) {
            System.out.println("The date you entered is incorrect, please try again");
            System.out.println("Remember to use the following format: dd/mm/yyyy");
            birthdate = sc.nextLine();
        }

        ++nextUserId;
        String newId = this.createId(nextUserId);
        User newUser = new User(name, password, birthdate, newId);
        System.out.println("The register process has ended");
        System.out.println("Your data:");
        System.out.println("Name: " + name);
        System.out.println("Birthdate: " + birthdate);
        System.out.println("Password: " + password);
        System.out.println("Id: " + newId);
        return newUser;
    }

    public boolean checkPassword(String password) {
        String pattern = "(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}";
        return password.matches(pattern);
    }

    public boolean checkDate(String date) {
        String regex = "/";
        String[] myArray = date.split(regex);
        int element1 = Integer.parseInt(myArray[0]);
        int element2 = Integer.parseInt(myArray[1]);
        int element3 = Integer.parseInt(myArray[2]);
        int year = Year.now().getValue();
        if (element1 <= 32 && element1 >= 0) {
            if ((element2 == 4 || element2 == 6 || element2 == 9 || element2 == 11) && element1 > 30) {
                return false;
            } else {
                if (element2 == 2) {
                    if (element3 % 4 == 0) {
                        if (element1 > 29) {
                            return false;
                        }
                    } else if (element1 > 28) {
                        return false;
                    }
                }

                return element3 >= 1900 && element3 <= year;
            }
        } else {
            return false;
        }
    }

    public String createId(int id) {
        String newId = "";

        for(int i = String.valueOf(id).length(); i < 8; ++i) {
            newId = "0" + newId;
        }

        return newId;
    }

    public BankAccount createBankAccount() {
        return null;
    }
}

