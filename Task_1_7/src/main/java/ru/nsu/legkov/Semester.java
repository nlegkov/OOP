package ru.nsu.legkov;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Результаты контролей одного семестра.
 */
public class Semester {
    private int number;
    private final List<Assessment> assessments;;

    /**
     * Создаёт семестр с независимой копией результатов.
     *
     * @param number номер семестра
     * @param assessments результаты контролей
     * @throws NullPointerException если список или его элемент равен null
     */
    Semester(int number, List<Assessment> assessments) {
        this.number = number;
        this.assessments = List.copyOf(assessments);
    }

    /**
     * Возвращает номер семестра.
     *
     * @return номер семестра
     */
    public int getNumber() {
        return number;
    }

    /**
     * Возвращает результаты контролей.
     *
     * @return неизменяемый список результатов
     */
    public List<Assessment> getAssessments() {
        return List.copyOf(assessments);
    }

    /**
     * Суммирует числовые оценки, исключая обычные зачёты.
     *
     * @return сумма оценок или ноль, если числовых оценок нет
     */
    public int getNumericGradeSum() {
        int sum = 0;
        for (Assessment assessment : assessments) {
            if (assessment.getGrade().isNumeric()) {
                sum += assessment.getGrade().getValue();
            }
        }
        return sum;
    }

    /**
     * Подсчитывает числовые оценки, исключая обычные зачёты.
     *
     * @return количество числовых оценок
     */
    public int getNumericGradeCount() {
        int count = 0;
        for (Assessment assessment : assessments) {
            if (assessment.getGrade().isNumeric()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Проверяет отсутствие троек, двоек и несданных зачётов.
     *
     * @return true, если все результаты — четвёрки, пятёрки или сданные зачёты; также true для пустого списка
     */
    public boolean hasOnlyGoodAndExcellentResults() {
        for (Assessment assessment : assessments) {
            Grade grade = assessment.getGrade();
            if (grade != Grade.EXCELLENT && grade != Grade.GOOD && grade != Grade.PASSED) {
                return false;
            }
        }
        return true;
    }

    /**
     * Проверяет наличие только пятёрок и сданных зачётов.
     *
     * @return true, если все результаты — пятёрки или сданные зачёты; также true для пустого списка
     */
    public boolean hasOnlyExcellentResults() {
        for (Assessment assessment : assessments) {
            Grade grade = assessment.getGrade();
            if (grade != Grade.EXCELLENT && grade != Grade.PASSED) {
                return false;
            }
        }
        return true;
    }

    /**
     * Проверяет соответствие результатов плану семестра по названию и виду контроля.
     * Предполагается, что план не содержит повторов одной пары «дисциплина и вид контроля».
     * Оценка не обязана быть положительной: проверяется полнота результатов.
     *
     * @param planned запланированные контроли семестра
     * @throws NullPointerException если план или его элемент равен null
     * @throws IllegalArgumentException если количество или состав контролей не соответствует плану
     */
    public void validateAgainst(List<PlannedAssessment> planned) {
        Objects.requireNonNull(planned, "planned");

        if (assessments.size() != planned.size()) {
            throw new IllegalArgumentException(
                    "Number of assessments does not match the curriculum"
            );
        }

        for (PlannedAssessment item : planned) {
            boolean found = false;

            for (Assessment assessment : assessments) {
                if (assessment.getSubjectName().equals(item.getSubjectName())
                        && assessment.getAssessmentType()
                        == item.getAssessmentType()) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                throw new IllegalArgumentException(
                        "Planned assessment is missing: " + item.getSubjectName()
                );
            }
        }
    }
}
