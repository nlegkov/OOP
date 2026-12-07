package ru.nsu.legkov;

public enum AssessmentEnum {
    EXCELLENT("5"),
    GOOD("4"),
    AVERAGE("3"),
    POOR("2"),
    PASSED("Зачтено"),
    NOT_PASSED("Не зачтено");

    private final String title;

    AssessmentEnum(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}

