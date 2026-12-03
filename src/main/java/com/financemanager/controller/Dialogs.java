package com.financemanager.controller;

import com.financemanager.dao.DataAccessException;
import com.financemanager.service.ValidationException;
import java.io.UncheckedIOException;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.stage.Window;

public final class Dialogs {

    /** A labelled input in a small form. */
    record Field(String label, Node input) {
    }

    private Dialogs() {
    }

    /** Runs an action and shows a friendly dialog if it fails. Returns whether it succeeded. */
    static boolean run(Runnable action) {
        try {
            action.run();
            return true;
        } catch (ValidationException e) {
            error(e.getMessage());
        } catch (DataAccessException e) {
            e.printStackTrace();
            error("Your data could not be read or saved. Please try again.");
        } catch (UncheckedIOException e) {
            e.printStackTrace();
            error("The file could not be saved. Check that it is not open in another program.");
        }
        return false;
    }

    public static void error(String message) {
        show(Alert.AlertType.ERROR, message);
    }

    static void info(String message) {
        show(Alert.AlertType.INFORMATION, message);
    }

    static boolean confirm(String message) {
        return show(Alert.AlertType.CONFIRMATION, message);
    }

    /** Shows a form until it is saved or cancelled. Returns whether it was saved. */
    static boolean form(String title, Node content, Runnable save) {
        Dialog<ButtonType> dialog = new Dialog<>();
        setOwner(dialog);
        dialog.setTitle(title);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);
        // Consuming the event keeps the dialog open, so invalid input can be corrected
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, event -> {
            if (!run(save)) {
                event.consume();
            }
        });
        return dialog.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    /** For forms of one or two fields, where a separate FXML file and controller would be overkill. */
    static boolean form(String title, Runnable save, Field... fields) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        for (int row = 0; row < fields.length; row++) {
            Label label = new Label(fields[row].label());
            label.setLabelFor(fields[row].input()); // read out by screen readers
            grid.addRow(row, label, fields[row].input());
        }
        return form(title, grid, save);
    }

    private static boolean show(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.setHeaderText(null);
        setOwner(alert);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    // Centre on the window in use, and never open behind it
    private static void setOwner(Dialog<?> dialog) {
        Window.getWindows().stream()
                .filter(window -> window instanceof Stage && window.isFocused())
                .findFirst()
                .ifPresent(dialog::initOwner);
    }
}
