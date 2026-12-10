package ru.nsu.legkov.elements.listElem;

import ru.nsu.legkov.elements.Element;
import ru.nsu.legkov.elements.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        MarkdownList markdownList = (MarkdownList) other;
        return content.equals(markdownList.content) && isNumbering == markdownList.isNumbering;
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, isNumbering);
    }

    public static class Builder {
        private List<Element> content = new ArrayList<>();
        private boolean isNumbering = false;

        public Builder addItem(Element content) {
            this.content.add(Objects.requireNonNull(content));
            return this;
        }

        public Builder withNumbering(boolean isNumbering) {
            this.isNumbering = isNumbering;
            return this;
        }

        public MarkdownList build() {
            return new MarkdownList(this);
        }
    }
}
