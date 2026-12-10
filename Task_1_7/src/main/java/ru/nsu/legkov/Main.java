package ru.nsu.legkov;

import java.util.List;

/**
 * Пример работы с зачётной книжкой на сокращённом учебном плане.
 *
 * @author Legkov
 */
public class Main {
    /**
     * Показывает расчёты для платного и бюджетного обучения.
     * В плане три семестра, первые два завершены, защита ВКР ещё предстоит.
     *
     * @param args аргументы командной строки, не используются
     */
    public static void main(String[] args) {
        Curriculum plan = new Curriculum(3, List.of(
                List.of(
                        new PlannedAssessment("Математика", AssessmentType.EXAM),
                        new PlannedAssessment("История", AssessmentType.EXAM),
                        new PlannedAssessment("Физкультура", AssessmentType.CREDIT)
                ),
                List.of(
                        new PlannedAssessment("ООП", AssessmentType.EXAM),
                        new PlannedAssessment("ООП", AssessmentType.COURSE_WORK),
                        new PlannedAssessment("Физкультура", AssessmentType.CREDIT)
                ),
                List.of(
                        new PlannedAssessment("ВКР", AssessmentType.THESIS_DEFENSE)
                )
        ));

        Semester first = new Semester(1, List.of(
                new Assessment("Математика", Grade.EXCELLENT, AssessmentType.EXAM),
                new Assessment("История", Grade.GOOD, AssessmentType.EXAM),
                new Assessment("Физкультура", Grade.PASSED, AssessmentType.CREDIT)
        ));

        Semester second = new Semester(2, List.of(
                new Assessment("ООП", Grade.EXCELLENT, AssessmentType.EXAM),
                new Assessment("ООП", Grade.EXCELLENT, AssessmentType.COURSE_WORK),
                new Assessment("Физкультура", Grade.PASSED, AssessmentType.CREDIT)
        ));

        System.out.println("Завершены два семестра из трёх. Защита ВКР ещё предстоит.");
        System.out.println("Ожидаемый средний балл: 4.75. Красный диплом возможен при ВКР на 5.");

        for (EducationType type : EducationType.values()) {
            GradeBook book = new GradeBook(type, plan);
            book.addSemester(first);
            book.addSemester(second);

            System.out.println();
            System.out.println(type == EducationType.BUDGET
                    ? "Бюджетное обучение:" : "Платное обучение:");
            System.out.println("Средний балл: " + book.getAverageGrade());
            System.out.println("Возможен перевод на бюджет: " + book.canTransferToBudget());
            System.out.println("Возможен красный диплом: " + book.canGetHonorsDiploma());
            System.out.println("Повышенная стипендия на следующий семестр: "
                    + book.canGetIncreasedScholarship());
        }
    }
}
