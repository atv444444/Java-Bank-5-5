package Person;

import Account.BankAccount;
import Account.StandardCreditAccount;

import java.io.Serializable;
import java.time.Year;
import java.util.ArrayList;

/**
 * Representa a un cliente físico del banco Java Bank.
 * Hereda de la clase {@link Person} y gestiona una colección de cuentas bancarias.
 * * @author Gemini
 * @version 2.1
 */
public class User extends Person implements Serializable {
    /** Identificador único del usuario (DNI/NIE). */
    public String id = "";

    /** Lista de cuentas bancarias asociadas al usuario. */
    public ArrayList<BankAccount> bankAccounts = new ArrayList<>();

    /**
     * Constructor para crear un nuevo usuario.
     * * @param name Nombre completo del usuario.
     * @param password Contraseña de acceso (debe cumplir requisitos de seguridad).
     * @param birthDate Fecha de nacimiento en formato DD/MM/AAAA.
     * @param id Identificación personal única.
     */
    public User(String name, String password, String birthDate, String id) {
        super(name, password, birthDate);
        this.active = true;
        this.id = id;
    }

    /**
     * Verifica si el usuario tiene deudas graves (más de 1 mes sin pagar).
     * Este método es utilizado por el sistema para bloquear operaciones de débito.
     * * @return true si el usuario tiene una deuda persistente; false en caso contrario.
     */
    public boolean hasDelinquentDebt() {
        for (BankAccount acc : bankAccounts) {
            if (acc instanceof StandardCreditAccount) {
                StandardCreditAccount creditAcc = (StandardCreditAccount) acc;
                // Si lleva 2 meses o más sin saldar la deuda, se considera moroso grave
                if (creditAcc.getMonthsInDebt() >= 2) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Valida que la fecha de nacimiento sea real y el usuario no sea del futuro.
     * Comprueba también años bisiestos para el mes de febrero.
     * * @param date Fecha en formato String DD/MM/AAAA.
     * @return true si la fecha es válida; false si el formato o los días son incorrectos.
     */
    @Override
    public boolean checkDate(String date) {
        try {
            String[] parts = date.split("/");
            if (parts.length != 3) return false;

            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int year = Integer.parseInt(parts[2]);
            int currentYear = Year.now().getValue();

            // Validaciones básicas de rango
            if (year < 1900 || year > currentYear) return false;
            if (month < 1 || month > 12) return false;

            int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};

            // Verificación de año bisiesto
            if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) {
                daysInMonth[1] = 29;
            }

            return day >= 1 && day <= daysInMonth[month - 1];
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Valida la fortaleza de la contraseña mediante una expresión regular.
     * Requisitos: 8+ caracteres, una mayúscula, una minúscula, un número y un símbolo.
     * * @param password La contraseña a validar.
     * @return true si cumple los requisitos de seguridad; false en caso contrario.
     */
    @Override
    public boolean checkPassword(String password) {
        // Explicación del patrón:
        // (?=.*[0-9]) -> Al menos un número
        // (?=.*[a-z]) -> Al menos una minúscula
        // (?=.*[A-Z]) -> Al menos una mayúscula
        // (?=.*[@#$%^&+=]) -> Al menos un carácter especial
        // .{8,} -> Mínimo 8 caracteres
        String pattern = "(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}";
        return password.matches(pattern);
    }
}