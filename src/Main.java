import javax.swing.*;
import java.io.IOException;

/**
 * Klasa glowna uruchamiajaca aplikacje "Alchemia Wiedzy".
 *
 * @author Jakub Piszczek
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) throws IOException {

        SwingUtilities.invokeLater(() -> {
            OknoGry oknoGry = new OknoGry();
            oknoGry.setVisible(true);
        });

    }
}
