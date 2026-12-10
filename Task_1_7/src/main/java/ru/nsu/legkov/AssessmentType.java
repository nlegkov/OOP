package ru.nsu.legkov;

import java.util.Objects;

/**
 * Виды контроля и допустимые для них оценки.
 */
public enum AssessmentType {
    CREDIT("Зачёт", false),
    EXAM("Экзамен", true),
    DIFFERENTIATED_CREDIT("Дифзачёт", true),
    COURSE_WORK("Курсовая работа", true),
    THESIS_DEFENSE("Защита ВКР", true);

    private final String title;
    private final boolean numeric;

    /**
     * Создаёт вид контроля.
     *
     * @param title название вида контроля
     * @param numeric признак использования числовых оценок
     */
    AssessmentType(String title, boolean numeric) {
        this.title = title;
        this.numeric = numeric;
    }

    /**
     * Проверяет совместимость оценки с видом контроля.
     *
     * @param grade проверяемая оценка
     * @return true, если числовой или зачётный формат оценки подходит
     * @throws NullPointerException если оценка равна null
     */
    public boolean isValidGrade(Grade grade) {
        Objects.requireNonNull(grade, "grade");
        return numeric == grade.isNumeric();
    }
}