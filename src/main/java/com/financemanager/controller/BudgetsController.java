package com.financemanager.controller;

import com.financemanager.model.Budget;
import com.financemanager.model.BudgetStatus;
import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import com.financemanager.service.AmountParser;
import com.financemanager.service.Services;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Budgets of one month, compared with the actual spending. */
public class BudgetsController {

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    private final Services services;
    private YearMonth month = YearMonth.now();

    @FXML private Label monthLabel;
    @FXML private Label warningLabel;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private TableView<BudgetStatus> table;
    @FXML private TableColumn<BudgetStatus, String> categoryColumn;
    @FXML private TableColumn<BudgetStatus, BigDecimal> budgetColumn;
    @FXML private TableColumn<BudgetStatus, BigDecimal> spentColumn;
    @FXML private TableColumn<BudgetStatus, BigDecimal> remainingColumn;
    @FXML private TableColumn<BudgetStatus, BudgetStatus> progressColumn;

    public BudgetsController(Services services) {
        this.services = services;
    }

    @FXML
    private void initialize() {
        categoryColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().budget().category().name()));
        budgetColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().budget().amount()));
        spentColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().spent()));
        remainingColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().remaining()));
        progressColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue()));
        for (var column : List.of(budgetColumn, spentColumn, remainingColumn)) {
            column.setCellFactory(c -> new MoneyCell<>(false));
        }
        progressColumn.setCellFactory(column -> new BudgetProgressCell());

        var nothingSelected = table.getSelectionModel().selectedItemProperty().isNull();
        editButton.disableProperty().bind(nothingSelected);
        deleteButton.disableProperty().bind(nothingSelected);
        warningLabel.managedProperty().bind(warningLabel.visibleProperty()); // takes no space when hidden
        refresh();
    }

    private void refresh() {
        monthLabel.setText(month.format(MONTH_FORMAT));
        table.getItems().clear();
        Dialogs.run(() -> table.getItems().setAll(services.budgets().findStatuses(month)));
        table.sort();

        String overBudget = table.getItems().stream()
                .filter(BudgetStatus::isOverBudget)
                .map(status -> status.budget().category().name())
                .collect(Collectors.joining(", "));
        warningLabel.setText("Over budget: " + overBudget);
        warningLabel.setVisible(!overBudget.isEmpty());
    }

    @FXML
    private void previousMonth() {
        month = month.minusMonths(1);
        refresh();
    }

    @FXML
    private void nextMonth() {
        month = month.plusMonths(1);
        refresh();
    }

    @FXML
    private void add() {
        // Offering only categories without a budget avoids silently overwriting an existing one
        Set<Category> taken = table.getItems().stream()
                .map(status -> status.budget().category())
                .collect(Collectors.toSet());
        ComboBox<Choice<Category>> category = new ComboBox<>();
        services.categories().findAll().stream()
                .filter(c -> c.type() == CategoryType.EXPENSE && !taken.contains(c))
                .forEach(c -> category.getItems().add(new Choice<>(c.name(), c)));
        if (category.getItems().isEmpty()) {
            Dialogs.error("Every expense category already has a budget for this month.");
            return;
        }
        category.getSelectionModel().selectFirst();
        TextField amount = new TextField();
        boolean saved = Dialogs.form("Add budget",
                () -> services.budgets().save(category.getValue().value(), month, AmountParser.parse(amount.getText())),
                new Dialogs.Field("Category", category),
                new Dialogs.Field("Monthly limit", amount));
        if (saved) {
            refresh();
        }
    }

    @FXML
    private void edit() {
        Budget budget = table.getSelectionModel().getSelectedItem().budget();
        TextField amount = new TextField(budget.amount().toPlainString());
        boolean saved = Dialogs.form("Edit budget: " + budget.category().name(),
                () -> services.budgets().save(budget.category(), month, AmountParser.parse(amount.getText())),
                new Dialogs.Field("Monthly limit", amount));
        if (saved) {
            refresh();
        }
    }

    @FXML
    private void delete() {
        Budget budget = table.getSelectionModel().getSelectedItem().budget();
        if (Dialogs.confirm("Delete the " + budget.category().name() + " budget for "
                + month.format(MONTH_FORMAT) + "? Transactions are not affected.")
                && Dialogs.run(() -> services.budgets().delete(budget))) {
            refresh();
        }
    }
}
