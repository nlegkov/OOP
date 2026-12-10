package ru.nsu.legkov;

import ru.nsu.legkov.elements.Element;

/**
 * Документ, объединяющий блоки Markdown.
 */
public class Document {
    private StringBuilder content;

    public Document() {
        this.content = new StringBuilder();
    }

    /**
     * Добавляет непустой блок Markdown в документ.
     */
    public void addElement(Element element) {
        String markdown = element.toString();

        if (markdown.isEmpty()) {
            return;
        }

        if (content.length() > 0) {
            content.append("\n\n");
        }

        content.append(markdown);
    }

    @Override
    public String toString() {
        return content.toString();
    }
}
