package com.minios.core;

import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;

public class MiniWindow {
    private final Pane root = new Pane();
    private final HBox titleBar = new HBox();
    private final StackPane content = new StackPane();

    private double dragOffsetX, dragOffsetY;
    private double startW, startH, startSX, startSY;

    // Optional callback invoked when this window is closed
    private Runnable onClose = () -> {};
    /** Set a callback that runs after the window is removed from the desktop. */
    public void setOnClose(Runnable r) { this.onClose = (r != null) ? r : () -> {}; }

    public MiniWindow(String title, double w, double h) {
        root.getStyleClass().add("mini-window");
        root.setPrefSize(w, h);
        root.setLayoutX(80 + Math.random() * 320);
        root.setLayoutY(80 + Math.random() * 160);

        titleBar.getStyleClass().add("title-bar");
        titleBar.setSpacing(8);
        titleBar.setPadding(new Insets(6, 8, 6, 8));

        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("×");
        closeBtn.getStyleClass().add("close-btn");
        closeBtn.setOnAction(e -> {
            if (root.getParent() instanceof Pane p) {
                p.getChildren().remove(root);
            }
            onClose.run();
        });

        titleBar.getChildren().addAll(titleLbl, spacer, closeBtn);

        BorderPane frame = new BorderPane();
        frame.getStyleClass().add("window-frame");
        content.getStyleClass().add("window-content");
        frame.setTop(titleBar);
        frame.setCenter(content);

        frame.prefWidthProperty().bind(root.prefWidthProperty());
        frame.prefHeightProperty().bind(root.prefHeightProperty());

        root.getChildren().add(frame);

        // Clip children to rounded corners (matches CSS radius ~14)
        Rectangle clip = new Rectangle();
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        clip.widthProperty().bind(root.prefWidthProperty());
        clip.heightProperty().bind(root.prefHeightProperty());
        root.setClip(clip);

        // enable drag + focus
        enableDrag(root, titleBar);
        root.setOnMousePressed(e -> root.toFront());
        content.setOnMousePressed(e -> root.toFront());

        // bottom-right resize grip
        addResizeHandle();
    }

    public Pane getRoot() { return root; }
    public StackPane content() { return content; }
    public void toFront() { root.toFront(); }

    private void enableDrag(Pane container, Region dragHandle) {
        dragHandle.setOnMousePressed(e -> {
            container.toFront();
            dragOffsetX = e.getSceneX() - container.getLayoutX();
            dragOffsetY = e.getSceneY() - container.getLayoutY();
            dragHandle.setCursor(Cursor.MOVE);
        });
        dragHandle.setOnMouseDragged(e -> {
            container.setLayoutX(e.getSceneX() - dragOffsetX);
            container.setLayoutY(e.getSceneY() - dragOffsetY);
        });
        dragHandle.setOnMouseReleased(e -> dragHandle.setCursor(Cursor.DEFAULT));
    }

    private void addResizeHandle() {
        // bottom-right resize grip
        javafx.scene.shape.Rectangle grip = new javafx.scene.shape.Rectangle(12, 12);
        grip.getStyleClass().add("resize-grip");
        grip.setManaged(false);

        // stick to bottom-right corner of the window
        grip.layoutXProperty().bind(root.prefWidthProperty().subtract(12));
        grip.layoutYProperty().bind(root.prefHeightProperty().subtract(12));

        // drag to resize
        grip.setOnMousePressed(e -> {
            root.toFront();
            startW = root.getPrefWidth();
            startH = root.getPrefHeight();
            startSX = e.getScreenX();
            startSY = e.getScreenY();
        });
        grip.setOnMouseDragged(e -> {
            double dx = e.getScreenX() - startSX;
            double dy = e.getScreenY() - startSY;
            root.setPrefWidth(Math.max(240, startW + dx));
            root.setPrefHeight(Math.max(160, startH + dy));
        });

        root.getChildren().add(grip);
    }
}