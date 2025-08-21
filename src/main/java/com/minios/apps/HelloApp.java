package com.minios.apps;

import com.minios.api.MiniOSApp;
import com.minios.core.MiniWindow;
import com.minios.core.WindowManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public class HelloApp implements MiniOSApp {
    @Override public String id() { return "hello"; }
    @Override public String name() { return "Hello App"; }

    @Override
    public void start(WindowManager wm) {
        MiniWindow win = wm.createWindow("Hello App", 420, 320);

        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        // Header with icon + title
        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("👋");
        Label title = new Label("Hello App");
        title.setStyle("-fx-font-size: 1.1em; -fx-font-weight: 700;");
        Region hspacer = new Region();
        HBox.setHgrow(hspacer, Priority.ALWAYS);
        header.getChildren().addAll(icon, title, hspacer);

        // Main text area
        TextArea area = new TextArea("Type here…");
        area.setWrapText(true);
        VBox.setVgrow(area, Priority.ALWAYS);

        // Actions row with a shortcut hint
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_LEFT);
        Button alertBtn = new Button("Pop alert");
        Label hint = new Label("Shortcut: Cmd/Ctrl + Enter");
        hint.setStyle("-fx-opacity: 0.7;");
        actions.getChildren().addAll(alertBtn, hint);

        // Status bar (character count)
        HBox status = new HBox();
        status.setAlignment(Pos.CENTER_RIGHT);
        Label statusLbl = new Label("Chars: 0");
        status.getChildren().add(statusLbl);

        // Wire up behaviors
        Runnable showAlert = () -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION,
                    "Hello from inside a MiniWindow!\n\nYou typed: " +
                    (area.getText() == null ? "" : area.getText().trim()));
            a.setHeaderText("MiniOS Demo");
            a.showAndWait();
        };
        alertBtn.setOnAction(e -> showAlert.run());

        // Keyboard shortcut: Cmd/Ctrl + Enter
        area.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            boolean cmdOrCtrl = e.isMetaDown() || e.isControlDown();
            if (cmdOrCtrl && e.getCode() == KeyCode.ENTER) {
                showAlert.run();
                e.consume();
            }
        });

        // Update status bar
        area.textProperty().addListener((obs, ov, nv) -> {
            int len = (nv == null) ? 0 : nv.length();
            statusLbl.setText("Chars: " + len);
        });

        // Assemble UI
        box.getChildren().addAll(header, area, actions, status);
        win.content().getChildren().add(box);
        area.requestFocus();
    }
}