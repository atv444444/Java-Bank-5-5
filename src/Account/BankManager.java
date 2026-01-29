package Account;

import Person.Employee;
import Person.Gerente;
import Person.Person;
import Person.User;

public class BankManager {
    public void ejecutarCrearCuenta(Person ejecutor, User cliente) {
        if (ejecutor instanceof Gerente) {
            System.out.println("Acceso Gerente: Creando cuenta con privilegios elevados...");
            this.realizarOperacion(cliente);
        } else if (ejecutor instanceof Employee) {
            System.out.println("Acceso Empleado: Creando cuenta estándar...");
            this.realizarOperacion(cliente);
        } else {
            System.out.println("ERROR: El usuario " + ejecutor.name + " es un Cliente.");
            System.out.println("Permisos insuficientes. Solo empleados o gerentes pueden crear cuentas.");
        }

    }

    private void realizarOperacion(User cliente) {
        System.out.println("Cuenta creada con éxito para el cliente: " + cliente.name);
    }
}
