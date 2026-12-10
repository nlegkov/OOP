package ru.nsu.legkov.elements;

import java.util.Objects;

/**
 * Пункт списка с флажком выполнения.
 */
public class Task extends Element {
    private final String content;
    private final boolean isCompleted;

    /**
     * Создаёт задачу с заданным состоянием.
     */
    public Task(String content, boolean isCompleted) {
        this.content = Objects.requireNonNull(content);
        this.isCompleted = isCompleted;
    }

    public String checkboxText() {
        return "[" + (isCompleted ? "x" : " ") + "] " + content;
    }

    @Override
    public String toString() {
        return "- " + checkboxText();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Task task = (Task) other;
        return isCompleted == task.isCompleted && Objects.equals(content, task.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, isCompleted);
    }

}
