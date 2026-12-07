package ru.nsu.legkov;

import java.util.Objects;

/**
 * Результат контроля по учебной дисциплине.
 */
public class Assessment {
    private String subjectName;
    private Grade grade;
    private AssessmentType assessmentType;

    /**
     * Создаёт результат контроля.
     *
     * @param subjectName название дисциплины
     * @param grade полученная оценка
     * @param type вид контроля
     * @throws NullPointerException если один из аргументов равен null
     * @throws IllegalArgumentException если оценка несовместима с видом контроля
     */
    Assessment(String subjectName, Grade grade, AssessmentType type) {
        Objects.requireNonNull(subjectName, "subjectName");
        Objects.requireNonNull(grade, "grade");
        Objects.requireNonNull(type, "type");
        this.subjectName = subjectName;
        this.grade = grade;
        this.assessmentType = type;

        if (!type.isValidGrade(grade)) {
            throw new IllegalArgumentException("Invalid grade");
        }
    }

    /**
     * Возвращает название дисциплины.
     *
     * @return название дисциплины
     */
    public String getSubjectName() {
        return subjectName;
    }

    /**
     * Возвращает полученную оценку.
     *
     * @return оценка за контроль
     */
    public Grade getGrade() {
        return grade;
    }

    /**
     * Возвращает вид контроля.
     *
     * @return вид контроля
     */
    public AssessmentType getAssessmentType() {
        return assessmentType;
    }

}
