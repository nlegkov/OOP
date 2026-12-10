package ru.nsu.legkov;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import ru.nsu.legkov.elements.Text;

class DocumentTest {

    @Test
    void separatesBlocksAndSkipsEmptyElements() {
        var document = new Document();
        assertEquals("", document.toString());

        document.addElement(new Text(""));
        document.addElement(new Text("Первая строка\nПродолжение"));
        document.addElement(new Text(""));
        document.addElement(new Text("Второй абзац"));
        document.addElement(new Text(""));

        assertEquals("Первая строка\nПродолжение\n\nВторой абзац", document.toString());
    }
}
