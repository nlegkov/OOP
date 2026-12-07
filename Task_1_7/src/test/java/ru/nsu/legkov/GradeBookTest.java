package ru.nsu.legkov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Тесты расчётов и добавления завершённых семестров.
 */
class GradeBookTest {
    private Assessment exam(String subject, Grade grade) {
        return new Assessment(subject, grade, AssessmentType.EXAM);
    }

    private Assessment thesis(Grade grade) {
        return new Assessment("ВКР", grade, AssessmentType.THESIS_DEFENSE);
    }

    private Assessment credit(Grade grade) {
        return new Assessment("Физкультура", grade, AssessmentType.CREDIT);
    }

    private GradeBook completed(EducationType type, Assessment[]... terms) {
        List<List<PlannedAssessment>> planned = new ArrayList<>();
        for (Assessment[] term : terms) {
            planned.add(List.of(term).stream()
                    .map(a -> new PlannedAssessment(a.getSubjectName(), a.getAssessmentType()))
                    .toList());
        }
        GradeBook book = new GradeBook(type, new Curriculum(terms.length, planned));
        for (int i = 0; i < terms.length; i++) {
            book.addSemester(new Semester(i + 1, List.of(terms[i])));
        }
        return book;
    }

    private GradeBook empty() {
        return new GradeBook(EducationType.PAID,
                new Curriculum(1, List.of(List.of(
                        new PlannedAssessment("Математика", AssessmentType.EXAM)))));
    }

    // ---------- Добавление семестров ----------

    @Test
    void addSemesterAndReadResults() {
        GradeBook book = completed(EducationType.PAID,
                new Assessment[]{exam("Математика", Grade.EXCELLENT)});
        assertEquals(EducationType.PAID, book.getEducationType());
        assertEquals(1, book.getSemesters().size());
        assertEquals(1, book.getSemesters().get(0).getNumber());
        assertEquals(Grade.EXCELLENT,
                book.getSemesters().get(0).getAssessments().get(0).getGrade());
        assertThrows(UnsupportedOperationException.class, () -> book.getSemesters().clear());
    }

    @Test
    void rejectNullInputs() {
        Curriculum plan = new Curriculum(1, List.of(List.of()));
        assertThrows(NullPointerException.class, () -> new GradeBook(null, plan));
        assertThrows(NullPointerException.class,
                () -> new GradeBook(EducationType.PAID, null));
        assertThrows(NullPointerException.class, () -> empty().addSemester(null));
    }

