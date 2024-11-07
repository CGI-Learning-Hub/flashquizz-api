package fr.cgi.learninghub.flashquizz.enums;

import java.util.Arrays;

public enum DisplayRanking {
    NEVER("NEVER"),
    END("END"),
    EVERYTIME("EVERYTIME");

    private final String value;

    private DisplayRanking(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

    public static DisplayRanking fromValue(String value) {
        return Arrays.stream(DisplayRanking.values())
                .filter(displayRanking -> displayRanking.getValue().equals(value))
                .findFirst().orElse(null);
    }

}
