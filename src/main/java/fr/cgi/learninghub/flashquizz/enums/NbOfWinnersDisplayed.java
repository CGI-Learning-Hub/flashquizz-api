package fr.cgi.learninghub.flashquizz.enums;

import java.util.Arrays;

public enum NbOfWinnersDisplayed {

    THREE("THREE"),
    FIVE("FIVE"),
    TEN("TEN"),
    ALL("ALL");

    private final String value;

    private NbOfWinnersDisplayed(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

    public static NbOfWinnersDisplayed fromValue(String value) {
        return Arrays.stream(NbOfWinnersDisplayed.values())
                .filter(nbOfWinnersDisplayed -> nbOfWinnersDisplayed.getValue().equals(value))
                .findFirst().orElse(null);
    }
}
