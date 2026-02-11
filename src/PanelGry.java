import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Panel zawierający obszar gry
 * <p>
 *     Łączy w sobie główny panel rozgrywki (GlownyPanelGry) oraz prawy panel z listą elementów (PrawyPanelGry).
 *     Wykorzystuje BorderLayout do organizacji komponentów.
 * </p>
 * @author Jakub Piszczek
 * @version 1.0
 */
public class PanelGry extends JPanel {

    /** Referencja do głównego okna */
    private OknoGry okno;

    /** Lista wszystkich elementów w grze */
    private List<Element> elementy;

    /** Silnik łączenia elementów */
    private SilnikLaczenia silnik;

    /** Prawy panel z listą odkrytych elementów */
    private PrawyPanelGry prawyPanelGry;

    /** Główny panel z obszarem rozgrywki */
    private GlownyPanelGry glownyPanelGry;

    /**
     * Konstruktor tworzący panel gry
     *
     * @param okno okno główne okno gry
     * @param elementy elementy lista wszystkich elementów
     * @param silnik silnik łączenia elementów
     */
    public PanelGry(OknoGry okno, List<Element> elementy, SilnikLaczenia silnik) {
        this.okno = okno;
        this.elementy = elementy;
        this.silnik = silnik;

        setLayout(new BorderLayout());

        //Dodanie paneli
        prawyPanelGry = new PrawyPanelGry(okno, elementy);
        glownyPanelGry = new GlownyPanelGry(okno,silnik,prawyPanelGry);

        add(prawyPanelGry, BorderLayout.EAST);
        add(glownyPanelGry, BorderLayout.WEST);
    }

    /**
     * Zwraca referencję do prawego panelu gry.
     *
     * @return prawy panel z listą elementów
     */
    public PrawyPanelGry getPrawyPanelGry() {
        return prawyPanelGry;
    }

    /**
     * Zwraca referencję do głównego panelu gry.
     *
     * @return główny panel rozgrywki
     */
    public GlownyPanelGry getGlownyPanelGry() {
        return glownyPanelGry;
    }
}
