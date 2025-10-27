package com.example.todai.ui.components;

import com.vaadin.flow.component.AbstractField;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.shared.Registration;
import java.util.function.Consumer;

public class TodoItem extends HorizontalLayout {

    private final Checkbox completed = new Checkbox();
    private final TextField text = new TextField();
    private final Button delete = new Button(new Icon(VaadinIcon.TRASH));

    public TodoItem(String initialText) {
        addClassName("todo-item");
        setWidthFull();
        setAlignItems(Alignment.CENTER);

        completed.addValueChangeListener(e -> updateCompletedStyle(e.getValue()));

        text.setValue(initialText == null ? "" : initialText);
        text.setPlaceholder("Task");
        text.setWidthFull();
        text.setClearButtonVisible(true);

        delete.getElement().getThemeList().add("tertiary-inline");
        delete.addClickListener(e -> fireEvent(new DeleteEvent(this, true)));

        add(completed, text, delete);
    }

    private void updateCompletedStyle(boolean value) {
        getElement().getThemeList().set("completed", value);
    }

    public boolean isCompleted() {
        return completed.getValue();
    }

    public void setCompleted(boolean value) {
        completed.setValue(value);
    }

    public String getText() {
        return text.getValue();
    }

    public void setText(String value) {
        text.setValue(value);
    }

    public Registration addDeleteListener(ComponentEventListener<DeleteEvent> listener) {
        return addListener(DeleteEvent.class, listener);
    }

    public Registration onCompletedChange(Consumer<Boolean> listener) {
        return completed.addValueChangeListener(e -> listener.accept(e.getValue()));
    }

    public Registration onTextChange(Consumer<String> listener) {
        return text.addValueChangeListener(e -> listener.accept(e.getValue()));
    }

    public static class DeleteEvent extends ComponentEvent<TodoItem> {
        public DeleteEvent(TodoItem source, boolean fromClient) {
            super(source, fromClient);
        }
    }
}