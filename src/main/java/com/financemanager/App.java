package com.financemanager;

import com.financemanager.controller.Dialogs;
import com.financemanager.controller.Views;
import com.financemanager.dao.DatabaseManager;
import com.financemanager.service.Services;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Application entry point: opens the database, then loads the main view. */
public class App extends Application {

    // In the user's home folder, so the data does not depend on where the app is started from
    private static final Path DB_FILE =
            Path.of(System.getProperty("user.home"), ".finance-manager", "finance.db");

    private DatabaseManager database;

    @Override
    public void start(Stage stage) {
        try {
            database = DatabaseManager.openFile(DB_FILE);
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            Dialogs.error("Could not open the database at " + DB_FILE);
            Platform.exit();
            return;
        }
        // Last resort for bugs: tell the user instead of failing silently
        Thread.currentThread().setUncaughtExceptionHandler((thread, e) -> {
            e.printStackTrace();
            Dialogs.error("Something went wrong. Your last action may not have been saved.");
        });
        Services services = Services.create(database.getConnection());
        Scene scene = new Scene(Views.load("main-view", services).getRoot());
        scene.getStylesheets().add(App.class.getResource("css/app.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Finance Manager");
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.show();
    }

    @Override
    public void stop() throws SQLException {
        if (database != null) {
            database.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
