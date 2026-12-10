package ru.nsu.legkov.elements;

public class Bold extends Text{
    public Bold(String content) {
        super(content);
    }

    @Override
    public String toString() {
        return "**" + super.toString() + "**";
    }
}
