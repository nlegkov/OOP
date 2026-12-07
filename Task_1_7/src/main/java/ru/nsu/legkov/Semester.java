package ru.nsu.legkov;

import java.util.ArrayList;
import java.util.List;

public class Semester {
    private int number;
    private final List<Assessment> assessments;;

    public Semester(int number) {
        this.number = number;
        this.assessments = new ArrayList<>();
    }

    Semester(int number, List<Assessment> assessments) {
        this.number = number;
        this.assessments = assessments;
    }

    public void addAssessment(Assessment assessment) {
        assessments.add(assessment);
    }

    public int getNumber() {
        return number;
    }

    public List<Assessment> getAssessments() {
        return List.copyOf(assessments);
    }
}
