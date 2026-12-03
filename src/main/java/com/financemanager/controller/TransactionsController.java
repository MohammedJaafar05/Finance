package com.financemanager.controller;

import com.financemanager.model.Account;
import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import com.financemanager.model.Transaction;
import com.financemanager.model.TransactionFilter;
import com.financemanager.service.CsvExporter;
import com.financemanager.service.Services;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

/** The transaction list with its filters and add/edit/delete actions. */
public class TransactionsController {

    private final Services services;

    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button exportButton;
    @FXML private DatePicker fromPicker;
    @FXML private DatePicker toPicker;
    @FXML private ComboBox<Choice<Account>> accountFilter;
    @FXML private ComboBox<Choice<Category>> categoryFilter;
    @FXML private ComboBox<Choice<CategoryType>> typeFilter;
    @FXML private TableView<Transaction> table;
    @FXML private TableColumn<Transaction, LocalDate> dateColumn;
    @FXML private TableColumn<Transaction, CategoryType> typeColumn;
    @FXML private TableColumn<Transaction, String> categoryColumn;
    @FXML private TableColumn<Transaction, String> accountColumn;
    @FXML private TableColumn<Transaction, String> noteColumn;
    @FXML private TableColumn<Transaction, BigDecimal> amountColumn;
    @FXML private Label countLabel;

    public TransactionsController(Services services) {
        this.services = services;
    }

    @FXML
    private void initialize() {
        setUpColumns();
        setUpFilters();
        var nothingSelected = table.getSelectionModel().selectedItemProperty().isNull();
        editButton.disableProperty().bind(nothingSelected);
        deleteButton.disableProperty().bind(nothingSelected);
        exportButton.disableProperty().bind(Bindings.isEmpty(table.getItems()));
        refresh();
    }

    private void setUpColumns() {
        // Columns hold real types (date, number), not text, so that sorting is correct
        dateColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().date()));
        typeColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().category().type()));
        categoryColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().category().name()));
        accountColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().account().name()));
        noteColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().note()));
        amountColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().signedAmount()));
        amountColumn.setCellFactory(column -> new MoneyCell<>(true));
    }

    private void setUpFilters() {
        accountFilter.getItems().add(new Choice<>("All accounts", null));
        services.accounts().findAll().forEach(account ->
                accountFilter.getItems().add(new Choice<>(account.name(), account)));
        categoryFilter.getItems().add(new Choice<>("All categories", null));
        // The type is included because a name can exist as both, such as "Other"
        services.categories().findAll().forEach(category -> categoryFilter.getItems().add(
                new Choice<>(category.name() + " (" + category.type() + ")", category)));
        typeFilter.getItems().setAll(List.of(new Choice<>("All types", null),
                new Choice<>("Income", CategoryType.INCOME), new Choice<>("Expense", CategoryType.EXPENSE)));
        clearFilters();

        fromPicker.valueProperty().addListener((obs, old, value) -> refresh());
        toPicker.valueProperty().addListener((obs, old, value) -> refresh());
        accountFilter.valueProperty().addListener((obs, old, value) -> refresh());
        categoryFilter.valueProperty().addListener((obs, old, value) -> refresh());
        typeFilter.valueProperty().addListener((obs, old, value) -> refresh());
    }

    @FXML
    private void clearFilters() {
        fromPicker.setValue(null);
        toPicker.setValue(null);
        accountFilter.getSelectionModel().selectFirst();
        categoryFilter.getSelectionModel().selectFirst();
        typeFilter.getSelectionModel().selectFirst();
    }

    private TransactionFilter currentFilter() {
        Account account = accountFilter.getValue().value();
        Category category = categoryFilter.getValue().value();
        return new TransactionFilter(fromPicker.getValue(), toPicker.getValue(),
                account == null ? null : account.id(),
                category == null ? null : category.id(),
                typeFilter.getValue().value());
    }

    private void refresh() {
        table.getItems().clear(); // never show rows that do not match the filters, even after an error
        Dialogs.run(() -> table.getItems().setAll(services.transactions().find(currentFilter())));
        table.sort(); // keep the sort order the user chose
        int count = table.getItems().size();
        countLabel.setText(count == 1 ? "1 transaction" : count + " transactions");
    }

    @FXML
    private void add() {
        if (services.accounts().findAll().isEmpty()) {
            Dialogs.error("Please create an account before adding transactions.");
            return;
        }
        openForm("Add transaction", null);
    }

    @FXML
    private void edit() {
        openForm("Edit transaction", table.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void delete() {
        Transaction selected = table.getSelectionModel().getSelectedItem();
        if (Dialogs.confirm("Delete this transaction? This cannot be undone.")
                && Dialogs.run(() -> services.transactions().delete(selected))) {
            refresh();
        }
    }

    /** Exports exactly what the table shows: the filtered rows in the current sort order. */
    @FXML
    private void exportCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export transactions");
        chooser.setInitialFileName("transactions-" + LocalDate.now() + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        File file = chooser.showSaveDialog(table.getScene().getWindow()); // also asks before overwriting
        if (file != null && Dialogs.run(() -> CsvExporter.export(table.getItems(), file.toPath()))) {
            Dialogs.info("Exported " + countLabel.getText() + " to " + file.getName() + ".");
        }
    }

    private void openForm(String title, Transaction existing) {
        FXMLLoader loader = Views.load("transaction-form", services);
        TransactionFormController form = loader.getController();
        if (existing != null) {
            form.edit(existing);
        }
        if (Dialogs.form(title, loader.getRoot(), form::save)) {
            refresh();
        }
    }
}
