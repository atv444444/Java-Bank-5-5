package Data;

import Person.Person;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PersonList implements Serializable {
    private List<Person> persons;

    public PersonList() {
        this.persons = new ArrayList();
    }

    public PersonList(List<Person> persons) {
        this.persons = persons;
    }

    public List<Person> getPersons() {
        return this.persons;
    }

    public void setPersons(List<Person> persons) {
        this.persons = persons;
    }

    public void addPerson(Person person) {
        this.persons.add(person);
    }
}
