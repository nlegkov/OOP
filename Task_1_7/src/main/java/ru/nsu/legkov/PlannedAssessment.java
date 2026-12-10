package ru.nsu.legkov;

import java.util.Objects;

/**
 * Запланированный контроль по дисциплине без выставленной оценки.
 */
public class PlannedAssessment {
    private String subjectName;
    private AssessmentType assessmentType;

    /**
     * Создаёт запись учебного плана.
     *
     * @param subjectName название дисциплины
     * @param type вид контроля
     * @throws NullPointerException если один из аргументов равен null
     */
    PlannedAssessment(String subjectName, AssessmentType type) {
        Objects.requireNonNull(subjectName, "subjectName");
        Objects.requireNonNull(type, "type");
        this.subjectName = subjectName;
        this.assessmentType = type;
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
     * Возвращает запланированный вид контроля.
     *
     * @return вид контроля
     */
    public AssessmentType getAssessmentType() {
        return assessmentType;
    }
}
