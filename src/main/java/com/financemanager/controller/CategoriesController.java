package com.financemanager.controller;

import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import com.financemanager.service.Services;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class CategoriesController {

    private final Services services;

    @FXML private Button renameButton;
    @FXML private Button deleteButton;
    @FXML private TableView<Category> table;
    @FXML private TableColumn<Category, String> nameColumn;
    @FXML private TableColumn<Category, CategoryType> typeColumn;

    public CategoriesController(Services services) {
        this.services = services;
    }

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().name()));
        typeColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().type()));
        var nothingSelected = table.getSelectionModel().selectedItemProperty().isNull();
        renameButton.disableProperty().bind(nothingSelected);
        deleteButton.disableProperty().bind(nothingSelected);
        refresh();
    }

    private void refresh() {
        Dialogs.run(() -> table.getItems().setAll(services.categories().findAll()));
        table.sort();
    }

    @FXML
    private void add() {
        TextField name = new TextField();
        ComboBox<CategoryType> type = new ComboBox<>();
        type.getItems().setAll(CategoryType.EXPENSE, CategoryType.INCOME);
        type.setValue(CategoryType.EXPENSE);
        boolean saved = Dialogs.form("Add category",
                () -> services.categories().create(name.getText(), type.getValue()),
                new Dialogs.Field("Name", name),
                new Dialogs.Field("Type", type));
        if (saved) {
            refresh();
        }
    }

    // Only the name can change, see CategoryDao.rename
    @FXML
    private void rename() {
        Category category = table.getSelectionModel().getSelectedItem();
        TextField name = new TextField(category.name());
        boolean saved = Dialogs.form("Rename category",
                () -> services.categories().rename(category, name.getText()),
                new Dialogs.Field("Name", name));
        if (saved) {
            refresh();
        }
    }

    @FXML
    private void delete() {
        Category category = table.getSelectionModel().getSelectedItem();
        if (Dialogs.confirm("Delete the category \"" + category.name()
                + "\" and all its budgets? This cannot be undone.")
                && Dialogs.run(() -> services.categories().delete(category))) {
            refresh();
        }
    }
}
