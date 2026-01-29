package Person;

import Account.BankAccount;
import java.time.Year;
import java.util.ArrayList;

public class User extends Person {
    public String id = "";
    public ArrayList<BankAccount> bankAccounts = new ArrayList();

    public User(String name, String password, String birthDate, String id) {
        super(name, password, birthDate);
        this.active = true;
        this.id = id;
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

    public boolean checkPassword(String password) {
        String pattern = "(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}";
        return password.matches(pattern);
    }
}
