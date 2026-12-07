package ru.nsu.legkov;

import java.util.Objects;

import java.util.Collections;
import java.util.List;

/**
 * Учебный план с распределением контролей по семестрам.
 */
public class Curriculum {
    private final int totalSemesters;
    private final List<List<PlannedAssessment>> listDisciplines;

    /**
     * Создаёт учебный план с независимыми копиями списков.
     *
     * @param totalSemesters количество семестров
     * @param listDisciplines списки контролей по семестрам, начиная с первого
     * @throws NullPointerException если список, вложенный список или его элемент равен null
     * @throws IllegalArgumentException если число списков не совпадает с количеством семестров
     */
    public Curriculum(int totalSemesters, List<List<PlannedAssessment>> listDisciplines) {
        Objects.requireNonNull(listDisciplines, "listDisciplines");
        this.totalSemesters = totalSemesters;
        this.listDisciplines = listDisciplines.stream()
                .map(List::copyOf)
                .toList();

        if (listDisciplines.size() != totalSemesters) {
            throw new IllegalArgumentException("Invalid number of semesters");
        }
    }

    /**
     * Возвращает продолжительность обучения в семестрах.
     *
     * @return количество семестров
     */
    public int getTotalSemesters() {
        return totalSemesters;
    }

    /**
     * Возвращает контроли указанного семестра.
     *
     * @param semesterNumber номер семестра, начиная с единицы
     * @return неизменяемый список запланированных контролей
     * @throws IllegalArgumentException если номер выходит за границы плана
     */
    public List<PlannedAssessment> getNumberListDisciplinesOfSemester(int semesterNumber) {
        if (semesterNumber < 1 || semesterNumber > totalSemesters) {
            throw new IllegalArgumentException("Invalid semester number");
        }

        return List.copyOf(listDisciplines.get(semesterNumber - 1));
    }
}
