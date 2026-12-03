package com.financemanager.controller;

import com.financemanager.model.Account;
import com.financemanager.model.AccountBalance;
import com.financemanager.model.Money;
import com.financemanager.service.AmountParser;
import com.financemanager.service.Services;
import java.math.BigDecimal;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AccountsController {

    private final Services services;

    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private TableView<AccountBalance> table;
    @FXML private TableColumn<AccountBalance, String> nameColumn;
    @FXML private TableColumn<AccountBalance, BigDecimal> initialColumn;
    @FXML private TableColumn<AccountBalance, BigDecimal> balanceColumn;
    @FXML private Label totalLabel;

    public AccountsController(Services services) {
        this.services = services;
    }

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().account().name()));
        initialColumn.setCellValueFactory(row ->
                new ReadOnlyObjectWrapper<>(row.getValue().account().initialBalance()));
        balanceColumn.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().balance()));
        initialColumn.setCellFactory(column -> new MoneyCell<>(false));
        balanceColumn.setCellFactory(column -> new MoneyCell<>(false));

        var nothingSelected = table.getSelectionModel().selectedItemProperty().isNull();
        editButton.disableProperty().bind(nothingSelected);
        deleteButton.disableProperty().bind(nothingSelected);
        refresh();
    }

    private void refresh() {
        Dialogs.run(() -> {
            table.getItems().setAll(services.accounts().findAllWithBalances());
            totalLabel.setText("Total balance: " + Money.format(services.reports().totalBalance()));
        });
        table.sort();
    }

    @FXML
    private void add() {
        openForm("Add account", new Account(0, "", BigDecimal.ZERO));
    }

    @FXML
    private void edit() {
        openForm("Edit account", table.getSelectionModel().getSelectedItem().account());
    }

    @FXML
    private void delete() {
        Account account = table.getSelectionModel().getSelectedItem().account();
        if (Dialogs.confirm("Delete the account \"" + account.name() + "\"? This cannot be undone.")
                && Dialogs.run(() -> services.accounts().delete(account))) {
            refresh();
        }
    }

    private void openForm(String title, Account account) {
        TextField name = new TextField(account.name());
        TextField balance = new TextField(account.initialBalance().toPlainString());
        boolean saved = Dialogs.form(title,
                () -> services.accounts().save(
                        new Account(account.id(), name.getText(), AmountParser.parse(balance.getText()))),
                new Dialogs.Field("Name", name),
                new Dialogs.Field("Initial balance", balance));
        if (saved) {
            refresh();
        }
    }
}
