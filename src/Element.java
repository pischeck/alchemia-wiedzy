import javax.imageio.IIOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Klasa reprezentujaca element w grze
 * <p>
 * Kazdy element posiada nazwe, opis naukowy, sciezke do ikony oraz status odkrycia.
 * Elementy moga byc lacone ze soba, tworzac nowe elementy.
 * </p>
 * @author Jakub Piszczek
 * @version 1.0
 */
public class Element {

    /** Nazwa elementu (np. "Ogień", "Woda") */
    private final String nazwa;

    /** Opis naukowy/ciekawostka o elemencie */
    private final String opisNaukowy;

    /** Ścieżka do pliku ikony elementu */
    private final String ikona;

    /** Flaga określająca, czy element został już odkryty przez gracza */
    private boolean czyOdkryty;

    /**
     * Konstruktor tworzący nowy element.
     *
     * @param nazwa nazwa elementu
     * @param opisNaukowy opis naukowy lub ciekawostka o elemencie
     * @param ikona ścieżka do pliku ikony
     */
    public Element(String nazwa, String opisNaukowy, String ikona) {
        this.nazwa = nazwa;
        this.opisNaukowy = opisNaukowy;
        this.ikona = ikona;
        this.czyOdkryty = false;
    }

    /**
     * Zwraca nazwę elementu.
     *
     * @return nazwa elementu
     */
    public String getNazwa() {
        return nazwa;
    }

    /**
     * Zwraca opis naukowy elementu.
     *
     * @return opis naukowy lub ciekawostka
     */
    public String getOpisNaukowy() {
        return opisNaukowy;
    }

    /**
     * Zwraca ścieżkę do ikony elementu.
     *
     * @return ścieżka do pliku ikony
     */
    public String getIkona() {
        return ikona;
    }

    /**
     * Sprawdza, czy element został odkryty.
     *
     * @return true jeśli element jest odkryty, false w przeciwnym razie
     */
    public boolean isCzyOdkryty() {
        return czyOdkryty;
    }

    /**
     * Ustawia status odkrycia elementu.
     *
     * @param czyOdkryty nowy status odkrycia
     */
    public void setCzyOdkryty(boolean czyOdkryty) {
        this.czyOdkryty = czyOdkryty;
    }

    /**
     * Wczytuje elementy z pliku tekstowego.
     * <p>
     * Format pliku: nazwa;opisNaukowy;ścieżkaIkony (jedna linia = jeden element).
     * </p>
     * @param sciezkaPliku ścieżka do pliku z elementami
     * @return lista wczytanych elementów
     * @throws IOException w przypadku błędu odczytu pliku
     */
    public static List<Element> wczytajElementyZPliku(String  sciezkaPliku) throws IOException {
        List<Element> elementy = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(sciezkaPliku))) {
            String linia;
            while ((linia = br.readLine()) != null) {
                String[] pola = linia.split(";");
                if(pola.length == 3) {
                    Element e = new Element(pola[0], pola[1], pola[2]);
                    elementy.add(e);
                }
            }
        } catch (IIOException ex) {
            ex.printStackTrace();
        }
        return elementy;
    }

    /**
     * Wyszukuje element po nazwie w podanej liście.
     *
     * @param elementy lista elementów do przeszukania
     * @param nazwa nazwa szukanego elementu
     * @return znaleziony element lub null jeśli nie znaleziono
     */
    public static Element znajdzElement(List<Element> elementy, String nazwa) {
        for (Element e : elementy) {
            if (e.getNazwa().equalsIgnoreCase(nazwa)) {
                return e;
            }
        }
        return null;
    }

}
