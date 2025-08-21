package com.minios.apps;

import com.minios.api.MiniOSApp;
import com.minios.core.MiniWindow;
import com.minios.core.WindowManager;
import com.minios.vfs.VfsEntry;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Callback;

import java.io.IOException;

public class ExplorerApp implements MiniOSApp {
    @Override public String id() { return "explorer"; }
    @Override public String name() { return "Explorer"; }

    private String currentPath = "/documents";

    @Override
    public void start(WindowManager wm) {
        MiniWindow win = wm.createWindow("Explorer", 720, 460);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(8));

        // Top bar: path + actions
        HBox top = new HBox(8);
        top.setAlignment(Pos.CENTER_LEFT);
        TextField pathField = new TextField(currentPath);
        HBox.setHgrow(pathField, Priority.ALWAYS);
        Button goBtn = new Button("Go");
        Button upBtn = new Button("Up");
        Button newFileBtn = new Button("New File");
        Button newFolderBtn = new Button("New Folder");
        Button deleteBtn = new Button("Delete");
        Button refreshBtn = new Button("Refresh");
        top.getChildren().addAll(new Label("Path:"), pathField, goBtn, upBtn, new Region(), newFileBtn, newFolderBtn, deleteBtn, refreshBtn);
        HBox.setHgrow(top.getChildren().get(4), Priority.ALWAYS); // spacer

        // Center: list + editor
        SplitPane center = new SplitPane();
        ListView<VfsEntry> list = new ListView<>();
        TextArea editor = new TextArea();
        editor.setWrapText(true);
        center.getItems().addAll(list, editor);
        center.setDividerPositions(0.35);

        // Bottom: save status
        HBox bottom = new HBox(8);
        bottom.setAlignment(Pos.CENTER_RIGHT);
        Button saveBtn = new Button("Save");
        Label status = new Label("");
        bottom.getChildren().addAll(status, new Region(), saveBtn);
        HBox.setHgrow(bottom.getChildren().get(1), Priority.ALWAYS);

        root.setTop(top);
        root.setCenter(center);
        root.setBottom(bottom);

        // List cell: show folder/file emoji + name
        list.setCellFactory(new Callback<>() {
            @Override public ListCell<VfsEntry> call(ListView<VfsEntry> v) {
                return new ListCell<>() {
                    @Override protected void updateItem(VfsEntry it, boolean empty) {
                        super.updateItem(it, empty);
                        if (empty || it == null) {
                            setText(null);
                        } else {
                            setText((it.isDirectory() ? "📁 " : "📄 ") + it.name());
                        }
                    }
                };
            }
        });

        Runnable loadDir = () -> {
            try {
                pathField.setText(currentPath);
                var entries = wm.vfs().list(currentPath);
                list.getItems().setAll(entries);
                editor.clear();
                status.setText("Opened " + currentPath);
            } catch (Exception ex) {
                status.setText("Error: " + ex.getMessage());
            }
        };

        // Navigation
        goBtn.setOnAction(e -> {
            String p = normalize(pathField.getText());
            currentPath = p.isEmpty() ? "/" : p;
            loadDir.run();
        });

        upBtn.setOnAction(e -> {
            currentPath = parentOf(currentPath);
            loadDir.run();
        });

        refreshBtn.setOnAction(e -> loadDir.run());

        list.setOnMouseClicked(e -> {
            if (list.getSelectionModel().getSelectedItem() == null) return;
            VfsEntry sel = list.getSelectionModel().getSelectedItem();
            if (e.getClickCount() == 2) {
                if (sel.isDirectory()) {
                    currentPath = sel.path();
                    loadDir.run();
                } else {
                    // open file
                    try {
                        editor.setText(wm.vfs().readString(sel.path()));
                        status.setText("Opened file " + sel.path());
                    } catch (IOException ex) {
                        showError("Open failed: " + ex.getMessage());
                    }
                }
            }
        });

        // Create file/folder
        newFolderBtn.setOnAction(e -> {
            TextInputDialog d = new TextInputDialog("New Folder");
            d.setHeaderText("Folder name");
            d.showAndWait().ifPresent(name -> {
                try {
                    wm.vfs().mkdirs(join(currentPath, name));
                    loadDir.run();
                } catch (Exception ex) {
                    showError("Create folder failed: " + ex.getMessage());
                }
            });
        });

        newFileBtn.setOnAction(e -> {
            TextInputDialog d = new TextInputDialog("untitled.txt");
            d.setHeaderText("File name");
            d.showAndWait().ifPresent(name -> {
                try {
                    wm.vfs().writeString(join(currentPath, name), "");
                    loadDir.run();
                } catch (Exception ex) {
                    showError("Create file failed: " + ex.getMessage());
                }
            });
        });

        deleteBtn.setOnAction(e -> {
            VfsEntry sel = list.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + sel.name() + "?");
            confirm.setHeaderText("Confirm delete");
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.OK) {
                    try {
                        wm.vfs().delete(sel.path());
                        loadDir.run();
                    } catch (Exception ex) {
                        showError("Delete failed: " + ex.getMessage());
                    }
                }
            });
        });

        // Save file
        saveBtn.setOnAction(e -> {
            VfsEntry sel = list.getSelectionModel().getSelectedItem();
            if (sel == null || sel.isDirectory()) {
                showInfo("Select a file to save.");
                return;
            }
            try {
                wm.vfs().writeString(sel.path(), editor.getText());
                status.setText("Saved " + sel.path());
            } catch (Exception ex) {
                showError("Save failed: " + ex.getMessage());
            }
        });

        win.content().getChildren().add(root);
        loadDir.run();
    }

    // ---------- helpers ----------
    private static String parentOf(String p) {
        if (p == null || p.isEmpty() || "/".equals(p)) return "/";
        int i = p.lastIndexOf('/');
        return (i <= 0) ? "/" : p.substring(0, i);
    }
    private static String join(String dir, String name) {
        if (dir.endsWith("/")) return dir + name;
        return dir + "/" + name;
    }
    private static String normalize(String s) {
        if (s == null || s.isBlank()) return "/";
        String t = s.trim().replace('\\','/');
        if (!t.startsWith("/")) t = "/" + t;
        if (t.length() > 1 && t.endsWith("/")) t = t.substring(0, t.length()-1);
        return t;
    }
    private static void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg).showAndWait(); }
    private static void showInfo(String msg) { new Alert(Alert.AlertType.INFORMATION, msg).showAndWait(); }
}