package ru.nsu.legkov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.legkov.elements.CodeBlock;
import ru.nsu.legkov.elements.Element;
import ru.nsu.legkov.elements.Heading;
import ru.nsu.legkov.elements.Image;
import ru.nsu.legkov.elements.InlineCode;
import ru.nsu.legkov.elements.Link;
import ru.nsu.legkov.elements.Quote;
import ru.nsu.legkov.elements.Task;
import ru.nsu.legkov.elements.Text;

class MarkdownElementsTest {

    @Test
    void textFormatting() {
        assertEquals("текст", new Text("текст").toString());
        assertEquals("**текст**", new Text.Bold("текст").toString());
        assertEquals("*текст*", new Text.Italic("текст").toString());
        assertEquals("~~текст~~", new Text.Strikethrough("текст").toString());
    }

    @Test
    void inlineCodePreservesBackticks() {
        assertEquals("`f()`", new InlineCode("f()").toString());
        assertEquals("```a``b```", new InlineCode("a``b").toString());
        assertEquals("`` `x` ``", new InlineCode("`x`").toString());
    }

    @Test
    void codeBlockPreservesInnerFence() {
        assertEquals("```\nx\n```", new CodeBlock("x").toString());
        assertEquals("````java\nx\n```\ny\n````",
                new CodeBlock("x\n```\ny", "java").toString());
    }

    @Test
    void headingsUseLevelsAndKeepFormatting() {
        assertEquals("## **Название**", new Heading(2, new Text.Bold("Название")).toString());
        assertEquals("###### Название", new Heading(6, new Text("Название")).toString());
        assertThrows(IllegalArgumentException.class, () -> new Heading(0, new Text("x")));
        assertThrows(IllegalArgumentException.class, () -> new Heading(7, new Text("x")));
    }

    @Test
    void quoteMarksEveryLine() {
        assertEquals("> Первая\n> \n> Последняя",
                new Quote(new Text("Первая\n\nПоследняя")).toString());
    }

    @Test
    void linksAndImagesUseDifferentSyntax() {
        assertEquals("[Сайт](https://example.com)",
                new Link("Сайт", "https://example.com").toString());
        assertEquals("![Кот](cat.png)", new Image("Кот", "cat.png").toString());
    }

    @Test
    void standaloneTasksIncludeTheCheckboxAndMarker() {
        assertEquals("- [x] Готово", new Task("Готово", true).toString());
        assertEquals("- [ ] В работе", new Task("В работе", false).toString());
    }

    @Test
    void equalElementsHaveEqualHashCodes() {
        assertEqualElements(new Text("x"), new Text("x"));
        assertEqualElements(new Text.Bold("x"), new Text.Bold("x"));
        assertEqualElements(new Heading(2, new Text("x")), new Heading(2, new Text("x")));
        assertEqualElements(new Quote(new Text("x")), new Quote(new Text("x")));
        assertEqualElements(new Link("x", "url"), new Link("x", "url"));
        assertEqualElements(new Image("x", "url"), new Image("x", "url"));
        assertEqualElements(new Task("x", true), new Task("x", true));
        assertEqualElements(new CodeBlock("x", "java"), new CodeBlock("x", "java"));
    }

    @Test
    void equalityDistinguishesElementTypesAndProperties() {
        assertNotEquals(new Text("**x**"), new Text.Bold("x"));
        assertNotEquals(new Text("x"), new Text("y"));
        assertNotEquals(new Heading(1, new Text("x")), new Heading(2, new Text("x")));
        assertNotEquals(new Quote(new Text("x")), new Quote(new Text("y")));
        assertNotEquals(new Link("x", "a"), new Link("x", "b"));
        assertNotEquals(new Image("x", "a"), new Image("x", "b"));
        assertNotEquals(new Task("x", true), new Task("x", false));
        assertNotEquals(new CodeBlock("x", "java"), new CodeBlock("x"));
    }

    private static void assertEqualElements(Element first, Element second) {
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
