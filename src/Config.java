/**
 * Klasa przechowująca stałe konfiguracyjne aplikacji.
 * <p>
 *    Zawiera ścieżki do plików zasobów (elementy, kombinacje, ikony, tła)
 *    oraz ścieżkę do pliku zapisu postępu gry.
 * </p>
 * @author Jakub Piszczek
 * @version 1.0
 */
public class Config {

    /** Ścieżka do obrazu tła menu */
    public static final String SCIEZKA_TLO = "res/Images/game-background.jpg";

    /** Ścieżka do pliku z definicjami elementów */
    public static final String SCIEZKA_ELEMENTY = "res/elementy.txt";

    /** Ścieżka do pliku z definicjami kombinacji */
    public static final String SCIEZKA_KOMBINACJE = "res/kombinacje.txt";

    /** Ścieżka do pliku z zapisanymi odkrytymi elementami */
    public static final String SCIEZKA_ODKRYTE = "res/odkryte.txt";

    /** Ścieżka do ikony aplikacji */
    public static final String IKONA_ALCHEMY = "res/Images/alchemy.png";
}
