package ru.nsu.legkov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.legkov.elements.Task;
import ru.nsu.legkov.elements.Text;
import ru.nsu.legkov.elements.listelem.MarkdownList;

class MarkdownListTest {

    @Test
    void unorderedListUsesOneMarkerPerItem() {
        var list = new MarkdownList.Builder()
                .addItem(new Task("Готово", true))
                .addItem(new Text.Bold("Дальше"))
                .build();

        assertEquals("- [x] Готово\n- **Дальше**", list.toString());
    }

    @Test
    void orderedListIndentsMultilineTasks() {
        var list = new MarkdownList.Builder()
                .withNumbering(true)
                .addItem(new Text("Начало"))
                .addItem(new Task("В работе\nПодробности", false))
                .build();

        assertEquals("1. Начало\n2. [ ] В работе\n   Подробности", list.toString());
    }

    @Test
    void builderChangesDoNotAffectBuiltList() {
        var builder = new MarkdownList.Builder().addItem(new Text("x"));
        var list = builder.build();
        final var equalList = new MarkdownList.Builder().addItem(new Text("x")).build();

        assertNotEquals(list, builder.withNumbering(true).build());
        builder.addItem(new Text("y"));

        assertEquals("- x", list.toString());
        assertEquals(equalList, list);
        assertEquals(equalList.hashCode(), list.hashCode());
    }

    @Test
    void emptyListAndNullItem() {
        var builder = new MarkdownList.Builder();
        assertEquals("", builder.build().toString());
        assertThrows(NullPointerException.class, () -> builder.addItem(null));
    }
}
