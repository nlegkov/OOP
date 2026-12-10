package ru.nsu.legkov.elements;

/**
 * Базовый тип элементов Markdown.
 */
public abstract class Element {

    @Override
    public abstract String toString();

    @Override
    public abstract boolean equals(Object other);

    @Override
    public abstract int hashCode();
}