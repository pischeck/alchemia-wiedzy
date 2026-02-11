import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.dnd.*;
import java.util.ArrayList;
import java.util.List;
/**
 * Główny panel rozgrywki umożliwiający przeciąganie i łączenie elementów.
 * <p>
 * Obsługuje mechanizm Drag and Drop, pozwalając graczowi:
 * - Przeciągać elementy z prawego panelu na obszar gry
 * - Łączyć elementy ze sobą przez ich nakładanie
 * - Przesuwać elementy po obszarze gry
 * - Usuwać elementy przez przeciągnięcie z powrotem na prawy panel
 * </p>
 * @author Jakub Piszczek
 * @version 1.0
 */
public class GlownyPanelGry extends JPanel {

    /** Referencja do głównego okna */
    private OknoGry okno;

    /** Silnik łączenia elementów */
    private SilnikLaczenia silnik;

    /** Referencja do prawego panelu */
    private PrawyPanelGry prawyPanel;

    /** Panel zawierający elementy na planszy */
    private final JPanel panelElementow;

    /** Etykieta wyświetlająca komunikaty o akcjach gracza */
    private JLabel komunikatLabel;

    /** Etykieta pokazująca licznik odkrytych elementów */
    private JLabel licznikElementowLabel;

    /** Lista paneli elementów znajdujących się obecnie na planszy */
    private List<ElementPanel> elementyNaPlanszy = new ArrayList<>();

    /** Niestandardowy DataFlavor dla elementów z planszy (do Drag and Drop) */
    public static DataFlavor elementPanelFlavor;

