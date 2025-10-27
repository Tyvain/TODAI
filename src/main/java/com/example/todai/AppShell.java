package com.example.todai;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.PWA;
import com.vaadin.flow.theme.Theme;

@PWA(name = "Todai", shortName = "Todai")
@Theme("todai")
public class AppShell implements AppShellConfigurator {
}