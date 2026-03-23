package fr.cgi.learninghub.flashquizz.enums;

import java.util.Arrays;

public enum QuestionType {

    BOOLEAN("BOOLEAN"),
    UNIQUE("UNIQUE"),
    MULTIPLE("MULTIPLE"),
    PRESENTATION("PRESENTATION"),
    WORD_CLOUD("WORD_CLOUD");

    private final String value;

    private QuestionType(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

    public static QuestionType fromValue(String value) {
        return Arrays.stream(QuestionType.values())
                .filter(questionType -> questionType.getValue().equals(value))
                .findFirst().orElse(null);
    }
}
