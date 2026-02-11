import javax.swing.*;
import java.awt.*;

/**
 * Panel dialogowy z potwierdzeniem resetowania postępu gry.
 * <p>
 *    Wyświetla pytanie czy użytkownik na pewno chce zresetować postęp
 *    oraz przyciski "Tak" i "Nie". Po potwierdzeniu resetuje grę do stanu początkowego
 *    z 4 podstawowymi żywiołami i odświeża wszystkie panele interfejsu.
 * </p>
 * @author Jakub Piszczek
 * @version 1.0
 */
public class PanelPotwierdzeniaResetu extends JPanel {

    /**
     * Konstruktor tworzący panel potwierdzenia resetu.
     *
     * @param dialog okno dialogowe zawierające ten panel
     * @param silnik silnik łączenia elementów (do wykonania resetu)
     * @param prawyPanel prawy panel gry (do odświeżenia listy elementów)
     * @param glownyPanel główny panel gry (do odświeżenia licznika i obszaru gry)
     */
    public PanelPotwierdzeniaResetu(JDialog dialog, SilnikLaczenia silnik,
                                    PrawyPanelGry prawyPanel,
                                    GlownyPanelGry glownyPanel) {  // DODAJ glownyPanel jako parametr
        setPreferredSize(new Dimension(400, 200));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(new Color(83, 67, 192), 5));

        // Tytuł
        JPanel panelTytul = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelTytul.setBackground(new Color(83, 67, 192));
        JLabel tytul = new JLabel("Potwierdzenie resetu gry");
        tytul.setForeground(Color.WHITE);
        tytul.setFont(new Font("Arial", Font.BOLD, 20));
        panelTytul.add(tytul);
        add(panelTytul, BorderLayout.NORTH);

        // Tekst pytania
        JLabel pytanie = new JLabel("Czy na pewno chcesz zresetować postęp gry?");
        pytanie.setHorizontalAlignment(SwingConstants.CENTER);
        pytanie.setFont(new Font("Arial", Font.PLAIN, 18));
        add(pytanie, BorderLayout.CENTER);

        // Przyciski tak/nie
        JPanel panelPrzyciskow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton takButton = new JButton("Tak");
        takButton.setFont(new Font("Arial", Font.PLAIN, 20));
        takButton.setBackground(new Color(198, 141, 122));
        takButton.setForeground(new Color(0, 0, 0));
        takButton.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0), 3));
        JButton nieButton = new JButton("Nie");
        nieButton.setFont(new Font("Arial", Font.PLAIN, 20));
        nieButton.setBackground(new Color(198, 141, 122));
        nieButton.setForeground(new Color(0, 0, 0));
        nieButton.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0), 3));
        takButton.setPreferredSize(new Dimension(100, 40));
        nieButton.setPreferredSize(new Dimension(100, 40));
        panelPrzyciskow.add(takButton);
        panelPrzyciskow.add(nieButton);
        add(panelPrzyciskow, BorderLayout.SOUTH);

        takButton.addActionListener(e -> {
            silnik.resetujGre(Config.SCIEZKA_ODKRYTE);

            // Odśwież panel
            if (prawyPanel != null) {
                prawyPanel.odswiezListeElementow();
            }

            if (glownyPanel != null) {
                glownyPanel.wyczyscObszar();
                glownyPanel.odswiezOdkryteElementy();
            }

            JOptionPane.showMessageDialog(dialog,
                    "Gra została zresetowana!\nMożesz zacząć od nowa z podstawowymi żywiołami:\nOgień, Woda, Ziemia, Powietrze",
                    "Reset zakończony",
                    JOptionPane.INFORMATION_MESSAGE);

            dialog.dispose();
        });

        nieButton.addActionListener(e -> {
            dialog.dispose();
        });
    }
}

