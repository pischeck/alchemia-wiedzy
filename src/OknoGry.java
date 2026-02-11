import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

/**
 * Główne okno aplikacji gry "Alchemia Wiedzy".
 * <p>
 *     Zarządza układem kart (CardLayout) do przełączania między menu a ekranem gry,
 *     wczytuje dane z plików oraz obsługuje wyświetlanie okien dialogowych (misje, informacje, potwierdzenia).
 * </p>
 * @author Jakub Piszczek
 * @version 1.0
 */
public class OknoGry extends JFrame {

    /** Menedżer układu kart do przełączania widoków */
    private CardLayout cardLayout;

    /** Panel główny zawierający wszystkie karty */
    private JPanel contentPanel;

    /** Lista wszystkich elementów w grze */
    private List<Element> elementy;

    /** Lista wszystkich kombinacji */
    private List<Kombinacja> kombinacje;

    /** Silnik łączenia elementów */
    private SilnikLaczenia silnik;

    /** Referencja do panelu gry */
    private PanelGry panelGry; // Referencja do panelu gry

    /**
     * Konstruktor inicjalizujący główne okno gry.
     * <p>
     *     Wczytuje dane z plików, inicjalizuje komponenty interfejsu i przygotowuje
     *     układ kart do przełączania między menu a grą.
     * </p>
     */
    public OknoGry() {
        setTitle("Alchemia Wiedzy");
        setSize(1280, 1024);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            elementy = Element.wczytajElementyZPliku(Config.SCIEZKA_ELEMENTY);
            kombinacje = Kombinacja.wczytajKombinacjeZPliku(Config.SCIEZKA_KOMBINACJE, elementy);
            silnik = new SilnikLaczenia(kombinacje, elementy);
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Błąd wczytania danych gry!",
                    "Błąd",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Dodanie paneli do contentPanel
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        PanelMenu panelMenu = new PanelMenu(this);
        contentPanel.add(panelMenu, "menu");

        panelGry = new PanelGry(this, elementy, silnik);
        contentPanel.add(panelGry, "gra");

        add(contentPanel);
        pokazPanel("menu");
    }

    /**
     * Zwraca referencję do panelu gry.
     *
     * @return panel gry
     */
    public PanelGry getPanelGry() {
        return panelGry;
    }

    /**
     * Przełącza widoczny panel.
     *
     * @param nazwaPanelu nazwa panelu do wyświetlenia ("menu" lub "gra")
     */
    public void pokazPanel(String nazwaPanelu) {
        cardLayout.show(contentPanel, nazwaPanelu);
    }

    /**
     * Wyświetla okno dialogowe z misjami do wykonania.
     */
    public void pokazOknoMisji() {
        JDialog dialog = new JDialog(this, true);
        dialog.setUndecorated(true);
        dialog.setSize(800, 700);
        dialog.setLocationRelativeTo(this);

        PanelMisje panelMisje = new PanelMisje(dialog,silnik);

        dialog.add(panelMisje);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }



    /**
     * Wyświetla okno dialogowe z informacjami o autorze gry.
     */
    public void pokazOknoInfo() {
        JDialog dialog = new JDialog(this, true);
        dialog.setUndecorated(true);
        dialog.setSize(800, 700);
        dialog.setLocationRelativeTo(this);

        PanelInfoAutor panelInfo = new PanelInfoAutor(dialog);

        dialog.add(panelInfo);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /**
     * Wyświetla okno dialogowe z potwierdzeniem wyjścia z aplikacji.
     */
    public void pokazOknoPotwierdzeniaWyjscia() {
        JDialog dialog = new JDialog(this, true);
        dialog.setUndecorated(true);
        dialog.setSize(420, 220);
        dialog.setLocationRelativeTo(this);

        PanelPotwierdzeniaWyjscia panel = new PanelPotwierdzeniaWyjscia(dialog);
        dialog.add(panel);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /**
     * Wyświetla okno dialogowe z potwierdzeniem resetowania gry.
     * <p>
     *     Po potwierdzeniu resetuje postęp gry i odświeża wszystkie panele.
     * </p>
     */
    public void pokazOknoPotwierdzeniaResetu() {
        JDialog dialog = new JDialog(this, true);
        dialog.setUndecorated(true);
        dialog.setSize(420, 220);
        dialog.setLocationRelativeTo(this);

        // Pobierz referencje do paneli z PanelGry
        PrawyPanelGry prawyPanel = panelGry.getPrawyPanelGry();
        GlownyPanelGry glownyPanel = panelGry.getGlownyPanelGry();

        PanelPotwierdzeniaResetu panel = new PanelPotwierdzeniaResetu(
                dialog, silnik, prawyPanel, glownyPanel);
        dialog.add(panel);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}


