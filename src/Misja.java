/**
 * Klasa reprezentująca misję do wykonania w grze.
 * <p>
 *    Każda misja posiada nazwę, opis oraz docelowy element do odkrycia.
 *    Misje służą jako podpowiedzi dla gracza, wskazując jakie elementy może odkryć.
 * </p>
 * @author Jakub Piszczek
 * @version 1.0
 */
public class Misja {

    /** Nazwa misji */
    private String nazwa;

    /** Opis misji zawierający podpowiedź */
    private String opis;

    /** Nazwa elementu będącego celem misji */
    private String elementDoOdkrycia; // nazwa elementu, np. "Szkło"

    /**
     * Konstruktor tworzący nową misję.
     *
     * @param nazwa nazwa misji
     * @param opis opis misji z podpowiedzią
     * @param elementDoOdkrycia nazwa elementu, który należy odkryć
     */
    public Misja(String nazwa, String opis, String elementDoOdkrycia) {
        this.nazwa = nazwa;
        this.opis = opis;
        this.elementDoOdkrycia = elementDoOdkrycia;
    }

    /**
     * Zwraca nazwę misji.
     *
     * @return nazwa misji
     */
    public String getNazwa() {
        return nazwa;
    }

    /**
     * Zwraca opis misji.
     *
     * @return opis misji z podpowiedzią
     */
    public String getOpis() {
        return opis;
    }

    /**
     * Zwraca nazwę docelowego elementu.
     *
     * @return nazwa elementu do odkrycia
     */
    public String getElementDoOdkrycia() {
        return elementDoOdkrycia;
    }

    /**
     * Zwraca informacje czy misja została wykonana
     * @param silnik silnik łączenia
     * @return czy oznaczona jako wykonana
     */
    public boolean czyWykonana(SilnikLaczenia silnik) {
        Element el = Element.znajdzElement(silnik.getElementy(), elementDoOdkrycia);
        return el != null && el.isCzyOdkryty();
    }
}
