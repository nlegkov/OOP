package ru.nsu.legkov.elements.listelem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import ru.nsu.legkov.elements.Element;
import ru.nsu.legkov.elements.Task;

/**
 * Маркированный или нумерованный список Markdown.
 */
public class MarkdownList extends Element {
    private final List<Element> content;
    private final boolean isNumbering;

    private MarkdownList(Builder builder) {
        this.content = new ArrayList<>(builder.content);
        this.isNumbering = builder.isNumbering;
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < content.size(); i++) {
            if (i > 0) {
                sb.append("\n");
            }

            String marker = isNumbering ? (i + 1) + ". " : "- ";
            String indent = " ".repeat(marker.length());
            Element item = content.get(i);
            String text = item instanceof Task task
                    ? task.checkboxText()
                    : item.toString();

            sb.append(marker)
                    .append(text.replace("\n", "\n" + indent));
        }

        return sb.toString();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        MarkdownList markdownList = (MarkdownList) other;
        return content.equals(markdownList.content) && isNumbering == markdownList.isNumbering;
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, isNumbering);
    }

    /**
     * Собирает список по шагам.
     */
    public static class Builder {
        private List<Element> content = new ArrayList<>();
        private boolean isNumbering = false;

        /**
         * Добавляет элемент в конец списка.
         */
        public Builder addItem(Element content) {
            this.content.add(Objects.requireNonNull(content));
            return this;
        }

        /**
         * Включает или отключает нумерацию пунктов.
         */
        public Builder withNumbering(boolean isNumbering) {
            this.isNumbering = isNumbering;
            return this;
        }

        /**
         * Создаёт список из накопленных пунктов.
         */
        public MarkdownList build() {
            return new MarkdownList(this);
        }
    }
}
