package ru.nsu.legkov;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Тесты результатов семестра и соответствия учебному плану.
 */
class SemesterTest {
    private Assessment exam(String name, Grade grade) {
        return new Assessment(name, grade, AssessmentType.EXAM);
    }

    @Test
    void resultsAreCopiedAndCannotBeChanged() {
        List<Assessment> source = new ArrayList<>(List.of(exam("A", Grade.GOOD)));
        Semester semester = new Semester(1, source);
        source.clear();
        assertEquals(1, semester.getNumber());
        assertEquals(1, semester.getAssessments().size());
        assertThrows(UnsupportedOperationException.class,
                () -> semester.getAssessments().clear());
    }

    @Test
    void rejectNullResults() {
        assertThrows(NullPointerException.class, () -> new Semester(1, null));
        assertThrows(NullPointerException.class,
                () -> new Semester(1, Arrays.asList((Assessment) null)));
    }

    @Test
    void excellentAndPassedResultsAreAllowed() {
        Semester semester = new Semester(1, List.of(exam("A", Grade.EXCELLENT),
                new Assessment("B", Grade.PASSED, AssessmentType.CREDIT)));
        assertTrue(semester.hasOnlyExcellentResults());
        assertTrue(semester.hasOnlyGoodAndExcellentResults());
    }

    @Test
    void goodResultPreventsOnlyExcellentStatus() {
        Semester semester = new Semester(1, List.of(exam("A", Grade.GOOD)));
        assertTrue(semester.hasOnlyGoodAndExcellentResults());
        assertFalse(semester.hasOnlyExcellentResults());
    }

    @Test
    void badResultsPreventBothStatuses() {
        for (Grade grade : List.of(Grade.AVERAGE, Grade.POOR)) {
            Semester semester = new Semester(1, List.of(exam("A", grade)));
            assertFalse(semester.hasOnlyGoodAndExcellentResults());
            assertFalse(semester.hasOnlyExcellentResults());
        }
        Semester semester = new Semester(1, List.of(
                new Assessment("A", Grade.NOT_PASSED, AssessmentType.CREDIT)));
        assertFalse(semester.hasOnlyGoodAndExcellentResults());
        assertFalse(semester.hasOnlyExcellentResults());
    }

    @Test
    void validatePlanRegardlessOfOrder() {
        Semester semester = new Semester(1,
                List.of(exam("B", Grade.GOOD), exam("A", Grade.POOR)));
        assertDoesNotThrow(() -> semester.validateAgainst(List.of(
                new PlannedAssessment("A", AssessmentType.EXAM),
                new PlannedAssessment("B", AssessmentType.EXAM))));
    }

    @Test
    void rejectMissingAndExtraResults() {
        Semester semester = new Semester(1, List.of(exam("A", Grade.EXCELLENT)));
        assertThrows(IllegalArgumentException.class,
                () -> semester.validateAgainst(List.of()));
        assertThrows(IllegalArgumentException.class, () -> semester.validateAgainst(List.of(
                new PlannedAssessment("A", AssessmentType.EXAM),
                new PlannedAssessment("B", AssessmentType.EXAM))));
    }

    @Test
    void rejectWrongSubjectOrControlType() {
        Semester semester = new Semester(1, List.of(exam("A", Grade.EXCELLENT)));
        assertThrows(IllegalArgumentException.class, () -> semester.validateAgainst(
                List.of(new PlannedAssessment("B", AssessmentType.EXAM))));
        assertThrows(IllegalArgumentException.class, () -> semester.validateAgainst(
                List.of(new PlannedAssessment("A", AssessmentType.COURSE_WORK))));
        assertThrows(NullPointerException.class, () -> semester.validateAgainst(null));
    }

    @Test
    void duplicateResultCannotReplaceMissingSubject() {
        Semester semester = new Semester(1,
                List.of(exam("A", Grade.EXCELLENT), exam("A", Grade.GOOD)));
        assertThrows(IllegalArgumentException.class, () -> semester.validateAgainst(List.of(
                new PlannedAssessment("A", AssessmentType.EXAM),
                new PlannedAssessment("B", AssessmentType.EXAM))));
    }
}
