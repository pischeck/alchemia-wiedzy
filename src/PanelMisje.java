import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel wyświetlający listę misji dostępnych w grze.
 * <p>
 *    Tworzy przewijalną listę misji, z których każda ma:
 *    nazwę, opis oraz status wykonania zależny od odkrycia danego elementu.
 *    Obramowanie i napis statusu zmieniają się w zależności od tego, czy misja została wykonana.
 *    Panel udostępnia przycisk powrotu do gry, który zamyka okno dialogowe.
 * </p>
 * @author Jakub Piszczek
 * @version 1.0
 */
public class PanelMisje extends JPanel {

    /** Panel wewnętrzny zawierający wizualne reprezentacje wszystkich misji. */
    private JPanel misjePanel;

    /** Lista wszystkich zdefiniowanych misji dostępnych dla gracza. */
    private List<Misja> misje;

    /** Silnik łączenia elementów używany do sprawdzania, czy misje zostały wykonane. */
    private SilnikLaczenia silnik;

    /**
     * Tworzy nowy panel misji.
     * <p>
     *    Inicjalizuje listę predefiniowanych misji, buduje interfejs z nagłówkiem,
     *    przewijalną listą oraz przyciskiem powrotu, a następnie od razu odświeża widok misji.
     * </p>
     * @param dialog okno dialogowe, w którym wyświetlany jest panel; używane do zamknięcia okna przy powrocie do gry
     * @param silnik silnik łączenia elementów wykorzystywany do oceny, czy dana misja jest już wykonana
     */
    public PanelMisje(JDialog dialog, SilnikLaczenia silnik) {
        this.silnik = silnik;
        setPreferredSize(new Dimension(780, 600));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(new Color(83, 67, 192), 5));


        // Tytuł
        JPanel panelTytul = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelTytul.setBackground(new Color(83, 67, 192));
        JLabel tytul = new JLabel("Misje");
        tytul.setForeground(Color.white);
        tytul.setFont(new Font("Arial", Font.BOLD, 20));
        panelTytul.add(tytul);
        add(panelTytul, BorderLayout.NORTH);

        // Definicja misji
        misje = new ArrayList<>();
        misje.add(new Misja("Epoka Kamienia","Gorąca płynna substancja po schłodzeniu staje " +
                "się twarda jak kamień","Kamień"));
        misje.add(new Misja("Szklana przygoda",
                "Jaki element należy podgrzać aby stworzyć szkło?",
                "Szkło"));
        misje.add(new Misja("Roślinność","Dzięki deszczom który spada na ziemie, rośliny" +
                "mogą rosnąć", "Roślina"));
        misje.add(new Misja("Chmury","Chmury powstają kiedy para" +
                " unosi się w powietrzu, ochładza i osiąga tzw. punkt rosy", "Chmura"));
        misje.add(new Misja("Geneza Życia","Życie powstało w wilgotnym środowisku zasilanym " +
                "energią", "Życie"));
        misje.add(new Misja("Homo sapiens", "Życie zakorzenione w ziemi dało początek" +
                " ludzkości", "Człowiek"));
        misje.add(new Misja("Rewolucja elektryczna", "Wykorzystaj przewodnictwo " +
                "metalu do wytworzenia prądu", "Prąd"));




