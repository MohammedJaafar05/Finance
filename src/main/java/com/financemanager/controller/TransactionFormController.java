package com.financemanager.controller;

import com.financemanager.model.Account;
import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import com.financemanager.model.Transaction;
import com.financemanager.service.AmountParser;
import com.financemanager.service.Services;
import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

/** The form inside the add/edit dialog. */
public class TransactionFormController {

    private final Services services;
    private long id; // 0 = new transaction

    @FXML private ComboBox<CategoryType> typeBox;
    @FXML private TextField amountField;
    @FXML private ComboBox<Choice<Category>> categoryBox;
    @FXML private ComboBox<Choice<Account>> accountBox;
    @FXML private DatePicker datePicker;
    @FXML private TextField noteField;

    public TransactionFormController(Services services) {
        this.services = services;
    }

    @FXML
    private void initialize() {
        List<Category> categories = services.categories().findAll();
        typeBox.getItems().setAll(CategoryType.EXPENSE, CategoryType.INCOME);
        typeBox.valueProperty().addListener((obs, old, type) -> {
            categoryBox.setValue(null);
            categoryBox.getItems().setAll(categories.stream()
                    .filter(category -> category.type() == type)
                    .map(category -> new Choice<>(category.name(), category))
                    .toList());
        });
        services.accounts().findAll().forEach(account ->
                accountBox.getItems().add(new Choice<>(account.name(), account)));

        // Defaults for the most common case: an expense today
        typeBox.setValue(CategoryType.EXPENSE);
        datePicker.setValue(LocalDate.now());
        accountBox.getSelectionModel().selectFirst();
    }

    /** Fills the form for editing. */
    void edit(Transaction t) {
        id = t.id();
        typeBox.setValue(t.category().type()); // first, because it resets the category list
        categoryBox.setValue(new Choice<>(t.category().name(), t.category()));
        accountBox.setValue(new Choice<>(t.account().name(), t.account()));
        amountField.setText(t.amount().toPlainString());
        datePicker.setValue(t.date());
        noteField.setText(t.note());
    }

    void save() {
        services.transactions().save(new Transaction(id, valueOf(accountBox), valueOf(categoryBox),
                AmountParser.parse(amountField.getText()), datePicker.getValue(), noteField.getText()));
    }

    private static <T> T valueOf(ComboBox<Choice<T>> box) {
        return box.getValue() == null ? null : box.getValue().value();
    }
}
