package Person;

public abstract class Person {
    public String name = "";
    public String birthDate = "";
    public String password = "";
    public boolean active = true;

    public Person(String name, String password, String birthDate) {
        this.name = name;
        this.password = password;
        this.birthDate = birthDate;
    }

    abstract boolean checkPassword(String password);

    abstract boolean checkDate(String date);
}
