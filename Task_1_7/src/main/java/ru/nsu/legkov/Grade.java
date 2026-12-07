package ru.nsu.legkov;

/**
 * Числовые оценки и результаты обычного зачёта.
 */
public enum Grade {
    EXCELLENT("5"),
    GOOD("4"),
    AVERAGE("3"),
    POOR("2"),
    PASSED("Зачтено"),
    NOT_PASSED("Не зачтено");

    private final String title;

    /**
     * Создаёт оценку с текстовым обозначением.
     *
     * @param title обозначение оценки
     */
    Grade(String title) {
        this.title = title;
    }

    /**
     * Проверяет, является ли оценка числовой.
     *
     * @return true для оценок от двух до пяти
     */
    public boolean isNumeric() {
        return !title.equals("Зачтено") && !title.equals("Не зачтено");
    }

    /**
     * Возвращает текстовое обозначение оценки.
     *
     * @return обозначение оценки
     */
    public String getTitle() {
        return title;
    }

    /**
     * Возвращает числовое значение оценки.
     *
     * @return значение от двух до пяти
     * @throws IllegalArgumentException для результатов обычного зачёта
     */
    public int getValue() {
        switch (this) {
            case EXCELLENT:
                return 5;
            case GOOD:
                return 4;
            case AVERAGE:
                return 3;
            case POOR:
                return 2;
            default:
                throw new IllegalArgumentException("Grade does not have a numeric value");
        }
    }
}