    @Test
    void rejectInvalidSemesterNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> empty().addSemester(new Semester(0, List.of())));
        assertThrows(IllegalArgumentException.class,
                () -> empty().addSemester(new Semester(2, List.of())));
    }

    @Test
    void rejectRepeatedSemester() {
        Assessment[] term = {exam("Математика", Grade.EXCELLENT)};
        GradeBook book = completed(EducationType.PAID, term);
        assertThrows(IllegalArgumentException.class,
                () -> book.addSemester(new Semester(1, List.of(term))));
    }

    @Test
    void rejectIncompleteSemesterWithoutAddingIt() {
        GradeBook book = empty();
        assertThrows(IllegalArgumentException.class,
                () -> book.addSemester(new Semester(1, List.of())));
        assertTrue(book.getSemesters().isEmpty());
    }

    @Test
    void rejectSemesterBeyondPlan() {
        GradeBook book = completed(EducationType.PAID,
                new Assessment[]{exam("Математика", Grade.EXCELLENT)});
        assertThrows(IllegalArgumentException.class,
                () -> book.addSemester(new Semester(2, List.of())));
    }

    // ---------- Средний балл ----------

    @Test
    void averageIgnoresCreditsAndUsesAllSemesters() {
        GradeBook book = completed(EducationType.PAID,
                new Assessment[]{exam("A", Grade.EXCELLENT), credit(Grade.PASSED)},
                new Assessment[]{exam("B", Grade.GOOD), exam("C", Grade.AVERAGE)});
        assertEquals(4.0f, book.getAverageGrade(), 0.001f);
    }

    @Test
    void averageRoundsToTwoDecimalPlaces() {
        GradeBook book = completed(EducationType.PAID, new Assessment[]{
                exam("A", Grade.EXCELLENT), exam("B", Grade.EXCELLENT),
                exam("C", Grade.GOOD)});
        assertEquals(4.67f, book.getAverageGrade(), 0.001f);
    }

    @Test
    void averageIncludesPoorNumericGrades() {
        GradeBook book = completed(EducationType.PAID,
                new Assessment[]{exam("A", Grade.POOR), exam("B", Grade.GOOD)});
        assertEquals(3.0f, book.getAverageGrade(), 0.001f);
    }

    @Test
    void averageWithoutNumericGradesThrows() {
        assertThrows(IllegalStateException.class, () -> empty().getAverageGrade());
        GradeBook book = completed(EducationType.PAID,
                new Assessment[]{credit(Grade.PASSED)});
        assertThrows(IllegalStateException.class, book::getAverageGrade);
    }

    // ---------- Перевод на бюджет ----------

    @Test
    void paidStudentWithTwoGoodSemestersCanTransfer() {
        GradeBook book = completed(EducationType.PAID,
                new Assessment[]{exam("A", Grade.GOOD)},
                new Assessment[]{exam("B", Grade.EXCELLENT), credit(Grade.PASSED)});
        assertTrue(book.canTransferToBudget());
    }

    @Test
    void transferRequiresTwoSemestersAndPaidEducation() {
        assertFalse(empty().canTransferToBudget());
        assertFalse(completed(EducationType.PAID,
                new Assessment[]{exam("A", Grade.EXCELLENT)}).canTransferToBudget());
        assertFalse(completed(EducationType.BUDGET,
                new Assessment[]{exam("A", Grade.EXCELLENT)},
                new Assessment[]{exam("B", Grade.EXCELLENT)}).canTransferToBudget());
    }

    @Test
    void transferRejectsBadResultsInEitherSemester() {
        for (Grade grade : List.of(Grade.AVERAGE, Grade.POOR)) {
            Assessment[] bad = {exam("A", grade)};
            Assessment[] good = {exam("B", Grade.EXCELLENT)};
            assertFalse(completed(EducationType.PAID, bad, good).canTransferToBudget());
            assertFalse(completed(EducationType.PAID, good, bad).canTransferToBudget());
        }
        assertFalse(completed(EducationType.PAID,
                new Assessment[]{credit(Grade.NOT_PASSED)},
                new Assessment[]{exam("B", Grade.EXCELLENT)}).canTransferToBudget());
    }

    @Test
    void transferUsesOnlyLastTwoSemesters() {
        assertTrue(completed(EducationType.PAID,
                new Assessment[]{exam("A", Grade.AVERAGE)},
                new Assessment[]{exam("B", Grade.GOOD)},
                new Assessment[]{exam("C", Grade.EXCELLENT)}).canTransferToBudget());
    }

    // ---------- Повышенная стипендия ----------

    @Test
    void scholarshipRequiresBudgetAndCompletedSemester() {
        assertFalse(empty().canGetIncreasedScholarship());
        assertFalse(completed(EducationType.PAID,
                new Assessment[]{exam("A", Grade.EXCELLENT)}).canGetIncreasedScholarship());
        assertTrue(completed(EducationType.BUDGET,
                new Assessment[]{exam("A", Grade.EXCELLENT), credit(Grade.PASSED)})
                .canGetIncreasedScholarship());
    }

    @Test
    void scholarshipRejectsNonExcellentResults() {
        for (Grade grade : List.of(Grade.GOOD, Grade.AVERAGE, Grade.POOR)) {
            assertFalse(completed(EducationType.BUDGET,
                    new Assessment[]{exam("A", grade)}).canGetIncreasedScholarship());
        }
        assertFalse(completed(EducationType.BUDGET,
                new Assessment[]{credit(Grade.NOT_PASSED)}).canGetIncreasedScholarship());
    }

    @Test
    void scholarshipUsesLastSemester() {
        assertTrue(completed(EducationType.BUDGET,
                new Assessment[]{exam("A", Grade.GOOD)},
                new Assessment[]{exam("B", Grade.EXCELLENT)}).canGetIncreasedScholarship());
    }

    // ---------- Красный диплом ----------

    @Test
    void honorsAllowsExactlySeventyFivePercentAndExcludesCredits() {
        assertTrue(completed(EducationType.BUDGET, new Assessment[]{
                exam("A", Grade.EXCELLENT), exam("B", Grade.EXCELLENT),
                exam("C", Grade.GOOD), thesis(Grade.EXCELLENT), credit(Grade.PASSED)})
                .canGetHonorsDiploma());
    }

    @Test
    void honorsRejectsBelowSeventyFivePercent() {
        assertFalse(completed(EducationType.BUDGET, new Assessment[]{
                exam("A", Grade.GOOD), exam("B", Grade.GOOD),
                thesis(Grade.EXCELLENT), credit(Grade.PASSED)}).canGetHonorsDiploma());
    }

    @Test
    void honorsRejectsBadGradesAndFailedCredits() {
        for (Grade grade : List.of(Grade.AVERAGE, Grade.POOR)) {
            assertFalse(completed(EducationType.BUDGET,
                    new Assessment[]{exam("A", grade), thesis(Grade.EXCELLENT)})
                    .canGetHonorsDiploma());
        }
        assertFalse(completed(EducationType.BUDGET,
                new Assessment[]{credit(Grade.NOT_PASSED), thesis(Grade.EXCELLENT)})
                .canGetHonorsDiploma());
    }

    @Test
    void honorsRequiresExcellentThesis() {
        assertFalse(completed(EducationType.BUDGET, new Assessment[]{
                exam("A", Grade.EXCELLENT), exam("B", Grade.EXCELLENT),
                exam("C", Grade.EXCELLENT), thesis(Grade.GOOD)}).canGetHonorsDiploma());
        assertThrows(IllegalStateException.class, () -> completed(EducationType.BUDGET,
                new Assessment[]{exam("A", Grade.EXCELLENT)}).canGetHonorsDiploma());
    }

    @Test
    void honorsPredictsFutureExcellentGrades() {
        Curriculum plan = new Curriculum(2, List.of(
                List.of(new PlannedAssessment("A", AssessmentType.EXAM)),
                List.of(new PlannedAssessment("B", AssessmentType.EXAM),
                        new PlannedAssessment("C", AssessmentType.EXAM),
                        new PlannedAssessment("ВКР", AssessmentType.THESIS_DEFENSE),
                        new PlannedAssessment("Физкультура", AssessmentType.CREDIT))));
        GradeBook book = new GradeBook(EducationType.PAID, plan);
        assertTrue(book.canGetHonorsDiploma());
        book.addSemester(new Semester(1, List.of(exam("A", Grade.GOOD))));
        assertTrue(book.canGetHonorsDiploma());
    }

    @Test
    void honorsUsesLatestExamGradeForRepeatedSubject() {
        assertTrue(completed(EducationType.PAID,
                new Assessment[]{exam("Математика", Grade.AVERAGE)},
                new Assessment[]{exam("Математика", Grade.EXCELLENT), thesis(Grade.EXCELLENT)})
                .canGetHonorsDiploma());
    }

    @Test
    void honorsKeepsCourseWorkSeparateFromExam() {
        // Курсовая и экзамен — самостоятельные виды контроля одного предмета.
        assertFalse(completed(EducationType.PAID, new Assessment[]{
                new Assessment("Математика", Grade.AVERAGE, AssessmentType.COURSE_WORK),
                exam("Математика", Grade.EXCELLENT), thesis(Grade.EXCELLENT)})
                .canGetHonorsDiploma());
    }
}
