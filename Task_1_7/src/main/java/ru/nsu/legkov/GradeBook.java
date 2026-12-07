package ru.nsu.legkov;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Зачётная книжка, хранящая результаты завершённых семестров.
 */
public class GradeBook {
    private final List<Semester> semesters;
    private EducationType educationType;
    private Curriculum plan;

    /**
     * Создаёт пустую зачётную книжку.
     *
     * @param educationType форма финансирования обучения
     * @param plan учебный план
     * @throws NullPointerException если один из аргументов равен null
     */
    public GradeBook(EducationType educationType, Curriculum plan) {
        Objects.requireNonNull(educationType, "educationType");
        Objects.requireNonNull(plan, "plan");
        this.semesters = new ArrayList<>();
        this.educationType = educationType;
        this.plan = plan;
    }

    /**
     * Добавляет завершённый семестр после сверки с учебным планом.
     *
     * @param semester семестр со всеми выставленными результатами
     * @throws NullPointerException если семестр равен null
     * @throws IllegalArgumentException если номер нарушает последовательность
     * или результаты не соответствуют плану
     */
    public void addSemester(Semester semester) {
        Objects.requireNonNull(semester, "semester");
        if (semester.getNumber() <= 0) {
            throw new IllegalArgumentException("Semester number must be positive");
        }

        if (semester.getNumber() != semesters.size() + 1) {
            throw new IllegalArgumentException("Semester number must be sequential");
        }

        for (Semester s : semesters) {
            if (s.getNumber() == semester.getNumber()) {
                throw new IllegalArgumentException("Semester with this number already exists");
            }
        }

        semester.validateAgainst(
                plan.getNumberListDisciplinesOfSemester(semester.getNumber())
        );

        semesters.add(new Semester(
                semester.getNumber(),
                List.copyOf(semester.getAssessments())
        ));
    }

    /**
     * Возвращает добавленные семестры в порядке обучения.
     *
     * @return неизменяемый список семестров
     */
    public List<Semester> getSemesters() {
        return List.copyOf(semesters);
    }

    /**
     * Возвращает форму финансирования обучения.
     *
     * @return форма финансирования
     */
    public EducationType getEducationType() {
        return educationType;
    }

    /**
     * Вычисляет средний балл по всем числовым оценкам завершённых семестров.
     * Обычные зачёты не учитываются. Результат округляется до сотых.
     *
     * @return средний балл
     * @throws IllegalStateException если числовых оценок нет
     */
    public float getAverageGrade() {
        float total = 0;
        int count = 0;

        for (Semester semester : semesters) {
            total += semester.getNumericGradeSum();
            count += semester.getNumericGradeCount();
        }

        if (count == 0) {
            throw new IllegalStateException("No numeric grades available to calculate average");
        }

        return Math.round(total / count * 100.0f) / 100.0f;
    }

    /**
     * Проверяет возможность перевода с платного обучения на бюджет.
     * Требуются два завершённых семестра с четвёрками, пятёрками и сданными зачётами.
     *
     * @return true, если последние два семестра удовлетворяют условиям перевода
     */
    public boolean canTransferToBudget() {
        if (semesters.size() < 2 || educationType == EducationType.BUDGET) {
            return false;
        }

        return semesters.get(semesters.size() - 1).hasOnlyGoodAndExcellentResults()
                && semesters.get(semesters.size() - 2).hasOnlyGoodAndExcellentResults();
    }

    /**
     * Проверяет возможность получения диплома с отличием по итоговым оценкам.
     * Для каждой пары «дисциплина и вид контроля» учитывается последний результат.
     * Будущие числовые оценки предполагаются отличными; обычные зачёты исключаются из доли пятёрок.
     * Требуются не менее 75 процентов пятёрок, отсутствие итоговых
     * троек, двоек и несданных зачётов,
     * а также отличная оценка за ВКР или возможность получить её в будущем.
     *
     * @return true, если диплом с отличием возможен
     * @throws IllegalStateException если ВКР отсутствует среди результатов и будущих контролей
     */
    public boolean canGetHonorsDiploma() {
        record AssessmentKey(
                String subjectName,
                AssessmentType type
        ) {}

        Map<AssessmentKey, Grade> subjectGrades = new HashMap<>();

        int vkr = 0;

        int i = 0;

        for (Semester semester : semesters) {
            i++;

            for (Assessment assessment : semester.getAssessments()) {
                String subject = assessment.getSubjectName();
                Grade grade = assessment.getGrade();

                if (assessment.getAssessmentType() == AssessmentType.THESIS_DEFENSE) {
                    vkr = grade.getValue();
                }
                subjectGrades.put(new AssessmentKey(subject, assessment.getAssessmentType()),
                        grade);
            }
        }

        while (i < plan.getTotalSemesters()) {
            i++;
            for (PlannedAssessment assessment : plan.getNumberListDisciplinesOfSemester(i)) {
                String subject = assessment.getSubjectName();

                if (assessment.getAssessmentType() == AssessmentType.THESIS_DEFENSE) {
                    vkr = 1;
                }

                if (assessment.getAssessmentType() != AssessmentType.CREDIT) {
                    subjectGrades.put(new AssessmentKey(subject, assessment.getAssessmentType()),
                            null);
                }
            }
        }

        if (vkr == 0) {
            throw new IllegalStateException("Thesis defense grade is not available");
        }

        if (vkr < 5 && vkr > 1) {
            return false;
        }

        int countExcellent = 0;
        int countNull = 0;
        int countCredit = 0;

        for (Grade grade : subjectGrades.values()) {
            if (grade == Grade.NOT_PASSED) {
                return false;
            }

            if (grade == Grade.PASSED) {
                countCredit++;
                continue;
            }

            if (grade == null) {
                countNull++;
                continue;
            }

            if (grade.getValue() < 4) {
                return false;
            }

            if (grade.getValue() == 5) {
                countExcellent++;
            }
        }

        if (countExcellent + countNull
                < 0.75 * (subjectGrades.size() - countCredit)) {
            return false;
        }

        return true;
    }

    /**
     * Проверяет право на повышенную стипендию в следующем семестре.
     * Для бюджетного обучения последний завершённый семестр должен содержать только пятёрки
     * и сданные зачёты.
     *
     * @return true, если выполнены принятые условия повышенной стипендии
     */
    public boolean canGetIncreasedScholarship() {
        if (semesters.isEmpty() || educationType != EducationType.BUDGET) {
            return false;
        }

        return semesters.get(semesters.size() - 1).hasOnlyExcellentResults();
    }
}