        // Panel z misjami
        misjePanel = new JPanel();
        misjePanel.setLayout(new BoxLayout(misjePanel, BoxLayout.Y_AXIS));
        misjePanel.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(misjePanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // Panel przycisku powrotu
        JPanel panelPowrot = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelPowrot.setBackground(Color.white);
        JButton powrotButton = new JButton("Powrót do gry");
        powrotButton.setFont(new Font("Arial", Font.PLAIN, 20));
        powrotButton.setBackground(new Color(198, 141, 122));
        powrotButton.setForeground(new Color(0, 0, 0));
        powrotButton.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0), 3));
        powrotButton.setPreferredSize(new Dimension(300, 40));
        powrotButton.addActionListener(e -> dialog.dispose());
        panelPowrot.add(powrotButton);
        add(panelPowrot, BorderLayout.SOUTH);

        // Odśwież misje przy starcie
        odswiezMisje();
    }

    /**
     * Odświeża listę misji wyświetlaną w panelu.
     * <p>
     *    Czyści aktualną zawartość, tworzy na nowo panele dla wszystkich misji
     *    i ustawia ich wygląd w zależności od statusu wykonania.
     * </p>
     */
    public void odswiezMisje() {
        misjePanel.removeAll();

        misjePanel.add(Box.createRigidArea(new Dimension(0,10)));

        for (Misja misja : misje) {
            JPanel misjaPanel = stworzPanelMisji(misja);
            misjePanel.add(misjaPanel);
            misjePanel.add(Box.createRigidArea(new Dimension(0, 10))); // odstęp między misjami
        }

        misjePanel.revalidate();
        misjePanel.repaint();
    }

    /**
     * Tworzy panel graficzny reprezentujący pojedynczą misję. [file:24]
     * <p>
     *    Panel zawiera:
     *    - ikonę docelowego elementu (jeśli istnieje),
     *    - tytuł misji,
     *    - opis z podpowiedzią,
     *    - opcjonalny napis „WYKONANA!” oraz zielone obramowanie, jeśli misja została wykonana. [file:24]
     * </p>
     * @param misja obiekt opisujący misję do wyrenderowania [file:24]
     * @return panel Swing przedstawiający podaną misję [file:24]
     */
    private JPanel stworzPanelMisji(Misja misja) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 5));
        panel.setBackground(Color.WHITE);

        // Kolor obramówki zależny od statusu
        boolean wykonana = misja.czyWykonana(silnik);
        Color kolorObramowki = wykonana ? new Color(34, 139, 34) : new Color(83, 67, 192);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(kolorObramowki, 3),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        panel.setMaximumSize(new Dimension(750, 100));


        JPanel lewaStrona = new JPanel();
        lewaStrona.setLayout(new BoxLayout(lewaStrona, BoxLayout.Y_AXIS));
        lewaStrona.setBackground(Color.WHITE);

        Element element = Element.znajdzElement(silnik.getElementy(), misja.getElementDoOdkrycia());
        if (element != null) {
            try {
                ImageIcon ikona = new ImageIcon(element.getIkona());
                Image img = ikona.getImage();
                Image scaledImg = img.getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                JLabel ikonaLabel = new JLabel(new ImageIcon(scaledImg));
                ikonaLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                lewaStrona.add(ikonaLabel);
            } catch (Exception e) {
                System.out.println("Nie można załadować ikony: " + element.getIkona());
            }
        }

        panel.add(lewaStrona, BorderLayout.WEST);

        // Panel z tekstem
        JPanel tekstPanel = new JPanel();
        tekstPanel.setLayout(new BoxLayout(tekstPanel, BoxLayout.Y_AXIS));
        tekstPanel.setBackground(Color.WHITE);

        // Tytuł misji
        JLabel tytulLabel = new JLabel(misja.getNazwa());
        tytulLabel.setFont(new Font("Arial", Font.BOLD, 16));
        tytulLabel.setForeground(Color.BLACK);
        tekstPanel.add(tytulLabel);

        tekstPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        // Opis misji
        JLabel opisLabel = new JLabel("<html>" + misja.getOpis() + "</html>");
        opisLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        opisLabel.setForeground(new Color(80, 80, 80));
        tekstPanel.add(opisLabel);

        // Status
        if (wykonana) {
            tekstPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            JLabel wykonanaLabel = new JLabel("WYKONANA!");
            wykonanaLabel.setFont(new Font("Arial", Font.BOLD, 12));
            wykonanaLabel.setForeground(new Color(34, 139, 34));
            tekstPanel.add(wykonanaLabel);
        }

        panel.add(tekstPanel, BorderLayout.CENTER);

        return panel;
    }

}

