package cz.dejvax.citydecoration;

import java.util.List;

/** Plain text only: no click events, commands or formatting are stored. */
public final class BoardText {
    public static final int LINE_COUNT = 4;
    public static final int MAX_CODEPOINTS = 48;
    public static String validate(String value) {
        if (value.codePointCount(0, value.length()) > MAX_CODEPOINTS)
            throw new IllegalArgumentException("Řádek může mít nejvýše 48 znaků.");
        if (value.codePoints().anyMatch(c -> Character.isISOControl(c) || Character.getType(c) == Character.FORMAT || c == 0xA7))
            throw new IllegalArgumentException("Použij prostý text bez řídicích a formátovacích znaků.");
        return value;
    }
    public static List<String> defaults(String id) {
        return switch (id) {
            case "departure_display" -> List.of("ODJEZDY", "Linka / Směr", "Bez údajů", "");
            case "timetable_board" -> List.of("JÍZDNÍ ŘÁD", "Linka / Směr", "Platnost:", "");
            case "terminal_bay_sign" -> List.of("STANOVIŠTĚ", "1", "", "");
            case "tram_information_board" -> List.of("TRAMVAJ", "Zastávka", "Linky:", "");
            default -> List.of("Zastávka", "Linky:", "", "");
        };
    }
    private BoardText() {}
}
