package Account;
import Person.*;

import java.io.Serializable;

public class BankManager implements Serializable {

    // Este método es la clave de los permisos
    public void ejecutarCrearCuenta(Person ejecutor, User cliente) {

        // El operador 'instanceof' comprueba el permiso real
        if (ejecutor instanceof Gerente) {
            System.out.println("Acceso Gerente: Creando cuenta con privilegios elevados...");
            realizarOperacion(cliente);
        }
        else if (ejecutor instanceof Employee) {
            System.out.println("Acceso Empleado: Creando cuenta estándar...");
            realizarOperacion(cliente);
        }
        else {
            // Si el ejecutor es un User (Cliente), denegamos
            System.out.println("ERROR: El usuario " + ejecutor.name + " es un Cliente.");
            System.out.println("Permisos insuficientes. Solo empleados o gerentes pueden crear cuentas.");
        }
    }

    private void realizarOperacion(User cliente) {
        // Aquí llamas a tu lógica de BankAccount
        System.out.println("Cuenta creada con éxito para el cliente: " + cliente.name);
    }
}

