package com.example.todai.ui;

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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Todo")
public class TodoView extends VerticalLayout {

    private final TextField newTaskField = new TextField();
    private final Button addButton = new Button("Add", new Icon(VaadinIcon.PLUS));
    private final Tabs filterTabs = new Tabs(new Tab("All"), new Tab("Active"), new Tab("Completed"));
    private final Span itemsLeft = new Span();
    private final Button clearCompleted = new Button("Clear completed");
    private final VerticalLayout listContainer = new VerticalLayout();

    private final List<TodoItem> items = new ArrayList<>();

    public TodoView() {
        addClassName("todo-view");
        setSizeFull();
        setPadding(false);

        configureHeader();
        configureList();
        configureFooter();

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
        filterTabs.addSelectedChangeListener(e -> applyFilter());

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
            var completed = items.stream().filter(TodoItem::isCompleted).collect(Collectors.toList());
            completed.forEach(item -> {
                items.remove(item);
                listContainer.remove(item);
            });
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

        TodoItem item = new TodoItem(text);
        items.add(item);
        listContainer.add(item);
        newTaskField.clear();

        // React to item changes
        item.addDeleteListener(e -> {
            items.remove(item);
            listContainer.remove(item);
            updateFooter();
        });
        item.onCompletedChange(v -> {
            applyFilter();
            updateFooter();
        });

        applyFilter();
        updateFooter();
    }

    private void updateFooter() {
        long remaining = items.stream().filter(i -> !i.isCompleted()).count();
        itemsLeft.setText(remaining + (remaining == 1 ? " item left" : " items left"));
    }

    private void applyFilter() {
        Tab selectedTab = filterTabs.getSelectedTab();
        String selected = selectedTab != null ? selectedTab.getLabel() : "All";

        listContainer.removeAll();
        switch (selected) {
            case "Active":
                items.stream().filter(i -> !i.isCompleted()).forEach(listContainer::add);
                break;
            case "Completed":
                items.stream().filter(TodoItem::isCompleted).forEach(listContainer::add);
                break;
            default:
                items.forEach(listContainer::add);
        }
    }
}