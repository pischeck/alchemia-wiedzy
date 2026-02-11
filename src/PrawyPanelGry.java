import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.dnd.*;
import java.util.List;

/**
 * Prawy panel wyświetlający listę odkrytych elementów.
 * <p>
 *    Zawiera przewijalną listę wszystkich odkrytych elementów, które gracz może
 *    przeciągać na główny obszar gry. Elementy są wyświetlane z ikonami i nazwami.
 *    Panel obsługuje również usuwanie elementów z głównego panelu przez upuszczenie ich na listę.
 * </p>
 * @author Jakub Piszczek
 * @version 1.0
 */
public class PrawyPanelGry extends JPanel {

    /** Referencja do głównego okna */
    private OknoGry okno;

    /** Lista wszystkich elementów w grze */
    private List<Element> elementy;

    /** Panel zawierający listę elementów */
    private JPanel panelLista;

    /**
     * Konstruktor tworzący prawy panel gry.
     *
     * @param okno główne okno gry
     * @param elementy lista wszystkich elementów w grze
     */
    public PrawyPanelGry(OknoGry okno, List<Element> elementy) {
        this.okno = okno;
        this.elementy = elementy;

        setPreferredSize(new Dimension(300, 0));
        setLayout(new BorderLayout());
        setBackground(new Color(153, 140, 254));
        setBorder(BorderFactory.createLineBorder(new Color(83, 67, 192), 4));

        // Nazwa gry z ikoną
        JPanel nazwaGryPanel = new JPanel();
        nazwaGryPanel.setBackground(new Color(153, 140, 254));
        ImageIcon ikonaAlchemy = new ImageIcon(Config.IKONA_ALCHEMY);
        Image image = ikonaAlchemy.getImage();
        Image scaledImage = image.getScaledInstance(80, 80, Image.SCALE_SMOOTH);
        ImageIcon scaledIkonaAlchemy = new ImageIcon(scaledImage);
        JLabel nazwaGryLabel = new JLabel("Alchemia Wiedzy!", scaledIkonaAlchemy, JLabel.CENTER);
        nazwaGryLabel.setIconTextGap(15);
        nazwaGryLabel.setFont(new Font("Arial", Font.BOLD, 20));
        nazwaGryPanel.add(nazwaGryLabel);
        add(nazwaGryPanel, BorderLayout.NORTH);

        // Lista Elementów
        panelLista = new JPanel();
        panelLista.setLayout(new BoxLayout(panelLista, BoxLayout.Y_AXIS));
        panelLista.setBackground(new Color(153, 140, 254));

        JScrollPane scrollPane = new JScrollPane(panelLista);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(153, 140, 254));

        add(scrollPane, BorderLayout.CENTER);

        // Wypełnij listę elementami
        odswiezListeElementow();

        // Panel z przyciskami
        JPanel panelPrzyciski = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelPrzyciski.setBackground(new Color(153, 140, 254));
        panelPrzyciski.setPreferredSize(new Dimension(300, 50));

        JButton buttonMenu = new JButton("Menu");
        buttonMenu.setFont(new Font("Arial", Font.PLAIN, 18));
        buttonMenu.setBackground(new Color(198, 141, 122));
        buttonMenu.setForeground(Color.BLACK);
        buttonMenu.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        buttonMenu.setPreferredSize(new Dimension(120, 40));
        panelPrzyciski.add(buttonMenu);
        buttonMenu.addActionListener(e -> okno.pokazPanel("menu"));

        JButton buttonMisje = new JButton("Misje");
        buttonMisje.setFont(new Font("Arial", Font.PLAIN, 18));
        buttonMisje.setBackground(new Color(198, 141, 122));
        buttonMisje.setForeground(Color.BLACK);
        buttonMisje.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        buttonMisje.setPreferredSize(new Dimension(120, 40));
        panelPrzyciski.add(buttonMisje);
        buttonMisje.addActionListener(e -> okno.pokazOknoMisji());

        add(panelPrzyciski, BorderLayout.SOUTH);


