package com.example.todai.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.AppLayout.Section;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.dom.ThemeList;
import com.vaadin.flow.theme.lumo.Lumo;

public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.NAVBAR);
        createHeader();
    }

    private void createHeader() {
        H1 title = new H1("Todo");
        title.getStyle().set("font-size", "var(--lumo-font-size-xl)").set("margin", "0");

        Checkbox darkMode = new Checkbox("Dark mode");
        darkMode.getElement().getThemeList().add("small");
        darkMode.addValueChangeListener(e -> {
            ThemeList themeList = UI.getCurrent().getElement().getThemeList();
            if (e.getValue()) {
                themeList.add(Lumo.DARK);
            } else {
                themeList.remove(Lumo.DARK);
            }
        });

        Icon sun = VaadinIcon.SUN_O.create();
        sun.getStyle().set("margin-right", "var(--lumo-space-s)");
        Icon moon = VaadinIcon.MOON_O.create();
        moon.getStyle().set("margin-left", "var(--lumo-space-s)");

        HorizontalLayout themeToggle = new HorizontalLayout(sun, darkMode, moon);
        themeToggle.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout header = new HorizontalLayout(title, themeToggle);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.addClassName("app-header");

        addToNavbar(header);
    }
}