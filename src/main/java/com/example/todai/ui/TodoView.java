package com.example.todai.ui;

import com.example.todai.data.Todo;
import com.example.todai.data.TodoService;
import com.example.todai.ui.components.TodoItem;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Todo")
public class TodoView extends VerticalLayout {

    private final TodoService todoService;

    private final TextField newTaskField = new TextField();
    private final Button addButton = new Button("Add", new Icon(VaadinIcon.PLUS));
    private final Tabs filterTabs = new Tabs(new Tab("All"), new Tab("Active"), new Tab("Completed"));
    private final Span itemsLeft = new Span();
    private final Button clearCompleted = new Button("Clear completed");
    private final VerticalLayout listContainer = new VerticalLayout();

    public TodoView(TodoService todoService) {
        this.todoService = todoService;

        addClassName("todo-view");
        setSizeFull();
        setPadding(false);

        configureHeader();
        configureList();
        configureFooter();

        refreshList();
        updateFooter();
    }

    private void configureHeader() {
        newTaskField.setPlaceholder("Add a new task...");
        newTaskField.setWidthFull();
        newTaskField.setClearButtonVisible(true);
        Shortcuts.addShortcutListener(newTaskField, this::addTaskFromField, Key.ENTER);

        addButton.getElement().getThemeList().add("primary");
        addButton.addClickListener(e -> addTaskFromField());

        HorizontalLayout header = new HorizontalLayout(newTaskField, addButton);
        header.setWidthFull();
        header.setAlignItems(Alignment.STRETCH);
        header.expand(newTaskField);

        filterTabs.setWidthFull();
        filterTabs.addSelectedChangeListener(e -> {
            refreshList();
            updateFooter();
        });

        add(header, filterTabs);
    }

    private void configureList() {
        listContainer.addClassName("todo-list");
        listContainer.setSpacing(false);
        listContainer.setPadding(false);
        listContainer.setWidthFull();
        add(listContainer);
    }

    private void configureFooter() {
        itemsLeft.addClassName("items-left");

        clearCompleted.getElement().getThemeList().add("tertiary");
        clearCompleted.addClickListener(e -> {
            todoService.clearCompleted();
            refreshList();
            updateFooter();
        });

        HorizontalLayout footer = new HorizontalLayout(itemsLeft, clearCompleted);
        footer.setWidthFull();
        footer.setJustifyContentMode(JustifyContentMode.BETWEEN);
        add(footer);
    }

    private void addTaskFromField() {
        String text = newTaskField.getValue() == null ? "" : newTaskField.getValue().trim();
        if (text.isEmpty()) {
            return;
        }

        Todo saved = todoService.create(text);
        newTaskField.clear();
        addItemComponent(saved);
        updateFooter();
    }

    private void updateFooter() {
        long remaining = todoService.countActive();
        itemsLeft.setText(remaining + (remaining == 1 ? " item left" : " items left"));
    }

    private void refreshList() {
        listContainer.removeAll();
        Tab selectedTab = filterTabs.getSelectedTab();
        String selected = selectedTab != null ? selectedTab.getLabel() : "All";
        List<Todo> data;
        switch (selected) {
            case "Active":
                data = todoService.findActive();
                break;
            case "Completed":
                data = todoService.findCompleted();
                break;
            default:
                data = todoService.findAll();
        }
        data.forEach(this::addItemComponent);
    }

    private void addItemComponent(Todo t) {
        TodoItem item = new TodoItem(t.getText());
        item.setCompleted(t.isCompleted());

        // React to item changes and persist
        item.addDeleteListener(e -> {
            todoService.delete(t.getId());
            listContainer.remove(item);
            updateFooter();
        });
        item.onCompletedChange(v -> {
            todoService.setCompleted(t.getId(), v);
            // For filters, re-apply to hide/show as needed
            refreshList();
            updateFooter();
        });
        item.onTextChange(newText -> {
            todoService.updateText(t.getId(), newText);
        });

        listContainer.add(item);
    }
}