    static {
        try {
            elementPanelFlavor = new DataFlavor(
                    DataFlavor.javaJVMLocalObjectMimeType +
                            ";class=" + ElementPanelData.class.getName()
            );
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Klasa danych przechowująca informacje o elemencie na planszy.
     * <p>
     *     Używana do transferu danych podczas operacji Drag and Drop.
     * </p>
     */
    static class ElementPanelData {

        /** Panel elementu na planszy */
        public ElementPanel panel;

        /** Obiekt elementu */
        public Element element;

        /**
         * Konstruktor tworzący dane elementu.
         *
         * @param panel panel elementu
         * @param element obiekt elementu
         */
        public ElementPanelData(ElementPanel panel, Element element) {
            this.panel = panel;
            this.element = element;
        }
    }

    /**
     * Konstruktor tworzący główny panel gry.
     *
     * @param okno główne okno gry
     * @param silnik silnik łączenia elementów
     * @param prawyPanel prawy panel z listą elementów
     */
    public GlownyPanelGry(OknoGry okno, SilnikLaczenia silnik, PrawyPanelGry prawyPanel) {
        this.okno = okno;
        this.silnik = silnik;
        this.prawyPanel = prawyPanel;

        setPreferredSize(new Dimension(964, 0));
        setBorder(BorderFactory.createLineBorder(new Color(175, 183, 245), 4));
        setBackground(new Color(255, 255, 255));
        setLayout(new BorderLayout());

        // Górny panel
        JPanel panelGorny = new JPanel(new BorderLayout());
        panelGorny.setBackground(new Color(175, 183, 245));
        panelGorny.setPreferredSize(new Dimension(964, 80));

        JLabel instrukcjaLabel = new JLabel("Przeciągnij elementy na siebie, aby je połączyć!");
        instrukcjaLabel.setFont(new Font("Arial", Font.BOLD, 18));
        instrukcjaLabel.setForeground(Color.BLACK);
        instrukcjaLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panelGorny.add(instrukcjaLabel, BorderLayout.NORTH);

        licznikElementowLabel = new JLabel();
        licznikElementowLabel.setFont(new Font("Arial", Font.BOLD, 16));
        licznikElementowLabel.setForeground(new Color(83, 67, 192));
        licznikElementowLabel.setHorizontalAlignment(SwingConstants.CENTER);
        aktualizujLicznik();
        panelGorny.add(licznikElementowLabel, BorderLayout.CENTER);

        add(panelGorny, BorderLayout.NORTH);

        // Główny panel
        panelElementow = new JPanel(null);
        panelElementow.setBackground(new Color(255, 255, 255));
        panelElementow.setBorder(BorderFactory.createLineBorder(new Color(175, 183, 245), 2));

        new DropTarget(panelElementow, new MainPanelDropListener());

        add(panelElementow, BorderLayout.CENTER);

        // Dolny panel
        JPanel panelDolny = new JPanel(new BorderLayout());
        panelDolny.setBackground(new Color(175, 183, 245));
        panelDolny.setPreferredSize(new Dimension(964, 60));

        komunikatLabel = new JLabel("Przeciągnij elementy z prawego panelu", SwingConstants.CENTER);
        komunikatLabel.setFont(new Font("Arial", Font.BOLD, 14));
        komunikatLabel.setForeground(Color.BLACK);
        panelDolny.add(komunikatLabel, BorderLayout.CENTER);

        JButton buttonWyczysc = new JButton("Wyczyść obszar");
        buttonWyczysc.setFont(new Font("Arial", Font.PLAIN, 18));
        buttonWyczysc.setBackground(new Color(198, 141, 122));
        buttonWyczysc.setForeground(Color.BLACK);
        buttonWyczysc.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        buttonWyczysc.setPreferredSize(new Dimension(160, 40));
        buttonWyczysc.addActionListener(e -> wyczyscObszar());
        panelDolny.add(buttonWyczysc, BorderLayout.EAST);

        add(panelDolny, BorderLayout.SOUTH);
    }

    /**
     * Wewnętrzna klasa reprezentująca panel elementu na obszarze gry.
     * <p>
     *     Każdy element umieszczony na planszy jest reprezentowany przez ten panel,
     *     który zawiera ikonę, nazwę i obsługuje Drag and Drop.
     * </p>
     */
    private class ElementPanel extends JPanel {

        /** Element reprezentowany przez ten panel */
        private Element element;

        /**
         * Konstruktor tworzący panel elementu.
         *
         * @param element element do wyświetlenia
         * @param x pozycja X na planszy
         * @param y pozycja Y na planszy
         */
        public ElementPanel(Element element, int x, int y) {
            this.element = element;
            setLayout(new BorderLayout());
            setPreferredSize(new Dimension(100, 100));
            setSize(100, 100);
            setLocation(x, y);
            setBackground(Color.WHITE);


            // Ikona
            try {
                ImageIcon ikona = new ImageIcon(element.getIkona());
                Image img = ikona.getImage();
                Image scaledImg = img.getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                JLabel ikonaLabel = new JLabel(new ImageIcon(scaledImg));
                add(ikonaLabel, BorderLayout.CENTER);
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Nazwa
            JLabel nazwaLabel = new JLabel(element.getNazwa(), SwingConstants.CENTER);
            nazwaLabel.setFont(new Font("Arial", Font.BOLD, 11));
            add(nazwaLabel, BorderLayout.SOUTH);

            setToolTipText(element.getOpisNaukowy());

            ustawDragging();
        }

        /**
         * Konfiguruje mechanizm Drag and Drop dla panelu elementu.
         * <p>
         *     Pozwala na przeciąganie elementu po planszy i upuszczanie na inne elementy.
         * </p>
         */
        private void ustawDragging() {
            DragSource dragSource = new DragSource();
            dragSource.createDefaultDragGestureRecognizer(
                    this,
                    DnDConstants.ACTION_MOVE,
                    new DragGestureListener() {
                        @Override
                        public void dragGestureRecognized(DragGestureEvent dge) {
                            TransferableElementPanel transferable = new TransferableElementPanel(
                                    new ElementPanelData(ElementPanel.this, element)
                            );
                            dge.startDrag(DragSource.DefaultMoveDrop, transferable);
                        }
                    }
            );

            new DropTarget(this, new ElementDropListener(this));
        }

        /**
         * Zwraca element reprezentowany przez ten panel.
         *
         * @return obiekt elementu
         */
        public Element getElement() {
            return element;
        }
    }

    /**
     * Klasa Transferable dla elementu z planszy.
     * <p>
     *     Umożliwia transfer danych elementu podczas operacji Drag and Drop.
     * </p>
     */
    private class TransferableElementPanel implements Transferable {

        /** Dane elementu do transferu */
        private ElementPanelData data;

        /**
         * Konstruktor tworzący obiekt Transferable.
         *
         * @param data dane elementu
         */
        public TransferableElementPanel(ElementPanelData data) {
            this.data = data;
        }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{elementPanelFlavor};
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return flavor.equals(elementPanelFlavor);
        }

        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (flavor.equals(elementPanelFlavor)) {
                return data;
            }
            throw new UnsupportedFlavorException(flavor);
        }
    }

    /**
     * Listener obsługujący upuszczanie elementów na głównym obszarze gry.
     * <p>
     * Rozróżnia między:
     * - Elementami z planszy (przemieszczanie/łączenie)
     * - Elementami z prawego panelu (dodawanie nowych)
     * </p>
     */
    private class MainPanelDropListener extends DropTargetAdapter {
        @Override
        public void drop(DropTargetDropEvent dtde) {
            try {
                Transferable transferable = dtde.getTransferable();

                // czy element z planszy
                if (transferable.isDataFlavorSupported(elementPanelFlavor)) {
                    dtde.acceptDrop(DnDConstants.ACTION_MOVE);

                    ElementPanelData data = (ElementPanelData) transferable.getTransferData(elementPanelFlavor);
                    Point dropPoint = dtde.getLocation();

                    // czy upuszczono na inny element
                    ElementPanel targetPanel = znajdzElementNaPozycji(dropPoint);

                    if (targetPanel != null && targetPanel != data.panel) {
                        polaczElementy(data.element, targetPanel.getElement(), data.panel, targetPanel);
                    } else {
                        // przenieś element
                        int newX = Math.max(0, Math.min(dropPoint.x - 50, panelElementow.getWidth() - 100));
                        int newY = Math.max(0, Math.min(dropPoint.y - 50, panelElementow.getHeight() - 100));
                        data.panel.setLocation(newX, newY);
                        panelElementow.revalidate();
                        panelElementow.repaint();
                    }

                    dtde.dropComplete(true);
                }
                // sprawdz czy element z prawego panelu
                else if (transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);

                    String nazwaElementu = (String) transferable.getTransferData(DataFlavor.stringFlavor);
                    Element element = Element.znajdzElement(silnik.getElementy(), nazwaElementu);

                    if (element != null && element.isCzyOdkryty()) {
                        Point dropPoint = dtde.getLocation();

                        // sprawdz czy nie upuszczono na istniejący element
                        ElementPanel targetPanel = znajdzElementNaPozycji(dropPoint);

                        if (targetPanel != null) {
                            polaczElementy(element, targetPanel.getElement(), null, targetPanel);
                        } else {
                            dodajElementNaPlansze(element, dropPoint.x - 50, dropPoint.y - 50);
                        }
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
    }


    /**
     * Listener obsługujący upuszczanie elementów bezpośrednio na inny element.
     * <p>
     *     Automatycznie próbuje połączyć elementy, gdy jeden zostanie upuszczony na drugi.
     * </p>
     */
    private class ElementDropListener extends DropTargetAdapter {

        /** Panel docelowy, na który upuszczono element */
        private ElementPanel targetPanel;

        /**
         * Konstruktor tworzący listener dla panelu elementu.
         *
         * @param targetPanel panel docelowy
         */
        public ElementDropListener(ElementPanel targetPanel) {
            this.targetPanel = targetPanel;
        }

        @Override
        public void drop(DropTargetDropEvent dtde) {
            try {
                Transferable transferable = dtde.getTransferable();

                // element z planszy
                if (transferable.isDataFlavorSupported(elementPanelFlavor)) {
                    dtde.acceptDrop(DnDConstants.ACTION_MOVE);
                    ElementPanelData data = (ElementPanelData) transferable.getTransferData(elementPanelFlavor);

                    if (data.panel != targetPanel &&
                            !data.element.getNazwa().equals(targetPanel.getElement().getNazwa())) {
                        polaczElementy(data.element, targetPanel.getElement(), data.panel, targetPanel);
                    }

                    dtde.dropComplete(true);
                }
                // element z prawego panelu
                else if (transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    String nazwaElementu = (String) transferable.getTransferData(DataFlavor.stringFlavor);
                    Element element = Element.znajdzElement(silnik.getElementy(), nazwaElementu);

                    if (element != null && !element.getNazwa().equals(targetPanel.getElement().getNazwa())) {
                        polaczElementy(element, targetPanel.getElement(), null, targetPanel);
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
            targetPanel.setBackground(new Color(200, 255, 200));
        }

        @Override
        public void dragExit(DropTargetEvent dte) {
            targetPanel.setBackground(Color.WHITE);
        }
    }

    /**
     * Wyszukuje panel elementu na określonej pozycji.
     *
     * @param p punkt do sprawdzenia
     * @return panel elementu na danej pozycji lub null jeśli nie znaleziono
     */
    private ElementPanel znajdzElementNaPozycji(Point p) {
        for (ElementPanel ep : elementyNaPlanszy) {
            if (ep.getBounds().contains(p)) {
                return ep;
            }
        }
        return null;
    }

    /**
     * Dodaje nowy element na planszę gry.
     *
     * @param element element do dodania
     * @param x pozycja X (zostanie ograniczona do granic planszy)
     * @param y pozycja Y (zostanie ograniczona do granic planszy)
     */
    private void dodajElementNaPlansze(Element element, int x, int y) {
        x = Math.max(0, Math.min(x, panelElementow.getWidth() - 100));
        y = Math.max(0, Math.min(y, panelElementow.getHeight() - 100));

        ElementPanel elementPanel = new ElementPanel(element, x, y);
        elementyNaPlanszy.add(elementPanel);
        panelElementow.add(elementPanel);
        panelElementow.revalidate();
        panelElementow.repaint();

        komunikatLabel.setText("Dodano " + element.getNazwa());
    }

    /**
     * Łączy dwa elementy ze sobą.
     * <p>
     *     Usuwa oba elementy źródłowe z planszy i dodaje element wynikowy na pozycji drugiego elementu.
     *     Jeśli kombinacja jest poprawna i odkryto nowy element, wyświetla okno z ciekawostką.
     * </p>
     * @param element1 pierwszy element do połączenia
     * @param element2 drugi element do połączenia
     * @param panel1 panel pierwszego elementu (może być null jeśli element z prawego panelu)
     * @param panel2 panel drugiego elementu
     */
    private void polaczElementy(Element element1, Element element2, ElementPanel panel1, ElementPanel panel2) {
        boolean[] nowy = new boolean[1];
        Element wynik = silnik.polacz(element1, element2);

        if (wynik != null) {
            if (panel1 != null) {
                elementyNaPlanszy.remove(panel1);
                panelElementow.remove(panel1);
            }
            if (panel2 != null) {
                Point pozycja = panel2.getLocation();
                elementyNaPlanszy.remove(panel2);
                panelElementow.remove(panel2);
                dodajElementNaPlansze(wynik, pozycja.x, pozycja.y);
            }

            pokazOdkrycie(wynik);
            aktualizujLicznik();
            prawyPanel.odswiezListeElementow();
            panelElementow.revalidate();
            panelElementow.repaint();
        } else {
            komunikatLabel.setText("Nie można połączyć: " + element1.getNazwa() + " + " + element2.getNazwa());
        }
    }

    /**
     * Wyświetla okno dialogowe z informacją o odkryciu nowego elementu.
     * <p>
     *    Pokazuje nazwę elementu oraz naukową ciekawostkę na jego temat.
     * </p>
     * @param wynik odkryty element
     */
    private void pokazOdkrycie(Element wynik) {
        Timer timer = new Timer(2000, e -> komunikatLabel.setText("Przeciągnij elementy aby je łączyć"));
        timer.setRepeats(false);
        komunikatLabel.setText("✨ Odkryto: " + wynik.getNazwa());
        timer.start();
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                    "Odkryto nowy element: " + wynik.getNazwa() + "\n\n" +
                            "Ciekawostka: " + wynik.getOpisNaukowy(),
                    "Nowe odkrycie! ✨",
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }

    /**
     * Usuwa wszystkie elementy z obszaru gry.
     */
    public void wyczyscObszar() {
        elementyNaPlanszy.clear();
        panelElementow.removeAll();
        panelElementow.revalidate();
        panelElementow.repaint();
        komunikatLabel.setText("Obszar wyczyszczony");
    }

    /**
     * Aktualizuje wyświetlany licznik odkrytych elementów.
     */
    private void aktualizujLicznik() {
        int odkryte = 0;
        int wszystkie = silnik.getElementy().size();

        for (Element e : silnik.getElementy()) {
            if (e.isCzyOdkryty()) {
                odkryte++;
            }
        }

        licznikElementowLabel.setText("Odkryte elementy: " + odkryte + "/" + wszystkie);
    }

    /**
     * Odświeża licznik odkrytych elementów.
     * <p>
     *    Wywoływana po resecie gry lub odkryciu nowych elementów.
     * </p>
     */
    public void odswiezOdkryteElementy() {
        aktualizujLicznik();
    }

    /**
     * Usuwa konkretny panel elementu z planszy.
     * <p>
     *    Używana gdy gracz przeciąga element z powrotem na prawy panel.
     * </p>
     * @param panel panel elementu do usunięcia
     */
    public void usunElementZPlanszy(ElementPanel panel) {
        elementyNaPlanszy.remove(panel);
        panelElementow.remove(panel);
        panelElementow.revalidate();
        panelElementow.repaint();
        komunikatLabel.setText("Usunięto element z obszaru gry");
    }
}
