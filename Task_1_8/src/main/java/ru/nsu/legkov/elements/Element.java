package ru.nsu.legkov.elements;

public abstract class Element {

    @Override
    public abstract String toString();

    @Override
    public abstract boolean equals(Object other);

    @Override
    public abstract int hashCode();
}