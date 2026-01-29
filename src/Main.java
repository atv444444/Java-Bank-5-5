
import Access.AccessScreen;

public class Main {
    public static void main(String[] args) {
        System.out.println("*** Sistema Bancario JavaBank ***");
        AccessScreen accessScreen = new AccessScreen();
        accessScreen.menu();
        System.out.println("Aplicación cerrada. ¡Hasta pronto!");
    }
}
