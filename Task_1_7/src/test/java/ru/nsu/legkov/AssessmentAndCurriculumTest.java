package ru.nsu.legkov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;



import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Тесты оценок, видов контроля и хранения учебного плана.
 */
class AssessmentAndCurriculumTest {
    @Test
    void numericGradeValues() {
        assertEquals(5, Grade.EXCELLENT.getValue());
        assertEquals(4, Grade.GOOD.getValue());
        assertEquals(3, Grade.AVERAGE.getValue());
        assertEquals(2, Grade.POOR.getValue());
        assertEquals("5", Grade.EXCELLENT.getTitle());
        assertTrue(Grade.EXCELLENT.isNumeric());
        assertFalse(Grade.PASSED.isNumeric());
        assertFalse(Grade.NOT_PASSED.isNumeric());
        assertThrows(IllegalArgumentException.class, Grade.PASSED::getValue);
        assertThrows(IllegalArgumentException.class, Grade.NOT_PASSED::getValue);
    }

    @Test
    void assessmentTypesAcceptOnlyCompatibleGrades() {
        for (AssessmentType type : AssessmentType.values()) {
            for (Grade grade : Grade.values()) {
                boolean expected = type == AssessmentType.CREDIT
                        ? !grade.isNumeric() : grade.isNumeric();
                assertEquals(expected, type.isValidGrade(grade), type + ": " + grade);
            }
        }
    }

    @Test
    void assessmentStoresItsData() {
        Assessment result = new Assessment("Математика", Grade.GOOD, AssessmentType.EXAM);
        assertEquals("Математика", result.getSubjectName());
        assertEquals(Grade.GOOD, result.getGrade());
        assertEquals(AssessmentType.EXAM, result.getAssessmentType());
        PlannedAssessment planned = new PlannedAssessment("Математика", AssessmentType.EXAM);
        assertEquals("Математика", planned.getSubjectName());
        assertEquals(AssessmentType.EXAM, planned.getAssessmentType());
    }

    @Test
    void rejectIncompatibleGrade() {
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment("A", Grade.PASSED, AssessmentType.EXAM));
        assertThrows(IllegalArgumentException.class,
                () -> new Assessment("A", Grade.EXCELLENT, AssessmentType.CREDIT));
    }

    @Test
    void rejectNullAssessmentInputs() {
        assertThrows(NullPointerException.class,
                () -> new Assessment(null, Grade.GOOD, AssessmentType.EXAM));
        assertThrows(NullPointerException.class,
                () -> new Assessment("A", null, AssessmentType.EXAM));
        assertThrows(NullPointerException.class,
                () -> new Assessment("A", Grade.GOOD, null));
        assertThrows(NullPointerException.class,
                () -> new PlannedAssessment(null, AssessmentType.EXAM));
        assertThrows(NullPointerException.class, () -> new PlannedAssessment("A", null));
        assertThrows(NullPointerException.class, () -> AssessmentType.EXAM.isValidGrade(null));
    }

    @Test
    void curriculumCopiesBothListLevels() {
        PlannedAssessment subject = new PlannedAssessment("A", AssessmentType.EXAM);
        List<PlannedAssessment> term = new ArrayList<>(List.of(subject));
        List<List<PlannedAssessment>> source = new ArrayList<>(List.of(term));
        Curriculum plan = new Curriculum(1, source);
        term.clear();
        source.clear();
        assertEquals(1, plan.getTotalSemesters());
        assertEquals(List.of(subject), plan.getNumberListDisciplinesOfSemester(1));
        assertThrows(UnsupportedOperationException.class,
                () -> plan.getNumberListDisciplinesOfSemester(1).clear());
    }

    @Test
    void curriculumRejectsInvalidSizeAndSemesterNumber() {
        assertThrows(IllegalArgumentException.class, () -> new Curriculum(2, List.of()));
        Curriculum plan = new Curriculum(1, List.of(List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> plan.getNumberListDisciplinesOfSemester(0));
        assertThrows(IllegalArgumentException.class,
                () -> plan.getNumberListDisciplinesOfSemester(2));
    }

    @Test
    void curriculumRejectsNullListsAndElements() {
        assertThrows(NullPointerException.class, () -> new Curriculum(1, null));
        assertThrows(NullPointerException.class,
                () -> new Curriculum(1, Arrays.asList((List<PlannedAssessment>) null)));
        assertThrows(NullPointerException.class,
                () -> new Curriculum(1, List.of(Arrays.asList((PlannedAssessment) null))));
    }
}
