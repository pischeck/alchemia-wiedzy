import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Klasa reprezentująca kombinację dwóch elementów prowadzącą do powstania nowego elementu.
 * <p>
 * Przechowuje informację o dwóch elementach wejściowych i jednym elemencie wynikowym.
 * </p>
 * @author Jakub Piszczek
 * @version 1.0
 */
public class Kombinacja {

    /** Pierwszy element kombinacji */
    private Element element1;

    /** Drugi element kombinacji */
    private Element element2;

    /** Element będący wynikiem połączenia */
    private Element wynik;

    /**
     * Konstruktor tworzący nową kombinację.
     *
     * @param element1 pierwszy element
     * @param element2 drugi element
     * @param wynik element wynikowy
     */
    public Kombinacja(Element element1, Element element2, Element wynik) {
        this.element1 = element1;
        this.element2 = element2;
        this.wynik = wynik;
    }

    /**
     * Zwraca pierwszy element kombinacji.
     *
     * @return pierwszy element
     */
    public Element getElement1() {
        return element1;
    }

    /**
     * Zwraca drugi element kombinacji.
     *
     * @return drugi element
     */
    public Element getElement2() {
        return element2;
    }

    /**
     * Zwraca element wynikowy kombinacji.
     *
     * @return element wynikowy
     */
    public Element getWynik() {
        return wynik;
    }


    /**
     * Wczytuje kombinacje z pliku tekstowego.
     * <p>
     * Format pliku: element1+element2=wynik (jedna linia = jedna kombinacja).
     * </p>
     * @param sciezkaPliku ścieżka do pliku z kombinacjami
     * @param elementy lista wszystkich dostępnych elementów w grze
     * @return lista wczytanych kombinacji
     */
    public static List<Kombinacja> wczytajKombinacjeZPliku(String sciezkaPliku, List<Element> elementy) {
        List<Kombinacja> kombinacje = new ArrayList<>();

        try(BufferedReader br = new BufferedReader(new FileReader(sciezkaPliku))) {
            String linia;
            while ((linia = br.readLine()) != null) {
                String[] czesci = linia.split("[+=]");
                if(czesci.length == 3) {
                    String nazwa1 = czesci[0].trim();
                    String nazwa2 = czesci[1].trim();
                    String wynik = czesci[2].trim();

                    Element e1 = Element.znajdzElement(elementy, nazwa1);
                    Element e2 = Element.znajdzElement(elementy, nazwa2);
                    Element wynikE1 = Element.znajdzElement(elementy, wynik);

                    if(e1 != null && e2 != null && wynikE1 != null) {
                        kombinacje.add(new Kombinacja(e1, e2, wynikE1));
                    } else {
                        System.out.println("Nie znalezniono elementow dla linii: " + linia);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return kombinacje;
    }


}

