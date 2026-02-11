import java.io.*;
import java.util.List;

/**
 * Silnik odpowiedzialny za łączenie elementów i zarządzanie postępem gry.
 * <p>
 * Obsługuje łączenie elementów według zdefiniowanych kombinacji, zapisuje i wczytuje
 * postęp gry z pliku, oraz zarządza statusami odkrycia elementów.
 * </p>
 * @author Jakub Piszczek
 * @version 1.0
 */
public class SilnikLaczenia {

    /** Lista wszystkich kombinacji w grze */
    private List<Kombinacja> kombinacje;

    /** Lista wszystkich elementów w grze */
    private List<Element> elementy;

    /**
     * Konstruktor inicjalizujący silnik łączenia.
     * <p>
     * Automatycznie wczytuje zapisany postęp gry i zapewnia dostępność podstawowych żywiołów.
     * </p>
     * @param kombinacje lista kombinacji elementów
     * @param elementy lista wszystkich elementów
     */
    public SilnikLaczenia(List<Kombinacja> kombinacje, List<Element> elementy) {
        this.kombinacje = kombinacje;
        this.elementy = elementy;
        wczytajOdkryteElementy(Config.SCIEZKA_ODKRYTE);
    }

    /**
     * Łączy dwa elementy zgodnie z zasadami kombinacji.
     * <p>
     * Jeśli kombinacja istnieje i wynik nie był wcześniej odkryty, oznacza go jako odkryty,
     * wyświetla ciekawostkę i zapisuje postęp do pliku.
     * </p>
     * @param e1 pierwszy element do połączenia
     * @param e2 drugi element do połączenia
     * @return element wynikowy lub null jeśli kombinacja nie istnieje
     */
    public Element polacz(Element e1, Element e2) {
        if (e1 == null || e2 == null) return null;

        for (Kombinacja k : kombinacje) {
            boolean dopasowanie1 = k.getElement1().getNazwa().equalsIgnoreCase(e1.getNazwa()) &&
                    k.getElement2().getNazwa().equalsIgnoreCase(e2.getNazwa());
            boolean dopasowanie2 = k.getElement1().getNazwa().equalsIgnoreCase(e2.getNazwa()) &&
                    k.getElement2().getNazwa().equalsIgnoreCase(e1.getNazwa());

            if (dopasowanie1 || dopasowanie2) {
                Element wynik = k.getWynik();
                if (!wynik.isCzyOdkryty()) {
                    wynik.setCzyOdkryty(true);
                    System.out.println("Odkryto nowy element: " + wynik.getNazwa());
                    System.out.println("Ciekawostka: " + wynik.getOpisNaukowy());
                    zapiszOdkryteElementy(Config.SCIEZKA_ODKRYTE);
                }
                return wynik;
            }
        }
        System.out.println("Nie znaleziono połączenia dla " + e1.getNazwa() + " + " + e2.getNazwa());
        return null;
    }

    /**
     * Zapisuje odkryte elementy do pliku.
     * <p>
     * Zapisuje nazwy wszystkich odkrytych elementów, każda w osobnej linii.
     * </p>
     * @param sciezka ścieżka do pliku zapisu
     */
    private void zapiszOdkryteElementy(String sciezka) {
        try (FileWriter fw = new FileWriter(sciezka)) {
            for (Element e : elementy) {
                if (e.isCzyOdkryty()) {
                    fw.write(e.getNazwa() + "\n");
                }
            }
            System.out.println("(Zapisano odkryte elementy do pliku)");
        } catch (IOException ex) {
            System.out.println("Błąd zapisu: " + ex.getMessage());
        }
    }

    /**
     * Wczytuje odkryte elementy z pliku.
     * <p>
     *     Odczytuje nazwę każdego odkrytego elementu i oznacza odpowiedni element jako odkryty.
     *     Jeśli plik nie istnieje, rozpoczyna nową grę z podstawowymi żywiołami.
     * </p>
     * @param sciezka ścieżka do pliku z zapisanym postępem
     */
    private void wczytajOdkryteElementy(String sciezka) {
        try (BufferedReader br = new BufferedReader(new FileReader(sciezka))) {
            String linia;
            while ((linia = br.readLine()) != null) {
                Element e = Element.znajdzElement(elementy, linia.trim());
                if (e != null) {
                    e.setCzyOdkryty(true);
                }
            }
            System.out.println("(Wczytano odkryte elementy z pliku)");
        } catch (IOException e) {
            System.out.println("Brak zapisanego postępu — zaczynamy od nowa.");
        }

        zapewnijPodstawoweElementy();
    }

    /**
     * Zapewnia dostępność podstawowych czterech żywiołów na początku gry.
     * <p>
     *     Oznacza jako odkryte: Ogień, Woda, Ziemia, Powietrze.
     * </p>
     */
    private void zapewnijPodstawoweElementy() {
        String[] podstawoweElementy = {"Ogień", "Woda", "Ziemia", "Powietrze"};
        boolean dodanoJakies = false;

        for (String nazwa : podstawoweElementy) {
            Element e = Element.znajdzElement(elementy, nazwa);
            if (e != null && !e.isCzyOdkryty()) {
                e.setCzyOdkryty(true);
                dodanoJakies = true;
                System.out.println("Dodano podstawowy element: " + nazwa);
            }
        }

        if (dodanoJakies) {
            zapiszOdkryteElementy(Config.SCIEZKA_ODKRYTE);
        }
    }

    /**
     * Wyświetla listę wszystkich odkrytych elementów w konsoli.
     */
    public void pokazOdkryteElementy() {
        System.out.println("\n=== Odkryte elementy ===");
        boolean czyJakies = false;
        for (Element e : elementy) {
            if (e.isCzyOdkryty()) {
                System.out.println("- " + e.getNazwa());
                czyJakies = true;
            }
        }
        if (!czyJakies) {
            System.out.println("Na razie nic nie odkryto!");
        }
    }

    /**
     * Resetuje postęp gry do stanu początkowego.
     * <p>
     *     Usuwa wszystkie odkrycia, pozostawiając tylko 4 podstawowe żywioły.
     *     Usuwa plik zapisu i tworzy nowy z podstawowymi elementami.
     * </p>
     * @param sciezkaZapisu ścieżka do pliku zapisu postępu
     */
    public void resetujGre(String sciezkaZapisu) {
        for (Element e : elementy) {
            e.setCzyOdkryty(false);
        }

        // Oznacz podstawowe elementy jako odkryte
        String[] podstawoweElementy = {"Ogień", "Woda", "Ziemia", "Powietrze"};
        for (String nazwa : podstawoweElementy) {
            Element e = Element.znajdzElement(elementy, nazwa);
            if (e != null) {
                e.setCzyOdkryty(true);
            }
        }

        // Usuń i zapisz nowy plik
        File plik = new File(sciezkaZapisu);
        if (plik.exists()) {
            plik.delete();
        }

        zapiszOdkryteElementy(sciezkaZapisu);
        System.out.println("Gra zresetowana do stanu początkowego z 4 podstawowymi żywiołami.");
    }

    /**
     * Zwraca listę wszystkich elementów w grze.
     *
     * @return lista elementów
     */
    public List<Element> getElementy() {
        return elementy;
    }
}
