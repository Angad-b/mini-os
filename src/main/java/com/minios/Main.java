package com.minios;

import com.minios.apps.HelloApp;
import com.minios.core.WindowManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    private WindowManager wm;

    @Override
    public void start(Stage stage) {
        wm = new WindowManager();

        Scene scene = new Scene(wm.getDesktopRoot(), 1200, 800);
        var css = Main.class.getResource("/styles.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());

        stage.setTitle("MiniOS Demo");
        stage.setScene(scene);
        stage.show();

        // Register apps in the Start Menu
        wm.registerApp(new com.minios.apps.HelloApp());
        wm.registerApp(new com.minios.apps.NotesApp());
        wm.registerApp(new com.minios.apps.ExplorerApp()); 

        // (Optional) Auto-open one app:
        // new com.minios.apps.HelloApp().start(wm);
    }

    public static void main(String[] args) {
        launch(args);
    }
}