        new DropTarget(this, new PrawyPanelDropListener());
    }

    /**
     * Listener obsługujący upuszczanie elementów na prawy panel.
     * <p>
     *    Gdy gracz przeciągnie element z głównego panelu na prawy panel,
     *    element zostaje usunięty z obszaru gry.
     * </p>
     */
    private class PrawyPanelDropListener extends DropTargetAdapter {
        @Override
        public void drop(DropTargetDropEvent dtde) {
            try {
                Transferable transferable = dtde.getTransferable();

                // sprawdz element z głównego panelu
                if (transferable.isDataFlavorSupported(GlownyPanelGry.elementPanelFlavor)) {
                    dtde.acceptDrop(DnDConstants.ACTION_MOVE);

                    GlownyPanelGry.ElementPanelData data =
                            (GlownyPanelGry.ElementPanelData) transferable.getTransferData(
                                    GlownyPanelGry.elementPanelFlavor
                            );

                    // Usuń element
                    if (okno.getPanelGry() != null && okno.getPanelGry().getGlownyPanelGry() != null) {
                        okno.getPanelGry().getGlownyPanelGry().usunElementZPlanszy(data.panel);
                        System.out.println("Usunięto element: " + data.element.getNazwa());
                    }

                    dtde.dropComplete(true);
                } else {
                    dtde.rejectDrop();
                }
            } catch (Exception e) {
                e.printStackTrace();
                dtde.dropComplete(false);
            }
        }

        @Override
        public void dragEnter(DropTargetDragEvent dtde) {
            setBackground(new Color(180, 160, 254));
        }

        @Override
        public void dragExit(DropTargetEvent dte) {
            setBackground(new Color(153, 140, 254));
        }
    }

    /**
     * Odświeża listę wyświetlanych elementów.
     * <p>
     *    Usuwa wszystkie elementy z listy i dodaje ponownie tylko odkryte elementy.
     *    Wywoływana po odkryciu nowego elementu lub resecie gry.
     * </p>
     */
    public void odswiezListeElementow() {
        panelLista.removeAll();

        for (Element element : elementy) {
            if (element.isCzyOdkryty()) {
                JPanel elementPanel = stworzPanelElementu(element);
                panelLista.add(elementPanel);
                panelLista.add(Box.createRigidArea(new Dimension(0, 5)));
            }
        }

        panelLista.revalidate();
        panelLista.repaint();
    }

    /**
     * Tworzy panel reprezentujący pojedynczy element na liście.
     * <p>
     *    Panel zawiera ikonę, nazwę elementu i obsługuje Drag and Drop.
     *    Tooltip wyświetla opis naukowy elementu.
     * </p>
     * @param element element do wyświetlenia
     * @return panel z reprezentacją elementu
     */
    private JPanel stworzPanelElementu(Element element) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(5, 5));
        panel.setBackground(new Color(198, 141, 122));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(83, 67, 192), 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        panel.setMaximumSize(new Dimension(280, 60));

        try {
            ImageIcon ikona = new ImageIcon(element.getIkona());
            Image img = ikona.getImage();
            Image scaledImg = img.getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            JLabel ikonaLabel = new JLabel(new ImageIcon(scaledImg));
            panel.add(ikonaLabel, BorderLayout.WEST);
        } catch (Exception e) {
            e.printStackTrace();
        }

        JLabel nazwaLabel = new JLabel(element.getNazwa());
        nazwaLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nazwaLabel.setForeground(Color.BLACK);
        panel.add(nazwaLabel, BorderLayout.CENTER);

        panel.setToolTipText(element.getOpisNaukowy());

        ustawDragSource(panel, element);

        return panel;
    }

    /**
     * Konfiguruje mechanizm Drag and Drop dla panelu elementu.
     * <p>
     *    Pozwala na przeciąganie elementu z listy na główny obszar gry.
     * </p>
     * @param panel panel elementu
     * @param element obiekt elementu
     */
    private void ustawDragSource(JPanel panel, Element element) {
        DragSource dragSource = new DragSource();
        dragSource.createDefaultDragGestureRecognizer(
                panel,
                DnDConstants.ACTION_COPY,
                new DragGestureListener() {
                    @Override
                    public void dragGestureRecognized(DragGestureEvent dge) {
                        StringSelection transferable = new StringSelection(element.getNazwa());
                        dge.startDrag(DragSource.DefaultCopyDrop, transferable);
                    }
                }
        );

        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}

