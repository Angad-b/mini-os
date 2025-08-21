package com.minios.apps;

import com.minios.api.MiniOSApp;
import com.minios.core.MiniWindow;
import com.minios.core.WindowManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class NotesApp implements MiniOSApp {
    private static String lastContent = "Write anything here…";
    private String currentFilePath = null;
    @Override public String id() { return "notes"; }
    @Override public String name() { return "Notes"; }

    @Override
    public void start(WindowManager wm) {
        MiniWindow win = wm.createWindow("Notes", 520, 380);

        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        // Header
        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("📝");
        Label title = new Label("Notes");
        title.setStyle("-fx-font-size: 1.1em; -fx-font-weight: 700;");
        Region hspacer = new Region();
        HBox.setHgrow(hspacer, Priority.ALWAYS);
        header.getChildren().addAll(icon, title, hspacer);

        // Text area
        TextArea area = new TextArea();
        area.setWrapText(true);
        area.setText(lastContent);
        VBox.setVgrow(area, Priority.ALWAYS);

        // Actions
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_LEFT);
        Button newBtn = new Button("New");
        Button clearBtn = new Button("Clear");
        Button previewBtn = new Button("Preview");
        Label hint = new Label("Shortcuts: Cmd/Ctrl+N, Cmd/Ctrl+O, Cmd/Ctrl+S, Cmd/Ctrl+Enter");
        hint.setStyle("-fx-opacity: 0.7;");
        actions.getChildren().addAll(newBtn, clearBtn, previewBtn, hint);

        // Status bar
        HBox status = new HBox();
        status.setAlignment(Pos.CENTER_RIGHT);
        Label statusLbl = new Label("Words: 0  Chars: 0  Lines: 1");
        status.getChildren().add(statusLbl);

        // Behaviors
        Runnable updateStatus = () -> {
            String txt = area.getText() == null ? "" : area.getText();
            int chars = txt.length();
            int words = txt.trim().isEmpty() ? 0 : txt.trim().split("\\s+").length;
            int lines = txt.split("\\R", -1).length; // includes trailing empty line
            statusLbl.setText("Words: " + words + "  Chars: " + chars + "  Lines: " + lines);
        };

        Runnable preview = () -> {
            String snippet = area.getText() == null ? "" : area.getText().trim();
            if (snippet.length() > 400) snippet = snippet.substring(0, 400) + "…";
            Alert a = new Alert(Alert.AlertType.INFORMATION, snippet.isEmpty() ? "(empty note)" : snippet);
            a.setHeaderText("Preview");
            a.showAndWait();
        };

        newBtn.setOnAction(e -> area.clear());
        clearBtn.setOnAction(e -> area.clear());
        previewBtn.setOnAction(e -> preview.run());

        // Shortcuts
        area.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            boolean cmdOrCtrl = e.isMetaDown() || e.isControlDown();
            if (cmdOrCtrl && e.getCode() == KeyCode.ENTER) { // Preview
                preview.run();
                e.consume();
            } else if (cmdOrCtrl && e.getCode() == KeyCode.O) { // Open from VFS
                try {
                    String txt = wm.vfs().readString("/documents/notes.txt");
                    area.setText(txt);
                    currentFilePath = "/documents/notes.txt";
                } catch (Exception ex) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Failed to open: " + ex.getMessage());
                    a.setHeaderText("MiniOS");
                    a.showAndWait();
                }
                e.consume();
            } else if (cmdOrCtrl && e.getCode() == KeyCode.S) { // Save to VFS
                try {
                    String target = (currentFilePath != null) ? currentFilePath : "/documents/notes.txt";
                    wm.vfs().mkdirs(parentOf(target));
                    wm.vfs().writeString(target, area.getText());
                    Alert a = new Alert(Alert.AlertType.INFORMATION, "Saved to " + target);
                    a.setHeaderText("MiniOS");
                    a.showAndWait();
                } catch (Exception ex) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Failed to save: " + ex.getMessage());
                    a.setHeaderText("MiniOS");
                    a.showAndWait();
                }
                e.consume();
            } else if (cmdOrCtrl && e.getCode() == KeyCode.N) { // New
                area.clear();
                e.consume();
            }
        });

        // Persist to session memory and update counts
        area.textProperty().addListener((obs, ov, nv) -> {
            lastContent = nv == null ? "" : nv;
            updateStatus.run();
        });
        updateStatus.run();

        // Assemble
        box.getChildren().addAll(header, area, actions, status);
        win.content().getChildren().add(box);
        area.requestFocus();
    }

    private static String parentOf(String p) {
        if (p == null || p.isEmpty() || "/".equals(p)) return "/";
        int i = p.lastIndexOf('/');
        return (i <= 0) ? "/" : p.substring(0, i);
    }
}