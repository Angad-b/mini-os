package com.minios.core;

import com.minios.api.MiniOSApp;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.minios.vfs.Vfs;
import com.minios.vfs.InMemoryVfs;

public class WindowManager {
    private final Pane desktop = new Pane();
    private final Vfs vfs = new InMemoryVfs();

    // Taskbar + Start Menu
    private final HBox taskbar = new HBox(6);
    private final VBox startMenu = new VBox(6);

    // Track taskbar buttons per window
    private final Map<MiniWindow, Button> buttons = new HashMap<>();

    // Registered apps for the Start Menu
    private final List<MiniOSApp> apps = new ArrayList<>();

    public WindowManager() {
        desktop.getStyleClass().add("desktop");
        desktop.setPrefSize(1200, 800);

        // Taskbar at the bottom
        taskbar.getStyleClass().add("taskbar");
        taskbar.setPrefHeight(40);
        desktop.getChildren().add(taskbar);
        taskbar.prefWidthProperty().bind(desktop.widthProperty());
        taskbar.layoutYProperty().bind(
            desktop.heightProperty().subtract(taskbar.prefHeightProperty())
        );

        // Start button (left side)
        Button startBtn = new Button("Start");
        startBtn.getStyleClass().add("start-btn");
        startBtn.setOnAction(e -> startMenu.setVisible(!startMenu.isVisible()));
        taskbar.getChildren().add(startBtn);

        // Start Menu panel
        startMenu.getStyleClass().add("start-menu");
        startMenu.setVisible(false);
        startMenu.setMaxWidth(220);
        desktop.getChildren().add(startMenu);
        startMenu.layoutXProperty().set(8);
        startMenu.layoutYProperty().bind(
            desktop.heightProperty()
                   .subtract(taskbar.prefHeightProperty())
                   .subtract(startMenu.heightProperty())
                   .subtract(8)
        );

        // Seed the virtual file system
        try {
            vfs.mkdirs("/documents");
            vfs.writeString("/documents/readme.txt",
                    "Welcome to MiniOS VFS!\n\nUse Explorer to browse /documents and edit files.\n");
        } catch (Exception ignore) {}
    }

    public Pane getDesktopRoot() { return desktop; }

    public Vfs vfs() { return vfs; }

    public MiniWindow createWindow(String title, double w, double h) {
        MiniWindow win = new MiniWindow(title, w, h);
        desktop.getChildren().add(win.getRoot());
        win.toFront();

        // Add a taskbar button for this window
        Button b = new Button(title);
        b.getStyleClass().add("task-btn");
        b.setOnAction(e -> win.toFront());
        taskbar.getChildren().add(b);
        buttons.put(win, b);

        // Remove button when window closes
        win.setOnClose(() -> {
            Button btn = buttons.remove(win);
            if (btn != null) taskbar.getChildren().remove(btn);
        });

        return win;
    }

    // Register an app and add it to the Start Menu
    public void registerApp(MiniOSApp app) {
        apps.add(app);
        Button item = new Button(app.name());
        item.getStyleClass().add("start-app-btn");
        item.setMaxWidth(Double.MAX_VALUE);
        item.setOnAction(e -> {
            app.start(this);
            startMenu.setVisible(false);
        });
        startMenu.getChildren().add(item);
    }

    public void hideStartMenu() { startMenu.setVisible(false); }
}